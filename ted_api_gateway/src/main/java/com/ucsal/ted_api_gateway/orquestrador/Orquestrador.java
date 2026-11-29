package com.ucsal.ted_api_gateway.orquestrador;

import com.ucsal.ted_api_gateway.cliente.Client;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Orquestrador generico. Em todo POST/PUT/PATCH com JSON, valida cada campo que algum Client declara em campo()
 * no microsservico dono; depois a requisicao segue para o roteamento do yaml. Client novo entra sozinho no Map.
 */
@Component
public class Orquestrador extends OncePerRequestFilter {

    private static final Set<String> METODOS = Set.of("POST", "PUT", "PATCH");

    private final Map<String, Client<?>> porCampo = new HashMap<>();

    public Orquestrador(Map<String, Client<?>> clientes) {
        clientes.values().forEach(c -> { if (c.campo() != null) porCampo.put(c.campo(), c); });
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        String tipo = req.getContentType();
        return !METODOS.contains(req.getMethod()) || tipo == null || !tipo.contains("json")
                || req.getRequestURI().startsWith("/api/auth");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        byte[] bytes = req.getInputStream().readAllBytes();
        try {
            if (bytes.length > 0 && new String(bytes, StandardCharsets.UTF_8).trim().startsWith("{")) {
                validar(JsonParserFactory.getJsonParser().parseMap(new String(bytes, StandardCharsets.UTF_8)),
                        req.getHeader("Authorization"));
            }
        } catch (RegraException e) {
            erro(res, 422, "{\"detail\":\"" + e.getMessage() + "\"}");
            return;
        } catch (RestClientResponseException e) {
            erro(res, e.getStatusCode().value(), e.getResponseBodyAsString());
            return;
        } catch (ResourceAccessException e) {
            erro(res, 503, "{\"detail\":\"Servico indisponivel\"}");
            return;
        }
        chain.doFilter(repetivel(req, bytes), res);
    }

    private void validar(Object no, String token) {
        if (no instanceof Map<?, ?> m) {
            m.forEach((k, v) -> {
                var cliente = porCampo.get(String.valueOf(k));
                if (cliente != null && v != null) cliente.validar(v, token);
                validar(v, token);
            });
        } else if (no instanceof List<?> l) {
            l.forEach(i -> validar(i, token));
        }
    }

    private void erro(HttpServletResponse res, int status, String json) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.getWriter().write(json);
    }

    /** O corpo ja foi lido; devolve um request que o roteamento consegue ler de novo. */
    private HttpServletRequest repetivel(HttpServletRequest req, byte[] bytes) {
        return new HttpServletRequestWrapper(req) {
            @Override
            public ServletInputStream getInputStream() {
                var in = new ByteArrayInputStream(bytes);
                return new ServletInputStream() {
                    public int read() { return in.read(); }
                    public boolean isFinished() { return in.available() == 0; }
                    public boolean isReady() { return true; }
                    public void setReadListener(ReadListener l) { }
                };
            }
        };
    }
}

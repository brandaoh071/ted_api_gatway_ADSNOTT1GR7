package com.ucsal.ted_api_gateway.cliente;

import com.ucsal.ted_api_gateway.orquestrador.RegraException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Classe mae dos clientes. Cada microsservico = uma subclasse @Component (3 linhas);
 * o Spring junta todas num Map<String, Client<?>> que o orquestrador usa.
 */
public abstract class Client<T> {

    private final RestClient http;
    private final String servico;
    private final String path;
    private final Class<T> tipo;

    protected Client(RestClient.Builder builder, String servico, String path, Class<T> tipo) {
        this.http = builder.build();
        this.servico = servico;
        this.path = path;
        this.tipo = tipo;
    }

    public String campo() { return null; }

    protected boolean ativo(T recurso) { return true; }

    public void validar(Object id, String token) {
        try {
            T r = http.get().uri("http://" + servico + path + "/{id}", id)
                    .header("Authorization", token).retrieve().body(tipo);
            if (!ativo(r)) throw new RegraException(campo() + " " + id + " esta inativo");
        } catch (HttpClientErrorException.NotFound e) {
            throw new RegraException(campo() + " " + id + " nao encontrado");
        }
    }
}

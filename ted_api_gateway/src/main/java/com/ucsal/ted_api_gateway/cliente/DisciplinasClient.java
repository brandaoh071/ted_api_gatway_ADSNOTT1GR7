package com.ucsal.ted_api_gateway.cliente;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component("disciplinas")
class DisciplinasClient extends Client<Map> {
    DisciplinasClient(@org.springframework.beans.factory.annotation.Qualifier("lb") RestClient.Builder b) { super(b, "ms-disciplinas", "/api/disciplinas", Map.class); }

    @Override public String campo() { return "disciplinaId"; }
    @Override protected boolean ativo(Map r) { return "ATIVO".equals(r.get("status")); }
}

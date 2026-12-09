package pe.edu.upt.sgitec.apigateway.configuration;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;
import static org.mockito.Mockito.*;

class GatewayProtegidoTest {
    @Test
    void verificar() throws Exception {
        var filtro = new FiltroJwt(mock(JwtGateway.class));
        var ex = MockServerWebExchange.from(MockServerHttpRequest.get("/api/inventario/activos").build());
        var chain = mock(GatewayFilterChain.class);
        filtro.filter(ex, chain).block();
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getResponse().getStatusCode());
        verifyNoInteractions(chain);
    }
}

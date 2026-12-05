package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.clients.AuthClient;
import br.com.qa.restfulbooker.clients.BookingClient;
import br.com.qa.restfulbooker.models.DatasReserva;
import br.com.qa.restfulbooker.models.Reserva;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

class ReservaNegativosTest {

    private static final int ID_INEXISTENTE = 999_999_999;
    private static String token;
    private final BookingClient reservas = new BookingClient();

    @BeforeAll
    static void obterToken() {
        token = new AuthClient().obterToken();
    }

    private int criarReserva() {
        Reserva reserva = new Reserva("Neg" + System.currentTimeMillis(), "Automacao",
                new BigDecimal("150"), true, new DatasReserva("2027-01-10", "2027-01-13"), null);
        return reservas.criar(reserva).then().statusCode(200).extract().path("bookingid");
    }

    @Test
    @DisplayName("Consultar reserva inexistente responde 404")
    void consultarInexistente() {
        reservas.buscar(ID_INEXISTENTE).then().statusCode(404);
    }

    @Test
    @DisplayName("Alterar sem token responde 403")
    void alterarSemToken() {
        int id = criarReserva();
        reservas.atualizarSemToken(id, Map.of("firstname", "X")).then().statusCode(403);
        reservas.excluir(id, token);
    }

    @Test
    @DisplayName("Excluir com token inválido responde 403")
    void excluirComTokenInvalido() {
        int id = criarReserva();
        reservas.excluir(id, "token-invalido").then().statusCode(403);
        reservas.excluir(id, token);
    }

    @Test
    @DisplayName("Consultar com Accept em lista responde 418 [observado; o HTTP permite lista]")
    void consultarComAcceptEmLista() {
        int id = criarReserva();
        reservas.buscarComAcceptEmLista(id).then().statusCode(418);
        reservas.excluir(id, token);
    }
    
}
package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.clients.AuthClient;
import br.com.qa.restfulbooker.clients.BookingClient;
import br.com.qa.restfulbooker.models.DatasReserva;
import br.com.qa.restfulbooker.models.Reserva;
import br.com.qa.restfulbooker.models.ReservaCriada;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ReservaCrudTest {

    private static String token;
    private final BookingClient reservas = new BookingClient();

    @BeforeAll
    static void obterToken() {
        token = new AuthClient().obterToken();
    }

    private Reserva novaReserva(String nome) {
        return new Reserva(nome, "Automacao", new BigDecimal("150"), true,
                new DatasReserva("2027-01-10", "2027-01-13"), "Cafe da manha");
    }

    @Test
    @DisplayName("Criar reserva devolve id e os mesmos dados enviados")
    void criarReserva() {
        Reserva enviada = novaReserva("Crud" + System.currentTimeMillis());

        ReservaCriada criada = reservas.criar(enviada)
            .then()
                .statusCode(200)
            .extract()
                .as(ReservaCriada.class);

        assertAll(
                () -> assertNotNull(criada.bookingid(), "bookingid não veio na resposta"),
                () -> assertEquals(enviada.firstname(), criada.booking().firstname()),
                () -> assertEquals(0, enviada.totalprice().compareTo(criada.booking().totalprice()),
                        "totalprice divergente"),
                () -> assertEquals(enviada.bookingdates(), criada.booking().bookingdates()));

        reservas.excluir(criada.bookingid(), token);
    }

    @Test
    @DisplayName("Fluxo completo: criar, consultar, PUT, PATCH, excluir e consultar de novo")
    void fluxoCompleto() {
        int id = reservas.criar(novaReserva("Crud" + System.currentTimeMillis()))
            .then()
                .statusCode(200)
            .extract()
                .path("bookingid");

        reservas.buscar(id).then().statusCode(200);

        Reserva alterada = novaReserva("Alterada" + System.currentTimeMillis());
        reservas.atualizar(id, alterada, token)
            .then()
                .statusCode(200)
                .body("firstname", equalTo(alterada.firstname()));

        reservas.atualizarParcial(id, Map.of("lastname", "Parcial"), token)
            .then()
                .statusCode(200)
                .body("lastname", equalTo("Parcial"))
                .body("firstname", equalTo(alterada.firstname()));

        reservas.excluir(id, token).then().statusCode(201);

        reservas.buscar(id).then().statusCode(404);
    }
}
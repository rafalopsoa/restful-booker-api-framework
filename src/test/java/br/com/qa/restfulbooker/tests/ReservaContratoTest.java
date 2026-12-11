package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.factories.ReservaFactory;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.TesteBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import io.qameta.allure.Feature;

@Feature("Reservas - contrato")
@Tag(Tags.CONTRATO)
class ReservaContratoTest extends TesteBase {

    @Test
    @DisplayName("GET /booking devolve lista de ids no formato do contrato")
    void contratoListaDeIds() {
        reservas.listarIds()
            .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/lista-ids-schema.json"));
    }

    @Test
    @DisplayName("POST /booking devolve id + reserva no formato do contrato")
    void contratoReservaCriada() {
        int id = reservas.criar(ReservaFactory.valida())
            .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/reserva-criada-schema.json"))
            .extract()
                .path("bookingid");
        registrarParaLimpeza(id);
    }

    @Test
    @DisplayName("GET /booking/{id} devolve reserva no formato do contrato")
    void contratoReserva() {
        int id = criarReservaDeTeste(ReservaFactory.valida());
        reservas.buscar(id)
            .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/reserva-schema.json"));
    }
}
package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.factories.ReservaBuilder;
import br.com.qa.restfulbooker.factories.ReservaFactory;
import br.com.qa.restfulbooker.models.Reserva;
import br.com.qa.restfulbooker.models.ReservaCriada;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.TesteBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import io.qameta.allure.Feature;
import io.qameta.allure.Allure;

@Feature("Reservas - CRUD")
class ReservaCrudTest extends TesteBase {

    @Test
    @Tag(Tags.SMOKE)
    @DisplayName("Criar reserva devolve id e os mesmos dados enviados")
    void criarReserva() {
        Reserva enviada = ReservaFactory.valida();

        ReservaCriada criada = reservas.criar(enviada)
            .then()
                .statusCode(200)
            .extract()
                .as(ReservaCriada.class);
        registrarParaLimpeza(criada.bookingid());

        assertAll(
                () -> assertNotNull(criada.bookingid(), "bookingid não veio na resposta"),
                () -> assertEquals(enviada.firstname(), criada.booking().firstname()),
                () -> assertEquals(enviada.lastname(), criada.booking().lastname()),
                () -> assertEquals(0, enviada.totalprice().compareTo(criada.booking().totalprice()),
                        "totalprice divergente"),
                () -> assertEquals(enviada.depositpaid(), criada.booking().depositpaid()),
                () -> assertEquals(enviada.bookingdates(), criada.booking().bookingdates()));
    }

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Fluxo completo: criar, consultar, alterar (PUT), alterar parcial (PATCH) e excluir")
    void fluxoCompleto() {
        int id = Allure.step("Criar reserva", () -> criarReservaDeTeste(ReservaFactory.valida()));

        Allure.step("Consultar a reserva criada", () -> {
            reservas.buscar(id).then().statusCode(200);
        });

        Reserva alterada = ReservaFactory.valida();
        Allure.step("Alterar a reserva inteira (PUT)", () -> {
            reservas.atualizar(id, alterada, token())
                .then()
                    .statusCode(200)
                    .body("firstname", equalTo(alterada.firstname()));
        });

        Allure.step("Alterar só o sobrenome (PATCH)", () -> {
            reservas.atualizarParcial(id, Map.of("lastname", "Parcial"), token())
                .then()
                    .statusCode(200)
                    .body("lastname", equalTo("Parcial"))
                    .body("firstname", equalTo(alterada.firstname()));
        });

        Allure.step("Excluir [201 observado; convenção seria 200 ou 204]", () -> {
            reservas.excluir(id, token()).then().statusCode(201);
        });

        Allure.step("Consultar de novo: não deve existir", () -> {
            reservas.buscar(id).then().statusCode(404);
        });
    }
    
    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Reserva sem depósito é gravada com depositpaid false")
    void criarSemDeposito() {
        int id = criarReservaDeTeste(ReservaFactory.semDeposito());
        reservas.buscar(id).then().statusCode(200).body("depositpaid", equalTo(false));
    }
    
    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Criar reserva montada pelo builder com nome e total definidos")
    void criarComBuilder() {
        Reserva enviada = ReservaBuilder.uma()
                .comNome(ReservaFactory.nomeUnico())
                .comTotal("200")
                .construir();

        int id = criarReservaDeTeste(enviada);

        reservas.buscar(id)
            .then()
                .statusCode(200)
                .body("firstname", equalTo(enviada.firstname()));
    }
}
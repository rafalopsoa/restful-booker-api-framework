package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.factories.ReservaFactory;
import br.com.qa.restfulbooker.models.Reserva;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.TesteBase;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Feature("Reservas - regras de negócio")
class ReservaRegraNegocioTest extends TesteBase {

    @ParameterizedTest(name = "totalprice inteiro {0} é gravado sem alteração")
    @ValueSource(strings = {"0", "1", "150", "999999"})
    @Tag(Tags.REGRESSAO)
    void totalInteiroPreservado(String valor) {
        verificarTotalGravado(new BigDecimal(valor));
    }

    @ParameterizedTest(name = "totalprice decimal {0} é gravado sem perder centavos")
    @ValueSource(strings = {"150.50", "100.10", "0.01"})
    @Tag(Tags.BUG_CONHECIDO) // BUG-001: relatado por terceiros; confirme e registre no docs/BUGS.md
    void totalDecimalPreservado(String valor) {
        verificarTotalGravado(new BigDecimal(valor));
    }

    @Test
    @Tag(Tags.BUG_CONHECIDO) // BUG-006: totalprice negativo é aceito
    @DisplayName("totalprice negativo deve ser rejeitado com 4xx")
    void totalNegativoRejeitado() {
        tentarCriar(ReservaFactory.comTotal(new BigDecimal("-1")))
            .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    @Test
    @Tag(Tags.BUG_CONHECIDO) // BUG-003: checkout anterior ao checkin é aceito
    @DisplayName("checkout antes do checkin deve ser rejeitado com 4xx")
    void checkoutAntesDoCheckinRejeitado() {
        tentarCriar(ReservaFactory.comDatas("2027-01-10", "2027-01-05"))
            .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    // Regra decidida no diário (Exercício 3 do Módulo 10): zero diárias não é uma reserva.
    @Test
    @Tag(Tags.BUG_CONHECIDO) // BUG-005: checkout igual ao checkin (zero diárias) é aceito
    @DisplayName("checkout igual ao checkin (zero diárias) deve ser rejeitado com 4xx")
    void checkoutIgualAoCheckinRejeitado() {
        tentarCriar(ReservaFactory.comDatas("2027-01-10", "2027-01-10"))
            .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    @Test
    @Tag(Tags.BUG_CONHECIDO) // BUG-002: relatado por terceiros; confirme e registre no docs/BUGS.md
    @DisplayName("Data fora do formato AAAA-MM-DD deve ser rejeitada com 4xx")
    void dataInvalidaRejeitada() {
        tentarCriar(ReservaFactory.comDatas("10/01/2027", "15/01/2027"))
            .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }

    private void verificarTotalGravado(BigDecimal enviado) {
        int id = criarReservaDeTeste(ReservaFactory.comTotal(enviado));

        BigDecimal gravado = reservas.buscar(id)
            .then()
                .statusCode(200)
            .extract()
                .as(Reserva.class)
                .totalprice();

        // compareTo, não equals: new BigDecimal("150.50").equals(new BigDecimal("150.5")) é false.
        assertEquals(0, enviado.compareTo(gravado),
                () -> "totalprice enviado " + enviado + ", gravado " + gravado);
    }
}

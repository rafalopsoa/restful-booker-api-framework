package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.factories.ReservaFactory;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.TesteBase;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThan;

/** As tags ficam nos métodos: um deles é bug-conhecido e não pode herdar regressao da classe. */
@Feature("Reservas - cenários negativos")
class ReservaNegativosTest extends TesteBase {

    private static final int ID_INEXISTENTE = 999_999_999;

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Consultar reserva inexistente responde 404")
    void consultarInexistente() {
        reservas.buscar(ID_INEXISTENTE).then().statusCode(404);
    }

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Alterar sem token responde 403")
    void alterarSemToken() {
        int id = criarReservaDeTeste(ReservaFactory.valida());
        reservas.atualizarSemToken(id, ReservaFactory.valida()).then().statusCode(403);
    }

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Excluir com token inválido responde 403")
    void excluirComTokenInvalido() {
        int id = criarReservaDeTeste(ReservaFactory.valida());
        reservas.excluir(id, "token-invalido").then().statusCode(403);
    }

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Consultar com Accept em lista responde 418 [observado: a API só aceita valor exato]")
    void consultarComAcceptEmLista() {
        int id = criarReservaDeTeste(ReservaFactory.valida());
        reservas.buscarComAcceptEmLista(id).then().statusCode(418);
    }

    @Test
    @Tag(Tags.BUG_CONHECIDO) // BUG-004: corpo sem campo obrigatório responde 500
    @DisplayName("Criar sem firstname deve ser rejeitado com erro do cliente (4xx), não do servidor")
    void criarSemCampoObrigatorio() {
        tentarCriar(ReservaFactory.semNome())
            .then()
                .statusCode(allOf(greaterThanOrEqualTo(400), lessThan(500)));
    }
}

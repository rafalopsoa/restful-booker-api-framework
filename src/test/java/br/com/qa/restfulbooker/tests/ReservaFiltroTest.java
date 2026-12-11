package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.factories.ReservaFactory;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.TesteBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;
import io.qameta.allure.Feature;

@Feature("Reservas - filtros")
@Tag(Tags.REGRESSAO)
class ReservaFiltroTest extends TesteBase {

    @Test
    @DisplayName("Zero-row: o filtro por firstname não traz reserva de outro nome")
    void filtroPorNomeSemVazamento() {
        String nome = ReservaFactory.nomeUnico();
        int id1 = criarReservaDeTeste(ReservaFactory.comNome(nome));
        int id2 = criarReservaDeTeste(ReservaFactory.comNome(nome));

        List<Integer> ids = reservas.listarIds(Map.of("firstname", nome))
            .then()
                .statusCode(200)
            .extract()
                .jsonPath().getList("bookingid", Integer.class);

        // Consulta de violações: reservas devolvidas cujo firstname NÃO é o filtrado.
        List<Integer> violacoes = ids.stream()
                .filter(id -> !nome.equals(reservas.buscar(id).then().statusCode(200)
                        .extract().path("firstname")))
                .toList();

        assertAll(
                () -> assertTrue(violacoes.isEmpty(), "Reservas fora do filtro: " + violacoes),
                () -> assertTrue(ids.containsAll(List.of(id1, id2)),
                        "O filtro não trouxe as reservas criadas. Devolvidos: " + ids));
        
        
    }
    
    @Test
    @DisplayName("Zero-row: o filtro por lastname não traz reserva de outro sobrenome")
    void filtroPorSobrenomeSemVazamento() {
        String sobrenome = ReservaFactory.nomeUnico();
        int id1 = criarReservaDeTeste(ReservaFactory.comSobrenome(sobrenome));
        int id2 = criarReservaDeTeste(ReservaFactory.comSobrenome(sobrenome));

        List<Integer> ids = reservas.listarIds(Map.of("lastname", sobrenome))
            .then()
                .statusCode(200)
            .extract()
                .jsonPath().getList("bookingid", Integer.class);

        List<Integer> violacoes = ids.stream()
                .filter(id -> !sobrenome.equals(reservas.buscar(id).then().statusCode(200)
                        .extract().path("lastname")))
                .toList();

        assertAll(
                () -> assertTrue(violacoes.isEmpty(), "Reservas fora do filtro: " + violacoes),
                () -> assertTrue(ids.containsAll(List.of(id1, id2)),
                        "O filtro não trouxe as reservas criadas. Devolvidos: " + ids));
    }
}
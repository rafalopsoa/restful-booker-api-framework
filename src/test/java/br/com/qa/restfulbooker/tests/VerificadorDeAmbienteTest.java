package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.support.Diagnostico;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.VerificadorDeAmbiente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa o PRÓPRIO VerificadorDeAmbiente sem depender de internet nem do Beeceptor.
 * Não estende TesteBase de propósito: o ambiente "fora do ar" é o cenário do teste.
 */
import io.qameta.allure.Feature;

@Feature("Framework - triagem de ambiente")
class VerificadorDeAmbienteTest {

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Porta sem servidor é diagnosticada como indisponível")
    void reconhecePortaFechada() {
        Diagnostico diagnostico = new VerificadorDeAmbiente(
                "http://localhost:65000", "/ping", 201).diagnosticar();

        assertAll(
                () -> assertFalse(diagnostico.disponivel(), "Deveria estar indisponível"),
                () -> assertTrue(diagnostico.motivo().contains("não respondeu"),
                        "Motivo inesperado: " + diagnostico.motivo()));
    }
}
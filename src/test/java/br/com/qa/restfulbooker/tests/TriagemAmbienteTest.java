package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.config.Config;
import br.com.qa.restfulbooker.support.Diagnostico;
import br.com.qa.restfulbooker.support.Tags;
import br.com.qa.restfulbooker.support.VerificadorDeAmbiente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testa o PRÓPRIO framework: o VerificadorDeAmbiente reconhece ambiente fora do ar?
 * Roda só com -Denv=beeceptor (falhas simuladas). Não estende TesteBase de propósito:
 * aqui o ambiente "quebrado" é o cenário do teste, não um motivo para abortar.
 */
import io.qameta.allure.Feature;

@Feature("Framework - triagem de ambiente")
@Tag(Tags.BEECEPTOR)
class TriagemAmbienteTest {

    @Test
    @DisplayName("Ambiente respondendo 503 é diagnosticado como indisponível")
    void reconhece503() {
        Diagnostico diagnostico = new VerificadorDeAmbiente(
                Config.baseUri(), Config.obter("cenario.indisponivel.caminho"), 200).diagnosticar();

        assertAll(
                () -> assertFalse(diagnostico.disponivel(), "Deveria estar indisponível"),
                () -> assertTrue(diagnostico.motivo().contains("503"),
                        "O motivo deveria citar o status 503: " + diagnostico.motivo()));
    }

    @Test
    @DisplayName("Ambiente lento é diagnosticado como indisponível dentro do timeout")
    void reconheceLentidao() {
        Instant inicio = Instant.now();
        Diagnostico diagnostico = new VerificadorDeAmbiente(
                Config.baseUri(), Config.obter("cenario.lento.caminho"), 200).diagnosticar();
        Duration duracao = Duration.between(inicio, Instant.now());

        Duration limite = Config.timeoutLeitura().plusSeconds(3);
        assertAll(
                () -> assertFalse(diagnostico.disponivel(), "Deveria estar indisponível"),
                () -> assertTrue(duracao.compareTo(limite) < 0,
                        "Demorou " + duracao.toMillis() + " ms; o limite era " + limite.toMillis() + " ms"));
    }
}
package br.com.qa.restfulbooker.support;

import br.com.qa.restfulbooker.config.Config;
import br.com.qa.restfulbooker.specs.Specs;

import static io.restassured.RestAssured.given;

/**
 * Pergunta ao ambiente "você está de pé?" antes da suíte começar.
 * Nunca lança exceção: devolve um Diagnostico, para quem chamou decidir o que fazer.
 */
public class VerificadorDeAmbiente {

    private final String baseUri;
    private final String caminho;
    private final int statusEsperado;

    public VerificadorDeAmbiente() {
        this(Config.baseUri(), Config.caminhoSaude(), Config.statusSaudeEsperado());
    }

    public VerificadorDeAmbiente(String baseUri, String caminho, int statusEsperado) {
        this.baseUri = baseUri;
        this.caminho = caminho;
        this.statusEsperado = statusEsperado;
    }

    public Diagnostico diagnosticar() {
        String alvo = baseUri + caminho;
        try {
            int status = given()
                    .baseUri(baseUri)
                    .config(Specs.configuracao())
                .when()
                    .get(caminho)
                .then()
                    .extract()
                    .statusCode();
            if (status == statusEsperado) {
                return Diagnostico.ok();
            }
            return Diagnostico.falha(alvo + " respondeu " + status + " (esperado " + statusEsperado + ")");
        } catch (Exception e) {
            return Diagnostico.falha(alvo + " não respondeu: "
                    + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
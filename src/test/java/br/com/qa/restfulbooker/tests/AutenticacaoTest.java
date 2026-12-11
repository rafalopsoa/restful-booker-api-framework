package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.support.TesteBase;
import br.com.qa.restfulbooker.clients.AuthClient;
import br.com.qa.restfulbooker.config.Config;
import br.com.qa.restfulbooker.models.Credenciais;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import br.com.qa.restfulbooker.support.TesteBase;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import br.com.qa.restfulbooker.support.Tags;
import org.junit.jupiter.api.Tag;

import io.qameta.allure.Feature;

@Feature("Autenticação")
class AutenticacaoTest extends TesteBase{
	
    private final AuthClient auth = new AuthClient();

    @Test
    @Tag(Tags.SMOKE)    
    @DisplayName("Credencial válida gera token")
    void credencialValidaGeraToken() {
        auth.criarToken(new Credenciais(Config.usuario(), Config.senha()))
            .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()));
    }

    @Test
    @Tag(Tags.REGRESSAO)
    @DisplayName("Senha errada não gera token [status e corpo: confirme no seu diário do Módulo 02]")
    void senhaErradaNaoGeraToken() {
        auth.criarToken(new Credenciais(Config.usuario(), "senha-errada"))
            .then()
                .statusCode(200)
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }
    
    @Test
    @Tag(Tags.CONTRATO)
    @DisplayName("POST /auth devolve token no formato do contrato")
    void contratoToken() {
        auth.criarToken(new Credenciais(Config.usuario(), Config.senha()))
            .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/token-schema.json"));
    }
}



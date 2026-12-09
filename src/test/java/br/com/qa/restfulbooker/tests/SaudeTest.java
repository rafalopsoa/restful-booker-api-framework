package br.com.qa.restfulbooker.tests;

import br.com.qa.restfulbooker.support.TesteBase;
import br.com.qa.restfulbooker.config.Config;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;

import br.com.qa.restfulbooker.support.Tags;
import org.junit.jupiter.api.Tag;

@Tag(Tags.SMOKE)

class SaudeTest extends TesteBase{

	@Test
	@DisplayName("GET /ping responde 201 em menos de 20 segundos [201 observado, convenção seria 200]")
	void pingResponde() {
		given()
				.baseUri(Config.baseUri())
			.when()
				.get("/ping")
			.then()
				.statusCode(201)
				.time(lessThan(20000L));
	}
	
	@Test
	void mostrarConfiguracao() {
	    System.out.println("Ambiente: " + Config.ambiente());
	    System.out.println("Base URI: " + Config.baseUri());
	    System.out.println("Timeout de leitura: " + Config.timeoutLeitura());
	}
	
	
}

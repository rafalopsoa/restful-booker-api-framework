package br.com.qa.restfulbooker.clients;

import br.com.qa.restfulbooker.config.Config;
import br.com.qa.restfulbooker.models.Credenciais;
import br.com.qa.restfulbooker.specs.Specs;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

/** Tudo o que é HTTP do recurso /auth.Não faz asserção de regra: só devolve a resposta. */

public class AuthClient {
	
	private static final String AUTH = "/auth";
	
	public Response criarToken(Credenciais credenciais) {
		return given()
				.spec(Specs.requisicaoSemEvidencia())
				.body(credenciais)
			.when()
				.post(AUTH);
	}
	
	 /** Atalho para os outros testes: obtém um token válido ou falha com mensagem clara. */
	
	public String obterToken() {
		return criarToken(new Credenciais(Config.usuario(), Config.senha()))
				.then()
					.statusCode(200)
					.body("token", notNullValue())
				.extract()
					.path("token");
	}

}

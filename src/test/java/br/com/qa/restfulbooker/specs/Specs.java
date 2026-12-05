package br.com.qa.restfulbooker.specs;

import br.com.qa.restfulbooker.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.common.config.NumberReturnType;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.JsonConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Especificações reutilizáveis: tudo o que toda requisição tem em comum fica aqui. */


public final class Specs {
	
	private Specs() {
		
	}

	public static RestAssuredConfig configuracao() {
	    return RestAssuredConfig.config()
	            .httpClient(HttpClientConfig.httpClientConfig()
	                    .connectTimeout(Config.timeoutConexao())
	                    .readTimeout(Config.timeoutLeitura()))
	            .jsonConfig(JsonConfig.jsonConfig()
	                    .numberReturnType(NumberReturnType.BIG_DECIMAL))
	            .logConfig(LogConfig.logConfig()
	                    .enableLoggingOfRequestAndResponseIfValidationFails());
	}
	
	/** Requisição padrão: JSON e Accept JSON, com log só quando uma verificação falhar. */
	
	public static RequestSpecification requisicao() {
		return base()
				.setAccept("application/json")
				.build();
	}
	
	/** Sem Accept explícito: o Rest Assured envia o padrão dele.Usada para investigar o 418. */
	
	public static RequestSpecification requisicaoSemAccept() {
		return base().build();
	}
	
	private static RequestSpecBuilder base() {
		return new RequestSpecBuilder()
				.setBaseUri(Config.baseUri())
				.setContentType(ContentType.JSON)
				.setConfig(configuracao());
	}
	
}

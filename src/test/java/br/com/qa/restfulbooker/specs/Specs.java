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

import io.qameta.allure.restassured.AllureRestAssured;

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
		
    /** Requisição padrão: JSON, Accept JSON, timeouts, log na falha e evidência no Allure. */
    public static RequestSpecification requisicao() {
        return base()
                .setAccept("application/json")
                .addFilter(new AllureRestAssured())
                .build();
    }

    /** Sem Accept definido na spec: usada para investigar o 418 (Accept em lista). */
    public static RequestSpecification requisicaoSemAccept() {
        return base()
                .addFilter(new AllureRestAssured())
                .build();
    }

    /** Para /auth: SEM filtro do Allure, para a senha não ir parar no relatório. */
    public static RequestSpecification requisicaoSemEvidencia() {
        return base()
                .setAccept("application/json")
                .build();
    }	
	private static RequestSpecBuilder base() {
		return new RequestSpecBuilder()
				.setBaseUri(Config.baseUri())
				.setContentType(ContentType.JSON)
				.setConfig(configuracao());
	}
	
}

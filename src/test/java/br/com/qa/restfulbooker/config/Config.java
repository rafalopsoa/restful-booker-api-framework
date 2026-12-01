package br.com.qa.restfulbooker.config;
/** Versão inicial: valores fixos.No Módulo 06, eles passam a vir de arquivo por ambiente. */

public final class Config {
	
	private Config() {
		
	}

	public static String baseUri() {
		return "https://restful-booker.herokuapp.com";
	}
	
	public static String usuario() {
		return "admin";
	}
	
	public static String senha() {
		String senha = System.getenv("RB_SENHA");
		if (senha == null || senha.isBlank()) {
			throw new IllegalStateException("Variável de ambiente RB_SENHA não definida.");
		}
		
		return senha;
	}
}

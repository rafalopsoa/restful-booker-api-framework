package br.com.qa.restfulbooker.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Lê a configuração do ambiente escolhido com -Denv=publico|beeceptor (padrão: publico).
 * Ordem de prioridade: -Dchave=valor (linha de comando) > arquivo ambientes/<env>.properties.
 * Segredos (senha) vêm só de variável de ambiente, nunca de arquivo versionado.
 */

public final class Config {
	
	private static final String AMBIENTE = System.getProperty("env", "publico");
	private static final Properties PROPRIEDADES = carregar(AMBIENTE);
	
	private Config() {
		
	}
	
	private static Properties carregar(String ambiente) {
			String arquivo = "ambientes/" + ambiente + ".properties";
			Properties propriedades = new Properties();
			try (InputStream entrada = Config.class.getClassLoader().getResourceAsStream(arquivo)){
				if (entrada == null) {
					throw new IllegalStateException(
							"Arquivo de ambiente não encontrado: " + arquivo + ". Use -Denv=publico ou -Denv=beeceptor.");
					
				}
				propriedades.load(entrada);
			} catch (IOException e) {
				throw new UncheckedIOException("Falha ao ler " + arquivo, e);
			}
			return propriedades;
	}
	
	public static String ambiente() {
		return AMBIENTE;
	}
	
	public static String obter(String chave) {
		String valor = System.getProperty(chave, PROPRIEDADES.getProperty(chave));
		if (valor == null || valor.isBlank()) {
			throw new IllegalStateException(
					"Configuração ausente: '" + chave + "' no ambiente '" + AMBIENTE + "'.");
		}
		return valor.trim();
	}
	
	public static String baseUri() {
		return obter("base.uri");
	}
	
	public static String caminhoSaude() {
		return obter("saude.caminho");
	}
	
	public static int statusSaudeEsperado() {
		return Integer.parseInt(obter("saude.status.esperado"));
	}
	
	public static Duration timeoutConexao() {
		return Duration.ofSeconds(Long.parseLong(obter("timeout.conexao.segundos")));
	}
	
	public static Duration timeoutLeitura() {
		return Duration.ofSeconds(Long.parseLong(obter("timeout.leitura.segundos")));
	}
	
	public static String usuario() {
		return obter("auth.usuario");
	}
	
	public static String senha() {
		String senha = System.getenv("RB_SENHA");
		if (senha == null || senha.isBlank()) {
			throw new IllegalStateException(
					"Variável de ambiente RB_SENHA não definida. " + "Defina-a no terminal, na Run Configuration do Eclipse ou nos Secrets do GitHub.");
		}
		return senha;
	}
/*	private Config() {
		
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
	}*/
	
	
}

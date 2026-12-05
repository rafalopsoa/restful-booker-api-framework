package br.com.qa.restfulbooker.clients;

import br.com.qa.restfulbooker.specs.Specs;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Tudo o que é HTTP do recurso /booking.Os testes nunca escrevem URL: chamam estes métodos. */

public class BookingClient {
	
	private static final String RESERVAS = "/booking";
	private static final String RESERVA = "/booking/{id}";
	
	public Response listarIds() {
		return given()
				.spec(Specs.requisicao())
			.when()
				.get(RESERVAS);
	}
	
	public Response listarIds(Map<String, ?> filtros) {
		return given()
				.spec(Specs.requisicao())
				.queryParams(filtros)
			.when()
				.get(RESERVAS);
	}
	
	public Response listarPorNome(String firstname) {
	    return listarIds(Map.of("firstname", firstname));
	}
	
	public Response buscar (int id) {
		return given()
				.spec(Specs.requisicaoSemAccept())
				.pathParam("id", id)
			.when()
				.get(RESERVA);
	}
	
	/** Envia o Accept em lista (o ContentType.JSON do Rest Assured). O Restful-booker responde 418. */
	public Response buscarComAcceptEmLista(int id) {
	    return given()
	            .spec(Specs.requisicaoSemAccept())
	            .accept(ContentType.JSON)
	            .pathParam("id", id)
	        .when()
	            .get(RESERVA);
	}
	
	public Response criar(Object reserva) {
		return given()
				.spec(Specs.requisicao())
				.body(reserva)
			.when()
				.post(RESERVAS);
	}
	
	public Response atualizar(int id, Object reserva, String token) {
		return given()
				.spec(Specs.requisicao())
				.cookie("token", token)
				.pathParam("id", id)
				.body(reserva)
			.when()
				.put(RESERVA);
	}
	
	public Response atualizarParcial(int id, Map<String, ?> campos, String token) {
		return given()
				.spec(Specs.requisicao())
				.cookie("token", token)
				.pathParam("id", id)
				.body(campos)
			.when()
				.patch(RESERVA);
	}
	
	public Response excluir(int id, String token) {
		return given()
				.spec(Specs.requisicao())
				.cookie("token", token)
				.pathParam("id", id)
			.when()
				.delete(RESERVA);
	}
	
	public Response atualizarSemToken(int id, Object reserva) {
		return given()
				.spec(Specs.requisicao())
				.pathParam("id", id)
				.body(reserva)
			.when()
				.put(RESERVA);
	}
	
	public Response excluirSemToken(int id) {
		return given()
				.spec(Specs.requisicao())
				.pathParam("id", id)
			.when()
				.delete(RESERVA);
	}

}

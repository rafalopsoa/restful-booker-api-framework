package br.com.qa.restfulbooker.support;

import br.com.qa.restfulbooker.clients.AuthClient;
import br.com.qa.restfulbooker.clients.BookingClient;
import br.com.qa.restfulbooker.config.Config;
import br.com.qa.restfulbooker.models.Reserva;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Base de todos os testes que falam com o Restful-booker:
 * 1) verifica o ambiente antes de cada classe de teste (Módulo 11);
 * 2) fornece o token sob demanda;
 * 3) apaga, depois de cada teste, as reservas que o teste criou.
 */
public abstract class TesteBase {

    private static Diagnostico diagnostico;
    private static String token;

    protected final BookingClient reservas = new BookingClient();
    private final List<Integer> idsParaExcluir = new ArrayList<>();

    @BeforeAll
    static void verificarAmbiente() {
        if (diagnostico == null) {
            diagnostico = new VerificadorDeAmbiente().diagnosticar();
        }
        assumeTrue(diagnostico.disponivel(),
                () -> "AMBIENTE INDISPONÍVEL [" + Config.ambiente() + "]: " + diagnostico.motivo()
                        + " | Testes abortados: isto não é defeito da aplicação.");
    }

    protected static String token() {
        if (token == null) {
            token = new AuthClient().obterToken();
        }
        return token;
    }

    /** Cria a reserva, guarda o id para limpeza e devolve o id. */
    protected int criarReservaDeTeste(Reserva reserva) {
        int id = reservas.criar(reserva)
            .then()
                .statusCode(200)
            .extract()
                .path("bookingid");
        idsParaExcluir.add(id);
        return id;
    }

    /**
     * Para testes negativos de criação: devolve a resposta sem exigir sucesso.
     * Se a API aceitar indevidamente (200), a reserva criada também entra na limpeza.
     */
    protected Response tentarCriar(Reserva reserva) {
        Response resposta = reservas.criar(reserva);
        if (resposta.statusCode() == 200) {
            Integer id = resposta.path("bookingid");
            if (id != null) {
                idsParaExcluir.add(id);
            }
        }
        return resposta;
    }

    /** Para testes que criam a reserva por conta própria e só precisam registrar a limpeza. */
    protected void registrarParaLimpeza(int id) {
        idsParaExcluir.add(id);
    }

    @AfterEach
    void excluirReservasCriadas() {
        for (Integer id : idsParaExcluir) {
            int status = reservas.excluir(id, token()).statusCode();
            if (status != 201 && status != 404 && status != 405) {
                System.err.println("Aviso: não consegui limpar a reserva " + id + " (status " + status + ")");
            }
        }
        idsParaExcluir.clear();
    }
}
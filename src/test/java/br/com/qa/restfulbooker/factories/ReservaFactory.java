package br.com.qa.restfulbooker.factories;

import br.com.qa.restfulbooker.models.DatasReserva;
import br.com.qa.restfulbooker.models.Reserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Gera massa de dados válida e única.Cada teste cria a sua; nenhum depende de dado alheio. */
public final class ReservaFactory {

    private ReservaFactory() {
    }

    /** Nome único por chamada: evita colisão entre testes e com dados de outras pessoas. */
    public static String nomeUnico() {
        return "QA" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public static DatasReserva datasFuturas() {
        LocalDate checkin = LocalDate.now().plusDays(30);
        return new DatasReserva(checkin.toString(), checkin.plusDays(3).toString());
    }

    public static Reserva valida() {
        return new Reserva(nomeUnico(), "Automacao", new BigDecimal("150"), true,
                datasFuturas(), "Cafe da manha");
    }

    public static Reserva comNome(String nome) {
        Reserva base = valida();
        return new Reserva(nome, base.lastname(), base.totalprice(), base.depositpaid(),
                base.bookingdates(), base.additionalneeds());
    }
    
    public static Reserva comSobrenome(String sobrenome) {
        Reserva base = valida();
        return new Reserva(base.firstname(), sobrenome, base.totalprice(), base.depositpaid(),
                base.bookingdates(), base.additionalneeds());
    }

    public static Reserva comTotal(BigDecimal total) {
        Reserva base = valida();
        return new Reserva(base.firstname(), base.lastname(), total, base.depositpaid(),
                base.bookingdates(), base.additionalneeds());
    }

    public static Reserva comDatas(String checkin, String checkout) {
        Reserva base = valida();
        return new Reserva(base.firstname(), base.lastname(), base.totalprice(), base.depositpaid(),
                new DatasReserva(checkin, checkout), base.additionalneeds());
    }

    /** Sem o campo obrigatório firstname (fica null e o Jackson o omite do JSON). */
    public static Reserva semNome() {
        return comNome(null);
    }
    
    public static Reserva semDeposito() {
        Reserva base = valida();
        return new Reserva(base.firstname(), base.lastname(), base.totalprice(), false,
                base.bookingdates(), base.additionalneeds());
    }
}
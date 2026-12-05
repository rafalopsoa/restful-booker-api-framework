package br.com.qa.restfulbooker.factories;

import br.com.qa.restfulbooker.models.DatasReserva;
import br.com.qa.restfulbooker.models.Reserva;

import java.math.BigDecimal;

/** Monta uma Reserva válida, permitindo trocar só os campos que o teste precisa. */
public final class ReservaBuilder {

    private String firstname = ReservaFactory.nomeUnico();
    private String lastname = "Automacao";
    private BigDecimal totalprice = new BigDecimal("150");
    private Boolean depositpaid = true;
    private DatasReserva bookingdates = ReservaFactory.datasFuturas();
    private String additionalneeds = "Cafe da manha";

    public static ReservaBuilder uma() {
        return new ReservaBuilder();
    }

    public ReservaBuilder comNome(String nome) {
        this.firstname = nome;
        return this;
    }

    public ReservaBuilder comTotal(String total) {
        this.totalprice = new BigDecimal(total);
        return this;
    }

    public Reserva construir() {
        return new Reserva(firstname, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
    }
}
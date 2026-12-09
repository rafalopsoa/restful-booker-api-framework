package br.com.qa.restfulbooker.support;

/** Resultado da verificação de ambiente: disponível ou não, e por quê. */
public record Diagnostico(boolean disponivel, String motivo) {

    public static Diagnostico ok() {
        return new Diagnostico(true, "ambiente respondeu como esperado");
    }

    public static Diagnostico falha(String motivo) {
        return new Diagnostico(false, motivo);
    }
}
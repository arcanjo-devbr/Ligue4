package br.dev.orbita4.dominio;

public enum Situacao {
    VEZ_HUMANO,
    VEZ_CPU,
    VITORIA_HUMANO,
    VITORIA_CPU,
    EMPATE;

    public boolean terminou() {
        return this != VEZ_HUMANO && this != VEZ_CPU;
    }

    public Cor vez() {
        if (this == VEZ_HUMANO) return Cor.VERMELHA;
        if (this == VEZ_CPU) return Cor.AZUL;
        return Cor.NEUTRA;
    }
}

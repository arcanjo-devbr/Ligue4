package br.dev.orbita4.dominio;

/** Flyweight. Posição e saldo ficam fora da representação imutável da cor. */
public final class Ficha {
    private static final Ficha[] TIPOS = {
        new Ficha(Cor.NEUTRA), new Ficha(Cor.VERMELHA), new Ficha(Cor.AZUL)
    };
    public final Cor cor;

    private Ficha(Cor cor) {
        this.cor = cor;
    }

    public static Ficha de(Cor cor) {
        return TIPOS[cor.ordinal()];
    }
}

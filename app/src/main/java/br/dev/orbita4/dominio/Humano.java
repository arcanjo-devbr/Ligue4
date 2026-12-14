package br.dev.orbita4.dominio;

public final class Humano extends Jogador {
    private final int toque;

    public Humano(int toque) {
        super(Cor.VERMELHA);
        this.toque = toque;
    }

    @Override
    protected int escolherColuna(Visao v) {
        return toque;
    }
}

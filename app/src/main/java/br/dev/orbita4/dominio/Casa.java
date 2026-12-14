package br.dev.orbita4.dominio;

public final class Casa {
    public final int linha, coluna;
    private Ficha ficha = Ficha.de(Cor.NEUTRA);

    Casa(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public Ficha ficha() {
        return ficha;
    }

    public boolean livre() {
        return ficha.cor == Cor.NEUTRA;
    }

    void marcar(Cor cor) {
        if (!livre() || cor == Cor.NEUTRA) throw new IllegalStateException("Marcação inválida");
        ficha = Ficha.de(cor);
    }
}

package br.dev.orbita4.dominio;

/** Template Method: a validação comum envolve o método abstrato de escolha. */
public abstract class Jogador {
    public final Cor cor;

    protected Jogador(Cor cor) {
        this.cor = cor;
    }

    public final int escolher(Visao v) {
        if (v.situacao.vez() != cor) throw new IllegalStateException("Fora da vez");
        return escolherColuna(v);
    }

    protected abstract int escolherColuna(Visao v);
}

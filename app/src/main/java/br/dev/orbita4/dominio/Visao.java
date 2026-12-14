package br.dev.orbita4.dominio;

/** Cópia imutável publicada para a interface, a persistência e a busca da CPU. */
public final class Visao {
    private final Cor[] cores = new Cor[Tabuleiro.TOTAL];
    private final long vencedoras;
    public final Situacao situacao;
    public final int livres, vitoriasHumano, vitoriasCpu, ultimaLinha, ultimaColuna;
    public final String historico;

    Visao(Tabuleiro t, Arbitro a, int humano, int cpu, String historico) {
        for (int l = 1; l <= Tabuleiro.LINHAS; l++)
            for (int c = 1; c <= Tabuleiro.COLUNAS; c++)
                cores[Tabuleiro.indice(l, c)] = t.casa(l, c).ficha().cor;
        livres = a.livres;
        situacao = a.situacao;
        vencedoras = a.vencedoras;
        ultimaLinha = a.ultima == null ? 0 : a.ultima.linha;
        ultimaColuna = a.ultima == null ? 0 : a.ultima.coluna;
        vitoriasHumano = humano;
        vitoriasCpu = cpu;
        this.historico = historico;
    }

    public Cor cor(int l, int c) {
        return cores[Tabuleiro.indice(l, c)];
    }

    public boolean vencedora(int l, int c) {
        return (vencedoras & (1L << Tabuleiro.indice(l, c))) != 0;
    }

    public int restantes(Cor cor) {
        if (cor == Cor.NEUTRA) return livres;
        int jogadas = Tabuleiro.TOTAL - livres;
        return Tabuleiro.POR_JOGADOR - (jogadas + (cor == Cor.VERMELHA ? 1 : 0)) / 2;
    }
}

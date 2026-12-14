package br.dev.orbita4.dominio;

/** Observer síncrono de jogadas aceitas. Examina os dois sentidos de cada eixo. */
final class Arbitro implements Observador<Casa> {
    private static final int[][] EIXOS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
    private final Tabuleiro tabuleiro;
    int livres = Tabuleiro.TOTAL;
    Situacao situacao = Situacao.VEZ_HUMANO;
    long vencedoras;
    Casa ultima;

    Arbitro(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
    }

    @Override
    public void atualizar(Casa jogada) {
        ultima = jogada;
        livres--;
        Cor cor = jogada.ficha().cor;
        for (int[] eixo : EIXOS) {
            int tamanho = 1;
            long trecho = bit(jogada.linha, jogada.coluna);
            for (int sentido = -1; sentido <= 1; sentido += 2) {
                int dl = eixo[0] * sentido, dc = eixo[1] * sentido;
                int l = jogada.linha + dl, c = jogada.coluna + dc;
                while (tabuleiro.igual(l, c, cor)) {
                    tamanho++;
                    trecho |= bit(l, c);
                    l += dl;
                    c += dc;
                }
            }
            if (tamanho >= Tabuleiro.ALVO) vencedoras |= trecho;
        }
        if (vencedoras != 0) {
            situacao = cor == Cor.VERMELHA ? Situacao.VITORIA_HUMANO : Situacao.VITORIA_CPU;
        } else if (livres == 0) {
            situacao = Situacao.EMPATE;
        } else {
            situacao = cor == Cor.VERMELHA ? Situacao.VEZ_CPU : Situacao.VEZ_HUMANO;
        }
    }

    private long bit(int l, int c) {
        return 1L << Tabuleiro.indice(l, c);
    }
}

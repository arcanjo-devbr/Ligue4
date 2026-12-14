package br.dev.orbita4.dominio;

/** Coordenadas públicas começam em 1. A linha 6 é a base. */
public final class Tabuleiro {
    public static final int LINHAS = 6, COLUNAS = 7, TOTAL = LINHAS * COLUNAS;
    public static final int POR_JOGADOR = TOTAL / 2, ALVO = 4;
    private final Linha[] linhas = new Linha[LINHAS];
    private final Coluna[] colunas = new Coluna[COLUNAS];

    public Tabuleiro() {
        for (int l = 1; l <= LINHAS; l++) linhas[l - 1] = new Linha(l);
        for (int c = 1; c <= COLUNAS; c++) colunas[c - 1] = new Coluna(c, linhas);
    }

    public Linha linha(int l) {
        return linhas[l - 1];
    }

    public Coluna coluna(int c) {
        return colunas[c - 1];
    }

    public Casa casa(int l, int c) {
        return linha(l).casa(c);
    }

    boolean igual(int l, int c, Cor cor) {
        return l >= 1 && l <= LINHAS && c >= 1 && c <= COLUNAS && casa(l, c).ficha().cor == cor;
    }

    static int indice(int l, int c) {
        return (l - 1) * COLUNAS + c - 1;
    }
}

package br.dev.orbita4.dominio;

public final class Linha {
    private final Casa[] casas = new Casa[Tabuleiro.COLUNAS];

    Linha(int numero) {
        for (int c = 1; c <= casas.length; c++) casas[c - 1] = new Casa(numero, c);
    }

    public Casa casa(int coluna) {
        return casas[coluna - 1];
    }
}

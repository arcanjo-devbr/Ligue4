package br.dev.orbita4.dominio;

public final class Coluna {
    private final Casa[] casas = new Casa[Tabuleiro.LINHAS];

    Coluna(int numero, Linha[] linhas) {
        for (int l = 0; l < casas.length; l++) casas[l] = linhas[l].casa(numero);
    }

    public Casa casa(int linha) {
        return casas[linha - 1];
    }

    public Casa proximaLivre() {
        for (int l = casas.length - 1; l >= 0; l--) if (casas[l].livre()) return casas[l];
        return null;
    }
}

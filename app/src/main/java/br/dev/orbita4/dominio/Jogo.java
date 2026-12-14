package br.dev.orbita4.dominio;

public interface Jogo {
    Visao ver();

    Resultado jogar(Cor jogador, int coluna);

    Resultado novaPartida();

    void observar(Observador<Visao> observador);

    void remover(Observador<Visao> observador);
}

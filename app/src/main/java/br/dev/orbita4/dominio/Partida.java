package br.dev.orbita4.dominio;

import java.util.ArrayList;
import java.util.List;

/** Objeto real. A aplicação só recebe o ProxyPartida, nunca o objeto mutável. */
public final class Partida implements Jogo {
    // Projeção estática da sessão publicada mais recentemente. A CPU nunca a modifica.
    private static volatile Visao atual;

    public static Situacao situacao() {
        Visao v = atual;
        return v == null ? Situacao.VEZ_HUMANO : v.situacao;
    }

    public static int casasLivres() {
        Visao v = atual;
        return v == null ? Tabuleiro.TOTAL : v.livres;
    }

    private Tabuleiro tabuleiro;
    private Arbitro arbitro;
    private final List<Observador<Casa>> regras = new ArrayList<>();
    private final List<Observador<Visao>> ouvintes = new ArrayList<>();
    private final StringBuilder historico = new StringBuilder();
    private int humano, cpu;
    private Visao visao;

    Partida(int humano, int cpu, String registro) {
        this.humano = Math.max(0, humano);
        this.cpu = Math.max(0, cpu);
        preparar();
        // Reconstruir só o tabuleiro. O placar persistido já inclui o eventual resultado.
        if (registro == null || registro.length() > Tabuleiro.TOTAL) registro = "";
        for (int i = 0; i < registro.length(); i++) {
            int c = registro.charAt(i) - '0';
            if (c < 1
                    || c > Tabuleiro.COLUNAS
                    || arbitro.situacao.terminou()
                    || tabuleiro.coluna(c).proximaLivre() == null) {
                preparar();
                break;
            }
            inserir(arbitro.situacao.vez(), c);
        }
        publicar();
    }

    private void preparar() {
        tabuleiro = new Tabuleiro();
        arbitro = new Arbitro(tabuleiro);
        regras.clear();
        regras.add(arbitro);
        historico.setLength(0);
    }

    private void inserir(Cor cor, int coluna) {
        Casa alvo = tabuleiro.coluna(coluna).proximaLivre();
        alvo.marcar(cor);
        historico.append(coluna);
        for (Observador<Casa> regra : regras) regra.atualizar(alvo);
    }

    private void publicar() {
        visao = new Visao(tabuleiro, arbitro, humano, cpu, historico.toString());
        atual = visao;
        for (Observador<Visao> o : new ArrayList<>(ouvintes)) o.atualizar(visao);
    }

    @Override
    public Visao ver() {
        return visao;
    }

    @Override
    public Resultado jogar(Cor jogador, int coluna) {
        inserir(jogador, coluna);
        if (arbitro.situacao == Situacao.VITORIA_HUMANO) humano++;
        if (arbitro.situacao == Situacao.VITORIA_CPU) cpu++;
        publicar();
        return Resultado.ACEITA;
    }

    @Override
    public Resultado novaPartida() {
        preparar();
        publicar();
        return Resultado.ACEITA;
    }

    @Override
    public void observar(Observador<Visao> o) {
        if (!ouvintes.contains(o)) ouvintes.add(o);
    }

    @Override
    public void remover(Observador<Visao> o) {
        ouvintes.remove(o);
    }
}

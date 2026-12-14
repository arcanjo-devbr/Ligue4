package br.dev.orbita4.dominio;

/** Proxy de proteção. Todas as validações antecedem qualquer mutação ou notificação. */
public final class ProxyPartida implements Jogo {
    private final Partida real;

    public ProxyPartida() {
        this(0, 0, "");
    }

    public ProxyPartida(int humano, int cpu, String historico) {
        real = new Partida(humano, cpu, historico);
    }

    @Override
    public synchronized Resultado jogar(Cor cor, int coluna) {
        Visao v = real.ver();
        if (v.situacao.terminou()) return Resultado.ENCERRADA;
        if (cor != v.situacao.vez()) return Resultado.FORA_DA_VEZ;
        if (coluna < 1 || coluna > Tabuleiro.COLUNAS) return Resultado.COLUNA_INVALIDA;
        if (v.restantes(cor) == 0) return Resultado.SEM_FICHAS;
        if (v.cor(1, coluna) != Cor.NEUTRA) return Resultado.COLUNA_COMPLETA;
        return real.jogar(cor, coluna);
    }

    @Override
    public synchronized Resultado novaPartida() {
        if (!ver().situacao.terminou()) return Resultado.EM_ANDAMENTO;
        return real.novaPartida();
    }

    @Override
    public synchronized Visao ver() {
        return real.ver();
    }

    @Override
    public synchronized void observar(Observador<Visao> o) {
        real.observar(o);
    }

    @Override
    public synchronized void remover(Observador<Visao> o) {
        real.remover(o);
    }
}

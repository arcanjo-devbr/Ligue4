package br.dev.orbita4.dominio;

import static br.dev.orbita4.dominio.Cor.*;
import static br.dev.orbita4.dominio.Resultado.*;
import static br.dev.orbita4.dominio.Situacao.*;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.Random;

public class PartidaTest {
    private static final String BASE40 = "1244647777776666655555544433333322221111";

    private Jogo disputar(String colunas) {
        Jogo j = new ProxyPartida();
        for (char c : colunas.toCharArray()) {
            assertEquals(ACEITA, j.jogar(j.ver().situacao.vez(), c - '0'));
        }
        return j;
    }

    @Test
    public void estruturaEFlyweight() {
        Tabuleiro t = new Tabuleiro();
        for (int l = 1; l <= 6; l++)
            for (int c = 1; c <= 7; c++) {
                assertSame(t.linha(l).casa(c), t.coluna(c).casa(l));
                assertSame(Ficha.de(NEUTRA), t.casa(l, c).ficha());
            }
        assertSame(Ficha.de(AZUL), Ficha.de(AZUL));
        assertNotSame(Ficha.de(AZUL), Ficha.de(VERMELHA));
    }

    @Test
    public void inicio() {
        Visao v = disputar("").ver();
        assertEquals(VEZ_HUMANO, v.situacao);
        assertEquals(21, v.restantes(VERMELHA));
        assertEquals(21, v.restantes(AZUL));
        assertEquals(42, Partida.casasLivres());
    }

    @Test
    public void gravidade() {
        Visao v = disputar("443").ver();
        assertEquals(VERMELHA, v.cor(6, 4));
        assertEquals(AZUL, v.cor(5, 4));
        assertEquals(VERMELHA, v.cor(6, 3));
        assertEquals(19, v.restantes(VERMELHA));
        assertEquals(20, v.restantes(AZUL));
        assertEquals(39, Partida.casasLivres());
        assertEquals(VEZ_CPU, Partida.situacao());
    }

    @Test
    public void recusaSemEfeito() {
        Jogo j = disputar("444444");
        Visao antes = j.ver();
        assertEquals(COLUNA_COMPLETA, j.jogar(VERMELHA, 4));
        assertEquals(COLUNA_INVALIDA, j.jogar(VERMELHA, 0));
        assertEquals(COLUNA_INVALIDA, j.jogar(VERMELHA, 8));
        assertEquals(FORA_DA_VEZ, j.jogar(AZUL, 3));
        assertEquals(EM_ANDAMENTO, j.novaPartida());
        assertSame(antes, j.ver());
    }

    @Test
    public void observadorRecebeApenasMudancas() {
        Jogo j = disputar("");
        int[] eventos = {0};
        Observador<Visao> o = v -> eventos[0]++;
        j.observar(o);
        j.observar(o);
        j.jogar(AZUL, 1);
        j.jogar(VERMELHA, 1);
        j.jogar(VERMELHA, 1);
        assertEquals(1, eventos[0]);
        j.remover(o);
        j.jogar(AZUL, 2);
        assertEquals(1, eventos[0]);
        assertEquals(40, j.ver().livres);
    }

    @Test
    public void horizontal() {
        assertEquals(VITORIA_HUMANO, disputar("1727364").ver().situacao);
    }

    @Test
    public void vertical() {
        assertEquals(VITORIA_HUMANO, disputar("1212121").ver().situacao);
    }

    @Test
    public void diagonalAscendente() {
        Visao v = disputar("12234334544").ver();
        assertEquals(VITORIA_HUMANO, v.situacao);
        for (int i = 0; i < 4; i++) assertTrue(v.vencedora(6 - i, 1 + i));
    }

    @Test
    public void diagonalDescendente() {
        Visao v = disputar("76654554344").ver();
        assertEquals(VITORIA_HUMANO, v.situacao);
        for (int i = 0; i < 4; i++) assertTrue(v.vencedora(3 + i, 4 + i));
    }

    @Test
    public void cincoContiguas() {
        Visao v = disputar("172746563").ver();
        assertEquals(VITORIA_HUMANO, v.situacao);
        for (int c = 1; c <= 5; c++) assertTrue(v.vencedora(6, c));
    }

    @Test
    public void empate() {
        Visao v = disputar(BASE40 + "12").ver();
        assertEquals(EMPATE, v.situacao);
        assertEquals(0, v.livres);
        assertEquals(0, v.vitoriasHumano + v.vitoriasCpu);
    }

    @Test
    public void vitoriaNaUltimaCasa() {
        Visao v = disputar(BASE40 + "21").ver();
        assertEquals(VITORIA_CPU, v.situacao);
        assertEquals(0, v.livres);
        assertEquals(1, v.vitoriasCpu);
    }

    @Test
    public void encerraSemDuplicarPontos() {
        Jogo j = disputar("1212121");
        assertEquals(ENCERRADA, j.jogar(AZUL, 7));
        assertEquals(1, j.ver().vitoriasHumano);
        assertEquals(ACEITA, j.novaPartida());
        assertEquals(1, j.ver().vitoriasHumano);
        assertEquals(42, j.ver().livres);
        assertEquals(VEZ_HUMANO, j.ver().situacao);
    }

    @Test
    public void restaurarNaoPontuaDeNovo() {
        Visao v = new ProxyPartida(5, 7, BASE40 + "21").ver();
        assertEquals(7, v.vitoriasCpu);
        assertEquals(5, v.vitoriasHumano);
        assertEquals(VITORIA_CPU, v.situacao);
        assertEquals(42, new ProxyPartida(1, 1, "1238").ver().livres);
    }

    @Test
    public void cpuGanha() {
        Jogo j = disputar("1717272");
        assertEquals(7, new Cpu().escolher(j.ver()));
        assertEquals(35, Partida.casasLivres());
        j.jogar(AZUL, 7);
        assertEquals(VITORIA_CPU, j.ver().situacao);
    }

    @Test
    public void cpuBloqueia() {
        Jogo j = disputar("17171");
        assertEquals(1, new Cpu().escolher(j.ver()));
        assertEquals(37, j.ver().livres);
    }

    @Test
    public void partidasCompletas() {
        Random aleatorio = new Random(41);
        for (int n = 0; n < 100; n++) {
            Jogo j = new ProxyPartida();
            while (!j.ver().situacao.terminou()) {
                Visao v = j.ver();
                int c;
                if (v.situacao == VEZ_CPU) c = new Cpu().escolher(v);
                else {
                    do {
                        c = 1 + aleatorio.nextInt(7);
                    } while (v.cor(1, c) != NEUTRA);
                }
                assertEquals(ACEITA, j.jogar(v.situacao.vez(), c));
                Visao d = j.ver();
                assertEquals(v.livres - 1, d.livres);
                assertEquals(d.livres, d.restantes(AZUL) + d.restantes(VERMELHA));
                assertEquals(42 - d.livres, d.historico.length());
                assertTrue(d.livres >= 0);
            }
            Visao v = j.ver();
            assertEquals(v.situacao == EMPATE ? 0 : 1, v.vitoriasCpu + v.vitoriasHumano);
        }
    }

    @Test
    public void duasPartidasContraCpuComPlacarAcumulado() {
        Jogo j = new ProxyPartida();
        Cpu cpu = new Cpu();
        for (String caminho : new String[] {"44464", "4455336"}) {
            for (char c : caminho.toCharArray()) {
                Humano h = new Humano(c - '0');
                assertEquals(ACEITA, j.jogar(h.cor, h.escolher(j.ver())));
                if (j.ver().situacao == VEZ_CPU) {
                    assertEquals(ACEITA, j.jogar(cpu.cor, cpu.escolher(j.ver())));
                }
            }
            if (caminho.length() == 5) {
                assertEquals(VITORIA_CPU, j.ver().situacao);
                assertEquals(ACEITA, j.novaPartida());
            } else assertEquals(VITORIA_HUMANO, j.ver().situacao);
        }
        assertEquals(1, j.ver().vitoriasCpu);
        assertEquals(1, j.ver().vitoriasHumano);
    }
}

package br.dev.orbita4.dominio;

import java.util.concurrent.CancellationException;

/** Minimax com poda alfa-beta em cópia privada. Jogadas hipotéticas não emitem eventos. */
public final class Cpu extends Jogador {
    private static final int[] ORDEM = {3, 2, 4, 1, 5, 0, 6};
    private static final int[][] EIXOS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};
    private static final int[] PESO = {0, 1, 9, 55, 500};
    private static final int VITORIA = 100000;
    private static final int PROFUNDIDADE = 4;

    public Cpu() {
        super(Cor.AZUL);
    }

    @Override
    protected int escolherColuna(Visao v) {
        int[][] m = new int[6][7];
        for (int l = 0; l < 6; l++) {
            for (int c = 0; c < 7; c++) {
                Cor cor = v.cor(l + 1, c + 1);
                m[l][c] = cor == Cor.AZUL ? 1 : cor == Cor.VERMELHA ? -1 : 0;
            }
        }
        int melhor = -1, max = Integer.MIN_VALUE;
        for (int c : ORDEM) {
            int l = livre(m, c);
            if (l < 0) continue;
            m[l][c] = 1;
            if (venceu(m, l, c, 1)) return c + 1;
            int valor = buscar(m, PROFUNDIDADE - 1, -1, max, Integer.MAX_VALUE);
            m[l][c] = 0;
            if (valor > max) {
                max = valor;
                melhor = c;
            }
        }
        return melhor + 1;
    }

    private int buscar(int[][] m, int nivel, int lado, int alfa, int beta) {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException();
        if (nivel == 0) return avaliar(m);
        int melhor = lado == 1 ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        boolean jogou = false;
        for (int c : ORDEM) {
            int l = livre(m, c);
            if (l < 0) continue;
            jogou = true;
            m[l][c] = lado;
            int valor =
                    venceu(m, l, c, lado)
                            ? lado * (VITORIA + nivel)
                            : buscar(m, nivel - 1, -lado, alfa, beta);
            m[l][c] = 0;
            if (lado == 1) {
                melhor = Math.max(melhor, valor);
                alfa = Math.max(alfa, melhor);
            } else {
                melhor = Math.min(melhor, valor);
                beta = Math.min(beta, melhor);
            }
            if (beta <= alfa) break;
        }
        return jogou ? melhor : 0;
    }

    private int livre(int[][] m, int c) {
        for (int l = 5; l >= 0; l--) if (m[l][c] == 0) return l;
        return -1;
    }

    private boolean dentro(int l, int c) {
        return l >= 0 && l < 6 && c >= 0 && c < 7;
    }

    private boolean venceu(int[][] m, int l, int c, int lado) {
        for (int[] eixo : EIXOS) {
            int n = 1;
            for (int s = -1; s <= 1; s += 2) {
                int dl = eixo[0] * s, dc = eixo[1] * s;
                int a = l + dl, b = c + dc;
                while (dentro(a, b) && m[a][b] == lado) {
                    n++;
                    a += dl;
                    b += dc;
                }
            }
            if (n >= 4) return true;
        }
        return false;
    }

    private int avaliar(int[][] m) {
        int total = 0;
        boolean cheia = true;
        for (int c = 0; c < 7; c++) if (m[0][c] == 0) cheia = false;
        if (cheia) return 0;
        for (int l = 0; l < 6; l++) {
            total += 4 * m[l][3];
            for (int c = 0; c < 7; c++) {
                for (int[] e : EIXOS) {
                    if (!dentro(l + 3 * e[0], c + 3 * e[1])) continue;
                    int cpu = 0, humano = 0;
                    for (int k = 0; k < 4; k++) {
                        int valor = m[l + k * e[0]][c + k * e[1]];
                        if (valor > 0) cpu++;
                        if (valor < 0) humano++;
                    }
                    if (humano == 0) total += PESO[cpu];
                    if (cpu == 0) total -= PESO[humano];
                }
            }
        }
        return total;
    }
}

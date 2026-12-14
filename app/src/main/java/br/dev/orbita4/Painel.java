package br.dev.orbita4;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import br.dev.orbita4.dominio.*;

import java.util.Random;
import java.util.function.IntConsumer;

/** Tabuleiro desenhado em coordenadas lógicas. Cada coluna é um botão acessível. */
final class Painel extends FrameLayout {
    private static final int BRANCO = 0xFFF4F7FF, CINZA = 0xFFA9BADA, MENTA = 0xFF70F1D0;
    private static final int VERMELHO = 0xFFFF5366, AZUL = 0xFF529BFF;
    private static final Typeface FORTE = Typeface.create("sans-serif", Typeface.BOLD);
    private static final Typeface NORMAL = Typeface.create("sans-serif", Typeface.NORMAL);
    private static final int DURACAO = 310;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Button[] botoes = new Button[7];
    private final Button ajuda, novamente;
    private Visao v;
    private long inicio;
    private float escala, ox, oy, bx, by, placarY, turnoY, acaoY, topo;
    private boolean deitado;
    private final float[] estrelas = new float[126];

    Painel(Context context, IntConsumer toque, Runnable explicar, Runnable repetir) {
        super(context);
        setWillNotDraw(false);
        Random gerador = new Random(141);
        for (int i = 0; i < estrelas.length; i++) estrelas[i] = gerador.nextFloat();
        ajuda = botao("Como jogar", b -> explicar.run());
        for (int i = 0; i < 7; i++) {
            final int coluna = i + 1;
            botoes[i] = botao("Coluna " + coluna, b -> toque.accept(coluna));
        }
        novamente = botao("Jogar novamente", b -> repetir.run());
    }

    private Button botao(String nome, OnClickListener executar) {
        Button b = new Button(getContext());
        b.setContentDescription(nome);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setStateListAnimator(null);
        if (android.os.Build.VERSION.SDK_INT >= 26) b.setDefaultFocusHighlightEnabled(false);
        b.setOnClickListener(executar);
        b.setOnFocusChangeListener((view, foco) -> invalidate());
        addView(b);
        return b;
    }

    boolean animando() {
        return SystemClock.uptimeMillis() - inicio < DURACAO;
    }

    void exibir(Visao nova, boolean animar) {
        v = nova;
        inicio = animar ? SystemClock.uptimeMillis() : -DURACAO;
        novamente.setVisibility(v.situacao.terminou() ? VISIBLE : GONE);
        for (int c = 1; c <= 7; c++) {
            StringBuilder descricao =
                    new StringBuilder("Coluna ").append(c).append(", da base ao topo");
            int livres = 0;
            for (int l = 6; l >= 1; l--) {
                Cor cor = v.cor(l, c);
                if (cor == Cor.NEUTRA) livres++;
                else descricao.append(cor == Cor.VERMELHA ? ", vermelha" : ", azul");
            }
            descricao.append(livres == 0 ? ", completa" : ", " + livres + " livres");
            botoes[c - 1].setContentDescription(descricao);
            botoes[c - 1].setEnabled(v.situacao == Situacao.VEZ_HUMANO);
        }
        if (animar)
            announceForAccessibility(
                    titulo()
                            + ". "
                            + v.livres
                            + " casas livres. Placar: você "
                            + v.vitoriasHumano
                            + ", CPU "
                            + v.vitoriasCpu);
        invalidate();
    }

    private String titulo() {
        switch (v.situacao) {
            case VITORIA_HUMANO:
                return "Você venceu!";
            case VITORIA_CPU:
                return "A CPU venceu";
            case EMPATE:
                return "Empate!";
            case VEZ_CPU:
                return "Vez da CPU";
            default:
                return "Sua vez";
        }
    }

    private void posicionar(View view, float x, float y, float w, float h) {
        view.layout(
                Math.round(ox + x * escala),
                Math.round(oy + y * escala),
                Math.round(ox + (x + w) * escala),
                Math.round(oy + (y + h) * escala));
    }

    @Override
    protected void onLayout(boolean mudou, int esq, int sup, int dir, int inf) {
        float w = dir - esq, h = inf - sup;
        deitado = w > h * 1.14f;
        escala = Math.min(w / (deitado ? 774f : 390f), h / (deitado ? 390f : 680f));
        ox = (w - (deitado ? 774 : 390) * escala) / 2;
        oy = (h - (deitado ? 390 : 680) * escala) / 2;
        bx = deitado ? 400 : 16;
        by = deitado ? 26 : 242;
        topo = deitado ? 53 : 39;
        placarY = deitado ? 106 : 88;
        turnoY = deitado ? 241 : 213;
        acaoY = deitado ? 315 : 628;
        posicionar(ajuda, 322, topo - 25, 52, 50);
        for (int c = 0; c < 7; c++) posicionar(botoes[c], bx + 11 + 48 * c, by, 48, 338);
        posicionar(novamente, 16, acaoY - 29, 358, 58);
    }

    private void tinta(int cor) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(cor);
    }

    private void traco(int cor, float largura) {
        tinta(cor);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(largura);
    }

    private void texto(
            Canvas c,
            String s,
            float x,
            float y,
            float tam,
            int cor,
            boolean forte,
            Paint.Align alin) {
        tinta(cor);
        p.setTextAlign(alin);
        p.setTypeface(forte ? FORTE : NORMAL);
        p.setTextSize(tam);
        c.drawText(s, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    private void centro(Canvas c, String s, float x, float y, float tam, int cor, boolean forte) {
        texto(c, s, x, y, tam, cor, forte, Paint.Align.CENTER);
    }

    private void bloco(Canvas c, float x, float y, float w, float h, float r, int cor) {
        tinta(cor);
        c.drawRoundRect(x, y, x + w, y + h, r, r, p);
    }

    private void ficha(Canvas c, float x, float y, float r, boolean vermelha) {
        int claro = vermelha ? 0xFFFF8490 : 0xFF87C8FF;
        int cor = vermelha ? 0xFFF92F4F : 0xFF2576F7;
        tinta(vermelha ? 0xFFA11739 : 0xFF11439F);
        c.drawCircle(x, y + 1.6f, r, p);
        tinta(BRANCO);
        p.setShader(
                new LinearGradient(
                        x - r * .35f,
                        y - r,
                        x + r * .4f,
                        y + r,
                        claro,
                        cor,
                        Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        traco(0x60FFFFFF, 1);
        c.drawCircle(x, y, r - .65f, p);
        traco(0xD8FFFFFF, 1.9f);
        if (vermelha) c.drawCircle(x, y, r * .36f, p);
        else {
            c.save();
            c.rotate(45, x, y);
            float a = r * .30f;
            c.drawRoundRect(x - a, y - a, x + a, y + a, 1.6f, 1.6f, p);
            c.restore();
        }
    }

    private void fundo(Canvas c) {
        tinta(BRANCO);
        p.setShader(
                new LinearGradient(
                        0,
                        0,
                        getWidth() * .25f,
                        getHeight(),
                        0xFF101830,
                        0xFF070D1B,
                        Shader.TileMode.CLAMP));
        c.drawRect(0, 0, getWidth(), getHeight(), p);
        for (int i = 0; i < estrelas.length; i += 3) {
            tinta(i % 2 == 0 ? 0x366BC5FF : 0x55A8BCFF);
            c.drawCircle(
                    estrelas[i] * getWidth(),
                    estrelas[i + 1] * getHeight(),
                    (.3f + .85f * estrelas[i + 2]) * escala,
                    p);
        }
    }

    private void cabecalho(Canvas c) {
        float y = topo;
        c.save();
        c.rotate(-32, 39, y);
        traco(MENTA, 2.1f);
        c.drawOval(17, y - 9, 61, y + 9, p);
        tinta(VERMELHO);
        c.drawCircle(39, y, 11.2f, p);
        traco(MENTA, 2.1f);
        c.drawArc(17, y - 9, 61, y + 9, 0, 180, false, p);
        tinta(AZUL);
        c.drawCircle(55, y - 7, 4.6f, p);
        c.restore();
        texto(c, "Órbita", 72, y - 1, 27, BRANCO, true, Paint.Align.LEFT);
        texto(c, "4", 153, y - 1, 27, MENTA, true, Paint.Align.LEFT);
        tinta(0xFF1B2842);
        c.drawCircle(348, y, 19, p);
        traco(ajuda.isFocused() ? MENTA : 0xFF384965, 1.2f);
        c.drawCircle(348, y, 19, p);
        centro(c, "?", 348, y, 19, BRANCO, true);
    }

    private void cartao(Canvas c, boolean humano) {
        float x = humano ? 16 : 201, y = placarY;
        boolean ativo =
                v.situacao.vez() == (humano ? Cor.VERMELHA : Cor.AZUL)
                        || v.situacao == (humano ? Situacao.VITORIA_HUMANO : Situacao.VITORIA_CPU);
        int cor = humano ? VERMELHO : AZUL;
        bloco(c, x, y, 173, 86, 18, humano ? 0xFF291C32 : 0xFF14294B);
        traco(ativo ? cor : (humano ? 0xFF563044 : 0xFF254D7C), ativo ? 1.8f : 1);
        c.drawRoundRect(x, y, x + 173, y + 86, 18, 18, p);
        ficha(c, x + 27, y + 29, 13.5f, humano);
        texto(c, humano ? "Você" : "CPU", x + 49, y + 29, 16, BRANCO, true, Paint.Align.LEFT);
        int n = v.restantes(humano ? Cor.VERMELHA : Cor.AZUL);
        texto(
                c,
                n + (n == 1 ? " ficha" : " fichas"),
                x + 16,
                y + 61,
                13,
                CINZA,
                false,
                Paint.Align.LEFT);
        int pontos = humano ? v.vitoriasHumano : v.vitoriasCpu;
        centro(c, Integer.toString(pontos), x + 135, y + 30, pontos < 100 ? 28 : 20, BRANCO, true);
        centro(c, pontos == 1 ? "vitória" : "vitórias", x + 135, y + 61, 12, CINZA, false);
    }

    private void turno(Canvas c) {
        int cor =
                v.situacao.terminou()
                        ? MENTA
                        : (v.situacao == Situacao.VEZ_HUMANO ? VERMELHO : AZUL);
        tinta((cor & 0xFFFFFF) | 0x33000000);
        c.drawCircle(26, turnoY, 10, p);
        tinta(cor);
        c.drawCircle(26, turnoY, 5, p);
        texto(c, titulo(), 46, turnoY, 21, BRANCO, true, Paint.Align.LEFT);
        texto(
                c,
                v.livres + (v.livres == 1 ? " casa livre" : " casas livres"),
                370,
                turnoY,
                14,
                CINZA,
                false,
                Paint.Align.RIGHT);
    }

    private void tabuleiro(Canvas c, float t) {
        c.save();
        c.translate(bx, by);
        bloco(c, 0, 6, 358, 338, 24, 0xFF070C1B);
        tinta(BRANCO);
        p.setShader(
                new LinearGradient(0, 0, 70, 343, 0xFF263A62, 0xFF142443, Shader.TileMode.CLAMP));
        c.drawRoundRect(0, 0, 358, 338, 24, 24, p);
        traco(0xFF415981, 1.3f);
        c.drawRoundRect(0, 0, 358, 338, 24, 24, p);
        for (int col = 1; col <= 7; col++) {
            float x = 35 + (col - 1) * 48;
            if (botoes[col - 1].isFocused()) bloco(c, x - 23, 5, 46, 326, 17, 0x3059EADE);
            centro(
                    c,
                    Integer.toString(col),
                    x,
                    21,
                    13,
                    v.cor(1, col) == Cor.NEUTRA ? 0xFFC6D7F3 : 0xFF7585A0,
                    true);
            for (int l = 1; l <= 6; l++) {
                float y = 60 + (l - 1) * 48;
                tinta(0xFF3A5079);
                c.drawCircle(x, y + 1.4f, 19.5f, p);
                tinta(0xFF060E22);
                c.drawCircle(x, y, 19.5f, p);
                tinta(0xFF0D1930);
                c.drawCircle(x, y + 1.25f, 17.6f, p);
                Cor cor = v.cor(l, col);
                boolean ultima = l == v.ultimaLinha && col == v.ultimaColuna;
                if (cor == Cor.NEUTRA || (ultima && t < 1)) continue;
                ficha(c, x, y, 17.6f, cor == Cor.VERMELHA);
                if (v.vencedora(l, col) && t >= 1) {
                    traco(MENTA, 2.7f);
                    c.drawCircle(x, y, 21.2f, p);
                } else if (ultima && !v.situacao.terminou()) {
                    traco(0xAAFFFFFF, 1.2f);
                    c.drawCircle(x, y, 20.8f, p);
                }
            }
        }
        if (t < 1 && v.ultimaLinha > 0) {
            float x = 35 + (v.ultimaColuna - 1) * 48, y = 60 + (v.ultimaLinha - 1) * 48;
            float pos =
                    t < .84f
                            ? 17 + (y - 17) * t * t / (.84f * .84f)
                            : y - 5 * (float) Math.sin((t - .84f) * Math.PI / .16f);
            ficha(c, x, pos, 17.6f, v.cor(v.ultimaLinha, v.ultimaColuna) == Cor.VERMELHA);
        }
        c.restore();
    }

    private void rodape(Canvas c) {
        if (v.situacao.terminou()) {
            bloco(c, 16, acaoY - 27, 358, 54, 17, novamente.isFocused() ? BRANCO : MENTA);
            centro(c, "Jogar novamente", 195, acaoY, 17, 0xFF0F2240, true);
        } else {
            boolean pessoa = v.situacao == Situacao.VEZ_HUMANO;
            centro(
                    c,
                    pessoa ? "Toque em uma coluna para jogar" : "A CPU está escolhendo uma coluna",
                    195,
                    acaoY - 4,
                    15,
                    BRANCO,
                    false);
            for (int i = 0; i < 4; i++) {
                tinta(i < 2 ? VERMELHO : AZUL);
                c.drawCircle(175.5f + i * 13, acaoY + 22, 3.6f, p);
            }
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (v == null || escala <= 0) return;
        fundo(c);
        c.save();
        c.translate(ox, oy);
        c.scale(escala, escala);
        float t = Math.min(1, (SystemClock.uptimeMillis() - inicio) / (float) DURACAO);
        cabecalho(c);
        cartao(c, true);
        cartao(c, false);
        turno(c);
        tabuleiro(c, t);
        rodape(c);
        c.restore();
        if (t < 1) postInvalidateOnAnimation();
    }
}

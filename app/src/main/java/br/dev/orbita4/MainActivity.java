package br.dev.orbita4;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.Toast;

import br.dev.orbita4.dominio.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Um único escritor no thread principal. A CPU trabalha com uma Visao imutável. */
public final class MainActivity extends Activity implements Observador<Visao> {
    private final Handler fila = new Handler(Looper.getMainLooper());
    private final ExecutorService calculo = Executors.newSingleThreadExecutor();
    private final Cpu cpu = new Cpu();
    private Future<?> tarefa;
    private SharedPreferences dados;
    private Jogo jogo;
    private Painel painel;
    private boolean ativa;
    private int geracao;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        dados = getSharedPreferences("orbita", MODE_PRIVATE);
        jogo =
                new ProxyPartida(
                        dados.getInt("humano", 0),
                        dados.getInt("cpu", 0),
                        dados.getString("colunas", ""));
        painel = new Painel(this, this::escolher, this::ajuda, () -> jogo.novaPartida());
        FrameLayout area = new FrameLayout(this);
        area.setBackgroundColor(0xFF090E1E);
        area.addView(painel);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            area.setOnApplyWindowInsetsListener(
                    (v, insets) -> {
                        android.graphics.Insets i =
                                insets.getInsets(
                                        WindowInsets.Type.systemBars()
                                                | WindowInsets.Type.displayCutout());
                        v.setPadding(i.left, i.top, i.right, i.bottom);
                        return insets;
                    });
        }
        setContentView(area);
        painel.exibir(jogo.ver(), false);
        jogo.observar(this);
    }

    private void escolher(int coluna) {
        Visao v = jogo.ver();
        if (!ativa || v.situacao != Situacao.VEZ_HUMANO || painel.animando()) return;
        Jogador humano = new Humano(coluna);
        Resultado r = jogo.jogar(humano.cor, humano.escolher(v));
        if (r == Resultado.COLUNA_COMPLETA) {
            Toast.makeText(this, "Coluna completa. Escolha outra.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void atualizar(Visao v) {
        dados.edit()
                .putString("colunas", v.historico)
                .putInt("humano", v.vitoriasHumano)
                .putInt("cpu", v.vitoriasCpu)
                .apply();
        painel.exibir(v, v.ultimaLinha != 0);
        agendarCpu();
    }

    private void agendarCpu() {
        final Visao base = jogo.ver();
        if (!ativa || base.situacao != Situacao.VEZ_CPU) return;
        final int id = ++geracao;
        tarefa =
                calculo.submit(
                        () -> {
                            int coluna = cpu.escolher(base);
                            fila.postDelayed(
                                    () -> {
                                        if (ativa && geracao == id && jogo.ver() == base)
                                            jogo.jogar(cpu.cor, coluna);
                                    },
                                    680);
                        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ativa = true;
        agendarCpu();
    }

    @Override
    protected void onPause() {
        ativa = false;
        geracao++;
        if (tarefa != null) tarefa.cancel(true);
        fila.removeCallbacksAndMessages(null);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        jogo.remover(this);
        calculo.shutdownNow();
        super.onDestroy();
    }

    private void ajuda() {
        new AlertDialog.Builder(this)
                .setTitle("Como jogar")
                .setMessage(
                        "Você começa com 21 fichas vermelhas, marcadas com um anel. A CPU tem 21"
                            + " fichas azuis, com um losango.\n\n"
                            + "Toque em uma coluna. Sua ficha cai até a casa livre mais baixa."
                            + " Depois, a CPU joga.\n\n"
                            + "Alinhe quatro fichas na horizontal, vertical ou diagonal. Se ninguém"
                            + " conseguir após 42 jogadas, há empate.\n\n"
                            + "Cada vitória vale um ponto. A partida e o placar ficam salvos neste"
                            + " aparelho.")
                .setPositiveButton("Entendi", null)
                .show();
    }
}

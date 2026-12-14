package br.dev.orbita4.dominio;

@FunctionalInterface
public interface Observador<T> {
    void atualizar(T evento);
}

package br.com.douglasvieira.conciliacao.exception;

public class ConciliacaoNotFoundException extends RuntimeException {

    public ConciliacaoNotFoundException(String id) {
        super("Conciliação não encontrada para o id: " + id);
    }
}

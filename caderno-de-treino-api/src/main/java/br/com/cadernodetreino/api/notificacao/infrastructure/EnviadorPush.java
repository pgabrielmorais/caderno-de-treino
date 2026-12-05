package br.com.cadernodetreino.api.notificacao.infrastructure;

/**
 * Envia uma notificação push para um aparelho. Interface (padrão Strategy) para trocar a
 * implementação sem mexer em quem usa: hoje só registra no log; com um projeto Firebase
 * configurado, uma implementação FCM entra no lugar.
 */
public interface EnviadorPush {

    void enviar(String token, String titulo, String mensagem);
}

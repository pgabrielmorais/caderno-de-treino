package br.com.cadernodetreino.api.shared.email;

/**
 * Envia e-mails transacionais (ex.: link de redefinição de senha). Interface para trocar a
 * implementação: hoje só registra no log; para enviar de verdade, adicione o
 * spring-boot-starter-mail e uma implementação com JavaMailSender (ou a API de um provedor).
 */
public interface EnviadorEmail {

    void enviar(String para, String assunto, String texto);
}

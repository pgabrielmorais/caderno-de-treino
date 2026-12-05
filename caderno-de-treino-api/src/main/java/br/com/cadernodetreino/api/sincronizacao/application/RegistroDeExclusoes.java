package br.com.cadernodetreino.api.sincronizacao.application;

import br.com.cadernodetreino.api.plano.domain.PlanoExcluidoEvent;
import br.com.cadernodetreino.api.sessao.domain.SessaoExcluidaEvent;
import br.com.cadernodetreino.api.sincronizacao.domain.RegistroExcluido;
import br.com.cadernodetreino.api.sincronizacao.domain.TipoRegistro;
import br.com.cadernodetreino.api.sincronizacao.infrastructure.RegistroExcluidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Escuta as exclusões dos outros módulos e grava as lápides (padrão Observer).
 * <p>
 * {@code @EventListener} comum (e não o "after commit") roda DENTRO da mesma transação de quem
 * publicou: ou o plano é apagado E a lápide é gravada, ou nenhum dos dois. Assim o app nunca fica
 * com um plano que não existe mais no servidor.
 */
@Component
@RequiredArgsConstructor
class RegistroDeExclusoes {

    private final RegistroExcluidoRepository repository;

    @EventListener
    void planoExcluido(PlanoExcluidoEvent evento) {
        repository.save(new RegistroExcluido(evento.planoId(), evento.usuarioId(), TipoRegistro.PLANO, evento.quando()));
    }

    @EventListener
    void sessaoExcluida(SessaoExcluidaEvent evento) {
        repository.save(new RegistroExcluido(evento.sessaoId(), evento.usuarioId(), TipoRegistro.SESSAO, evento.quando()));
    }
}

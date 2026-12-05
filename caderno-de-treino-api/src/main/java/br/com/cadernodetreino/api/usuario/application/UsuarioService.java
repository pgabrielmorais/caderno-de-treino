package br.com.cadernodetreino.api.usuario.application;

import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.usuario.domain.UnidadePeso;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import br.com.cadernodetreino.api.usuario.domain.UsuarioExcluidoEvent;
import br.com.cadernodetreino.api.usuario.infrastructure.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * API pública do módulo usuario. Outros módulos (ex.: auth) usam esta classe, nunca o repositório.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final ApplicationEventPublisher eventos;

    /** Cria o usuário. A senha já deve chegar com hash (responsabilidade do módulo auth). */
    @Transactional
    public Usuario criar(String nome, String email, String senhaHash) {
        String emailNormalizado = Usuario.normalizarEmail(email);
        if (repository.existsByEmail(emailNormalizado)) {
            throw new ConflitoException("Já existe uma conta com este e-mail.");
        }
        return repository.save(new Usuario(nome, emailNormalizado, senhaHash));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(Usuario.normalizarEmail(email));
    }

    @Transactional
    public Usuario atualizarPerfil(UUID id, String nome, UnidadePeso unidadePeso, Integer descansoPadraoSeg) {
        Usuario usuario = buscarPorId(id);
        usuario.atualizarPerfil(nome, unidadePeso, descansoPadraoSeg);
        return usuario;
    }

    /** Troca a senha. Recebe o hash pronto (quem sabe gerar hash é o módulo auth). */
    @Transactional
    public void alterarSenha(UUID id, String novoSenhaHash) {
        buscarPorId(id).alterarSenha(novoSenhaHash);
    }

    /**
     * Exclui a conta e TODOS os dados. Primeiro avisa os outros módulos (evento síncrono, mesma
     * transação), depois apaga a linha: o banco remove o resto pelo ON DELETE CASCADE.
     */
    @Transactional
    public void excluir(UUID id) {
        Usuario usuario = buscarPorId(id);
        eventos.publishEvent(new UsuarioExcluidoEvent(id));
        repository.delete(usuario);
    }
}

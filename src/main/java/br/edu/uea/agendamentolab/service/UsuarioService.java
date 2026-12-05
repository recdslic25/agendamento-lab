package br.edu.uea.agendamentolab.service;

import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Usuario;
import br.edu.uea.agendamentolab.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listar(PerfilUsuario perfil) {
        if (perfil != null) {
            return usuarioRepository.findByPerfil(perfil);
        }
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(UUID id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario cadastrar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RegraNegocioException("Já existe usuário cadastrado com este e-mail.");
        }
        if (usuarioRepository.existsByMatricula(usuario.getMatricula())) {
            throw new RegraNegocioException("Já existe usuário cadastrado com esta matrícula.");
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(UUID id, Usuario dados) {
        Usuario atual = buscarPorId(id);
        if (!atual.getEmail().equals(dados.getEmail()) && usuarioRepository.existsByEmail(dados.getEmail())) {
            throw new RegraNegocioException("Outro usuário já utiliza este e-mail.");
        }
        if (!atual.getMatricula().equals(dados.getMatricula()) && usuarioRepository.existsByMatricula(dados.getMatricula())) {
            throw new RegraNegocioException("Outro usuário já utiliza esta matrícula.");
        }
        atual.setNome(dados.getNome());
        atual.setEmail(dados.getEmail());
        atual.setMatricula(dados.getMatricula());
        atual.setPerfil(dados.getPerfil());
        return usuarioRepository.save(atual);
    }

    @Transactional
    public void excluir(UUID id) {
        usuarioRepository.delete(buscarPorId(id));
    }
}

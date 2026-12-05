package br.edu.uea.agendamentolab.repository;

import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Usuario;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    List<Usuario> findByPerfil(PerfilUsuario perfil);
    boolean existsByEmail(String email);
    boolean existsByMatricula(String matricula);
}

package br.edu.uea.agendamentolab.repository;

import br.edu.uea.agendamentolab.model.CategoriaRecurso;
import br.edu.uea.agendamentolab.model.Recurso;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecursoRepository extends JpaRepository<Recurso, UUID> {
    List<Recurso> findByCategoria(CategoriaRecurso categoria);
}

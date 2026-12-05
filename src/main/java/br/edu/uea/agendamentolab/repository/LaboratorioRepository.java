package br.edu.uea.agendamentolab.repository;

import br.edu.uea.agendamentolab.model.Laboratorio;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LaboratorioRepository extends JpaRepository<Laboratorio, UUID> {
    boolean existsByCodigo(String codigo);
    List<Laboratorio> findByAtivoTrue();
}

package br.edu.uea.agendamentolab.repository;

import br.edu.uea.agendamentolab.model.Reserva;
import br.edu.uea.agendamentolab.model.SituacaoReserva;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    List<Reserva> findByLaboratorioIdOrderByDataHoraInicioAsc(UUID laboratorioId);

    List<Reserva> findBySolicitanteIdOrderByDataHoraInicioAsc(UUID solicitanteId);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reserva r
        WHERE r.laboratorio.id = :laboratorioId
          AND r.situacao IN :situacoesAtivas
          AND r.dataHoraInicio < :fim
          AND r.dataHoraFim > :inicio
        """)
    boolean existeConflitoNoLaboratorio(
        @Param("laboratorioId") UUID laboratorioId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim,
        @Param("situacoesAtivas") Collection<SituacaoReserva> situacoesAtivas
    );

    @Query("""
        SELECT COUNT(r) > 0 FROM Reserva r
        WHERE r.solicitante.id = :solicitanteId
          AND r.situacao IN :situacoesAtivas
          AND r.dataHoraInicio < :fim
          AND r.dataHoraFim > :inicio
        """)
    boolean existeConflitoDoSolicitante(
        @Param("solicitanteId") UUID solicitanteId,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim,
        @Param("situacoesAtivas") Collection<SituacaoReserva> situacoesAtivas
    );
}

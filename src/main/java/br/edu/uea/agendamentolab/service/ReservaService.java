package br.edu.uea.agendamentolab.service;

import br.edu.uea.agendamentolab.model.FinalidadeUso;
import br.edu.uea.agendamentolab.model.Laboratorio;
import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Reserva;
import br.edu.uea.agendamentolab.model.SituacaoReserva;
import br.edu.uea.agendamentolab.model.Usuario;
import br.edu.uea.agendamentolab.repository.ReservaRepository;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {

    private static final Set<SituacaoReserva> SITUACOES_ATIVAS = EnumSet.of(
        SituacaoReserva.PENDENTE_APROVACAO,
        SituacaoReserva.CONFIRMADA,
        SituacaoReserva.EM_ANDAMENTO
    );

    private final ReservaRepository reservaRepository;
    private final UsuarioService usuarioService;
    private final LaboratorioService laboratorioService;

    public ReservaService(
        ReservaRepository reservaRepository,
        UsuarioService usuarioService,
        LaboratorioService laboratorioService
    ) {
        this.reservaRepository = reservaRepository;
        this.usuarioService = usuarioService;
        this.laboratorioService = laboratorioService;
    }

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    public List<Reserva> listarPorLaboratorio(UUID laboratorioId) {
        return reservaRepository.findByLaboratorioIdOrderByDataHoraInicioAsc(laboratorioId);
    }

    public List<Reserva> listarPorSolicitante(UUID solicitanteId) {
        return reservaRepository.findBySolicitanteIdOrderByDataHoraInicioAsc(solicitanteId);
    }

    public Reserva buscarPorId(UUID id) {
        return reservaRepository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Reserva não encontrada: " + id));
    }

    @Transactional
    public Reserva agendar(
        UUID solicitanteId,
        UUID laboratorioId,
        LocalDateTime inicio,
        LocalDateTime fim,
        FinalidadeUso finalidade,
        Integer quantidadeParticipantes
    ) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) {
            throw new RegraNegocioException("A data/hora de início deve ser anterior à data/hora de término.");
        }

        Usuario solicitante = usuarioService.buscarPorId(solicitanteId);
        Laboratorio laboratorio = laboratorioService.buscarPorId(laboratorioId);

        if (!Boolean.TRUE.equals(laboratorio.getAtivo())) {
            throw new RegraNegocioException("O laboratório informado está inativo.");
        }
        if (solicitante.getPerfil() == PerfilUsuario.ALUNO && !Boolean.TRUE.equals(laboratorio.getUsoDiscenteLiberado())) {
            throw new RegraNegocioException("Este laboratório não está liberado para uso discente.");
        }
        if (quantidadeParticipantes == null || quantidadeParticipantes < 1
                || quantidadeParticipantes > laboratorio.getCapacidade()) {
            throw new RegraNegocioException("Quantidade de participantes inválida para a capacidade do laboratório.");
        }
        if (reservaRepository.existeConflitoNoLaboratorio(laboratorioId, inicio, fim, SITUACOES_ATIVAS)) {
            throw new RegraNegocioException("Conflito de horário: já existe reserva ativa neste laboratório.");
        }
        if (reservaRepository.existeConflitoDoSolicitante(solicitanteId, inicio, fim, SITUACOES_ATIVAS)) {
            throw new RegraNegocioException("Conflito de horário: o solicitante já possui outra reserva nesse período.");
        }

        Reserva reserva = new Reserva();
        reserva.setSolicitante(solicitante);
        reserva.setLaboratorio(laboratorio);
        reserva.setDataHoraInicio(inicio);
        reserva.setDataHoraFim(fim);
        reserva.setFinalidade(finalidade);
        reserva.setQuantidadeParticipantes(quantidadeParticipantes);
        reserva.setSituacao(
            solicitante.getPerfil() == PerfilUsuario.ALUNO
                ? SituacaoReserva.PENDENTE_APROVACAO
                : SituacaoReserva.CONFIRMADA
        );
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva aprovar(UUID id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getSituacao() != SituacaoReserva.PENDENTE_APROVACAO) {
            throw new RegraNegocioException("Apenas reservas pendentes podem ser aprovadas.");
        }
        reserva.setSituacao(SituacaoReserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cancelar(UUID id, String motivo) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getSituacao() != SituacaoReserva.CONFIRMADA
                && reserva.getSituacao() != SituacaoReserva.PENDENTE_APROVACAO) {
            throw new RegraNegocioException("Não é possível cancelar uma reserva na situação: " + reserva.getSituacao());
        }
        if (!LocalDateTime.now().isBefore(reserva.getDataHoraInicio())) {
            throw new RegraNegocioException("Prazo expirado: não é permitido cancelar após o horário de início.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Informe o motivo do cancelamento.");
        }
        reserva.setSituacao(SituacaoReserva.CANCELADA);
        reserva.setMotivoJustificativa(motivo);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva iniciarUso(UUID id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getSituacao() != SituacaoReserva.CONFIRMADA) {
            throw new RegraNegocioException("Check-in permitido apenas para reservas confirmadas.");
        }
        reserva.setSituacao(SituacaoReserva.EM_ANDAMENTO);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva concluirUso(UUID id) {
        Reserva reserva = buscarPorId(id);
        if (reserva.getSituacao() != SituacaoReserva.EM_ANDAMENTO) {
            throw new RegraNegocioException("Conclusão permitida apenas para reservas em andamento.");
        }
        reserva.setSituacao(SituacaoReserva.CONCLUIDA);
        return reservaRepository.save(reserva);
    }
}

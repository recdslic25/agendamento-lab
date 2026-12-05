package br.edu.uea.agendamentolab.controller;

import br.edu.uea.agendamentolab.model.FinalidadeUso;
import br.edu.uea.agendamentolab.model.Reserva;
import br.edu.uea.agendamentolab.service.ReservaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    public record NovaReservaInput(
        @NotNull UUID solicitanteId,
        @NotNull UUID laboratorioId,
        @NotNull LocalDateTime dataHoraInicio,
        @NotNull LocalDateTime dataHoraFim,
        @NotNull FinalidadeUso finalidade,
        @NotNull @Min(1) Integer quantidadeParticipantes
    ) {}

    public record MotivoInput(@NotBlank String motivo) {}

    @GetMapping
    public List<Reserva> listar(
        @RequestParam(required = false) UUID laboratorioId,
        @RequestParam(required = false) UUID solicitanteId
    ) {
        if (laboratorioId != null) {
            return service.listarPorLaboratorio(laboratorioId);
        }
        if (solicitanteId != null) {
            return service.listarPorSolicitante(solicitanteId);
        }
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    public Reserva buscar(@PathVariable UUID id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva agendar(@Valid @RequestBody NovaReservaInput input) {
        return service.agendar(
            input.solicitanteId(),
            input.laboratorioId(),
            input.dataHoraInicio(),
            input.dataHoraFim(),
            input.finalidade(),
            input.quantidadeParticipantes()
        );
    }

    @PatchMapping("/{id}/aprovar")
    public Reserva aprovar(@PathVariable UUID id) {
        return service.aprovar(id);
    }

    @PatchMapping("/{id}/cancelar")
    public Reserva cancelar(@PathVariable UUID id, @Valid @RequestBody MotivoInput input) {
        return service.cancelar(id, input.motivo());
    }

    @PatchMapping("/{id}/check-in")
    public Reserva checkIn(@PathVariable UUID id) {
        return service.iniciarUso(id);
    }

    @PatchMapping("/{id}/concluir")
    public Reserva concluir(@PathVariable UUID id) {
        return service.concluirUso(id);
    }
}

package br.edu.uea.agendamentolab.controller;

import br.edu.uea.agendamentolab.model.Laboratorio;
import br.edu.uea.agendamentolab.service.LaboratorioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/laboratorios")
public class LaboratorioController {

    private final LaboratorioService service;

    public LaboratorioController(LaboratorioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Laboratorio> listar(@RequestParam(defaultValue = "false") boolean apenasAtivos) {
        return service.listar(apenasAtivos);
    }

    @GetMapping("/{id}")
    public Laboratorio buscar(@PathVariable UUID id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Laboratorio criar(@Valid @RequestBody Laboratorio laboratorio) {
        return service.cadastrar(laboratorio);
    }

    @PutMapping("/{id}")
    public Laboratorio atualizar(@PathVariable UUID id, @Valid @RequestBody Laboratorio laboratorio) {
        return service.atualizar(id, laboratorio);
    }

    @PostMapping("/{laboratorioId}/recursos/{recursoId}")
    public Laboratorio associarRecurso(@PathVariable UUID laboratorioId, @PathVariable UUID recursoId) {
        return service.associarRecurso(laboratorioId, recursoId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);
    }
}

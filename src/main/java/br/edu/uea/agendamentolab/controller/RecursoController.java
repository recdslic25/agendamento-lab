package br.edu.uea.agendamentolab.controller;

import br.edu.uea.agendamentolab.model.CategoriaRecurso;
import br.edu.uea.agendamentolab.model.Recurso;
import br.edu.uea.agendamentolab.service.RecursoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recursos")
public class RecursoController {

    private final RecursoService service;

    public RecursoController(RecursoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Recurso> listar(@RequestParam(required = false) CategoriaRecurso categoria) {
        return service.listar(categoria);
    }

    @GetMapping("/{id}")
    public Recurso buscar(@PathVariable UUID id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Recurso criar(@Valid @RequestBody Recurso recurso) {
        return service.cadastrar(recurso);
    }

    @PutMapping("/{id}")
    public Recurso atualizar(@PathVariable UUID id, @Valid @RequestBody Recurso recurso) {
        return service.atualizar(id, recurso);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);
    }
}

package br.edu.uea.agendamentolab.controller;

import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Usuario;
import br.edu.uea.agendamentolab.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Usuario> listar(@RequestParam(required = false) PerfilUsuario perfil) {
        return service.listar(perfil);
    }

    @GetMapping("/{id}")
    public Usuario buscar(@PathVariable UUID id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario criar(@Valid @RequestBody Usuario usuario) {
        return service.cadastrar(usuario);
    }

    @PutMapping("/{id}")
    public Usuario atualizar(@PathVariable UUID id, @Valid @RequestBody Usuario usuario) {
        return service.atualizar(id, usuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);
    }
}

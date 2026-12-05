package br.edu.uea.agendamentolab.service;

import br.edu.uea.agendamentolab.model.CategoriaRecurso;
import br.edu.uea.agendamentolab.model.Recurso;
import br.edu.uea.agendamentolab.repository.RecursoRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecursoService {

    private final RecursoRepository recursoRepository;

    public RecursoService(RecursoRepository recursoRepository) {
        this.recursoRepository = recursoRepository;
    }

    public List<Recurso> listar(CategoriaRecurso categoria) {
        if (categoria != null) {
            return recursoRepository.findByCategoria(categoria);
        }
        return recursoRepository.findAll();
    }

    public Recurso buscarPorId(UUID id) {
        return recursoRepository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Recurso não encontrado: " + id));
    }

    @Transactional
    public Recurso cadastrar(Recurso recurso) {
        return recursoRepository.save(recurso);
    }

    @Transactional
    public Recurso atualizar(UUID id, Recurso dados) {
        Recurso atual = buscarPorId(id);
        atual.setNome(dados.getNome());
        atual.setCategoria(dados.getCategoria());
        atual.setQuantidade(dados.getQuantidade());
        return recursoRepository.save(atual);
    }

    @Transactional
    public void excluir(UUID id) {
        recursoRepository.delete(buscarPorId(id));
    }
}

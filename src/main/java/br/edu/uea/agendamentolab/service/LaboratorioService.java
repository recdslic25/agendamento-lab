package br.edu.uea.agendamentolab.service;

import br.edu.uea.agendamentolab.model.Laboratorio;
import br.edu.uea.agendamentolab.model.Recurso;
import br.edu.uea.agendamentolab.repository.LaboratorioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LaboratorioService {

    private final LaboratorioRepository laboratorioRepository;
    private final RecursoService recursoService;

    public LaboratorioService(LaboratorioRepository laboratorioRepository, RecursoService recursoService) {
        this.laboratorioRepository = laboratorioRepository;
        this.recursoService = recursoService;
    }

    public List<Laboratorio> listar(boolean apenasAtivos) {
        return apenasAtivos ? laboratorioRepository.findByAtivoTrue() : laboratorioRepository.findAll();
    }

    public Laboratorio buscarPorId(UUID id) {
        return laboratorioRepository.findById(id)
            .orElseThrow(() -> new EntidadeNaoEncontradaException("Laboratório não encontrado: " + id));
    }

    @Transactional
    public Laboratorio cadastrar(Laboratorio laboratorio) {
        if (laboratorioRepository.existsByCodigo(laboratorio.getCodigo())) {
            throw new RegraNegocioException("Já existe laboratório cadastrado com o código: " + laboratorio.getCodigo());
        }
        return laboratorioRepository.save(laboratorio);
    }

    @Transactional
    public Laboratorio atualizar(UUID id, Laboratorio dados) {
        Laboratorio atual = buscarPorId(id);
        if (!atual.getCodigo().equals(dados.getCodigo()) && laboratorioRepository.existsByCodigo(dados.getCodigo())) {
            throw new RegraNegocioException("Outro laboratório já usa o código: " + dados.getCodigo());
        }
        atual.setCodigo(dados.getCodigo());
        atual.setNome(dados.getNome());
        atual.setBloco(dados.getBloco());
        atual.setCapacidade(dados.getCapacidade());
        atual.setUsoDiscenteLiberado(dados.getUsoDiscenteLiberado());
        atual.setAtivo(dados.getAtivo());
        return laboratorioRepository.save(atual);
    }

    @Transactional
    public Laboratorio associarRecurso(UUID laboratorioId, UUID recursoId) {
        Laboratorio lab = buscarPorId(laboratorioId);
        Recurso recurso = recursoService.buscarPorId(recursoId);
        lab.getRecursos().add(recurso);
        return laboratorioRepository.save(lab);
    }

    @Transactional
    public void excluir(UUID id) {
        laboratorioRepository.delete(buscarPorId(id));
    }
}

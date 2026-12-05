package br.edu.uea.agendamentolab;

import br.edu.uea.agendamentolab.model.CategoriaRecurso;
import br.edu.uea.agendamentolab.model.FinalidadeUso;
import br.edu.uea.agendamentolab.model.Laboratorio;
import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Recurso;
import br.edu.uea.agendamentolab.model.Usuario;
import br.edu.uea.agendamentolab.repository.LaboratorioRepository;
import br.edu.uea.agendamentolab.repository.RecursoRepository;
import br.edu.uea.agendamentolab.repository.UsuarioRepository;
import br.edu.uea.agendamentolab.service.ReservaService;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CargaInicialConfig {

    @Bean
    CommandLineRunner inicializarDados(
        UsuarioRepository usuarioRepository,
        RecursoRepository recursoRepository,
        LaboratorioRepository laboratorioRepository,
        ReservaService reservaService
    ) {
        return args -> {
            if (usuarioRepository.count() > 0) {
                return;
            }

            Usuario prof = usuarioRepository.save(
                new Usuario("Prof. Dr. João da Mata", "joao.mata@uea.edu.br", "DOC-1001", PerfilUsuario.PROFESSOR)
            );
            usuarioRepository.save(
                new Usuario("Ronaldo Ewertom Costa dos Santos", "ronaldo.santos@uea.edu.br", "ALU-202501", PerfilUsuario.ALUNO)
            );
            usuarioRepository.save(
                new Usuario("Carlos Técnico", "carlos.tecnico@uea.edu.br", "TEC-3001", PerfilUsuario.TECNICO)
            );
            usuarioRepository.save(
                new Usuario("Coordenação de Laboratórios", "coord.lab@uea.edu.br", "ADM-4001", PerfilUsuario.ADMINISTRADOR)
            );

            Recurso pg = recursoRepository.save(new Recurso("PostgreSQL 16", CategoriaRecurso.SOFTWARE, 30));
            Recurso ide = recursoRepository.save(new Recurso("VS Code + JDK 21", CategoriaRecurso.SOFTWARE, 30));
            Recurso projetor = recursoRepository.save(new Recurso("Projetor Full HD", CategoriaRecurso.EQUIPAMENTO, 1));

            Laboratorio lab01 = new Laboratorio("LAB-01", "Laboratório de Engenharia de Software", "Bloco A", 30, true, true);
            lab01.getRecursos().add(pg);
            lab01.getRecursos().add(ide);
            lab01.getRecursos().add(projetor);
            lab01 = laboratorioRepository.save(lab01);

            Laboratorio lab02 = new Laboratorio("LAB-02", "Laboratório de Redes e Infraestrutura", "Bloco B", 25, false, true);
            lab02.getRecursos().add(ide);
            laboratorioRepository.save(lab02);

            LocalDateTime amanhaInicio = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime amanhaFim = amanhaInicio.plusHours(2);
            reservaService.agendar(prof.getId(), lab01.getId(), amanhaInicio, amanhaFim, FinalidadeUso.AULA_PRATICA, 24);
        };
    }
}

package br.edu.uea.agendamentolab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.uea.agendamentolab.model.FinalidadeUso;
import br.edu.uea.agendamentolab.model.Laboratorio;
import br.edu.uea.agendamentolab.model.PerfilUsuario;
import br.edu.uea.agendamentolab.model.Reserva;
import br.edu.uea.agendamentolab.model.SituacaoReserva;
import br.edu.uea.agendamentolab.model.Usuario;
import br.edu.uea.agendamentolab.repository.LaboratorioRepository;
import br.edu.uea.agendamentolab.repository.RecursoRepository;
import br.edu.uea.agendamentolab.repository.ReservaRepository;
import br.edu.uea.agendamentolab.repository.UsuarioRepository;
import br.edu.uea.agendamentolab.service.RegraNegocioException;
import br.edu.uea.agendamentolab.service.ReservaService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AgendamentoLabApplicationTests {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LaboratorioRepository laboratorioRepository;

    @Autowired
    private RecursoRepository recursoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ReservaService reservaService;

    @Test
    void deveCarregarContextoECriarEsquemaH2ComCargaInicial() {
        assertTrue(usuarioRepository.count() >= 4);
        assertTrue(laboratorioRepository.count() >= 2);
        assertTrue(recursoRepository.count() >= 3);
        assertTrue(reservaRepository.count() >= 1);
    }

    @Test
    void deveCriarReservaEImpedirConflitoDeHorario() {
        Usuario aluno = usuarioRepository.findByPerfil(PerfilUsuario.ALUNO).getFirst();
        Laboratorio lab = laboratorioRepository.findByAtivoTrue().stream()
            .filter(Laboratorio::getUsoDiscenteLiberado)
            .findFirst()
            .orElseThrow();

        LocalDateTime inicio = LocalDateTime.now().plusDays(5).withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime fim = inicio.plusHours(2);

        Reserva criada = reservaService.agendar(
            aluno.getId(),
            lab.getId(),
            inicio,
            fim,
            FinalidadeUso.PESQUISA_PROJETO,
            4
        );

        assertNotNull(criada.getId());
        assertEquals(SituacaoReserva.PENDENTE_APROVACAO, criada.getSituacao());

        assertThrows(RegraNegocioException.class, () ->
            reservaService.agendar(aluno.getId(), lab.getId(), inicio.plusMinutes(30), fim, FinalidadeUso.ESTUDO_LIVRE, 2)
        );
    }
}

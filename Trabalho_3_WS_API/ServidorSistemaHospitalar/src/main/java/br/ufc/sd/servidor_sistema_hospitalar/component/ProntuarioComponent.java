package br.ufc.sd.servidor_sistema_hospitalar.component;

import br.ufc.sd.servidor_sistema_hospitalar.model.Atendimento;
import br.ufc.sd.servidor_sistema_hospitalar.model.Prontuario;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProntuarioComponent {
    private final Map<UUID, Prontuario> prontuariosPorPaciente = new ConcurrentHashMap<>();
    private final PacienteComponent pacienteComponent;

    public ProntuarioComponent(PacienteComponent pacienteComponent) {
        this.pacienteComponent = pacienteComponent;
    }

    public Prontuario criarParaPaciente(UUID pacienteId) {
        if (pacienteComponent.buscarPorId(pacienteId) == null) {
            throw new IllegalArgumentException("Paciente não encontrado.");
        }
        Prontuario prontuario = new Prontuario();
        prontuario.setId(UUID.randomUUID());
        prontuario.setPacienteId(pacienteId);
        prontuariosPorPaciente.put(pacienteId, prontuario);
        return prontuario;
    }

    public Prontuario buscarPorPaciente(UUID pacienteId) {
        return prontuariosPorPaciente.get(pacienteId);
    }

    public Atendimento registrarAtendimento(UUID pacienteId, Atendimento atendimento) {
        Prontuario prontuario = buscarPorPaciente(pacienteId);
        if (prontuario == null) {
            throw new IllegalArgumentException("Prontuário não encontrado para o paciente.");
        }
        atendimento.setId(UUID.randomUUID());
        if (atendimento.getDataHora() == null || atendimento.getDataHora().isBlank()) {
            atendimento.setDataHora(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }
        prontuario.getAtendimentos().add(atendimento);
        return atendimento;
    }
}

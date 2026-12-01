package br.ufc.sd.servidor_sistema_hospitalar.component;

import br.ufc.sd.servidor_sistema_hospitalar.model.Paciente;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PacienteComponent {
    private final Map<UUID, Paciente> pacientes = new ConcurrentHashMap<>();

    public Paciente cadastrar(Paciente paciente) {
        paciente.setId(UUID.randomUUID());
        pacientes.put(paciente.getId(), paciente);
        return paciente;
    }

    public Paciente buscarPorId(UUID id) {
        return pacientes.get(id);
    }

    public Collection<Paciente> listarTodos() {
        return pacientes.values();
    }
}
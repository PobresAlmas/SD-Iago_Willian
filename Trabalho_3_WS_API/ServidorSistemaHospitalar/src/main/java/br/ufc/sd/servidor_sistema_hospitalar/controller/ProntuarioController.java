package br.ufc.sd.servidor_sistema_hospitalar.controller;

import br.ufc.sd.servidor_sistema_hospitalar.component.PacienteComponent;
import br.ufc.sd.servidor_sistema_hospitalar.component.ProntuarioComponent;
import br.ufc.sd.servidor_sistema_hospitalar.model.Atendimento;
import br.ufc.sd.servidor_sistema_hospitalar.model.Prontuario;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/prontuarios")
public class ProntuarioController {
    private final ProntuarioComponent prontuarioComponent;
    private final PacienteComponent pacienteComponent;

    public ProntuarioController(ProntuarioComponent prontuarioComponent, PacienteComponent pacienteComponent) {
        this.prontuarioComponent = prontuarioComponent;
        this.pacienteComponent = pacienteComponent;
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<Prontuario> buscarPorPaciente(@PathVariable UUID pacienteId) {
        if (pacienteComponent.buscarPorId(pacienteId) == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(prontuarioComponent.buscarPorPaciente(pacienteId));
    }

    @GetMapping("/email")
    public ResponseEntity<Prontuario> buscarPorEmail(@RequestParam String email) {
        var paciente = pacienteComponent.buscarPorEmail(email);
        if (paciente == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(prontuarioComponent.buscarPorPaciente(paciente.getId()));
    }

    @PostMapping("/paciente/{pacienteId}/atendimentos")
    public ResponseEntity<?> registrarAtendimento(@PathVariable UUID pacienteId, @RequestBody Atendimento atendimento) {
        try {
            Atendimento criado = prontuarioComponent.registrarAtendimento(pacienteId, atendimento);
            return ResponseEntity.status(HttpStatus.CREATED).body(criado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }
}

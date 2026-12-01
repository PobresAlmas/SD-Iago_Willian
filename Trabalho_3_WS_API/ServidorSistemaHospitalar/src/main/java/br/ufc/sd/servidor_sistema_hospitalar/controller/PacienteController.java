package br.ufc.sd.servidor_sistema_hospitalar.controller;

import br.ufc.sd.servidor_sistema_hospitalar.component.PacienteComponent;
import br.ufc.sd.servidor_sistema_hospitalar.component.ProntuarioComponent;
import br.ufc.sd.servidor_sistema_hospitalar.model.Paciente;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.UUID;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {
    private final PacienteComponent pacienteComponent;
    private final ProntuarioComponent prontuarioComponent;

    public PacienteController(PacienteComponent pacienteComponent, ProntuarioComponent prontuarioComponent) {
        this.pacienteComponent = pacienteComponent;
        this.prontuarioComponent = prontuarioComponent;
    }

    @PostMapping
    public ResponseEntity<Paciente> cadastrar(@RequestBody Paciente paciente) {
        Paciente criado = pacienteComponent.cadastrar(paciente);
        prontuarioComponent.criarParaPaciente(criado.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    public ResponseEntity<Collection<Paciente>> listarTodos() {
        return ResponseEntity.ok(pacienteComponent.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paciente> buscarPorId(@PathVariable UUID id) {
        Paciente paciente = pacienteComponent.buscarPorId(id);
        return paciente == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(paciente);
    }
}

package br.ufc.sd.servidor_sistema_hospitalar.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
public class Prontuario {
    private UUID id;
    private UUID pacienteId;
    private List<Atendimento> atendimentos = new ArrayList<>();
}

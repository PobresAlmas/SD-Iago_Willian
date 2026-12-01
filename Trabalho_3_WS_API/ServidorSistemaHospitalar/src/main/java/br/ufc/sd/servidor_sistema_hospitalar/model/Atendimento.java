package br.ufc.sd.servidor_sistema_hospitalar.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class Atendimento {
    private UUID id;
    private String profissional;
    private String descricao;
    private String diagnostico;
    private String medicamentos;
    private String dataHora;
}

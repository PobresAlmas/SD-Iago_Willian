package br.ufc.sd.servidor_notificacoes.model;

import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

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

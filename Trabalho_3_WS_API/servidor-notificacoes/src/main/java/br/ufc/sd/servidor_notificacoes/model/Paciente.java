package br.ufc.sd.servidor_notificacoes.model;

import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Paciente {
    private UUID id;
    private String nome;
    private int idade;
    private String email;
}

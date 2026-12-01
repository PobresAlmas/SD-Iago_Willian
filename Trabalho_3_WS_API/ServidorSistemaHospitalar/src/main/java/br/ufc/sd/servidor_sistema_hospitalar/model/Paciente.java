package br.ufc.sd.servidor_sistema_hospitalar.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class Paciente {
    private UUID id;
    private String nome;
    private int idade;
    private String email;
}

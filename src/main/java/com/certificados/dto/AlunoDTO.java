package com.certificados.dto;

import com.certificados.model.Turma;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class AlunoDTO implements Serializable {
    private Long id;
    private String nome;
    private String email;
    private String cpf;
    private String whatsapp;
    private Integer idade;
    private String genero;

}

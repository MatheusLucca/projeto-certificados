package com.certificados.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TurmaAlunoDTO implements Serializable {
    private Long id;
    private Long turmaId;
    private Long alunoId;
}

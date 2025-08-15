package com.certificados.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TurmaDTO implements Serializable {
    private Long id;
    private LocalDate dtInicio;
    private LocalDate dtFim;
    private String professor;
    private Long cursoId;
}

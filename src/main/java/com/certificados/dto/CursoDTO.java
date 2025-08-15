package com.certificados.dto;

import com.certificados.model.Curso;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class CursoDTO implements Serializable {
    private Long id;
    private String nomeCurso;
    private Integer cargaHoraria;
    private String local;
    private Curso.Modalidade modalidade;

}

package com.certificados.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class CertificadoGeradoDTO implements Serializable {
    private Long id;
    private Long alunoId;
    private Long turmaId;
    private Long modeloId;
    private Long usuarioId;
    private LocalDateTime dataEmissao;
    private String caminhoArquivo;
    private String linkPublico;

}

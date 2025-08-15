package com.certificados.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class ModeloCertificadoDTO implements Serializable {
    private Long id;
    private String nome;

    @JsonIgnore
    private MultipartFile imagemFile; // Campo para receber o arquivo de imagem

    private String caminhoImagem; // Caminho onde a imagem está armazenada

    @JsonRawValue
    private String variaveis;

    @JsonProperty("variaveis")
    public void setVariaveis(Object variaveis) {
        if (variaveis instanceof String) {
            this.variaveis = (String) variaveis;
        } else {
            try {
                this.variaveis = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(variaveis);
            } catch (Exception e) {
                throw new RuntimeException("Erro ao converter variáveis para JSON", e);
            }
        }
    }
}
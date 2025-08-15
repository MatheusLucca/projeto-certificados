package com.certificados.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.certificados.dto.ModeloCertificadoDTO;
import com.certificados.service.ModeloCertificadoService;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/modelos")
public class ModeloCertificadoController {

    @Autowired
    private ModeloCertificadoService modeloService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    public List<ModeloCertificadoDTO> listarTodos() {
        return modeloService.findAll();
    }

    @GetMapping("/{id}")
    public ModeloCertificadoDTO buscarPorId(@PathVariable Long id) {
        return modeloService.findById(id);
    }

    @GetMapping("/buscar")
    public List<ModeloCertificadoDTO> buscarPorNome(@RequestParam String nome) {
        return modeloService.findByNome(nome);
    }

    @PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ModeloCertificadoDTO criar(
            @RequestParam("nome") String nome,
            @RequestParam("variaveis") String variaveis,
            @RequestParam("imagem") MultipartFile imagem) throws IOException {

        ModeloCertificadoDTO dto = new ModeloCertificadoDTO();
        dto.setNome(nome);
        dto.setVariaveis(variaveis);
        dto.setImagemFile(imagem);

        return modeloService.create(dto);
    }

    @PutMapping(value = "/{id}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ModeloCertificadoDTO atualizar(
            @PathVariable Long id,
            @RequestParam("nome") String nome,
            @RequestParam("variaveis") String variaveis,
            @RequestParam(value = "imagem", required = false) MultipartFile imagem) throws IOException {

        ModeloCertificadoDTO dto = new ModeloCertificadoDTO();
        dto.setNome(nome);
        dto.setVariaveis(variaveis);

        if (imagem != null && !imagem.isEmpty()) {
            dto.setImagemFile(imagem);
        }

        return modeloService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        modeloService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/imagem")
    public ResponseEntity<Resource> obterImagem(@PathVariable Long id) {
        try {
            ModeloCertificadoDTO modelo = modeloService.findById(id);

            if (modelo.getCaminhoImagem() == null) {
                return ResponseEntity.notFound().build();
            }

            Path imagemPath = modeloService.obterCaminhoAbsolutoImagem(modelo.getCaminhoImagem());
            Resource resource = new UrlResource(imagemPath.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(imagemPath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + imagemPath.getFileName().toString() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
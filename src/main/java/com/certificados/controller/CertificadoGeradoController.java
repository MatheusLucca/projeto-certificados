package com.certificados.controller;

import com.certificados.dto.CertificadoGeradoDTO;
import com.certificados.service.CertificadoGeradoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificados")
public class CertificadoGeradoController {

    @Autowired
    private CertificadoGeradoService certificadoGeradoService;

    @GetMapping
    public ResponseEntity<List<CertificadoGeradoDTO>> getAllCertificadosGerados() {
        return ResponseEntity.ok(certificadoGeradoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CertificadoGeradoDTO> getCertificadoGeradoById(@PathVariable Long id) {
        return ResponseEntity.ok(certificadoGeradoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CertificadoGeradoDTO> createCertificadoGerado(@RequestBody CertificadoGeradoDTO certificadoDTO) {
        return new ResponseEntity<>(certificadoGeradoService.create(certificadoDTO), HttpStatus.CREATED);
    }
/*
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadCertificado(@PathVariable Long id) {
        Resource pdfResource = certificadoGeradoService.downloadCertificado(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"certificado.pdf\"")
                .body(pdfResource);
    }

    @GetMapping("/publico/{linkPublico}")
    public ResponseEntity<Resource> getCertificadoByLink(@PathVariable String linkPublico) {
        Resource pdfResource = certificadoGeradoService.getCertificadoByLink(linkPublico);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"certificado.pdf\"")
                .body(pdfResource);
    }
*/
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<CertificadoGeradoDTO>> getCertificadosByAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(certificadoGeradoService.findByAluno(alunoId));
    }

    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<CertificadoGeradoDTO>> getCertificadosByTurma(@PathVariable Long turmaId) {
        return ResponseEntity.ok(certificadoGeradoService.findByTurma(turmaId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificadoGerado(@PathVariable Long id) {
        certificadoGeradoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

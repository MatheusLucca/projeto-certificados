package com.certificados.controller;

import com.certificados.dto.TurmaAlunoDTO;
import com.certificados.service.TurmaAlunoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turma-alunos")
public class TurmaAlunoController {

    @Autowired
    private TurmaAlunoService turmaAlunoService;

    @GetMapping
    public ResponseEntity<List<TurmaAlunoDTO>> getAllTurmaAlunos() {
        return ResponseEntity.ok(turmaAlunoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurmaAlunoDTO> getTurmaAlunoById(@PathVariable Long id) {
        return ResponseEntity.ok(turmaAlunoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TurmaAlunoDTO> createTurmaAluno(@RequestBody TurmaAlunoDTO turmaAlunoDTO) {
        return new ResponseEntity<>(turmaAlunoService.create(turmaAlunoDTO), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTurmaAluno(@PathVariable Long id) {
        turmaAlunoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

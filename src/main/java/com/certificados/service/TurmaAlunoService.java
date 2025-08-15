package com.certificados.service;

import java.util.List;
import java.util.stream.Collectors;

import com.certificados.mapper.GenericMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificados.dto.TurmaAlunoDTO;
import com.certificados.model.Aluno;
import com.certificados.model.Turma;
import com.certificados.model.TurmaAluno;
import com.certificados.repository.AlunoRepository;
import com.certificados.repository.TurmaAlunoRepository;
import com.certificados.repository.TurmaRepository;

@Service
public class TurmaAlunoService {

    @Autowired
    private TurmaAlunoRepository turmaAlunoRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    // CRUD Operations

    public List<TurmaAlunoDTO> findAll() {
        return turmaAlunoRepository.findAll().stream()
                .map(turmaALuno ->{
                    TurmaAlunoDTO dto = GenericMapper.toDTO(turmaALuno, TurmaAlunoDTO.class);
                    dto.setTurmaId(turmaALuno.getTurma().getId());
                    dto.setAlunoId(turmaALuno.getAluno().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public TurmaAlunoDTO findById(Long id) {
        return turmaAlunoRepository.findById(id)
                .map(turmaAluno -> {
                    TurmaAlunoDTO dto = GenericMapper.toDTO(turmaAluno, TurmaAlunoDTO.class);
                    dto.setTurmaId(turmaAluno.getTurma().getId());
                    dto.setAlunoId(turmaAluno.getAluno().getId());
                    return dto;
                })
                .orElseThrow(() -> new RuntimeException("Relação Turma-Aluno não encontrada"));
    }

    public List<TurmaAlunoDTO> findByTurma(Long turmaId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));

        return turmaAlunoRepository.findByTurma(turma).stream()
                .map(turmaAluno -> {
                    TurmaAlunoDTO dto = GenericMapper.toDTO(turmaAluno, TurmaAlunoDTO.class);
                    dto.setTurmaId(turmaAluno.getTurma().getId());
                    dto.setAlunoId(turmaAluno.getAluno().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<TurmaAlunoDTO> findByAluno(Long alunoId) {
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        return turmaAlunoRepository.findByAluno(aluno).stream()
                .map(turmaAluno -> {
                    TurmaAlunoDTO dto = GenericMapper.toDTO(turmaAluno, TurmaAlunoDTO.class);
                    dto.setTurmaId(turmaAluno.getTurma().getId());
                    dto.setAlunoId(turmaAluno.getAluno().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public TurmaAlunoDTO create(TurmaAlunoDTO dto) {
        // Verificar se já existe essa relação
        Turma turma = turmaRepository.findById(dto.getTurmaId())
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));

        Aluno aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        if (turmaAlunoRepository.existsByTurmaAndAluno(turma, aluno)) {
            throw new RuntimeException("Aluno já está matriculado nesta turma");
        }

        TurmaAluno turmaAluno = GenericMapper.toEntity(dto, TurmaAluno.class);
        turmaAluno.setAluno(aluno);
        turmaAluno.setTurma(turma);
        turmaAluno = turmaAlunoRepository.save(turmaAluno);
        TurmaAlunoDTO turmaAlunoDTO = GenericMapper.toDTO(turmaAluno, TurmaAlunoDTO.class);
        turmaAlunoDTO.setTurmaId(turma.getId());
        turmaAlunoDTO.setAlunoId(aluno.getId());
        return turmaAlunoDTO;
    }

    public void delete(Long id) {
        if (!turmaAlunoRepository.existsById(id)) {
            throw new RuntimeException("Relação Turma-Aluno não encontrada");
        }
        turmaAlunoRepository.deleteById(id);
    }

    public void deleteByTurmaAndAluno(Long turmaId, Long alunoId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));

        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        TurmaAluno turmaAluno = turmaAlunoRepository.findByTurmaAndAluno(turma, aluno)
                .orElseThrow(() -> new RuntimeException("Aluno não está matriculado nesta turma"));

        turmaAlunoRepository.delete(turmaAluno);
    }
}
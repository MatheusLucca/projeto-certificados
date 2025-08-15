package com.certificados.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.certificados.mapper.GenericMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificados.dto.TurmaDTO;
import com.certificados.model.Curso;
import com.certificados.model.Turma;
import com.certificados.repository.CursoRepository;
import com.certificados.repository.TurmaRepository;

@Service
public class TurmaService {

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private CursoRepository cursoRepository;
    // CRUD Operations

    public List<TurmaDTO> findAll() {
        return turmaRepository.findAll().stream()
                .map(turma -> {
                    TurmaDTO dto = GenericMapper.toDTO(turma, TurmaDTO.class);
                    dto.setCursoId(turma.getCurso().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public TurmaDTO findById(Long id) {
        return turmaRepository.findById(id)
                .map(turma -> {
                    TurmaDTO dto = GenericMapper.toDTO(turma, TurmaDTO.class);
                    dto.setCursoId(turma.getCurso().getId());
                    return dto;
                })
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));
    }

    public List<TurmaDTO> findByCurso(Long cursoId) {
        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));

        return turmaRepository.findByCurso(curso).stream()
                .map(turma -> {
                    TurmaDTO dto = GenericMapper.toDTO(turma, TurmaDTO.class);
                    dto.setCursoId(turma.getCurso().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<TurmaDTO> findByProfessor(String professor) {
        return turmaRepository.findByProfessorContainingIgnoreCase(professor).stream()
                .map(turma -> {
                    TurmaDTO dto = GenericMapper.toDTO(turma, TurmaDTO.class);
                    dto.setCursoId(turma.getCurso().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<TurmaDTO> findTurmasAtivas() {
        LocalDate hoje = LocalDate.now();
        return turmaRepository.findByDtFimLessThanEqual(hoje).stream()
                .map(turma -> {
                    TurmaDTO dto = GenericMapper.toDTO(turma, TurmaDTO.class);
                    dto.setCursoId(turma.getCurso().getId());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public TurmaDTO create(TurmaDTO dto) {
        // Validar datas
        if (dto.getDtFim().isBefore(dto.getDtInicio())) {
            throw new RuntimeException("Data de término não pode ser anterior à data de início");
        }

        Turma turma = GenericMapper.toEntity(dto, Turma.class);
        return getTurmaDTO(dto.getCursoId(), turma);
    }


    public TurmaDTO update(Long id, TurmaDTO dto) {
        if (!turmaRepository.existsById(id)) {
            throw new RuntimeException("Turma não encontrada");
        }

        // Validar datas
        if (dto.getDtFim().isBefore(dto.getDtInicio())) {
            throw new RuntimeException("Data de término não pode ser anterior à data de início");
        }

        Turma turma = turmaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));
        turma.setId(id);
        turma.setDtFim(dto.getDtFim());
        turma.setDtInicio(dto.getDtInicio());
        turma.setProfessor(dto.getProfessor());
        return getTurmaDTO(dto.getCursoId(), turma);
    }

    public void delete(Long id) {
        if (!turmaRepository.existsById(id)) {
            throw new RuntimeException("Turma não encontrada");
        }
        turmaRepository.deleteById(id);
    }

    private TurmaDTO getTurmaDTO(Long id, Turma turma) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
        turma.setCurso(curso);
        turma = turmaRepository.save(turma);
        TurmaDTO turmaDTO = GenericMapper.toDTO(turma, TurmaDTO.class);
        turmaDTO.setCursoId(curso.getId());
        return turmaDTO;
    }
}
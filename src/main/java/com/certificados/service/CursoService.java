package com.certificados.service;

import java.util.List;
import java.util.stream.Collectors;

import com.certificados.mapper.GenericMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificados.dto.CursoDTO;
import com.certificados.model.Curso;
import com.certificados.repository.CursoRepository;

@Service
public class CursoService {

    @Autowired
    private CursoRepository cursoRepository;


    // CRUD Operations

    public List<CursoDTO> findAll() {
        return cursoRepository.findAll().stream()
                .map(curso -> GenericMapper.toDTO(curso, CursoDTO.class))
                .collect(Collectors.toList());
    }

    public CursoDTO findById(Long id) {
        return cursoRepository.findById(id)
                .map(curso -> GenericMapper.toDTO(curso, CursoDTO.class))
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
    }

    public List<CursoDTO> findByNome(String nome) {
        return cursoRepository.findByNomeCursoContainingIgnoreCase(nome).stream()
                .map(curso -> GenericMapper.toDTO(curso, CursoDTO.class))
                .collect(Collectors.toList());
    }

    public List<CursoDTO> findByModalidade(Curso.Modalidade modalidade) {
        return cursoRepository.findByModalidade(modalidade).stream()
                .map(curso -> GenericMapper.toDTO(curso, CursoDTO.class))
                .collect(Collectors.toList());
    }

    public CursoDTO create(CursoDTO dto) {
        Curso curso = GenericMapper.toEntity(dto, Curso.class);
        curso = cursoRepository.save(curso);
        return GenericMapper.toDTO(curso, CursoDTO.class);
    }

    public CursoDTO update(Long id, CursoDTO dto) {
        if (!cursoRepository.existsById(id)) {
            throw new RuntimeException("Curso não encontrado");
        }

        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
        curso.setNomeCurso(dto.getNomeCurso());
        curso.setModalidade(dto.getModalidade());
        curso.setCargaHoraria(dto.getCargaHoraria());
        curso.setLocal(dto.getLocal());
        curso = cursoRepository.save(curso);
        return GenericMapper.toDTO(curso, CursoDTO.class);
    }

    public void delete(Long id) {
        if (!cursoRepository.existsById(id)) {
            throw new RuntimeException("Curso não encontrado");
        }
        cursoRepository.deleteById(id);
    }
}
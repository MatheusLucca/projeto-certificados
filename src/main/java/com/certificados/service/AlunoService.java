package com.certificados.service;

import java.util.List;
import java.util.stream.Collectors;

import com.certificados.mapper.GenericMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificados.dto.AlunoDTO;
import com.certificados.model.Aluno;
import com.certificados.repository.AlunoRepository;

@Service
public class AlunoService {

    @Autowired
    private AlunoRepository alunoRepository;

    // CRUD Operations

    public List<AlunoDTO> findAll() {
        return alunoRepository.findAll().stream()
                .map(aluno -> GenericMapper.toDTO(aluno, AlunoDTO.class))
                .collect(Collectors.toList());
    }

    public AlunoDTO findById(Long id) {
        return alunoRepository.findById(id)
                .map(aluno -> GenericMapper.toDTO(aluno, AlunoDTO.class))
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));
    }

    public List<AlunoDTO> findByNome(String nome) {
        return alunoRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(aluno -> GenericMapper.toDTO(aluno, AlunoDTO.class))
                .collect(Collectors.toList());
    }

    public AlunoDTO create(AlunoDTO dto) {
        if (alunoRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }

        if (alunoRepository.existsByCpf(dto.getCpf())) {
            throw new RuntimeException("CPF já cadastrado");
        }

        Aluno aluno = GenericMapper.toEntity(dto, Aluno.class);
        aluno = alunoRepository.save(aluno);
        return GenericMapper.toDTO(aluno, AlunoDTO.class);
    }

    public AlunoDTO update(Long id, AlunoDTO dto) {
        Aluno existingAluno = alunoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        // Verificar se o email já existe (se for diferente do email atual)
        if (!existingAluno.getEmail().equals(dto.getEmail()) &&
                alunoRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }
        if (!existingAluno.getCpf().equals(dto.getCpf()) &&
                alunoRepository.existsByCpf(dto.getCpf())) {
            throw new RuntimeException("CPF já cadastrado");
        }

        existingAluno.setNome(dto.getNome());
        existingAluno.setEmail(dto.getEmail());
        existingAluno.setCpf(dto.getCpf());
        existingAluno.setWhatsapp(dto.getWhatsapp());
        existingAluno.setIdade(dto.getIdade());
        existingAluno.setGenero(dto.getGenero());
        /*existingAluno.setTurmas(dto.getTurmas());
        existingAluno.setCertificados(dto.getCertificados());*/

        existingAluno = alunoRepository.save(existingAluno);
        return GenericMapper.toDTO(existingAluno, AlunoDTO.class);
    }

    public void delete(Long id) {
        if (!alunoRepository.existsById(id)) {
            throw new RuntimeException("Aluno não encontrado");
        }
        alunoRepository.deleteById(id);
    }
}
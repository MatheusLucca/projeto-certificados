package com.certificados.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certificados.model.Aluno;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {
    Optional<Aluno> findByEmail(String email);
    Optional<Aluno> findByCpf(String cpf);
    List<Aluno> findByNomeContainingIgnoreCase(String nome);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}
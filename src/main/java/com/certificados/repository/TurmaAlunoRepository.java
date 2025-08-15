package com.certificados.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certificados.model.Aluno;
import com.certificados.model.Turma;
import com.certificados.model.TurmaAluno;

@Repository
public interface TurmaAlunoRepository extends JpaRepository<TurmaAluno, Long> {
    List<TurmaAluno> findByAluno(Aluno aluno);
    List<TurmaAluno> findByTurma(Turma turma);
    Optional<TurmaAluno> findByTurmaAndAluno(Turma turma, Aluno aluno);
    boolean existsByTurmaAndAluno(Turma turma, Aluno aluno);
}


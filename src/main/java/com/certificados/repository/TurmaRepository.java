package com.certificados.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certificados.model.Curso;
import com.certificados.model.Turma;

@Repository
public interface TurmaRepository extends JpaRepository<Turma, Long> {
    List<Turma> findByCurso(Curso curso);
    List<Turma> findByProfessorContainingIgnoreCase(String professor);
    List<Turma> findByDtInicioGreaterThanEqual(LocalDate data);
    List<Turma> findByDtFimLessThanEqual(LocalDate data);
}

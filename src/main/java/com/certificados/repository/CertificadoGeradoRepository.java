package com.certificados.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certificados.model.Aluno;
import com.certificados.model.CertificadoGerado;
import com.certificados.model.ModeloCertificado;
import com.certificados.model.Turma;
import com.certificados.model.Usuario;

@Repository
public interface CertificadoGeradoRepository extends JpaRepository<CertificadoGerado, Long> {
    List<CertificadoGerado> findByAluno(Aluno aluno);
    List<CertificadoGerado> findByTurma(Turma turma);
    List<CertificadoGerado> findByModelo(ModeloCertificado modelo);
    List<CertificadoGerado> findByUsuario(Usuario usuario);
    List<CertificadoGerado> findByDataEmissaoBetween(LocalDateTime inicio, LocalDateTime fim);
    Optional<CertificadoGerado> findByLinkPublico(String linkPublico);
}
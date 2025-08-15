package com.certificados.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certificados.model.ModeloCertificado;

@Repository
public interface ModeloCertificadoRepository extends JpaRepository<ModeloCertificado, Long> {
    List<ModeloCertificado> findByNomeContainingIgnoreCase(String nome);
}
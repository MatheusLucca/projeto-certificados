package com.certificados.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import com.certificados.mapper.GenericMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.certificados.dto.ModeloCertificadoDTO;
import com.certificados.model.ModeloCertificado;
import com.certificados.repository.ModeloCertificadoRepository;

@Service
public class ModeloCertificadoService {

    @Autowired
    private ModeloCertificadoRepository modeloRepository;

    @Value("${app.upload.dir:${user.home}/uploads/certificados}")
    private String uploadDir;

    // CRUD Operations

    public List<ModeloCertificadoDTO> findAll() {
        return modeloRepository.findAll().stream()
                .map(modeloCertificado -> GenericMapper.toDTO(modeloCertificado, ModeloCertificadoDTO.class))
                .collect(Collectors.toList());
    }

    public ModeloCertificadoDTO findById(Long id) {
        return modeloRepository.findById(id)
                .map(modeloCertificado -> GenericMapper.toDTO(modeloCertificado, ModeloCertificadoDTO.class))
                .orElseThrow(() -> new RuntimeException("Modelo de certificado não encontrado"));
    }

    public List<ModeloCertificadoDTO> findByNome(String nome) {
        return modeloRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(modeloCertificado -> GenericMapper.toDTO(modeloCertificado, ModeloCertificadoDTO.class))
                .collect(Collectors.toList());
    }

    public ModeloCertificadoDTO create(ModeloCertificadoDTO dto) {
        if (dto.getVariaveis() != null) {
            validarVariaveis(dto.getVariaveis());
        }

        ModeloCertificado modelo = new ModeloCertificado();
        modelo.setNome(dto.getNome());
        modelo.setVariaveis(dto.getVariaveis());

        // Salvar o modelo para obter o ID
        modelo = modeloRepository.save(modelo);

        // Salvar a imagem no sistema de arquivos
        if (dto.getImagemFile() != null && !dto.getImagemFile().isEmpty()) {
            String caminhoImagem = salvarImagem(dto.getImagemFile(), modelo.getId());
            modelo.setCaminhoImagem(caminhoImagem);
            modelo = modeloRepository.save(modelo); // Atualizar com o caminho da imagem
        } else {
            throw new RuntimeException("Arquivo de imagem é obrigatório");
        }

        return GenericMapper.toDTO(modelo, ModeloCertificadoDTO.class);
    }

    public ModeloCertificadoDTO update(Long id, ModeloCertificadoDTO dto) {
        if (!modeloRepository.existsById(id)) {
            throw new RuntimeException("Modelo de certificado não encontrado");
        }

        if (dto.getVariaveis() != null) {
            validarVariaveis(dto.getVariaveis());
        }

        ModeloCertificado modelo = modeloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Modelo de certificado não encontrado"));
        modelo.setNome(dto.getNome());
        modelo.setVariaveis(dto.getVariaveis());

        // Atualizar a imagem se uma nova for fornecida
        if (dto.getImagemFile() != null && !dto.getImagemFile().isEmpty()) {
            // Remover imagem antiga se existir
            if (modelo.getCaminhoImagem() != null) {
                removerImagemExistente(modelo.getCaminhoImagem());
            }

            // Salvar nova imagem
            String caminhoImagem = salvarImagem(dto.getImagemFile(), id);
            modelo.setCaminhoImagem(caminhoImagem);
        }

        modelo = modeloRepository.save(modelo);
        return GenericMapper.toDTO(modelo, ModeloCertificadoDTO.class);
    }

    public void delete(Long id) {
        ModeloCertificado modelo = modeloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Modelo de certificado não encontrado"));

        // Remover a imagem associada ao modelo
        if (modelo.getCaminhoImagem() != null) {
            removerImagemExistente(modelo.getCaminhoImagem());
        }

        modeloRepository.deleteById(id);
    }

    private void validarVariaveis(String variaveis) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(variaveis);

            // Check if it's an object
            if (!root.isObject()) {
                throw new RuntimeException("Formato de JSON inválido para variáveis: deve ser um objeto");
            }

            // Check each field for required properties
            root.fields().forEachRemaining(entry -> {
                JsonNode variable = entry.getValue();

                // Check if each field has the required properties
                if (!variable.has("x") || !variable.has("y") ||
                        !variable.has("fonte") || !variable.has("tamanho") ||
                        !variable.has("cor") || !variable.has("texto")) {

                    throw new RuntimeException("Variável '" + entry.getKey() +
                            "' está faltando propriedades obrigatórias (x, y, fonte, tamanho, cor, texto)");
                }

                // Validate types
                if (!variable.get("x").isNumber()) {
                    throw new RuntimeException("Propriedade 'x' deve ser um número");
                }
                if (!variable.get("y").isNumber()) {
                    throw new RuntimeException("Propriedade 'y' deve ser um número");
                }
                if (!variable.get("tamanho").isNumber()) {
                    throw new RuntimeException("Propriedade 'tamanho' deve ser um número");
                }
                if (!variable.get("fonte").isTextual()) {
                    throw new RuntimeException("Propriedade 'fonte' deve ser texto");
                }
                if (!variable.get("cor").isTextual() || !variable.get("cor").asText().matches("^#[0-9A-Fa-f]{6}$")) {
                    throw new RuntimeException("Propriedade 'cor' deve ser um código hexadecimal válido (ex: #000000)");
                }
                if (!variable.get("texto").isTextual()) {
                    throw new RuntimeException("Propriedade 'texto' deve ser texto");
                }
            });

        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Formato de JSON inválido para variáveis: " + e.getMessage());
        }
    }
    /**
     * Salva a imagem no sistema de arquivos
     * @param file Arquivo de imagem
     * @param modeloId ID do modelo de certificado
     * @return Caminho relativo onde a imagem foi salva
     */
    private String salvarImagem(MultipartFile file, Long modeloId) {
        try {
            // Criar diretório de uploads se não existir
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Obter extensão original do arquivo
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = "";
            if (originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Gerar nome do arquivo baseado no ID do modelo
            String fileName = "modelo_" + modeloId + fileExtension;
            Path filePath = uploadPath.resolve(fileName);

            // Salvar o arquivo
            Files.copy(file.getInputStream(), filePath);

            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Falha ao salvar a imagem: " + e.getMessage(), e);
        }
    }

    /**
     * Remove uma imagem existente do sistema de arquivos
     * @param caminhoRelativo Caminho relativo da imagem a ser removida
     */
    private void removerImagemExistente(String caminhoRelativo) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(caminhoRelativo);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log e continue, não interrompa o processo por falha na remoção
            System.err.println("Erro ao remover imagem existente: " + e.getMessage());
        }
    }

    /**
     * Obtém o caminho absoluto para a imagem do modelo
     * @param caminhoRelativo Caminho relativo salvo no banco de dados
     * @return Caminho absoluto para a imagem
     */
    public Path obterCaminhoAbsolutoImagem(String caminhoRelativo) {
        return Paths.get(uploadDir).resolve(caminhoRelativo);
    }
}
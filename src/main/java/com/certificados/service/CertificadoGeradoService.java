package com.certificados.service;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import com.certificados.mapper.GenericMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.certificados.dto.CertificadoGeradoDTO;
import com.certificados.model.Aluno;
import com.certificados.model.CertificadoGerado;
import com.certificados.model.ModeloCertificado;
import com.certificados.model.Turma;
import com.certificados.model.Usuario;
import com.certificados.model.Curso;
import com.certificados.repository.AlunoRepository;
import com.certificados.repository.CertificadoGeradoRepository;
import com.certificados.repository.ModeloCertificadoRepository;
import com.certificados.repository.TurmaRepository;
import com.certificados.repository.UsuarioRepository;
import com.certificados.repository.CursoRepository;

@Service
public class CertificadoGeradoService {

    @Autowired
    private CertificadoGeradoRepository certificadoRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private ModeloCertificadoRepository modeloRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private ModeloCertificadoService modeloCertificadoService;

    @Value("${certificados.storage.path:/tmp/certificados}")
    private String certificadosPath;

    @Value("${certificados.base.url:http://localhost:8080/certificados}")
    private String baseUrl;

    @Value("${certificados.fonts.path:/tmp/fonts}")
    private String fontsPath;

    @PostConstruct
    public void init() {
        // Cria diretório de certificados
        File directory = new File(certificadosPath);
        if (!directory.exists()) {
            directory.mkdirs();
            System.out.println("Diretório de certificados criado em: " + certificadosPath);
        } else {
            System.out.println("Diretório de certificados já existe: " + certificadosPath);
        }

        // Cria diretório de fontes
        File fontsDir = new File(fontsPath);
        if (!fontsDir.exists()) {
            fontsDir.mkdirs();
            System.out.println("Diretório de fontes criado em: " + fontsPath);
        }
    }

    // CRUD Operations

    public List<CertificadoGeradoDTO> findAll() {
        return certificadoRepository.findAll().stream()
                .map(certificadoGerado -> GenericMapper.toDTO(certificadoGerado, CertificadoGeradoDTO.class))
                .collect(Collectors.toList());
    }

    public CertificadoGeradoDTO findById(Long id) {
        return certificadoRepository.findById(id)
                .map(certificadoGerado -> GenericMapper.toDTO(certificadoGerado, CertificadoGeradoDTO.class))
                .orElseThrow(() -> new RuntimeException("Certificado não encontrado"));
    }

    public CertificadoGeradoDTO findByLinkPublico(String linkPublico) {
        return certificadoRepository.findByLinkPublico(linkPublico)
                .map(certificadoGerado -> GenericMapper.toDTO(certificadoGerado, CertificadoGeradoDTO.class))
                .orElseThrow(() -> new RuntimeException("Certificado não encontrado"));
    }

    public List<CertificadoGeradoDTO> findByAluno(Long alunoId) {
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        return certificadoRepository.findByAluno(aluno).stream()
                .map(certificadoGerado -> GenericMapper.toDTO(certificadoGerado, CertificadoGeradoDTO.class))
                .collect(Collectors.toList());
    }

    public List<CertificadoGeradoDTO> findByTurma(Long turmaId) {
        Turma turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));

        return certificadoRepository.findByTurma(turma).stream()
                .map(certificadoGerado -> GenericMapper.toDTO(certificadoGerado, CertificadoGeradoDTO.class))
                .collect(Collectors.toList());
    }

    public CertificadoGeradoDTO create(CertificadoGeradoDTO dto) {
        try {
            // Get all required entities
            Aluno aluno = alunoRepository.findById(dto.getAlunoId())
                    .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

            Turma turma = turmaRepository.findById(dto.getTurmaId())
                    .orElseThrow(() -> new RuntimeException("Turma não encontrada"));

            ModeloCertificado modelo = modeloRepository.findById(dto.getModeloId())
                    .orElseThrow(() -> new RuntimeException("Modelo de certificado não encontrado"));

            Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

            Curso curso = turma.getCurso();
            if (curso == null) {
                throw new RuntimeException("Curso não associado à turma");
            }

            // Parse the modelo JSON
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode modeloJson = objectMapper.readTree(modelo.getVariaveis());

            // Generate unique filename
            String uniqueId = UUID.randomUUID().toString();
            String fileName = String.format("certificado_%s_%s.pdf", aluno.getId(), uniqueId);

            // Create directory if it doesn't exist
            Path directoryPath = Paths.get(certificadosPath);
            Files.createDirectories(directoryPath);

            // Get the image path
            Path imagePath = modeloCertificadoService.obterCaminhoAbsolutoImagem(modelo.getCaminhoImagem());

            // Método 1: Imagem como base + texto renderizado de alta qualidade
            String filePath = Paths.get(certificadosPath, fileName).toString();

            // Criar PDF de alta qualidade com texto direto no PDF
            createHighQualityPdf(imagePath.toFile(), filePath, modeloJson, createVariableMap(aluno, turma, curso));

            // Generate public link
            String linkPublico = uniqueId;

            // Create and save certificado gerado
            CertificadoGerado certificado = new CertificadoGerado();
            certificado.setAluno(aluno);
            certificado.setTurma(turma);
            certificado.setModelo(modelo);
            certificado.setUsuario(usuario);
            certificado.setDataEmissao(LocalDateTime.now());
            certificado.setCaminhoArquivo(filePath);
            certificado.setLinkPublico(linkPublico);

            certificado = certificadoRepository.save(certificado);
            return GenericMapper.toDTO(certificado, CertificadoGeradoDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar certificado: " + e.getMessage(), e);
        }
    }

    public CertificadoGeradoDTO update(Long id, CertificadoGeradoDTO dto) {
        if (!certificadoRepository.existsById(id)) {
            throw new RuntimeException("Certificado não encontrado");
        }

        CertificadoGerado certificado = certificadoRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Certificado Gerado não encontrando"));
        certificado.setId(id);
        certificado = certificadoRepository.save(certificado);
        return GenericMapper.toDTO(certificado, CertificadoGeradoDTO.class);
    }

    public void delete(Long id) {
        if (!certificadoRepository.existsById(id)) {
            throw new RuntimeException("Certificado não encontrado");
        }
        CertificadoGerado certificado = certificadoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certificado não encontrado"));

        // Delete the file if it exists
        if (certificado.getCaminhoArquivo() != null) {
            try {
                Files.deleteIfExists(Paths.get(certificado.getCaminhoArquivo()));
            } catch (IOException e) {
                // Log the error but continue
                System.err.println("Erro ao excluir arquivo do certificado: " + e.getMessage());
            }
        }

        certificadoRepository.deleteById(id);
    }

    // Helper methods - Nova abordagem para alta qualidade

    private void createHighQualityPdf(File imageFile, String outputPath, JsonNode variablesNode, Map<String, String> variableValues) throws IOException {
        // Carregar a imagem original
        BufferedImage originalImage = ImageIO.read(imageFile);

        // Criar documento PDF
        PDDocument document = new PDDocument();

        try {
            // Calculate page size from the image dimensions
            PDRectangle pageSize = new PDRectangle(originalImage.getWidth(), originalImage.getHeight());
            PDPage page = new PDPage(pageSize);
            document.addPage(page);

            // Add the image to the PDF
            PDImageXObject pdImage = LosslessFactory.createFromImage(document, originalImage);

            // Create content stream to add text
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            // First draw the image
            contentStream.drawImage(pdImage, 0, 0, originalImage.getWidth(), originalImage.getHeight());

            // Usando Helvetica como fonte padrão
            PDFont defaultFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            // Now add text elements directly to the PDF
            variablesNode.fields().forEachRemaining(entry -> {
                JsonNode variable = entry.getValue();

                try {
                    float x = variable.get("x").asInt();
                    float y = originalImage.getHeight() - variable.get("y").asInt(); // Convert from Java coord to PDF
                    String fontName = variable.get("fonte").asText();
                    int fontSize = variable.get("tamanho").asInt();
                    String colorHex = variable.get("cor").asText();
                    String text = variable.get("texto").asText();

                    // Replace variables in the text
                    text = replaceVariables(text, variableValues);

                    // Try to load custom font
                    PDFont font;
                    try {
                        // First try to load from fonts directory
                        Path fontPath = Paths.get(fontsPath, fontName + ".ttf");
                        if (Files.exists(fontPath)) {
                            font = PDType0Font.load(document, fontPath.toFile());
                        } else {
                            // Fallback to a default font
                            font = defaultFont;
                        }
                    } catch (Exception e) {
                        // Fallback to a standard font
                        font = defaultFont;
                    }

                    // Set text color
                    Color color = Color.decode(colorHex);
                    contentStream.setNonStrokingColor(color);

                    // Position and draw text
                    contentStream.beginText();
                    contentStream.setFont(font, fontSize);
                    contentStream.newLineAtOffset(x, y);
                    contentStream.showText(text);
                    contentStream.endText();

                } catch (IOException e) {
                    System.err.println("Erro ao adicionar texto ao PDF: " + e.getMessage());
                }
            });

            // Close content stream and save
            contentStream.close();
            document.save(outputPath);
        } finally {
            // Always close the document
            document.close();
        }
    }

    // Método alternativo que usa alta qualidade na imagem primeiro (caso o método direto não funcione)
    private BufferedImage addHighQualityTextToImage(BufferedImage originalImage, JsonNode variablesNode, Map<String, String> variableValues) {
        // Cria uma nova imagem com resolução maior (2x) para melhor qualidade
        BufferedImage highResImage = new BufferedImage(
                originalImage.getWidth() * 2,
                originalImage.getHeight() * 2,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = highResImage.createGraphics();

        // Configurar para alta qualidade
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // Escala a imagem original para a nova resolução
        g2d.scale(2.0, 2.0);
        g2d.drawImage(originalImage, 0, 0, null);

        // Adiciona texto com qualidade melhorada
        variablesNode.fields().forEachRemaining(entry -> {
            JsonNode variable = entry.getValue();

            int x = variable.get("x").asInt();
            int y = variable.get("y").asInt();
            String fontName = variable.get("fonte").asText();
            int fontSize = variable.get("tamanho").asInt();
            String colorHex = variable.get("cor").asText();
            String text = variable.get("texto").asText();

            // Replace variables in the text
            text = replaceVariables(text, variableValues);

            // Set font - aumenta o tamanho para compensar o upscaling
            Font font = new Font(fontName, Font.PLAIN, fontSize);
            g2d.setFont(font);

            // Set color
            g2d.setColor(Color.decode(colorHex));

            // Draw text
            g2d.drawString(text, x, y);
        });

        g2d.dispose();

        // Reduzir resolução para o tamanho original (downsampling suave)
        BufferedImage finalImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2dFinal = finalImage.createGraphics();
        g2dFinal.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2dFinal.drawImage(highResImage, 0, 0, originalImage.getWidth(), originalImage.getHeight(), null);
        g2dFinal.dispose();

        return finalImage;
    }

    private String replaceVariables(String text, Map<String, String> variables) {
        String result = text;

        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            result = result.replace(placeholder, entry.getValue());
        }

        return result;
    }

    private Map<String, String> createVariableMap(Aluno aluno, Turma turma, Curso curso) {
        Map<String, String> variables = new HashMap<>();

        // Add aluno variables
        variables.put("aluno.nome", aluno.getNome());
        variables.put("aluno.cpf", aluno.getCpf());
        variables.put("aluno.email", aluno.getEmail());

        // Add turma variables
        variables.put("turma.nome", turma.getProfessor());
        variables.put("turma.dataInicio", turma.getDtInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        variables.put("turma.dataFim", turma.getDtFim().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        // Add curso variables
        variables.put("curso.nomeCurso", curso.getNomeCurso());
        variables.put("curso.cargaHoraria", String.valueOf(curso.getCargaHoraria()));

        // Add data atual
        variables.put("data.atual", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        return variables;
    }
}
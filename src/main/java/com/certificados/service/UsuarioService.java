package com.certificados.service;

import java.util.List;
import java.util.stream.Collectors;

import com.certificados.dto.UsuarioCreateDTO;
import com.certificados.mapper.GenericMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.certificados.dto.UsuarioDTO;
import com.certificados.model.Usuario;
import com.certificados.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;



    // CRUD Operations

    public List<UsuarioDTO> findAll() {
        return usuarioRepository.findAll().stream()
                .map(usuario -> GenericMapper.toDTO(usuario, UsuarioDTO.class))
                .collect(Collectors.toList());
    }


    public UsuarioDTO findById(Long id) {
        return usuarioRepository.findById(id)
                .map(usuario -> GenericMapper.toDTO(usuario, UsuarioDTO.class))
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public UsuarioDTO findByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .map(usuario -> GenericMapper.toDTO(usuario, UsuarioDTO.class))
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public UsuarioDTO create(UsuarioCreateDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }
        Usuario usuario = GenericMapper.toEntity(dto, Usuario.class);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario = usuarioRepository.save(usuario);
        return GenericMapper.toDTO(usuario, UsuarioDTO.class);
    }

    public UsuarioDTO update(Long id, UsuarioCreateDTO dto) {
        Usuario existingUsuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Verificar se o email já existe (se for diferente do email atual)
        if (!existingUsuario.getEmail().equals(dto.getEmail()) &&
                usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }

        existingUsuario.setEmail(dto.getEmail());

        if (dto.getSenha() != null && !dto.getSenha().isEmpty()) {
            existingUsuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        existingUsuario = usuarioRepository.save(existingUsuario);
        return GenericMapper.toDTO(existingUsuario, UsuarioDTO.class);
    }

    public void delete(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado");
        }
        usuarioRepository.deleteById(id);
    }
}

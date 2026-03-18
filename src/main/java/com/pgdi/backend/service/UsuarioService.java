package com.pgdi.backend.service;

import com.pgdi.backend.dto.UsuarioResponseDTO;
import com.pgdi.backend.model.Usuario;
import com.pgdi.backend.repository.UsuarioRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDTO buscarPorId(@NonNull Long id) {
        return toDTO(usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado")));
    }

    public UsuarioResponseDTO alterarStatus(@NonNull Long id, boolean ativo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuario.setAtivo(ativo);
        return toDTO(usuarioRepository.save(usuario));
    }

    public void deletar(@NonNull Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private UsuarioResponseDTO toDTO(Usuario u) {
        return new UsuarioResponseDTO(
            Objects.requireNonNullElse(u.getId(), 0L),
            u.getUsername(),
            u.getEmail(),
            u.getRole(),
            u.isAtivo()
        );
    }
}
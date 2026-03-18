package com.pgdi.backend.service;

import com.pgdi.backend.dto.DocumentoResponseDTO;
import com.pgdi.backend.model.*;
import com.pgdi.backend.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentoService {

    @Value("${api.upload.directory}")
    private String uploadDir;

    private final DocumentoRepository documentoRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final FilaRepository filaRepository;

    public DocumentoService(DocumentoRepository documentoRepository,
                            TipoDocumentoRepository tipoDocumentoRepository,
                            FilaRepository filaRepository) {
        this.documentoRepository = documentoRepository;
        this.tipoDocumentoRepository = tipoDocumentoRepository;
        this.filaRepository = filaRepository;
    }

    private DocumentoResponseDTO toDTO(Documento doc) {
        return new DocumentoResponseDTO(
            doc.getId(),
            doc.getNomeArquivo(),
            doc.getStatus(),
            doc.getMotivoReprovacao(),
            doc.getTipoDocumento().getNome(),
            doc.getUsuario().getUsername(),
            doc.getFila().getNome(),
            doc.getDataUpload()
        );
    }

    public DocumentoResponseDTO salvarDocumento(MultipartFile arquivo, Long tipoId, Long filaId, Usuario usuario) throws IOException {
        Objects.requireNonNull(tipoId, "O ID do tipo não pode ser nulo");
        Objects.requireNonNull(filaId, "O ID da fila não pode ser nulo");

        TipoDocumento tipo = tipoDocumentoRepository.findById(tipoId)
                .orElseThrow(() -> new RuntimeException("Tipo de documento não encontrado"));

        Fila fila = filaRepository.findById(filaId)
                .orElseThrow(() -> new RuntimeException("Fila não encontrada"));

        String nomeOriginal = arquivo.getOriginalFilename();
        String extensao = (nomeOriginal != null && nomeOriginal.contains(".")) ?
                nomeOriginal.substring(nomeOriginal.lastIndexOf(".")) : "";

        String novoNome = UUID.randomUUID().toString() + extensao;
        Path caminhoDestino = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(novoNome);

        Files.createDirectories(caminhoDestino.getParent());
        Files.copy(arquivo.getInputStream(), caminhoDestino);

        Documento documento = new Documento();
        documento.setNomeArquivo(nomeOriginal);
        documento.setCaminhoArquivo(caminhoDestino.toString());
        documento.setTipoDocumento(tipo);
        documento.setFila(fila);
        documento.setUsuario(usuario);
        documento.setStatus(StatusDocumento.PENDENTE);

        return toDTO(documentoRepository.save(documento));
    }

   public List<DocumentoResponseDTO> listarFila(StatusDocumento status, Long tipoId, Long filaId) {
    List<Documento> docs;

    if (filaId != null && status != null) {
        docs = documentoRepository.findByFilaIdAndStatus(filaId, status);
    } else if (filaId != null) {
        docs = documentoRepository.findByFilaId(filaId);
    } else if (status != null && tipoId != null) {
        docs = documentoRepository.findByStatusAndTipoDocumentoId(status, tipoId);
    } else if (status != null) {
        docs = documentoRepository.findByStatus(status);
    } else if (tipoId != null) {
        docs = documentoRepository.findByTipoDocumentoId(tipoId);
    } else {
        docs = documentoRepository.findAll();
    }

    return docs.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public DocumentoResponseDTO atualizarStatus(Long id, StatusDocumento novoStatus, String motivo) {
        Objects.requireNonNull(id, "O ID não pode ser nulo");

        Documento documento = documentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Documento não encontrado"));

        documento.setStatus(novoStatus);
        documento.setMotivoReprovacao(novoStatus == StatusDocumento.REPROVADO ? motivo : null);

        return toDTO(documentoRepository.save(documento));
    }

    public Resource carregarArquivo(Long id) {
    Objects.requireNonNull(id, "ID não pode ser nulo");

    Documento doc = documentoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Documento não encontrado"));

    try {
        Path caminho = Paths.get(doc.getCaminhoArquivo()).toAbsolutePath().normalize();
        java.net.URI uri = Objects.requireNonNull(caminho.toUri(), "URI não pode ser nula");
        Resource resource = new UrlResource(uri);

        if (resource.exists() && resource.isReadable()) {
            return resource;
        }
        throw new RuntimeException("Arquivo não encontrado ou ilegível");
    } catch (MalformedURLException e) {
        throw new RuntimeException("Erro ao processar o caminho do arquivo", e);
    }
}
}
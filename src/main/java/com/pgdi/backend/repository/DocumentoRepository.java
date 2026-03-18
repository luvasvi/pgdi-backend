package com.pgdi.backend.repository;

import com.pgdi.backend.model.Documento;
import com.pgdi.backend.model.StatusDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findByStatus(StatusDocumento status);
    List<Documento> findByTipoDocumentoId(Long tipoId);
    List<Documento> findByStatusAndTipoDocumentoId(StatusDocumento status, Long tipoId);
    List<Documento> findByFilaId(Long filaId);
    List<Documento> findByFilaIdAndStatus(Long filaId, StatusDocumento status);
}
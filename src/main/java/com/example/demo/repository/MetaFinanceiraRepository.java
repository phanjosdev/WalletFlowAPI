
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.MetaFinanceira;

import jakarta.persistence.LockModeType;

public interface MetaFinanceiraRepository extends JpaRepository<MetaFinanceira, Integer> {

    List<MetaFinanceira> findAllByUsuario_IdUsuario(Integer usuarioId);

    Optional<MetaFinanceira> findByIdMetaAndUsuario_IdUsuario(Integer idMeta, Integer usuarioId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m FROM MetaFinanceira m
        WHERE m.idMeta = :idMeta
        AND m.usuario.idUsuario = :usuarioId
    """)
    Optional<MetaFinanceira> buscarMetaComBloqueio(
            @Param("idMeta") Integer idMeta,
            @Param("usuarioId") Integer usuarioId
    );
}

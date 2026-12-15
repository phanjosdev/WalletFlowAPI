
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.MetaFinanceira;

public interface MetaFinanceiraRepository extends JpaRepository<MetaFinanceira, Integer> {

    List<MetaFinanceira> findAllByUsuario_IdUsuario(Integer usuarioId);

    Optional<MetaFinanceira> findByIdMetaAndUsuario_IdUsuario(Integer idMeta, Integer usuarioId);
}

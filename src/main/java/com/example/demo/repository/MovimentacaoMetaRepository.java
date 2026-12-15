
package com.example.demo.repository;

import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovimentacaoMetaRepository
        extends JpaRepository<MovimentacaoMeta, Integer> {

    List<MovimentacaoMeta> findByMetaFinanceira(MetaFinanceira metaFinanceira);

    Optional<MovimentacaoMeta> findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(
            Integer idMovimentacao,
            Integer usuarioId
    );
}

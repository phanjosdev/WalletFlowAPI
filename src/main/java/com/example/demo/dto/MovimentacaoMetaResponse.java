
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.demo.enums.TipoMovimentacaoMeta;

public record MovimentacaoMetaResponse(
    Integer idMovimentacao,
    BigDecimal valor,
    LocalDate data,
    TipoMovimentacaoMeta tipoMovimentacao,
    Integer metaId
) {}

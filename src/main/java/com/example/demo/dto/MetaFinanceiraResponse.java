
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetaFinanceiraResponse(
    Integer idMeta,
    String nomeMeta,
    BigDecimal valorObjetivo,
    LocalDate dataLimite,
    BigDecimal valorAcumulado
) {}

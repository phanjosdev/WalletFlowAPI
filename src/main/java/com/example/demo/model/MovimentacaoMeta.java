
package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.demo.enums.TipoMovimentacaoMeta;

import jakarta.persistence.*;

@Entity
@Table(name = "movimentacao_meta")
public class MovimentacaoMeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimentacao")
    private Integer idMovimentacao;

    @Column(name = "valor_movimentacao", nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_movimentacao", nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimentacao", nullable = false, length = 10)
    private TipoMovimentacaoMeta tipoMovimentacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meta_id", nullable = false)
    private MetaFinanceira metaFinanceira;

    public Integer getIdMovimentacao() {
        return idMovimentacao;
    }

    public void setIdMovimentacao(Integer idMovimentacao) {
        this.idMovimentacao = idMovimentacao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public TipoMovimentacaoMeta getTipoMovimentacao() {
        return tipoMovimentacao;
    }

    public void setTipoMovimentacao(TipoMovimentacaoMeta tipoMovimentacao) {
        this.tipoMovimentacao = tipoMovimentacao;
    }

    public MetaFinanceira getMetaFinanceira() {
        return metaFinanceira;
    }

    public void setMetaFinanceira(MetaFinanceira metaFinanceira) {
        this.metaFinanceira = metaFinanceira;
    }
}

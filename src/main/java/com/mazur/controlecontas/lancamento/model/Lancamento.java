package com.mazur.controlecontas.lancamento.model;

import com.mazur.controlecontas.lancamento.enums.Recorrencia;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "lancamento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lancamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Column(nullable = false, length = 100)
    private String descricao;
    @Positive
    @NotNull
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoLancamento tipo;
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;
    @Max(24)
    @Min(1)
    private Integer numeroParcelas;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Recorrencia recorrencia;
    @NotNull(message = "A data de pagamento é obrigatória")
    @Column(nullable = false)
    private LocalDate dataPagamento;

    public boolean ocorreNoMes(YearMonth mes) {
        return recorrencia.ocorreNoMes(dataPagamento, numeroParcelas, mes);
    }
}

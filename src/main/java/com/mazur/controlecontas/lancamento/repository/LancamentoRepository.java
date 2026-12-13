package com.mazur.controlecontas.lancamento.repository;

import com.mazur.controlecontas.lancamento.model.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

    List<Lancamento> findByDataPagamentoLessThanEqual(LocalDate data);
}

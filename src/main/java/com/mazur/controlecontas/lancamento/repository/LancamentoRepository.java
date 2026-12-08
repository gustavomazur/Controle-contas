package com.mazur.controlecontas.lancamento.repository;

import com.mazur.controlecontas.lancamento.model.Lancamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRepository extends JpaRepository<Lancamento, Long> {

}

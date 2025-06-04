package com.indemil.agendasala.agenda.repository;

import com.indemil.agendasala.agenda.entidade.Agendamento;
import com.indemil.agendasala.agenda.entidade.Salas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
// Estou passando extends para que o meu repository faça a consulta na minha classe e dps veja pela chave primaria, por isso as tags para informar quais vão ser <classe, tipo da chave primaria>

@Repository
public interface AgendamentoRepository extends JpaRepository <Agendamento, Long> {


    List<Agendamento> findBySalaAndData(Salas salas, LocalDate data);
}

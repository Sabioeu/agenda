package com.indemil.agendasala.agenda.repository;

import com.indemil.agendasala.agenda.entidade.Salas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SalasRepository extends JpaRepository<Salas, Long > {

}

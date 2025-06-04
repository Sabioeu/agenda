package com.indemil.agendasala.agenda.repository;

import com.indemil.agendasala.agenda.entidade.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuarios,Long> {
    Usuarios findByEmail(String email);

}

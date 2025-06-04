package com.indemil.agendasala.agenda.service;
import com.indemil.agendasala.agenda.entidade.Salas;
import com.indemil.agendasala.agenda.repository.SalasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class SalaService {

    @Autowired
    private SalasRepository salasRepository;


    public Salas salvarSalas (Salas salas){

        return salasRepository.save(salas);

    }

    public List<Salas> listarSalas() {

       return salasRepository.findAll();

    }

    public Optional<Salas> buscarPordId (Long id){

        return salasRepository.findById(id);

    }

   /* public void deleteSalas (Long id){
        Optional<Salas> excluiSala = salasRepository.findById(id);

        if(excluiSala.isPresent()){
            Salas salas = excluiSala.get();
            salas.setStatus(false);
            salasRepository.save(salas);
        }else{

            throw new RuntimeException("Sala com id "+id+ "não encontrada.");
        }

    }*/

    public Salas editarSalas (Long id, Salas salas) {
        Optional<Salas> editaSalas = salasRepository.findById(salas.getId());

        if (editaSalas.isPresent()) {

            Salas editar = editaSalas.get();

            editar.setNome(salas.getNome());

            editar.setStatus(salas.getStatus());

            return salasRepository.save(editar);

        }
        else {
            throw new RuntimeException("Sala não encontrada");
        }

    }

}

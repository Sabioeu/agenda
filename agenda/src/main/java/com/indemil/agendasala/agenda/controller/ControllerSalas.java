package com.indemil.agendasala.agenda.controller;

import com.indemil.agendasala.agenda.entidade.Salas;
import com.indemil.agendasala.agenda.service.SalaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

//Annottation para definir que esta classe será o controler
@RestController
//Annottation para mapear a classe quando for definido os metodos http
@RequestMapping ("/Salas")
@CrossOrigin(origins = "http://localhost:3000")
public class ControllerSalas {

    @Autowired
    private SalaService salaService;

    @PostMapping
    public Salas setSalas(@RequestBody Salas salas){

        return salaService.salvarSalas(salas);

    }

    @GetMapping
    public List<Salas> salas(){

    return salaService.listarSalas();

}

    @GetMapping("/{id}")
    Optional<Salas> salasId(@PathVariable Long id){

        return salaService.buscarPordId(id);

    }


    @PutMapping("/{id}")
    public Salas alteraSalas(@PathVariable Long id, @RequestBody Salas salas){

        salas.setId(id);
        return salaService.editarSalas(id,salas);

    }


}

package com.indemil.agendasala.agenda.controller;
import com.indemil.agendasala.agenda.entidade.Agendamento;
import com.indemil.agendasala.agenda.entidade.Usuarios;
import com.indemil.agendasala.agenda.service.AgendamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

//Annottation para definir que esta classe será o controler
@RestController
//Annottation para mapear a classe quando for definido os metodos http
@RequestMapping ("/Agendamento")
@CrossOrigin(origins = "http://localhost:3000")
public class ControllerAgendamento {

    @Autowired
    private AgendamentoService agendaService;


    @PostMapping
    public Agendamento setAgendamento (@RequestBody Agendamento agendamento){

        return agendaService.agendaSalva(agendamento);

    }


    @GetMapping("/{id}")
    Optional<Agendamento> buscarId (@PathVariable Long id) {

        return agendaService.buscarAgendaId(id);


    }

    @GetMapping
    public List<Agendamento> listaaAgenda(){

        return agendaService.listaAgenda();

    }


    @PutMapping ("/{id}")
    public Agendamento editarAgendas(@PathVariable Long id, @RequestBody Agendamento agendamento){

        return agendaService.alteraAgenda(id, agendamento);

    }


    // Feito na Data 09/05/25
    @GetMapping("/ativos/{usuarioId}")
    public List<Agendamento> listaAgendamentoAtivosPorUsuario (@PathVariable Long usuarioId) {
        List<Agendamento> todosAgendamentos = agendaService.listaAgenda();
        LocalDate hoje = LocalDate.now();
        return todosAgendamentos.stream()
                .filter(a -> a.getUsuario() != null && a.getUsuario().getId().equals(usuarioId))
                .filter(a -> a.getSituacao() != null && a.getSituacao())
                .filter(a -> a.getData() != null && !a.getData(). isBefore(hoje))
                .collect(Collectors.toList());
    }
}
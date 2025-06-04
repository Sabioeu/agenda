package com.indemil.agendasala.agenda.service;

import com.indemil.agendasala.agenda.entidade.Agendamento;
import com.indemil.agendasala.agenda.entidade.Salas;
import com.indemil.agendasala.agenda.entidade.Usuarios;
import com.indemil.agendasala.agenda.repository.AgendamentoRepository;
import com.indemil.agendasala.agenda.repository.SalasRepository;
import com.indemil.agendasala.agenda.repository.UsuariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private SalasRepository salasRepository;

    @Autowired
    private UsuariosRepository usuariosRepository;

    @Autowired
    private EmailService emailService;

    public Agendamento agendaSalva(Agendamento agendamento) {
        // Busca o usuário no banco de dados pelo ID que está no objeto agendamento
        Optional<Usuarios> usuarioOpt = usuariosRepository.findById(agendamento.getUsuario().getId());
        if (usuarioOpt.isPresent()) {
            Usuarios usuario = usuarioOpt.get();

            // Validação do status do usuário
            Boolean statusUsuario = usuario.getStatus();
            boolean usuarioAtivo = (statusUsuario != null) ? statusUsuario : true;
            if (!usuarioAtivo) {
                throw new RuntimeException("O usuário está inativo !");
            }

            // Validação da permissão do usuário
            Boolean permissaoUsuario = usuario.getPermissao();
            boolean usuariosPermitido = (permissaoUsuario != null) ? permissaoUsuario : true;
            if (!usuariosPermitido) {
                throw new RuntimeException("O usuário não possui permissão para estar agendando uma reunião !");
            }

            agendamento.setUsuario(usuario);
        } else {
            throw new RuntimeException("Usuário com ID " + agendamento.getUsuario().getId() + " não encontrado.");
        }

        // Busca a sala no banco de dados pelo ID que está no objeto agendamento
        Optional<Salas> salaOpt = salasRepository.findById(agendamento.getSala().getId());
        if (salaOpt.isPresent()) {
            Salas salas = salaOpt.get();
            Boolean statusSala = salas.getStatus();
            boolean salaAtiva = (statusSala != null) ? statusSala : true;
            if (!salaAtiva) {
                throw new RuntimeException("A sala " + salas.getNome() + " está inativa e não pode ser agendada.");
            }
            agendamento.setSala(salas);
        } else {
            throw new RuntimeException("Sala com ID " + agendamento.getSala().getId() + " não encontrada.");
        }

        // Verifica se o horário de início é anterior ao horário de término
        if (agendamento.getHora_inicio().compareTo(agendamento.getHora_fim()) >= 0) {
            throw new IllegalArgumentException("O horário de início deve ser antes do horário de término");
        }

        if (existeConflitoDeHorario(agendamento, null)) {
            throw new IllegalArgumentException("Já existe um agendamento para esta sala, data e horário. Escolha outro horário");
        }

        // Salva o agendamento no banco de dados
        Agendamento novoAgendamento = agendamentoRepository.save(agendamento);

        // Envia um e-mail de confirmação
        enviarEmailConfirmacao(novoAgendamento, "Sala de reunião agendada com sucesso!");

        return novoAgendamento;
    }

    public List<Agendamento> listaAgenda() {
        return agendamentoRepository.findAll();
    }

    public Optional<Agendamento> buscarAgendaId(Long id) {
        return agendamentoRepository.findById(id);
    }

    public Agendamento alteraAgenda(Long id, Agendamento agendamento) {
        // Busca o agendamento existente no banco de dados pelo ID
        Optional<Agendamento> alteraAgendamento = agendamentoRepository.findById(id);
        if (!alteraAgendamento.isPresent()) {
            throw new RuntimeException("Agendamento com ID " + id + " não encontrado");
        }

        // Busca o usuário no banco de dados pelo ID que está no objeto agendamento
        Optional<Usuarios> usuarioOpt = usuariosRepository.findById(agendamento.getUsuario().getId());
        if (usuarioOpt.isPresent()) {
            Usuarios usuario = usuarioOpt.get();

            // Validação do status do usuário
            Boolean statusUsuario = usuario.getStatus();
            boolean usuarioAtivo = (statusUsuario != null) ? statusUsuario : true;
            if (!usuarioAtivo) {
                throw new RuntimeException("O usuário está inativo para realizar agendamentos !");
            }

            // Validação da permissão do usuário
            Boolean permissaoUsuario = usuario.getPermissao();
            boolean usuariosPermitido = (permissaoUsuario != null) ? permissaoUsuario : true;
            if (!usuariosPermitido) {
                throw new RuntimeException("O usuário não possui permissão para estar realizando agendamentos !");
            }

            agendamento.setUsuario(usuario);
        } else {
            throw new RuntimeException("Usuário " + agendamento.getUsuario().getNome() + " não encontrado.");
        }

        // Busca a sala no banco de dados pelo ID que está no objeto agendamento
        Optional<Salas> salaOpt = salasRepository.findById(agendamento.getSala().getId());
        if (salaOpt.isPresent()) {
            agendamento.setSala(salaOpt.get());
        } else {
            throw new RuntimeException("Sala com ID " + agendamento.getSala().getId() + " não encontrada.");
        }

        Agendamento edita = alteraAgendamento.get();
        Boolean antigaSituacaoObj = edita.getSituacao();
        Boolean novaSituacaoObj = agendamento.getSituacao();
        boolean antigaSituacao = (antigaSituacaoObj != null) ? antigaSituacaoObj : false;
        boolean novaSituacao = (novaSituacaoObj != null) ? novaSituacaoObj : false;

        Usuarios usuarioAntigo = edita.getUsuario();
        Usuarios usuarioNovo = agendamento.getUsuario();
        boolean usuarioModificado = !usuarioAntigo.getId().equals(usuarioNovo.getId());

        edita.setHora_inicio(agendamento.getHora_inicio());
        edita.setHora_fim(agendamento.getHora_fim());
        edita.setData(agendamento.getData());
        edita.setSituacao(novaSituacao);
        edita.setSala(agendamento.getSala());
        edita.setUsuario(agendamento.getUsuario());

        Agendamento updateAgendamento = agendamentoRepository.save(edita);

        if (antigaSituacao && !novaSituacao) {
            Agendamento agendamentoParaCancelamento = new Agendamento();
            agendamentoParaCancelamento.setId(updateAgendamento.getId());
            agendamentoParaCancelamento.setHora_inicio(updateAgendamento.getHora_inicio());
            agendamentoParaCancelamento.setHora_fim(updateAgendamento.getHora_fim());
            agendamentoParaCancelamento.setData(updateAgendamento.getData());
            agendamentoParaCancelamento.setSituacao(updateAgendamento.getSituacao());
            agendamentoParaCancelamento.setSala(updateAgendamento.getSala());
            agendamentoParaCancelamento.setUsuario(usuarioAntigo);

            enviarEmailCancelamento(agendamentoParaCancelamento, "Sala de reunião cancelada");
        } else {
            enviarEmailConfirmacao(updateAgendamento, "Agendamento de sala de reunião alterado com sucesso!");
        }

        return updateAgendamento;
    }

    private void enviarEmailConfirmacao(Agendamento agendamento, String assunto) {
        Usuarios usuario = agendamento.getUsuario();
        if (usuario != null && usuario.getEmail() != null) {
            String destinatario = usuario.getEmail();
            String nomeSala = agendamento.getSala().getNome();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            String dataFormatada = agendamento.getData().format(formatter);
            String mensagem = "Olá " + usuario.getNome() + "\n" +
                    "\nSeu agendamento para a sala de reunião foi realizado com sucesso !!!" + "\n" +
                    "\nDetalhes sobre o agendamento:" +
                    "\nData: " + dataFormatada +
                    "\nSala: " + nomeSala +
                    "\nHorário de início da reunião: " + agendamento.getHora_inicio() +
                    "\nHorário de término da reunião: " + agendamento.getHora_fim();
            emailService.enviarEmail(destinatario, assunto, mensagem);
        }
    }

    public void enviarEmailCancelamento(Agendamento agendamento, String assunto) {
        Usuarios usuario = agendamento.getUsuario();
        if (usuario != null && usuario.getEmail() != null) {
            String destinatario = usuario.getEmail();
            String nomeSala = agendamento.getSala().getNome();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            String dataFormatada = agendamento.getData().format(formatter);
            String mensagem = "Olá " + usuario.getNome() + ",\n" +
                    "\nInformamos que seu agendamento para a sala de reunião foi cancelado.\n" +
                    "\nDetalhes do agendamento cancelado:" +
                    "\nData: " + dataFormatada +
                    "\nSala: " + nomeSala +
                    "\nHorário de início: " + agendamento.getHora_inicio() +
                    "\nHorário de término: " + agendamento.getHora_fim() +
                    "\n\nCaso tenha dúvidas, entre em contato conosco.";
            emailService.enviarEmail(destinatario, assunto, mensagem);
        }
    }

    private boolean existeConflitoDeHorario(Agendamento novoAgendamento, Long idAgendamentoIgnorado) {
        Salas salas = novoAgendamento.getSala();
        LocalDate data = novoAgendamento.getData();

        List<Agendamento> agendamentoExistente = agendamentoRepository.findBySalaAndData(salas, data);

        LocalTime novoInicio = parseHora(novoAgendamento.getHora_inicio());
        LocalTime novoFim = parseHora(novoAgendamento.getHora_fim());

        for (Agendamento existente : agendamentoExistente) {
            if (idAgendamentoIgnorado != null && existente.getId().equals(idAgendamentoIgnorado)) {
                continue;
            }
            LocalTime existenteInicio = parseHora(existente.getHora_inicio());
            LocalTime existenteFim = parseHora(existente.getHora_fim());

            if (existenteInicio.equals(novoInicio) && existenteFim.equals(novoFim)) {
                System.out.println("Duplicidade exata encontrada: existente [" + existenteInicio + " às " + existenteFim + "], novo [" + novoInicio + " às " + novoFim + "]");
                return true;
            }

            if (novoInicio.isBefore(existenteFim) && novoFim.isAfter(existenteInicio)) {
                System.out.println("Sobreposição encontrada: existente [" + existenteInicio + " às " + existenteFim + "], novo [" + novoInicio + " às " + novoFim + "]");
                return true;
            }
        }
        return false;
    }

    private LocalTime parseHora(String hora) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.parse(hora, formatter);
    }
}
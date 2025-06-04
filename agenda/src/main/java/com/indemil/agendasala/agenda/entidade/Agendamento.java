package com.indemil.agendasala.agenda.entidade;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter

@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table (name = "AGENDAMENTOS")
public class Agendamento  {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "agendamento_seq")
    @SequenceGenerator(name = "agendamento_seq", sequenceName = "AGENDAMENTOS_SEQ", allocationSize = 1)
    @Column(name = "ID_AGENDAMENTO")
    private Long id;


    @Column (name = "INICIO_HORA", nullable = false)
    private String hora_inicio;


    @Column (name = "FIM_HORA", nullable = false)
    private String hora_fim;


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    @Column(name = "DATA", nullable = false)
    private LocalDate data;


    @Column(name = "SITUACAO", nullable = false)
    private Boolean situacao;

    @ManyToOne
    @JoinColumn (name = "COD_SALA", referencedColumnName = "ID_SALA", nullable = true)
    private Salas sala;

    @ManyToOne
    @JoinColumn(name = "USUARIO", referencedColumnName = "ID_USUARIO", nullable = false)
    private Usuarios usuario;


}

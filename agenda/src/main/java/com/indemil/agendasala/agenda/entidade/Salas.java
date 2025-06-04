package com.indemil.agendasala.agenda.entidade;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;


@Setter
@Getter
@Table(name = "SALAS")
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Salas {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "salas_seq")
    @SequenceGenerator(name = "salas_seq", sequenceName = "SALAS_SEQ", allocationSize = 1)
    @Column(name = "ID_SALA")
    private Long id;

    @Column (name = "NOME_SALA")
    private String nome;

    @Column (name = "STATUS")
    private Boolean status;


    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    @OneToMany  (mappedBy = "sala")

    @JsonBackReference
    private List <Agendamento> agendamentos;


}








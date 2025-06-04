package com.indemil.agendasala.agenda.entidade;
import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table (name = "USUARIOS")

     public class Usuarios  {
     @Id
     @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "usuarios_seq")
     @SequenceGenerator(name = "usuarios_seq", sequenceName = "USUARIOS_SEQ", allocationSize = 1)
     @Column(name = "ID_USUARIO")
     private Long id;

     @Column (name = "NOME_USER", nullable = false)
     private String nome;

     @Column (name = "SENHA_USER", nullable = false, unique = true)
     private String senha;

     @Column(name = "STATUS" , nullable = false)
     private Boolean status;

     @Column(name = "PERMISSAO", nullable = false)
     private Boolean permissao;

     @Column (name = "EMAIL", nullable = false)
     private String email;


}

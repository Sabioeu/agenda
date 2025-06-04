package com.indemil.agendasala.agenda.service;
import com.indemil.agendasala.agenda.entidade.Usuarios;
import com.indemil.agendasala.agenda.repository.UsuariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service

public class UsuarioService {

    @Autowired
    private UsuariosRepository usuariosrepository;

    public Usuarios buscaPorEmail(String email){

       return usuariosrepository.findByEmail(email);
    }

    // Cria/salva usuario e tmb criptografa a senha quando for salva

    public Usuarios salvarUsuario (Usuarios usuarios){
        BCryptPasswordEncoder criptografar = new BCryptPasswordEncoder();
        String senhaCripto = criptografar.encode(usuarios.getSenha());
        usuarios.setSenha(senhaCripto);
        return usuariosrepository.save(usuarios);
    }

   //Edita alguns dados do usuário e tmb mantém a senha criptografada caso alguém edite

    public Usuarios editarUsuario(Long id,Usuarios usuarios) {
        Optional<Usuarios> usuarioExistente = usuariosrepository.findById(usuarios.getId());

        if (usuarioExistente.isPresent()) {

            Usuarios usuarioAtualizado = usuarioExistente.get();

            usuarioAtualizado.setNome(usuarios.getNome());
            usuarioAtualizado.setEmail(usuarios.getEmail());

            if (usuarios.getSenha() != null && !usuarios.getSenha().isEmpty()) {
                BCryptPasswordEncoder criptografar = new BCryptPasswordEncoder();
                String senhaCripto = criptografar.encode(usuarios.getSenha());
                usuarioAtualizado.setSenha(senhaCripto);
            }

            // Atualiza status e permissão

            if(usuarios.getPermissao() != null){

                usuarioAtualizado.setPermissao(usuarios.getPermissao());
            }

            if(usuarios.getStatus() != null){

                usuarioAtualizado.setStatus(usuarios.getStatus());
            }


            return usuariosrepository.save(usuarioAtualizado);
        } else {
            throw new RuntimeException("Usuário não encontrado");
        }
    }

    public void deletarUsuario (Long id){

        Optional<Usuarios> deleteUsuarios = usuariosrepository.findById(id);

        if(deleteUsuarios.isPresent()){

            usuariosrepository.deleteById(id);

        }

    }

    public List<Usuarios> listarUsuarios (){

        return usuariosrepository.findAll();

    }

    public Optional<Usuarios> buscarPorId(Long Id) {

        return usuariosrepository.findById(Id);
    }


}

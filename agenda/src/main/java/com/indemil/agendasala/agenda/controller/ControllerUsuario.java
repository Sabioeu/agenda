package com.indemil.agendasala.agenda.controller;

import com.indemil.agendasala.agenda.config.JwtTokenProvider;
import com.indemil.agendasala.agenda.entidade.Usuarios;
import com.indemil.agendasala.agenda.service.UsuarioService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:3000")
public class ControllerUsuario {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

     @Autowired
    private UsuarioService usuarioService;

    @GetMapping
       public List<Usuarios> listar(){

        return usuarioService.listarUsuarios();
    }



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest) {
        Usuarios usuarios = usuarioService.buscaPorEmail(loginRequest.getEmail());
        if (usuarios == null || !passwordEncoder.matches(loginRequest.getSenha(), usuarios.getSenha())) {
            return ResponseEntity.status(401).body("E-mail ou senha inválidos");
        }

        try {
            String token = jwtTokenProvider.generateToken(usuarios.getEmail());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao gerar o token: " + e.getMessage());
        }
    }

    @PostMapping
    public Usuarios setUsuarios(@RequestBody Usuarios usuarios){
        return usuarioService.salvarUsuario(usuarios);

    }

    @GetMapping("/{id}")
    public Optional<Usuarios> buscarPorId (@PathVariable Long id){
        return usuarioService.buscarPorId(id);

    }

    @PutMapping ("/{id}")
    public Usuarios editarUsuarios (@PathVariable Long id, @RequestBody Usuarios usuarios){

        usuarios.setId(id);
       return usuarioService.editarUsuario(id, usuarios);

    }

    @DeleteMapping("/{id}")

    public void deletarUsuarios(@PathVariable Long id){

        usuarioService.deletarUsuario(id);

    }


}

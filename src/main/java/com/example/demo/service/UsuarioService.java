package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
     
    public UsuarioService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioResponse criarUsuario(UsuarioRequest request){

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(request.getNome());
        usuario.setEmailUsuario(request.getEmail());
        usuario.setDataNascimento(request.getDataNascimento());
        usuario.setSenhaUsuario(passwordEncoder.encode(request.getSenha()));

    }

    public UsuarioResponse atualizarUsuario(Integer id, UsuarioRequest request){

    }

    public void excluirUsuario(Integer id){

    }
    
}

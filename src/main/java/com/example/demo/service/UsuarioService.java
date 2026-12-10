package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder;
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder){
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse criarUsuario(UsuarioRequest request){

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(request.getNome());
        usuario.setEmailUsuario(request.getEmail());
        usuario.setDataNascimento(request.getDataNascimento());
        usuario.setSenhaUsuario(passwordEncoder.encode(request.getSenha()));

        Usuario usuariosalvo = usuarioRepository.save(usuario);
        return converterParaResponse(usuariosalvo);
    }

    public UsuarioResponse atualizarUsuario(Integer idUsuario, UsuarioRequest request){
        Usuario usuario = usuarioRepository.findById(idUsuario)
        .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));

        usuario.setNomeUsuario(request.getNome());
        usuario.setEmailUsuario(request.getEmail());
        usuario.setSenhaUsuario(passwordEncoder.encode(request.getSenha()));

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterParaResponse(usuarioSalvo);

    }

    public void excluirUsuario(Integer idUsuario){
        Usuario usuario = usuarioRepository.findById(idUsuario)
        .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuarioRepository.delete(usuario);
        System.out.println("Usuário excluído com sucesso");
    }
    
    private UsuarioResponse converterParaResponse(Usuario usuario) {

    return new UsuarioResponse(
        usuario.getIdUsuario(),
        usuario.getNomeUsuario(),
        usuario.getEmailUsuario(),
        usuario.getDataNascimento()
    );
}
}

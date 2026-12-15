package com.example.demo.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.exception.EmailJaCadastradoException;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse criarUsuario(UsuarioRequest request) {

        String email = normalizarEmail(request.getEmail());

        if (usuarioRepository.existsByEmailUsuarioIgnoreCase(email)) {
            throw new EmailJaCadastradoException();
        }

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(request.getNome());
        usuario.setEmailUsuario(email);
        usuario.setDataNascimento(request.getDataNascimento());
        usuario.setSenhaUsuario(passwordEncoder.encode(request.getSenha()));

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterParaResponse(usuarioSalvo);
    }

    public UsuarioResponse atualizarUsuario(Integer idUsuario, UsuarioRequest request) {

        validarProprietario(idUsuario);

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        String email = normalizarEmail(request.getEmail());

        if (usuarioRepository.existsByEmailUsuarioIgnoreCaseAndIdUsuarioNot(
                email, idUsuario)) {
            throw new EmailJaCadastradoException();
        }

        usuario.setNomeUsuario(request.getNome());
        usuario.setEmailUsuario(email);
        usuario.setDataNascimento(request.getDataNascimento());
        usuario.setSenhaUsuario(passwordEncoder.encode(request.getSenha()));

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        return converterParaResponse(usuarioSalvo);
    }

    public void excluirUsuario(Integer idUsuario) {

        validarProprietario(idUsuario);

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuarioRepository.delete(usuario);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validarProprietario(Integer idUsuario) {

        Integer usuarioAutenticadoId = obterUsuarioId();

        if (!usuarioAutenticadoId.equals(idUsuario)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar esta conta."
            );
        }
    }

    private Integer obterUsuarioId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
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
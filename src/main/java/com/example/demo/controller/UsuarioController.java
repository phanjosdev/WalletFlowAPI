
package com.example.demo.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.service.UsuarioService;

@RestController
@RequestMapping("/api/walletflow/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public UsuarioResponse criarUsuario(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.criarUsuario(request);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizarUsuario(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioRequest request) {

        return usuarioService.atualizarUsuario(id, request);
    }

    @DeleteMapping("/{id}")
    public void excluirUsuario(@PathVariable Integer id) {
        usuarioService.excluirUsuario(id);
    }
}

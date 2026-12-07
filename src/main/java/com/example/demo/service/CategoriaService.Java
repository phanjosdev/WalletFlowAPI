
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.CategoriaResponse;
import com.example.demo.model.Categoria;
import com.example.demo.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<CategoriaResponse> listarCategorias() {

        List<Categoria> categorias = categoriaRepository.findAll();
        List<CategoriaResponse> responses = new ArrayList<>();

        for (int i = 0; i < categorias.size(); i++) {

            Categoria categoria = categorias.get(i);

            CategoriaResponse response = new CategoriaResponse(
                categoria.getIdCategoria(),
                categoria.getNomeCategoria(),
                categoria.getTipoCategoria()
            );

            responses.add(response);
        }

        return responses;
    }

    public CategoriaResponse buscarCategoriaPorId(Integer idCategoria) {

        Categoria categoria = categoriaRepository.findById(idCategoria)
            .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        return new CategoriaResponse(
            categoria.getIdCategoria(),
            categoria.getNomeCategoria(),
            categoria.getTipoCategoria()
        );
    }
}

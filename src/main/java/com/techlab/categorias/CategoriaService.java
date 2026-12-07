package com.techlab.categorias;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.ValidacionNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para la gestion de categorias de productos.
 */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return new ArrayList<>(categoriaRepository.findAll());
    }

    @Transactional(readOnly = true)
    public Categoria obtenerPorId(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria", id));
    }

    @Transactional
    public Categoria crear(CategoriaRequestDTO dto) {
        String nombreLimpio = dto.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new ValidacionNegocioException("Ya existe una categoria con el nombre: " + nombreLimpio);
        }
        Categoria categoria = new Categoria(nombreLimpio, dto.descripcion());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Integer id, CategoriaRequestDTO dto) {
        Categoria existente = obtenerPorId(id);
        String nombreLimpio = dto.nombre().trim();
        categoriaRepository.findByNombreIgnoreCase(nombreLimpio).ifPresent(otra -> {
            if (!otra.getId().equals(id)) {
                throw new ValidacionNegocioException("Ya existe otra categoria con el nombre: " + nombreLimpio);
            }
        });
        existente.setNombre(nombreLimpio);
        existente.setDescripcion(dto.descripcion());
        return categoriaRepository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Categoria existente = obtenerPorId(id);
        try {
            categoriaRepository.delete(existente);
            categoriaRepository.flush();
        } catch (Exception ex) {
            throw new ValidacionNegocioException("No se puede eliminar la categoria porque tiene productos asociados.");
        }
    }
}

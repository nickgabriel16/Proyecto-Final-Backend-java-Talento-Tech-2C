package com.techlab.productos;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestionar productos en /api/productos.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponseDTO> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer categoriaId) {
        return productoService.listar(nombre, categoriaId);
    }

    @GetMapping("/{id}")
    public ProductoResponseDTO obtenerPorId(@PathVariable Integer id) {
        return productoService.obtenerPorId(id);
    }

    @GetMapping("/buscar")
    public List<ProductoResponseDTO> buscar(@RequestParam(name = "q", required = false) String query) {
        return productoService.buscarPorIdONombre(query);
    }

    @GetMapping("/alertas-stock")
    public List<ProductoResponseDTO> alertasStock() {
        return productoService.obtenerAlertasStockBajo();
    }

    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(dto));
    }

    @PutMapping("/{id}")
    public ProductoResponseDTO actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoRequestDTO dto) {
        return productoService.actualizar(id, dto);
    }

    @PatchMapping("/{id}")
    public ProductoResponseDTO actualizarParcial(@PathVariable Integer id, @RequestBody ProductoPatchDTO dto) {
        return productoService.actualizarParcial(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

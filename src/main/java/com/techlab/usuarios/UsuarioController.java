package com.techlab.usuarios;

import com.techlab.pedidos.PedidoResponseDTO;
import com.techlab.pedidos.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para gestionar usuarios y consultar historial de pedidos por usuario
 * en /api/usuarios/{id}/pedidos.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;

    public UsuarioController(UsuarioService usuarioService, PedidoService pedidoService) {
        this.usuarioService = usuarioService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listarTodos();
    }

    @GetMapping("/{id}")
    public Usuario obtenerPorId(@PathVariable Integer id) {
        return usuarioService.obtenerPorId(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(dto));
    }

    @PatchMapping("/{id}/activo")
    public Usuario actualizarEstadoActivo(@PathVariable Integer id, @RequestBody Map<String, Boolean> body) {
        boolean activo = Boolean.TRUE.equals(body.get("activo"));
        return usuarioService.actualizarEstadoActivo(id, activo);
    }

    @GetMapping("/{id}/pedidos")
    public List<PedidoResponseDTO> obtenerHistorialPedidos(@PathVariable Integer id) {
        return pedidoService.listarPorUsuario(id);
    }
}

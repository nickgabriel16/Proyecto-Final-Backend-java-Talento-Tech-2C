package com.techlab.usuarios;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.ValidacionNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio para la administracion de usuarios.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuarioRepository.findAll());
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    @Transactional
    public Usuario crear(UsuarioRequestDTO dto) {
        String emailLimpio = dto.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailLimpio)) {
            throw new ValidacionNegocioException("Ya existe un usuario registrado con el email: " + emailLimpio);
        }
        String rol = (dto.rol() != null && !dto.rol().isBlank()) ? dto.rol().trim().toUpperCase() : "CLIENTE";
        Usuario usuario = new Usuario(dto.nombre().trim(), emailLimpio, rol);
        if (dto.activo() != null) {
            usuario.setActivo(dto.activo());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizarEstadoActivo(Integer id, boolean activo) {
        Usuario usuario = obtenerPorId(id);
        usuario.setActivo(activo);
        return usuarioRepository.save(usuario);
    }
}

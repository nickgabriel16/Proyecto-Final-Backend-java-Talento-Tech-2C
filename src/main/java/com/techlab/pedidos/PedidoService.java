package com.techlab.pedidos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.excepciones.ValidacionNegocioException;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import com.techlab.productos.ProductoService;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para creacion de pedidos, validacion y descuento automatico de stock,
 * consulta por usuario y transiciones de estado.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoService productoService;
    private final ProductoRepository productoRepository;
    private final UsuarioService usuarioService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoService productoService,
                         ProductoRepository productoRepository,
                         UsuarioService usuarioService) {
        this.pedidoRepository = pedidoRepository;
        this.productoService = productoService;
        this.productoRepository = productoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        return convertirAListaDTO(pedidoRepository.findAllByOrderByFechaCreacionDesc());
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPorId(Integer id) {
        return PedidoResponseDTO.desdeEntidad(obtenerEntidadPorId(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPorUsuario(Integer usuarioId) {
        // Verifica que el usuario exista (lanza 404 si no existe)
        usuarioService.obtenerPorId(usuarioId);
        return convertirAListaDTO(pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId));
    }

    /**
     * Crea un nuevo pedido:
     * 1. Valida que el usuario exista y este activo.
     * 2. Agrupa cantidades por productoId usando Map<Integer, Integer>.
     * 3. Verifica que exista stock suficiente (lanza StockInsuficienteException si falta).
     * 4. Descuenta el stock y guarda el pedido en estado 'pendiente'.
     */
    @Transactional
    public PedidoResponseDTO crearPedido(CrearPedidoRequestDTO dto) {
        Usuario usuario = usuarioService.obtenerPorId(dto.usuarioId());
        if (!usuario.isActivo()) {
            throw new ValidacionNegocioException("El usuario '" + usuario.getNombre() + "' esta inactivo y no puede realizar pedidos.");
        }

        // Agrupar cantidades por productoId para evitar duplicados que evadan la validacion de stock
        Map<Integer, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemPedidoDTO item : dto.itemsPedido()) {
            if (item.cantidad() <= 0) {
                throw new ValidacionNegocioException("La cantidad solicitada debe ser mayor a 0.");
            }
            cantidadesPorProducto.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido(usuario);
        ArrayList<Producto> productosModificados = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entrada : cantidadesPorProducto.entrySet()) {
            Integer productoId = entrada.getKey();
            int cantidadSolicitada = entrada.getValue();

            Producto producto = productoService.obtenerEntidadPorId(productoId);
            if (producto.getStock() < cantidadSolicitada) {
                throw new StockInsuficienteException(
                        producto.getId(), producto.getNombre(), producto.getStock(), cantidadSolicitada
                );
            }

            producto.descontarStock(cantidadSolicitada);
            productosModificados.add(producto);
            pedido.agregarLinea(new LineaPedido(producto, cantidadSolicitada));
        }

        productoRepository.saveAll(productosModificados);
        pedido.recalcularTotal();
        Pedido guardado = pedidoRepository.save(pedido);
        return PedidoResponseDTO.desdeEntidad(guardado);
    }

    /**
     * Actualiza el estado de un pedido (pendiente, confirmado, enviado, entregado, cancelado).
     * Si se cancela un pedido activo, repone automaticamente el stock de los productos.
     */
    @Transactional
    public PedidoResponseDTO actualizarEstado(Integer id, ActualizarEstadoPedidoDTO dto) {
        Pedido pedido = obtenerEntidadPorId(id);
        EstadoPedido nuevoEstado = EstadoPedido.desdeTexto(dto.estado());
        EstadoPedido estadoActual = pedido.getEstado();

        if (estadoActual == EstadoPedido.CANCELADO && nuevoEstado != EstadoPedido.CANCELADO) {
            throw new ValidacionNegocioException("Un pedido cancelado no puede reactivarse.");
        }
        if (estadoActual == EstadoPedido.ENTREGADO && nuevoEstado == EstadoPedido.CANCELADO) {
            throw new ValidacionNegocioException("Un pedido ya entregado no puede cancelarse.");
        }

        if (nuevoEstado == EstadoPedido.CANCELADO && estadoActual != EstadoPedido.CANCELADO) {
            for (LineaPedido linea : pedido.getItems()) {
                Producto producto = linea.getProducto();
                producto.reponerStock(linea.getCantidad());
                productoRepository.save(producto);
            }
        }

        pedido.setEstado(nuevoEstado);
        return PedidoResponseDTO.desdeEntidad(pedidoRepository.save(pedido));
    }

    private Pedido obtenerEntidadPorId(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido", id));
    }

    private List<PedidoResponseDTO> convertirAListaDTO(List<Pedido> pedidos) {
        ArrayList<PedidoResponseDTO> dtos = new ArrayList<>();
        for (Pedido p : pedidos) {
            dtos.add(PedidoResponseDTO.desdeEntidad(p));
        }
        return dtos;
    }
}

package com.techlab.productos;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaService;
import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.ValidacionNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio que encapsula la logica de negocio para agregar, listar,
 * buscar por ID o nombre, actualizar, eliminar y monitorear alertas de stock.
 */
@Service
public class ProductoService {

    private static final int STOCK_MINIMO_DEFAULT = 5;

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listar(String nombre, Integer categoriaId) {
        ArrayList<Producto> productos;
        if (nombre != null && !nombre.isBlank()) {
            productos = new ArrayList<>(productoRepository.findByNombreContainingIgnoreCase(nombre.trim()));
        } else if (categoriaId != null) {
            productos = new ArrayList<>(productoRepository.findByCategoriaId(categoriaId));
        } else {
            productos = new ArrayList<>(productoRepository.findAll());
        }
        return convertirAListaDTO(productos);
    }

    @Transactional(readOnly = true)
    public Producto obtenerEntidadPorId(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(Integer id) {
        return ProductoResponseDTO.desdeEntidad(obtenerEntidadPorId(id));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> buscarPorIdONombre(String termino) {
        if (termino == null || termino.isBlank()) {
            return listar(null, null);
        }
        String limpio = termino.trim();
        ArrayList<Producto> resultados = new ArrayList<>();

        // Intentar interpretar como ID numerico usando try/catch de NumberFormatException
        try {
            int idBuscado = Integer.parseInt(limpio);
            productoRepository.findById(idBuscado).ifPresent(resultados::add);
        } catch (NumberFormatException ignored) {
            // No es un ID numerico: se busca por nombre debajo
        }

        for (Producto p : productoRepository.findByNombreContainingIgnoreCase(limpio)) {
            boolean yaAgregado = resultados.stream().anyMatch(r -> r.getId().equals(p.getId()));
            if (!yaAgregado) {
                resultados.add(p);
            }
        }
        return convertirAListaDTO(resultados);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> obtenerAlertasStockBajo() {
        return convertirAListaDTO(productoRepository.findProductosConStockBajo());
    }

    @Transactional
    public ProductoResponseDTO crear(ProductoRequestDTO dto) {
        validarValoresProducto(dto.precio(), dto.stock(), dto.stockMinimo());
        Categoria categoria = categoriaService.obtenerPorId(dto.categoriaId());
        int stockMin = dto.stockMinimo() != null ? dto.stockMinimo() : STOCK_MINIMO_DEFAULT;

        Producto nuevo = instanciarSegunTipo(dto, categoria, stockMin);
        Producto guardado = productoRepository.save(nuevo);
        return ProductoResponseDTO.desdeEntidad(guardado);
    }

    @Transactional
    public ProductoResponseDTO actualizar(Integer id, ProductoRequestDTO dto) {
        validarValoresProducto(dto.precio(), dto.stock(), dto.stockMinimo());
        Producto existente = obtenerEntidadPorId(id);
        Categoria categoria = categoriaService.obtenerPorId(dto.categoriaId());

        existente.setNombre(dto.nombre().trim());
        existente.setDescripcion(dto.descripcion());
        existente.setPrecio(dto.precio());
        existente.setStock(dto.stock());
        if (dto.stockMinimo() != null) {
            existente.setStockMinimo(dto.stockMinimo());
        }
        existente.setImagenUrl(dto.imagenUrl());
        existente.setCategoria(categoria);

        if (existente instanceof Bebida bebida) {
            bebida.setVolumenLitros(dto.volumenLitros());
            bebida.setEsFria(dto.esFria());
        } else if (existente instanceof Comida comida) {
            comida.setFechaVencimiento(dto.fechaVencimiento());
            comida.setPesoGramos(dto.pesoGramos());
        }

        return ProductoResponseDTO.desdeEntidad(productoRepository.save(existente));
    }

    @Transactional
    public ProductoResponseDTO actualizarParcial(Integer id, ProductoPatchDTO dto) {
        Producto existente = obtenerEntidadPorId(id);

        if (dto.nombre() != null) {
            if (dto.nombre().isBlank()) {
                throw new ValidacionNegocioException("El nombre no puede estar vacio.");
            }
            existente.setNombre(dto.nombre().trim());
        }
        if (dto.descripcion() != null) {
            existente.setDescripcion(dto.descripcion());
        }
        if (dto.precio() != null) {
            if (dto.precio() <= 0) {
                throw new ValidacionNegocioException("El precio debe ser mayor a 0.");
            }
            existente.setPrecio(dto.precio());
        }
        if (dto.stock() != null) {
            if (dto.stock() < 0) {
                throw new ValidacionNegocioException("El stock no puede ser negativo.");
            }
            existente.setStock(dto.stock());
        }
        if (dto.stockMinimo() != null) {
            if (dto.stockMinimo() < 0) {
                throw new ValidacionNegocioException("El stock minimo no puede ser negativo.");
            }
            existente.setStockMinimo(dto.stockMinimo());
        }
        if (dto.categoriaId() != null) {
            existente.setCategoria(categoriaService.obtenerPorId(dto.categoriaId()));
        }
        if (dto.imagenUrl() != null) {
            existente.setImagenUrl(dto.imagenUrl());
        }

        return ProductoResponseDTO.desdeEntidad(productoRepository.save(existente));
    }

    @Transactional
    public void eliminar(Integer id) {
        Producto existente = obtenerEntidadPorId(id);
        try {
            productoRepository.delete(existente);
            productoRepository.flush();
        } catch (Exception ex) {
            throw new ValidacionNegocioException(
                    "No se puede eliminar el producto porque esta asociado a pedidos existentes."
            );
        }
    }

    private Producto instanciarSegunTipo(ProductoRequestDTO dto, Categoria categoria, int stockMin) {
        String tipo = dto.tipoProducto() != null ? dto.tipoProducto().trim().toUpperCase() : "GENERAL";
        return switch (tipo) {
            case "BEBIDA" -> new Bebida(
                    dto.nombre().trim(), dto.descripcion(), dto.precio(), dto.stock(),
                    stockMin, dto.imagenUrl(), categoria, dto.volumenLitros(), dto.esFria()
            );
            case "COMIDA" -> new Comida(
                    dto.nombre().trim(), dto.descripcion(), dto.precio(), dto.stock(),
                    stockMin, dto.imagenUrl(), categoria, dto.fechaVencimiento(), dto.pesoGramos()
            );
            case "GENERAL", "" -> new Producto(
                    dto.nombre().trim(), dto.descripcion(), dto.precio(), dto.stock(),
                    stockMin, dto.imagenUrl(), categoria
            );
            default -> throw new ValidacionNegocioException("Tipo de producto no soportado: " + tipo);
        };
    }

    private void validarValoresProducto(Double precio, Integer stock, Integer stockMinimo) {
        if (precio == null || precio <= 0) {
            throw new ValidacionNegocioException("El precio debe ser mayor a 0.");
        }
        if (stock == null || stock < 0) {
            throw new ValidacionNegocioException("El stock no puede ser negativo.");
        }
        if (stockMinimo != null && stockMinimo < 0) {
            throw new ValidacionNegocioException("El stock minimo no puede ser negativo.");
        }
    }

    private List<ProductoResponseDTO> convertirAListaDTO(List<Producto> productos) {
        ArrayList<ProductoResponseDTO> dtos = new ArrayList<>();
        for (Producto p : productos) {
            dtos.add(ProductoResponseDTO.desdeEntidad(p));
        }
        return dtos;
    }
}

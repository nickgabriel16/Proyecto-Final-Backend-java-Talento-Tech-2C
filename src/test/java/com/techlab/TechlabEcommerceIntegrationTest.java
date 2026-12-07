package com.techlab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techlab.productos.Bebida;
import com.techlab.productos.Comida;
import com.techlab.productos.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class TechlabEcommerceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void flujoCompletoProductosYValidaciones() throws Exception {
        // 1. Listar productos iniciales
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(15))));

        // 2. Crear producto con el JSON exacto del ejemplo de las diapositivas
        String nuevoProductoJson = """
                {
                  "nombre": "Café Premium Test",
                  "descripcion": "Café colombiano tostado",
                  "precio": 12.50,
                  "categoriaId": 3,
                  "imagenUrl": "http://ejemplo.com/cafe.jpg",
                  "stock": 100
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoProductoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Café Premium Test"))
                .andExpect(jsonPath("$.precio").value(12.50))
                .andExpect(jsonPath("$.stock").value(100))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(created.getResponse().getContentAsString());
        int productoId = createdNode.get("id").asInt();

        // 3. Buscar por ID y por nombre
        mockMvc.perform(get("/api/productos/buscar").param("q", String.valueOf(productoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(productoId));

        mockMvc.perform(get("/api/productos/buscar").param("q", "Café Premium Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Café Premium Test"));

        // 4. Actualizar parcialmente stock y precio
        mockMvc.perform(patch("/api/productos/{id}", productoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"precio\": 14.00, \"stock\": 80}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(14.00))
                .andExpect(jsonPath("$.stock").value(80));

        // 5. Validar rechazo de stock negativo
        mockMvc.perform(patch("/api/productos/{id}", productoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\": -5}"))
                .andExpect(status().isBadRequest());

        // 6. Eliminar producto creado
        mockMvc.perform(delete("/api/productos/{id}", productoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/productos/{id}", productoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void flujoPedidosStockInsuficienteYHistorialUsuario() throws Exception {
        // Consultar stock previo de productos 10 y 15
        JsonNode p10Antes = objectMapper.readTree(
                mockMvc.perform(get("/api/productos/10")).andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        );
        JsonNode p15Antes = objectMapper.readTree(
                mockMvc.perform(get("/api/productos/15")).andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()
        );
        int stock10Antes = p10Antes.get("stock").asInt();
        int stock15Antes = p15Antes.get("stock").asInt();

        // 1. Crear pedido valido para usuarioId 5 (ejemplo de diapositiva 15)
        String pedidoJson = """
                {
                  "usuarioId": 5,
                  "itemsPedido": [
                    { "productoId": 10, "cantidad": 2 },
                    { "productoId": 15, "cantidad": 1 }
                  ]
                }
                """;

        MvcResult pedidoResult = mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(5))
                .andExpect(jsonPath("$.estado").value("pendiente"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andReturn();

        int pedidoId = objectMapper.readTree(pedidoResult.getResponse().getContentAsString()).get("id").asInt();

        // Verificar descuento automatico de stock
        mockMvc.perform(get("/api/productos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(stock10Antes - 2));

        mockMvc.perform(get("/api/productos/15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(stock15Antes - 1));

        // 2. Consultar historial de pedidos de usuario 5
        mockMvc.perform(get("/api/usuarios/5/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        // 3. Intentar pedir mas stock del disponible -> 400 Bad Request + StockInsuficienteException
        String pedidoSinStockJson = """
                {
                  "usuarioId": 5,
                  "itemsPedido": [
                    { "productoId": 10, "cantidad": 9999 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoSinStockJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.excepcion").value("StockInsuficienteException"));

        // 4. Cancelar pedido y verificar reposicion automatica de stock
        mockMvc.perform(patch("/api/pedidos/{id}/estado", pedidoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\": \"cancelado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("cancelado"));

        mockMvc.perform(get("/api/productos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(stock10Antes));
    }

    @Test
    void alertasStockYPolimorfismoProductos() throws Exception {
        mockMvc.perform(get("/api/productos/alertas-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].bajoStock").value(true));

        Producto general = new Producto();
        Producto bebida = new Bebida("Agua", "Mineral", 2.0, 10, 2, null, null, 0.5, true);
        Producto comida = new Comida("Barrita", "Cereal", 3.0, 10, 2, null, null, "2027-01-01", 50);

        assertEquals("GENERAL", general.getTipoProducto());
        assertTrue(bebida.obtenerDetalleEspecifico().contains("Bebida"));
        assertTrue(comida.obtenerDetalleEspecifico().contains("Comida"));
    }
}

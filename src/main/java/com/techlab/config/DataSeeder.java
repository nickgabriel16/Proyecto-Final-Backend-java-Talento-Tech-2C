package com.techlab.config;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaRepository;
import com.techlab.pedidos.*;
import com.techlab.productos.Bebida;
import com.techlab.productos.Comida;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Carga inicial de datos para pruebas inmediatas del E-Commerce TechLab.
 * Solo inserta registros si las tablas estan vacias.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner inicializarDatos(
            CategoriaRepository categoriaRepo,
            ProductoRepository productoRepo,
            UsuarioRepository usuarioRepo,
            PedidoRepository pedidoRepo) {
        return args -> {
            if (categoriaRepo.count() > 0 || productoRepo.count() > 0 || usuarioRepo.count() > 0) {
                return;
            }

            // 1. Categorias
            Categoria catPerifericos = categoriaRepo.save(new Categoria("Perifericos", "Teclados mecanicos, mouses y audio para setup"));
            Categoria catComputacion = categoriaRepo.save(new Categoria("Computacion", "Monitores, laptops y estaciones de trabajo"));
            Categoria catCafeteria = categoriaRepo.save(new Categoria("Cafeteria & Bebidas", "Cafe de especialidad y bebidas energeticas para devs"));
            Categoria catSnacks = categoriaRepo.save(new Categoria("Snacks Saludables", "Opciones practicas para largas jornadas de codigo"));
            Categoria catAccesorios = categoriaRepo.save(new Categoria("Accesorios Desk", "Soportes, hubs USB-C y organizadores de escritorio"));

            // 2. Productos (15 productos incluyendo subclases Bebida y Comida + algunos en stock minimo)
            List<Producto> productos = List.of(
                    new Producto("Teclado Mecanico K8 Pro", "Teclado mecanico inalambrico switches tactiles retroiluminado RGB", 119.90, 18, 5,
                            "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=600&q=80", catPerifericos),
                    new Producto("Mouse Ergonomico MX Lab", "Mouse optico de alta precision con rueda magnetica y 7 botones", 74.50, 22, 5,
                            "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=600&q=80", catPerifericos),
                    new Producto("Auriculares Studio ANC", "Cancelacion activa de ruido y microfono dual para reuniones", 149.00, 4, 5,
                            "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80", catPerifericos),
                    new Producto("Monitor UltraWide 34\"", "Panel IPS curvo 144Hz ideal para programacion y multitarea", 489.00, 7, 3,
                            "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=600&q=80", catComputacion),
                    new Producto("Laptop DevBook 16", "Procesador 12 nucleos, 32GB RAM y SSD NVMe de 1TB", 1399.00, 3, 4,
                            "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=600&q=80", catComputacion),
                    new Producto("Mini PC Server Node", "Servidor compacto silencioso ideal para contenedores Docker", 560.00, 9, 3,
                            "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=600&q=80", catComputacion),
                    new Bebida("Cold Brew TechLab", "Extraccion en frio de 18 horas con notas de cacao y avellana", 4.80, 40, 10,
                            "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?auto=format&fit=crop&w=600&q=80", catCafeteria, 0.35, true),
                    new Bebida("Matcha Ceremonial Latte", "Te verde japones organico energizante sin picos de cafeina", 5.50, 4, 8,
                            "https://images.unsplash.com/photo-1515823064-d6e0c04616a7?auto=format&fit=crop&w=600&q=80", catCafeteria, 0.30, true),
                    new Bebida("Te Chai Especiado", "Mezcla aromatica de te negro, canela, cardamomo y jengibre", 4.20, 28, 6,
                            "https://images.unsplash.com/photo-1571934811356-5cc061b6821f?auto=format&fit=crop&w=600&q=80", catCafeteria, 0.35, false),
                    new Bebida("Cafe Espresso Origen", "Grano Arabica recien tostado en presentacion lista para preparar", 12.50, 35, 8,
                            "https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=600&q=80", catCafeteria, 0.50, false),
                    new Comida("Mix Frutos Secos Pro", "Almendras, nueces y arandanos sin sal agregada", 6.40, 25, 6,
                            "https://images.unsplash.com/photo-1599599810769-bcde5a160d32?auto=format&fit=crop&w=600&q=80", catSnacks, "2027-06-30", 200),
                    new Comida("Barra Proteica Cacao", "Snack energetico de avena, datiles y chocolate amargo 70%", 3.50, 3, 10,
                            "https://images.unsplash.com/photo-1622484212850-eb596d769edc?auto=format&fit=crop&w=600&q=80", catSnacks, "2027-03-15", 65),
                    new Comida("Granola Artesanal Miel", "Crujiente de avena integral horneada con semillas de chia", 7.90, 14, 5,
                            "https://images.unsplash.com/photo-1517093157656-b9eccef91cb1?auto=format&fit=crop&w=600&q=80", catSnacks, "2027-08-20", 350),
                    new Producto("Hub USB-C 8 en 1", "HDMI 4K, Ethernet Gigabit, lector SD y carga rapida 100W", 45.00, 16, 5,
                            "https://images.unsplash.com/photo-1625723044792-44de16ccb4e9?auto=format&fit=crop&w=600&q=80", catAccesorios),
                    new Producto("Soporte Aluminio Laptop", "Base ajustable ergonomica plegable con disipacion termica", 34.90, 20, 5,
                            "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=600&q=80", catAccesorios)
            );
            List<Producto> guardados = productoRepo.saveAll(productos);

            // 3. Usuarios (incluyendo ID 5 para coincidir con el ejemplo de flujo de las diapositivas)
            Usuario u1 = usuarioRepo.save(new Usuario("Ana Admin", "ana.admin@techlab.com", "ADMIN"));
            Usuario u2 = usuarioRepo.save(new Usuario("Lucas Dev", "lucas.dev@techlab.com", "CLIENTE"));
            Usuario u3 = usuarioRepo.save(new Usuario("Sofia Frontend", "sofia.js@techlab.com", "CLIENTE"));
            Usuario u4 = usuarioRepo.save(new Usuario("Mateo Backend", "mateo.java@techlab.com", "CLIENTE"));
            Usuario u5 = usuarioRepo.save(new Usuario("Valentina Tech", "valentina@techlab.com", "CLIENTE"));

            // 4. Pedidos iniciales de demostracion
            Pedido p1 = new Pedido(u5);
            p1.agregarLinea(new LineaPedido(guardados.get(0), 1));
            p1.agregarLinea(new LineaPedido(guardados.get(9), 2));
            p1.setEstado(EstadoPedido.CONFIRMADO);
            p1.recalcularTotal();
            pedidoRepo.save(p1);

            Pedido p2 = new Pedido(u2);
            p2.agregarLinea(new LineaPedido(guardados.get(13), 1));
            p2.setEstado(EstadoPedido.ENVIADO);
            p2.recalcularTotal();
            pedidoRepo.save(p2);

            Pedido p3 = new Pedido(u1);
            p3.agregarLinea(new LineaPedido(guardados.get(1), 1));
            p3.setEstado(EstadoPedido.ENTREGADO);
            p3.recalcularTotal();
            pedidoRepo.save(p3);
        };
    }
}

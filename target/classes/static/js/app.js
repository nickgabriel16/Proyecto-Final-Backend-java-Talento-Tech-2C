const API_BASE = '/api';

const state = {
    productos: [],
    categorias: [],
    usuarios: [],
    usuarioActivoId: Number(localStorage.getItem('techlab_user_id')) || 5,
    carrito: JSON.parse(localStorage.getItem('techlab_cart') || '[]'),
    modoTablaProductos: false,
    vistaPedidos: 'usuario',
    sesionCerrada: false
};

const FALLBACK_IMG =
    "data:image/svg+xml;utf8," +
    encodeURIComponent(
        `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="240" viewBox="0 0 400 240">
            <rect width="400" height="240" fill="#ccfbf1"/>
            <text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle"
                  font-family="sans-serif" font-size="22" font-weight="bold" fill="#0f766e">TechLab Store</text>
        </svg>`
    );

document.addEventListener('DOMContentLoaded', () => {
    inicializarEventos();
    cargarDatosIniciales();
});

function inicializarEventos() {
    document.getElementById('active-user-select').addEventListener('change', (e) => {
        state.usuarioActivoId = Number(e.target.value);
        localStorage.setItem('techlab_user_id', String(state.usuarioActivoId));
        actualizarBadgeUsuarioCarrito();
        mostrarToast(`Usuario activo cambiado a ${obtenerNombreUsuarioActivo()}`, 'success');
        if (document.getElementById('sec-pedidos').classList.contains('active') && state.vistaPedidos === 'usuario') {
            cargarPedidos('usuario');
        }
    });

    document.getElementById('search-product-input').addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            buscarProductos();
        }
    });

    document.getElementById('product-form').addEventListener('submit', guardarProducto);
    document.getElementById('category-form').addEventListener('submit', guardarCategoria);
    document.getElementById('user-form').addEventListener('submit', crearUsuario);
}

async function cargarDatosIniciales() {
    await Promise.all([cargarCategorias(), cargarUsuarios(), cargarProductos()]);
    await Promise.all([cargarAlertasStock(), actualizarEstadisticasInicio()]);
    renderizarCarrito();
}

async function apiFetch(path, options = {}) {
    const config = {
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    };
    const response = await fetch(`${API_BASE}${path}`, config);
    if (response.status === 204) {
        return null;
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
        const msg = data?.mensaje || data?.error || `Error HTTP ${response.status}`;
        throw new Error(msg);
    }
    return data;
}

/* ================= NAVEGACION ================= */
function navegar(seccion, opciones = {}) {
    if (state.sesionCerrada && seccion !== 'salir') {
        mostrarToast('La sesión está cerrada. Iniciá sesión para continuar.', 'error');
        seccion = 'salir';
    }

    document.querySelectorAll('.view-section').forEach((el) => el.classList.remove('active'));
    document.querySelectorAll('.nav-btn').forEach((btn) => {
        btn.classList.toggle('active', btn.dataset.section === seccion);
    });

    const target = document.getElementById(`sec-${seccion}`);
    if (target) target.classList.add('active');

    if (seccion === 'inicio') {
        actualizarEstadisticasInicio();
    } else if (seccion === 'productos') {
        cargarProductos();
    } else if (seccion === 'categorias') {
        cargarCategorias();
    } else if (seccion === 'carrito') {
        renderizarCarrito();
        if (opciones.highlightCheckout) {
            document.getElementById('btn-checkout').focus();
        }
    } else if (seccion === 'pedidos') {
        cargarPedidos(state.vistaPedidos);
    } else if (seccion === 'admin') {
        cargarAlertasStock();
        cargarUsuarios();
    }
}

function cerrarSesion() {
    state.sesionCerrada = true;
    document.getElementById('navbar').classList.add('hidden');
    document.querySelectorAll('.view-section').forEach((el) => el.classList.remove('active'));
    document.getElementById('sec-salir').classList.add('active');
    renderizarSelectoresUsuarios();
}

function iniciarSesion() {
    const select = document.getElementById('relogin-user-select');
    if (select.value) {
        state.usuarioActivoId = Number(select.value);
        localStorage.setItem('techlab_user_id', String(state.usuarioActivoId));
    }
    state.sesionCerrada = false;
    document.getElementById('navbar').classList.remove('hidden');
    renderizarSelectoresUsuarios();
    navegar('inicio');
    mostrarToast(`Bienvenido/a, ${obtenerNombreUsuarioActivo()}`, 'success');
}

/* ================= ESTADISTICAS ================= */
async function actualizarEstadisticasInicio() {
    try {
        const [productos, categorias, pedidos, alertas] = await Promise.all([
            apiFetch('/productos'),
            apiFetch('/categorias'),
            apiFetch('/pedidos'),
            apiFetch('/productos/alertas-stock')
        ]);
        document.getElementById('stat-productos').textContent = productos.length;
        document.getElementById('stat-categorias').textContent = categorias.length;
        document.getElementById('stat-pedidos').textContent = pedidos.length;
        document.getElementById('stat-alertas').textContent = alertas.length;
    } catch (err) {
        console.error('Error cargando estadísticas:', err);
    }
}

/* ================= USUARIOS ================= */
async function cargarUsuarios() {
    try {
        state.usuarios = await apiFetch('/usuarios');
        if (!state.usuarios.some((u) => u.id === state.usuarioActivoId) && state.usuarios.length > 0) {
            state.usuarioActivoId = state.usuarios[0].id;
            localStorage.setItem('techlab_user_id', String(state.usuarioActivoId));
        }
        renderizarSelectoresUsuarios();
        renderizarListaUsuarios();
        actualizarBadgeUsuarioCarrito();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function renderizarSelectoresUsuarios() {
    const html = state.usuarios
        .map((u) => `<option value="${u.id}" ${u.id === state.usuarioActivoId ? 'selected' : ''}>#${u.id} ${escapeHtml(u.nombre)} (${u.rol})</option>`)
        .join('');
    document.getElementById('active-user-select').innerHTML = html;
    document.getElementById('relogin-user-select').innerHTML = html;
}

function obtenerNombreUsuarioActivo() {
    const u = state.usuarios.find((x) => x.id === state.usuarioActivoId);
    return u ? `${u.nombre} (ID ${u.id})` : `Usuario #${state.usuarioActivoId}`;
}

function actualizarBadgeUsuarioCarrito() {
    const el = document.getElementById('cart-user-label');
    if (el) el.textContent = obtenerNombreUsuarioActivo();
}

function renderizarListaUsuarios() {
    const cont = document.getElementById('users-list');
    if (!state.usuarios.length) {
        cont.innerHTML = '<p class="muted-note">No hay usuarios registrados.</p>';
        return;
    }
    cont.innerHTML = state.usuarios
        .map(
            (u) => `
        <div class="list-item">
            <div>
                <strong>#${u.id} ${escapeHtml(u.nombre)}</strong>
                <span class="pill-btn" style="margin-left:0.35rem; cursor:default;">${escapeHtml(u.rol)}</span>
                <p>${escapeHtml(u.email)} — Estado: <strong>${u.activo ? 'Activo' : 'Inactivo'}</strong></p>
            </div>
            <div class="header-actions">
                <button class="btn btn-sm btn-light" onclick="usarUsuario(${u.id})">Usar sesión</button>
                <button class="btn btn-sm ${u.activo ? 'btn-danger' : 'btn-primary'}" onclick="toggleActivoUsuario(${u.id}, ${!u.activo})">
                    ${u.activo ? 'Desactivar' : 'Activar'}
                </button>
            </div>
        </div>`
        )
        .join('');
}

function usarUsuario(id) {
    state.usuarioActivoId = id;
    localStorage.setItem('techlab_user_id', String(id));
    renderizarSelectoresUsuarios();
    actualizarBadgeUsuarioCarrito();
    mostrarToast(`Sesión activa: ${obtenerNombreUsuarioActivo()}`, 'success');
}

async function crearUsuario(e) {
    e.preventDefault();
    const payload = {
        nombre: document.getElementById('usr-nombre').value.trim(),
        email: document.getElementById('usr-email').value.trim(),
        rol: document.getElementById('usr-rol').value
    };
    try {
        await apiFetch('/usuarios', { method: 'POST', body: JSON.stringify(payload) });
        document.getElementById('user-form').reset();
        mostrarToast('Usuario creado correctamente.', 'success');
        await cargarUsuarios();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

async function toggleActivoUsuario(id, activo) {
    try {
        await apiFetch(`/usuarios/${id}/activo`, { method: 'PATCH', body: JSON.stringify({ activo }) });
        mostrarToast('Estado de usuario actualizado.', 'success');
        await cargarUsuarios();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

/* ================= CATEGORIAS ================= */
async function cargarCategorias() {
    try {
        state.categorias = await apiFetch('/categorias');
        renderizarSelectoresCategorias();
        renderizarListaCategorias();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function renderizarSelectoresCategorias() {
    const filterSelect = document.getElementById('filter-category-select');
    const prodSelect = document.getElementById('prod-categoria');
    const opts = state.categorias.map((c) => `<option value="${c.id}">${escapeHtml(c.nombre)}</option>`).join('');
    filterSelect.innerHTML = `<option value="">Todas las categorías</option>${opts}`;
    prodSelect.innerHTML = opts;
}

function renderizarListaCategorias() {
    const cont = document.getElementById('categories-list');
    if (!state.categorias.length) {
        cont.innerHTML = '<p class="muted-note">No hay categorías cargadas.</p>';
        return;
    }
    cont.innerHTML = state.categorias
        .map(
            (c) => `
        <div class="list-item">
            <div>
                <strong>#${c.id} ${escapeHtml(c.nombre)}</strong>
                <p>${escapeHtml(c.descripcion || 'Sin descripción')}</p>
            </div>
            <div class="header-actions">
                <button class="btn btn-sm btn-light" onclick="verProductosDeCategoria(${c.id})">Ver productos</button>
                <button class="btn btn-sm btn-secondary" onclick="editarCategoria(${c.id})">Editar</button>
                <button class="btn btn-sm btn-danger" onclick="confirmarEliminarCategoria(${c.id}, '${escapeAttr(c.nombre)}')">Eliminar</button>
            </div>
        </div>`
        )
        .join('');
}

function verProductosDeCategoria(catId) {
    navegar('productos');
    document.getElementById('filter-category-select').value = String(catId);
    filtrarPorCategoria();
}

function editarCategoria(id) {
    const cat = state.categorias.find((c) => c.id === id);
    if (!cat) return;
    document.getElementById('cat-id').value = cat.id;
    document.getElementById('cat-nombre').value = cat.nombre;
    document.getElementById('cat-descripcion').value = cat.descripcion || '';
    document.getElementById('cat-form-title').textContent = `Editar Categoría #${cat.id}`;
    document.getElementById('cat-cancel-edit').classList.remove('hidden');
}

function resetearFormCategoria() {
    document.getElementById('category-form').reset();
    document.getElementById('cat-id').value = '';
    document.getElementById('cat-form-title').textContent = 'Nueva Categoría';
    document.getElementById('cat-cancel-edit').classList.add('hidden');
}

async function guardarCategoria(e) {
    e.preventDefault();
    const id = document.getElementById('cat-id').value;
    const payload = {
        nombre: document.getElementById('cat-nombre').value.trim(),
        descripcion: document.getElementById('cat-descripcion').value.trim()
    };
    try {
        if (id) {
            await apiFetch(`/categorias/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
            mostrarToast('Categoría actualizada.', 'success');
        } else {
            await apiFetch('/categorias', { method: 'POST', body: JSON.stringify(payload) });
            mostrarToast('Categoría creada.', 'success');
        }
        resetearFormCategoria();
        await cargarCategorias();
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function confirmarEliminarCategoria(id, nombre) {
    abrirConfirmacion(`¿Deseás eliminar la categoría "${nombre}"?`, async () => {
        try {
            await apiFetch(`/categorias/${id}`, { method: 'DELETE' });
            mostrarToast('Categoría eliminada.', 'success');
            await cargarCategorias();
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });
}

/* ================= PRODUCTOS ================= */
async function cargarProductos(queryParams = '') {
    try {
        state.productos = await apiFetch(`/productos${queryParams}`);
        document.getElementById('product-search-highlight').classList.add('hidden');
        renderizarProductos(state.productos);
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function enfocarBuscador() {
    const input = document.getElementById('search-product-input');
    input.focus();
    input.select();
}

async function buscarProductos() {
    const q = document.getElementById('search-product-input').value.trim();
    if (!q) {
        cargarProductos();
        return;
    }
    try {
        const resultados = await apiFetch(`/productos/buscar?q=${encodeURIComponent(q)}`);
        state.productos = resultados;
        const banner = document.getElementById('product-search-highlight');
        if (resultados.length === 0) {
            banner.classList.remove('hidden');
            banner.innerHTML = `No se encontraron productos para "<strong>${escapeHtml(q)}</strong>".`;
        } else if (resultados.length === 1) {
            const p = resultados[0];
            banner.classList.remove('hidden');
            banner.innerHTML = `
                <strong>Resultado encontrado (ID #${p.id}):</strong> ${escapeHtml(p.nombre)} —
                Categoría: <em>${escapeHtml(p.categoriaNombre)}</em> —
                Precio: <strong>$${p.precio.toFixed(2)}</strong> —
                Stock: <strong>${p.stock}</strong> (${escapeHtml(p.detalleEspecifico)})
            `;
        } else {
            banner.classList.add('hidden');
        }
        renderizarProductos(resultados);
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function limpiarBusquedaProductos() {
    document.getElementById('search-product-input').value = '';
    document.getElementById('filter-category-select').value = '';
    cargarProductos();
}

function filtrarPorCategoria() {
    const catId = document.getElementById('filter-category-select').value;
    if (!catId) {
        cargarProductos();
    } else {
        cargarProductos(`?categoriaId=${encodeURIComponent(catId)}`);
    }
}

function alternarModoTabla() {
    state.modoTablaProductos = !state.modoTablaProductos;
    document.getElementById('products-grid').classList.toggle('hidden', state.modoTablaProductos);
    document.getElementById('products-table-wrapper').classList.toggle('hidden', !state.modoTablaProductos);
    renderizarProductos(state.productos);
}

function renderizarProductos(lista) {
    const grid = document.getElementById('products-grid');
    const tbody = document.getElementById('products-table-body');

    if (!lista.length) {
        grid.innerHTML = '<div class="panel"><p>No hay productos para mostrar.</p></div>';
        tbody.innerHTML = '<tr><td colspan="7">No hay productos para mostrar.</td></tr>';
        return;
    }

    grid.innerHTML = lista
        .map((p) => {
            const stockBadge =
                p.stock === 0
                    ? '<span class="stock-tag stock-out">Sin stock</span>'
                    : p.bajoStock
                      ? `<span class="stock-tag stock-low">Stock bajo: ${p.stock}</span>`
                      : `<span class="stock-tag stock-ok">Stock: ${p.stock}</span>`;

            return `
            <article class="product-card">
                <div class="product-img-wrap">
                    <img src="${escapeAttr(p.imagenUrl || FALLBACK_IMG)}" alt="${escapeAttr(p.nombre)}" onerror="this.src='${FALLBACK_IMG}'">
                    <span class="product-id-tag">ID #${p.id}</span>
                    ${stockBadge}
                </div>
                <div class="product-body">
                    <span class="product-cat">${escapeHtml(p.categoriaNombre || 'General')}</span>
                    <h3 class="product-title">${escapeHtml(p.nombre)}</h3>
                    <p class="product-desc">${escapeHtml(p.descripcion || 'Sin descripción disponible.')}</p>
                    <div class="product-meta">${escapeHtml(p.detalleEspecifico)}</div>
                    <div class="product-footer">
                        <span class="product-price">$${p.precio.toFixed(2)}</span>
                        <button class="btn btn-sm btn-primary" ${p.stock === 0 ? 'disabled' : ''} onclick="agregarAlCarrito(${p.id})">
                            + Carrito
                        </button>
                    </div>
                    <div class="product-card-actions">
                        <button class="btn btn-sm btn-light" style="flex:1" onclick="abrirModalProducto(${p.id})">Editar</button>
                        <button class="btn btn-sm btn-danger" onclick="confirmarEliminarProducto(${p.id}, '${escapeAttr(p.nombre)}')">Eliminar</button>
                    </div>
                </div>
            </article>`;
        })
        .join('');

    tbody.innerHTML = lista
        .map(
            (p) => `
        <tr>
            <td><strong>#${p.id}</strong></td>
            <td><strong>${escapeHtml(p.nombre)}</strong><br><small>${escapeHtml(p.descripcion || '')}</small></td>
            <td><small>${escapeHtml(p.detalleEspecifico)}</small></td>
            <td>${escapeHtml(p.categoriaNombre || '-')}</td>
            <td>$${p.precio.toFixed(2)}</td>
            <td>${p.stock} ${p.bajoStock ? '⚠️' : ''}</td>
            <td>
                <button class="btn btn-sm btn-secondary" onclick="abrirModalProducto(${p.id})">Editar</button>
                <button class="btn btn-sm btn-danger" onclick="confirmarEliminarProducto(${p.id}, '${escapeAttr(p.nombre)}')">Eliminar</button>
            </td>
        </tr>`
        )
        .join('');
}

function abrirModalProducto(productoId = null) {
    const form = document.getElementById('product-form');
    form.reset();
    document.getElementById('prod-id').value = '';
    document.getElementById('prod-stock-min').value = 5;
    document.getElementById('prod-tipo').disabled = false;

    if (productoId) {
        const p = state.productos.find((x) => x.id === productoId);
        if (!p) return;
        document.getElementById('modal-product-title').textContent = `Actualizar Producto #${p.id}`;
        document.getElementById('prod-id').value = p.id;
        document.getElementById('prod-nombre').value = p.nombre;
        document.getElementById('prod-descripcion').value = p.descripcion || '';
        document.getElementById('prod-precio').value = p.precio;
        document.getElementById('prod-stock').value = p.stock;
        document.getElementById('prod-stock-min').value = p.stockMinimo;
        document.getElementById('prod-categoria').value = p.categoriaId;
        document.getElementById('prod-imagen').value = p.imagenUrl || '';
        document.getElementById('prod-tipo').value = p.tipoProducto || 'GENERAL';
        document.getElementById('prod-tipo').disabled = true;
        document.getElementById('prod-volumen').value = p.volumenLitros ?? '';
        document.getElementById('prod-fria').checked = Boolean(p.esFria);
        document.getElementById('prod-vencimiento').value = p.fechaVencimiento || '';
        document.getElementById('prod-peso').value = p.pesoGramos ?? '';
    } else {
        document.getElementById('modal-product-title').textContent = 'Agregar Producto';
    }

    actualizarCamposTipoProducto();
    document.getElementById('product-modal').classList.remove('hidden');
}

function cerrarModalProducto() {
    document.getElementById('product-modal').classList.add('hidden');
}

function actualizarCamposTipoProducto() {
    const tipo = document.getElementById('prod-tipo').value;
    document.getElementById('fields-bebida').classList.toggle('hidden', tipo !== 'BEBIDA');
    document.getElementById('fields-comida').classList.toggle('hidden', tipo !== 'COMIDA');
}

async function guardarProducto(e) {
    e.preventDefault();
    const id = document.getElementById('prod-id').value;
    const precio = Number(document.getElementById('prod-precio').value);
    const stock = Number(document.getElementById('prod-stock').value);

    if (Number.isNaN(precio) || precio <= 0) {
        mostrarToast('El precio debe ser mayor a 0.', 'error');
        return;
    }
    if (Number.isNaN(stock) || stock < 0) {
        mostrarToast('El stock no puede ser negativo.', 'error');
        return;
    }

    const tipo = document.getElementById('prod-tipo').value;
    const payload = {
        nombre: document.getElementById('prod-nombre').value.trim(),
        descripcion: document.getElementById('prod-descripcion').value.trim(),
        precio,
        stock,
        stockMinimo: Number(document.getElementById('prod-stock-min').value || 5),
        categoriaId: Number(document.getElementById('prod-categoria').value),
        imagenUrl: document.getElementById('prod-imagen').value.trim() || null,
        tipoProducto: tipo,
        volumenLitros: tipo === 'BEBIDA' && document.getElementById('prod-volumen').value
            ? Number(document.getElementById('prod-volumen').value) : null,
        esFria: tipo === 'BEBIDA' ? document.getElementById('prod-fria').checked : null,
        fechaVencimiento: tipo === 'COMIDA' ? (document.getElementById('prod-vencimiento').value || null) : null,
        pesoGramos: tipo === 'COMIDA' && document.getElementById('prod-peso').value
            ? Number(document.getElementById('prod-peso').value) : null
    };

    try {
        if (id) {
            await apiFetch(`/productos/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
            mostrarToast('Producto actualizado correctamente.', 'success');
        } else {
            await apiFetch('/productos', { method: 'POST', body: JSON.stringify(payload) });
            mostrarToast('Producto creado correctamente.', 'success');
        }
        cerrarModalProducto();
        await Promise.all([cargarProductos(), cargarAlertasStock()]);
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

function confirmarEliminarProducto(id, nombre) {
    abrirConfirmacion(`¿Estás seguro de eliminar el producto "${nombre}" (ID #${id})?`, async () => {
        try {
            await apiFetch(`/productos/${id}`, { method: 'DELETE' });
            mostrarToast('Producto eliminado.', 'success');
            await Promise.all([cargarProductos(), cargarAlertasStock()]);
        } catch (err) {
            mostrarToast(err.message, 'error');
        }
    });
}

/* ================= CARRITO & PEDIDOS ================= */
function guardarCarritoLocal() {
    localStorage.setItem('techlab_cart', JSON.stringify(state.carrito));
    actualizarBadgeCarrito();
}

function actualizarBadgeCarrito() {
    const total = state.carrito.reduce((acc, item) => acc + item.cantidad, 0);
    document.getElementById('cart-badge').textContent = total;
}

function agregarAlCarrito(productoId) {
    const prod = state.productos.find((p) => p.id === productoId);
    if (!prod) return;

    const existente = state.carrito.find((item) => item.productoId === productoId);
    const nuevaCant = (existente ? existente.cantidad : 0) + 1;

    if (nuevaCant > prod.stock) {
        mostrarToast(`Solo hay ${prod.stock} unidades disponibles de "${prod.nombre}".`, 'error');
        return;
    }

    if (existente) {
        existente.cantidad = nuevaCant;
    } else {
        state.carrito.push({
            productoId: prod.id,
            nombre: prod.nombre,
            precio: prod.precio,
            cantidad: 1
        });
    }
    guardarCarritoLocal();
    mostrarToast(`"${prod.nombre}" agregado al carrito.`, 'success');
}

function cambiarCantidadCarrito(productoId, delta) {
    const item = state.carrito.find((i) => i.productoId === productoId);
    if (!item) return;
    item.cantidad += delta;
    if (item.cantidad <= 0) {
        state.carrito = state.carrito.filter((i) => i.productoId !== productoId);
    }
    guardarCarritoLocal();
    renderizarCarrito();
}

function vaciarCarrito() {
    state.carrito = [];
    guardarCarritoLocal();
    renderizarCarrito();
}

function renderizarCarrito() {
    actualizarBadgeCarrito();
    actualizarBadgeUsuarioCarrito();
    const cont = document.getElementById('cart-items-container');
    document.getElementById('cart-error-box').classList.add('hidden');

    if (!state.carrito.length) {
        cont.innerHTML = '<p class="muted-note">Tu carrito está vacío. Agregá productos desde el catálogo.</p>';
        document.getElementById('cart-total-items').textContent = '0';
        document.getElementById('cart-total-amount').textContent = '$0.00';
        return;
    }

    let totalItems = 0;
    let totalMonto = 0;

    cont.innerHTML = state.carrito
        .map((item) => {
            const subtotal = item.precio * item.cantidad;
            totalItems += item.cantidad;
            totalMonto += subtotal;
            return `
            <div class="cart-item">
                <div>
                    <strong>${escapeHtml(item.nombre)}</strong>
                    <p class="muted-note">ID #${item.productoId} — $${item.precio.toFixed(2)} c/u</p>
                </div>
                <div class="qty-controls">
                    <button class="qty-btn" onclick="cambiarCantidadCarrito(${item.productoId}, -1)">-</button>
                    <strong>${item.cantidad}</strong>
                    <button class="qty-btn" onclick="cambiarCantidadCarrito(${item.productoId}, 1)">+</button>
                    <strong style="min-width:80px; text-align:right;">$${subtotal.toFixed(2)}</strong>
                </div>
            </div>`;
        })
        .join('');

    document.getElementById('cart-total-items').textContent = String(totalItems);
    document.getElementById('cart-total-amount').textContent = `$${totalMonto.toFixed(2)}`;
}

async function realizarPedido() {
    const errorBox = document.getElementById('cart-error-box');
    const successBox = document.getElementById('cart-success-box');
    errorBox.classList.add('hidden');
    successBox.classList.add('hidden');

    if (!state.carrito.length) {
        mostrarToast('Agregá al menos un producto al carrito antes de realizar el pedido.', 'error');
        return;
    }

    const payload = {
        usuarioId: state.usuarioActivoId,
        itemsPedido: state.carrito.map((i) => ({
            productoId: i.productoId,
            cantidad: i.cantidad
        }))
    };

    try {
        const pedido = await apiFetch('/pedidos', { method: 'POST', body: JSON.stringify(payload) });
        state.carrito = [];
        guardarCarritoLocal();
        renderizarCarrito();
        successBox.classList.remove('hidden');
        successBox.innerHTML = `
            Pedido <strong>${pedido.numeroPedido}</strong> generado en estado <strong>${pedido.estado}</strong>
            por un total de <strong>$${pedido.costoTotal.toFixed(2)}</strong>.
            <button class="btn btn-sm btn-primary" style="margin-left:0.6rem" onclick="navegar('pedidos')">Ver en Pedidos</button>
        `;
        mostrarToast(`Pedido ${pedido.numeroPedido} creado con éxito.`, 'success');
        await Promise.all([cargarProductos(), cargarAlertasStock()]);
    } catch (err) {
        errorBox.classList.remove('hidden');
        errorBox.textContent = `No se pudo confirmar el pedido: ${err.message}`;
        mostrarToast(err.message, 'error');
    }
}

/* ================= HISTORIAL Y GESTION DE PEDIDOS ================= */
async function cargarPedidos(modo = 'usuario') {
    state.vistaPedidos = modo;
    document.getElementById('btn-orders-user').classList.toggle('pill-primary', modo === 'usuario');
    document.getElementById('btn-orders-all').classList.toggle('pill-primary', modo === 'todos');

    const cont = document.getElementById('orders-list');
    try {
        const endpoint = modo === 'usuario' ? `/usuarios/${state.usuarioActivoId}/pedidos` : '/pedidos';
        const pedidos = await apiFetch(endpoint);

        if (!pedidos.length) {
            cont.innerHTML = '<div class="panel"><p>No hay pedidos registrados para esta vista.</p></div>';
            return;
        }

        const estados = ['pendiente', 'confirmado', 'enviado', 'entregado', 'cancelado'];
        cont.innerHTML = pedidos
            .map((ped) => {
                const fecha = new Date(ped.fecha).toLocaleString('es-AR');
                const itemsHtml = ped.items
                    .map(
                        (it) => `
                    <div class="order-line">
                        <span>${escapeHtml(it.productoNombre)} (x${it.cantidad})</span>
                        <span>$${it.subtotal.toFixed(2)}</span>
                    </div>`
                    )
                    .join('');

                const optionsHtml = estados
                    .map((est) => `<option value="${est}" ${est === ped.estado ? 'selected' : ''}>${est}</option>`)
                    .join('');

                return `
                <article class="order-card">
                    <div class="order-top">
                        <div>
                            <strong>${escapeHtml(ped.numeroPedido)}</strong> —
                            <span>Cliente: ${escapeHtml(ped.usuarioNombre)} (ID #${ped.usuarioId})</span>
                            <div class="muted-note" style="margin:0;">Fecha: ${fecha}</div>
                        </div>
                        <span class="status-badge status-${ped.estado}">${ped.estado}</span>
                    </div>
                    <div class="order-items">${itemsHtml}</div>
                    <div class="order-bottom">
                        <strong>Total del Pedido: $${ped.costoTotal.toFixed(2)}</strong>
                        <div class="order-status-control">
                            <select id="status-select-${ped.id}">${optionsHtml}</select>
                            <button class="btn btn-sm btn-secondary" onclick="actualizarEstadoPedido(${ped.id})">Actualizar Estado</button>
                        </div>
                    </div>
                </article>`;
            })
            .join('');
    } catch (err) {
        cont.innerHTML = `<div class="alert-box alert-danger">${escapeHtml(err.message)}</div>`;
    }
}

async function actualizarEstadoPedido(pedidoId) {
    const nuevoEstado = document.getElementById(`status-select-${pedidoId}`).value;
    try {
        await apiFetch(`/pedidos/${pedidoId}/estado`, {
            method: 'PATCH',
            body: JSON.stringify({ estado: nuevoEstado })
        });
        mostrarToast(`Estado del pedido actualizado a "${nuevoEstado}".`, 'success');
        await Promise.all([cargarPedidos(state.vistaPedidos), cargarProductos(), cargarAlertasStock()]);
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

/* ================= ADMINISTRACION Y ALERTAS DE STOCK ================= */
async function cargarAlertasStock() {
    try {
        const alertas = await apiFetch('/productos/alertas-stock');
        const badge = document.getElementById('stock-alert-badge');
        badge.textContent = alertas.length;
        badge.classList.toggle('hidden', alertas.length === 0);

        const cont = document.getElementById('low-stock-container');
        if (!alertas.length) {
            cont.innerHTML = '<p class="muted-note">Todos los productos superan su nivel de stock mínimo.</p>';
            return;
        }
        cont.innerHTML = alertas
            .map(
                (p) => `
            <div class="low-stock-card">
                <strong>#${p.id} ${escapeHtml(p.nombre)}</strong>
                <span>Stock actual: <strong>${p.stock}</strong> / Mínimo: ${p.stockMinimo}</span>
                <button class="btn btn-sm btn-primary" onclick="reponerRapido(${p.id}, ${p.stock + 15})">
                    + Reponer 15 unidades
                </button>
            </div>`
            )
            .join('');
    } catch (err) {
        console.error('Error cargando alertas de stock:', err);
    }
}

async function reponerRapido(productoId, nuevoStock) {
    try {
        await apiFetch(`/productos/${productoId}`, {
            method: 'PATCH',
            body: JSON.stringify({ stock: nuevoStock })
        });
        mostrarToast('Stock repuesto correctamente.', 'success');
        await Promise.all([cargarAlertasStock(), cargarProductos(), actualizarEstadisticasInicio()]);
    } catch (err) {
        mostrarToast(err.message, 'error');
    }
}

/* ================= UTILIDADES ================= */
function abrirConfirmacion(mensaje, onConfirm) {
    document.getElementById('confirm-modal-text').textContent = mensaje;
    const btn = document.getElementById('confirm-modal-btn');
    btn.onclick = async () => {
        cerrarModalConfirmacion();
        await onConfirm();
    };
    document.getElementById('confirm-modal').classList.remove('hidden');
}

function cerrarModalConfirmacion() {
    document.getElementById('confirm-modal').classList.add('hidden');
}

function mostrarToast(mensaje, tipo = 'info') {
    const cont = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${tipo === 'error' ? 'toast-error' : tipo === 'success' ? 'toast-success' : ''}`;
    toast.textContent = mensaje;
    cont.appendChild(toast);
    setTimeout(() => toast.remove(), 3800);
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function escapeAttr(text) {
    return escapeHtml(text).replace(/'/g, '&#39;');
}

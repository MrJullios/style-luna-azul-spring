/*
 * Style Luna Azul - Interfaz web del módulo de clientes y citas.
 * Consume la API REST de Spring Boot con fetch() y muestra los errores
 * de validación que devuelve el servidor debajo de cada campo.
 * Los datos se insertan con textContent para evitar inyección de HTML.
 */
'use strict';

const API_CLIENTES = '/api/clientes';
const API_CITAS = '/api/citas';

const estadoApp = { clientes: [], servicios: [] };

/* ----------------------- Utilidades generales ----------------------- */

/** Atajo para document.getElementById. */
const $ = (id) => document.getElementById(id);

/** Muestra un mensaje general de éxito o de error en la parte superior. */
function mostrarMensaje(texto, esError = false) {
    const caja = $('mensaje');
    caja.textContent = texto;
    caja.className = 'mensaje ' + (esError ? 'fallo' : 'exito');
    clearTimeout(mostrarMensaje.temporizador);
    mostrarMensaje.temporizador = setTimeout(() => caja.classList.add('oculto'), 7000);
}

/** Borra los mensajes de error de los campos de un formulario. */
function limpiarErrores(formulario) {
    formulario.querySelectorAll('.error').forEach((e) => { e.textContent = ''; });
    formulario.querySelectorAll('.invalido').forEach((e) => e.classList.remove('invalido'));
}

/** Escribe los errores por campo que devolvió el servidor. */
function pintarErrores(formulario, errores) {
    Object.entries(errores || {}).forEach(([campo, texto]) => {
        const destino = formulario.querySelector(`.error[data-campo="${campo}"]`);
        if (destino) {
            destino.textContent = texto;
            const control = destino.parentElement.querySelector('input, select, textarea');
            if (control) control.classList.add('invalido');
        }
    });
}

/**
 * Envía una petición a la API y devuelve el JSON.
 * Si la respuesta no es exitosa lanza un error con el cuerpo recibido.
 */
async function pedir(url, opciones = {}) {
    const respuesta = await fetch(url, {
        headers: { 'Content-Type': 'application/json' },
        ...opciones
    });
    const cuerpo = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) {
        const error = new Error(cuerpo.mensaje || `Error HTTP ${respuesta.status}`);
        error.errores = cuerpo.errores;
        error.estado = respuesta.status;
        throw error;
    }
    return cuerpo;
}

/** Crea una celda de tabla con texto plano. */
function celda(texto) {
    const td = document.createElement('td');
    td.textContent = texto ?? '';
    return td;
}

/** Crea una etiqueta de color para estados. */
function etiqueta(texto, clase) {
    const span = document.createElement('span');
    span.className = 'etiqueta ' + clase;
    span.textContent = texto;
    return span;
}

/** Crea un botón pequeño para las acciones de la tabla. */
function botonAccion(texto, clase, accion) {
    const boton = document.createElement('button');
    boton.type = 'button';
    boton.className = 'boton mini ' + clase;
    boton.textContent = texto;
    boton.addEventListener('click', accion);
    return boton;
}

/** Fila que se muestra cuando una tabla no tiene datos. */
function filaVacia(columnas, texto) {
    const tr = document.createElement('tr');
    const td = celda(texto);
    td.colSpan = columnas;
    td.className = 'vacio';
    tr.appendChild(td);
    return tr;
}

const formatoPesos = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
const textoEstado = (estado) => estado.charAt(0) + estado.slice(1).toLowerCase();

/* ----------------------------- Pestañas ----------------------------- */

document.querySelectorAll('.pestana').forEach((pestana) => {
    pestana.addEventListener('click', () => {
        document.querySelectorAll('.pestana').forEach((p) => p.classList.remove('activa'));
        document.querySelectorAll('.seccion').forEach((s) => s.classList.add('oculto'));
        pestana.classList.add('activa');
        $(pestana.dataset.seccion).classList.remove('oculto');
    });
});

/* ----------------------------- Clientes ----------------------------- */

const formCliente = $('form-cliente');

/** Consulta los clientes (con búsqueda opcional) y llena la tabla. */
async function cargarClientes(buscar = '') {
    const url = buscar ? `${API_CLIENTES}?buscar=${encodeURIComponent(buscar)}` : API_CLIENTES;
    try {
        const clientes = await pedir(url);
        if (!buscar) {
            estadoApp.clientes = clientes;
            llenarSelectClientes();
        }
        pintarTablaClientes(clientes, buscar);
    } catch (error) {
        mostrarMensaje('No fue posible consultar los clientes: ' + error.message, true);
    }
}

function pintarTablaClientes(clientes, buscar) {
    const cuerpo = $('tabla-clientes');
    cuerpo.replaceChildren();
    if (clientes.length === 0) {
        cuerpo.appendChild(filaVacia(8, buscar ? `No hay clientes que coincidan con "${buscar}".` : 'No hay clientes registrados.'));
        return;
    }
    clientes.forEach((cliente) => {
        const tr = document.createElement('tr');
        tr.append(
            celda(cliente.id),
            celda(cliente.documento),
            celda(cliente.nombre),
            celda(cliente.correo),
            celda(cliente.telefono),
            celda(cliente.fechaNacimiento)
        );
        const tdEstado = document.createElement('td');
        tdEstado.appendChild(cliente.activo ? etiqueta('Activo', 'activo') : etiqueta('Inactivo', 'inactivo'));
        const tdAcciones = document.createElement('td');
        tdAcciones.className = 'acciones-celda';
        tdAcciones.append(
            botonAccion('Editar', '', () => editarCliente(cliente)),
            botonAccion('Eliminar', 'peligro', () => eliminarCliente(cliente))
        );
        tr.append(tdEstado, tdAcciones);
        cuerpo.appendChild(tr);
    });
}

/** Pasa los datos de un cliente al formulario para editarlo. */
function editarCliente(cliente) {
    limpiarErrores(formCliente);
    $('cliente-id').value = cliente.id;
    $('cliente-documento').value = cliente.documento ?? '';
    $('cliente-nombre').value = cliente.nombre ?? '';
    $('cliente-correo').value = cliente.correo ?? '';
    $('cliente-telefono').value = cliente.telefono ?? '';
    $('cliente-fecha').value = cliente.fechaNacimiento ?? '';
    $('cliente-activo').checked = Boolean(cliente.activo);
    $('titulo-form-cliente').textContent = `Editar cliente #${cliente.id}`;
    $('btn-guardar-cliente').textContent = 'Actualizar cliente';
    formCliente.scrollIntoView({ behavior: 'smooth' });
}

function reiniciarFormCliente() {
    formCliente.reset();
    limpiarErrores(formCliente);
    $('cliente-id').value = '';
    $('titulo-form-cliente').textContent = 'Registrar cliente';
    $('btn-guardar-cliente').textContent = 'Guardar cliente';
}

/** Registra o actualiza un cliente según haya un id en el formulario. */
formCliente.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    limpiarErrores(formCliente);
    const id = $('cliente-id').value;
    const datos = {
        documento: $('cliente-documento').value,
        nombre: $('cliente-nombre').value,
        correo: $('cliente-correo').value,
        telefono: $('cliente-telefono').value,
        fechaNacimiento: $('cliente-fecha').value || null,
        activo: $('cliente-activo').checked
    };
    try {
        const guardado = await pedir(id ? `${API_CLIENTES}/${id}` : API_CLIENTES, {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(datos)
        });
        mostrarMensaje(id ? `Cliente "${guardado.nombre}" actualizado correctamente.` : `Cliente "${guardado.nombre}" registrado con el id ${guardado.id}.`);
        reiniciarFormCliente();
        await cargarClientes();
        await cargarCitas();
    } catch (error) {
        pintarErrores(formCliente, error.errores);
        mostrarMensaje(error.message, true);
    }
});

async function eliminarCliente(cliente) {
    if (!confirm(`¿Desea eliminar al cliente "${cliente.nombre}"?`)) return;
    try {
        const respuesta = await pedir(`${API_CLIENTES}/${cliente.id}`, { method: 'DELETE' });
        mostrarMensaje(respuesta.mensaje);
        await cargarClientes();
    } catch (error) {
        mostrarMensaje(error.message, true);
    }
}

$('btn-cancelar-cliente').addEventListener('click', reiniciarFormCliente);
$('form-buscar-cliente').addEventListener('submit', (evento) => {
    evento.preventDefault();
    cargarClientes($('buscar-cliente').value.trim());
});

/* ------------------------------ Citas ------------------------------ */

const formCita = $('form-cita');

/** Llena los selectores de cliente del formulario y del filtro. */
function llenarSelectClientes() {
    const selectForm = $('cita-cliente');
    const selectFiltro = $('filtro-cliente');
    const valorForm = selectForm.value;
    const valorFiltro = selectFiltro.value;
    selectForm.replaceChildren(new Option('Seleccione un cliente', ''));
    selectFiltro.replaceChildren(new Option('Todos los clientes', ''));
    estadoApp.clientes.forEach((cliente) => {
        const texto = cliente.activo ? cliente.nombre : `${cliente.nombre} (inactivo)`;
        selectForm.appendChild(new Option(texto, cliente.id));
        selectFiltro.appendChild(new Option(cliente.nombre, cliente.id));
    });
    selectForm.value = valorForm;
    selectFiltro.value = valorFiltro;
}

/** Carga el catálogo de servicios desde la API. */
async function cargarServicios() {
    try {
        estadoApp.servicios = await pedir(`${API_CITAS}/servicios`);
        const select = $('cita-servicio');
        select.replaceChildren(new Option('Seleccione un servicio', ''));
        estadoApp.servicios.forEach((s) => select.appendChild(new Option(`${s.nombre} (${formatoPesos.format(s.precioBase)})`, s.codigo)));
    } catch (error) {
        mostrarMensaje('No fue posible cargar los servicios: ' + error.message, true);
    }
}

/** Al elegir un servicio se sugiere su precio base. */
$('cita-servicio').addEventListener('change', () => {
    const servicio = estadoApp.servicios.find((s) => s.codigo === $('cita-servicio').value);
    if (servicio) $('cita-precio').value = servicio.precioBase;
});

/** Contador de caracteres de las observaciones. */
$('cita-observaciones').addEventListener('input', actualizarContador);
function actualizarContador() {
    const largo = $('cita-observaciones').value.length;
    $('contador-obs').textContent = `${largo}/250`;
}

/** Consulta las citas con los filtros seleccionados. */
async function cargarCitas() {
    const parametros = new URLSearchParams();
    if ($('filtro-fecha').value) parametros.set('fecha', $('filtro-fecha').value);
    if ($('filtro-estado').value) parametros.set('estado', $('filtro-estado').value);
    if ($('filtro-cliente').value) parametros.set('clienteId', $('filtro-cliente').value);
    const url = parametros.toString() ? `${API_CITAS}?${parametros}` : API_CITAS;
    try {
        pintarTablaCitas(await pedir(url), parametros.toString() !== '');
    } catch (error) {
        mostrarMensaje('No fue posible consultar las citas: ' + error.message, true);
    }
}

function pintarTablaCitas(citas, hayFiltros) {
    const cuerpo = $('tabla-citas');
    cuerpo.replaceChildren();
    if (citas.length === 0) {
        cuerpo.appendChild(filaVacia(9, hayFiltros ? 'No hay citas con los filtros seleccionados.' : 'No hay citas agendadas.'));
        return;
    }
    citas.forEach((cita) => {
        const tr = document.createElement('tr');
        tr.append(
            celda(cita.id),
            celda(cita.fecha),
            celda(String(cita.hora).slice(0, 5)),
            celda(cita.clienteNombre),
            celda(cita.servicioNombre),
            celda(formatoPesos.format(cita.precio))
        );
        const tdEstado = document.createElement('td');
        tdEstado.appendChild(etiqueta(textoEstado(cita.estado), cita.estado));
        const tdAcciones = document.createElement('td');
        tdAcciones.className = 'acciones-celda';
        tdAcciones.append(
            botonAccion('Editar', '', () => editarCita(cita)),
            botonAccion('Eliminar', 'peligro', () => eliminarCita(cita))
        );
        tr.append(tdEstado, celda(cita.observaciones), tdAcciones);
        cuerpo.appendChild(tr);
    });
}

function editarCita(cita) {
    limpiarErrores(formCita);
    $('cita-id').value = cita.id;
    $('cita-cliente').value = cita.clienteId;
    $('cita-servicio').value = cita.servicio;
    $('cita-precio').value = cita.precio;
    $('cita-fecha').value = cita.fecha;
    $('cita-hora').value = String(cita.hora).slice(0, 5);
    $('cita-estado').value = cita.estado;
    $('cita-observaciones').value = cita.observaciones ?? '';
    actualizarContador();
    $('titulo-form-cita').textContent = `Editar cita #${cita.id}`;
    $('btn-guardar-cita').textContent = 'Actualizar cita';
    formCita.scrollIntoView({ behavior: 'smooth' });
}

function reiniciarFormCita() {
    formCita.reset();
    limpiarErrores(formCita);
    $('cita-id').value = '';
    actualizarContador();
    $('titulo-form-cita').textContent = 'Agendar cita';
    $('btn-guardar-cita').textContent = 'Agendar cita';
}

/** Agenda o actualiza una cita. */
formCita.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    limpiarErrores(formCita);

    // Validación en el navegador: el precio debe ser numérico antes de enviarlo.
    const precioTexto = $('cita-precio').value.trim().replace(',', '.');
    if (precioTexto && !/^-?\d+(\.\d+)?$/.test(precioTexto)) {
        pintarErrores(formCita, { precio: 'El precio debe ser un número, sin letras ni símbolos ($, puntos de mil).' });
        mostrarMensaje('Hay datos no válidos. Revise los campos marcados.', true);
        return;
    }

    const id = $('cita-id').value;
    const hora = $('cita-hora').value;
    const datos = {
        clienteId: $('cita-cliente').value ? Number($('cita-cliente').value) : null,
        servicio: $('cita-servicio').value || null,
        precio: precioTexto ? Number(precioTexto) : null,
        fecha: $('cita-fecha').value || null,
        hora: hora || null,
        estado: $('cita-estado').value,
        observaciones: $('cita-observaciones').value
    };
    try {
        const guardada = await pedir(id ? `${API_CITAS}/${id}` : API_CITAS, {
            method: id ? 'PUT' : 'POST',
            body: JSON.stringify(datos)
        });
        mostrarMensaje(id
            ? `Cita #${guardada.id} actualizada correctamente.`
            : `Cita #${guardada.id} agendada para ${guardada.clienteNombre} el ${guardada.fecha} a las ${String(guardada.hora).slice(0, 5)}.`);
        reiniciarFormCita();
        await cargarCitas();
    } catch (error) {
        pintarErrores(formCita, error.errores);
        mostrarMensaje(error.message, true);
    }
});

async function eliminarCita(cita) {
    if (!confirm(`¿Desea eliminar la cita #${cita.id} de ${cita.clienteNombre}?`)) return;
    try {
        const respuesta = await pedir(`${API_CITAS}/${cita.id}`, { method: 'DELETE' });
        mostrarMensaje(respuesta.mensaje);
        await cargarCitas();
    } catch (error) {
        mostrarMensaje(error.message, true);
    }
}

$('btn-cancelar-cita').addEventListener('click', reiniciarFormCita);
$('form-filtrar-citas').addEventListener('submit', (evento) => {
    evento.preventDefault();
    cargarCitas();
});
$('btn-quitar-filtros').addEventListener('click', () => {
    $('filtro-fecha').value = '';
    $('filtro-estado').value = '';
    $('filtro-cliente').value = '';
    cargarCitas();
});

/* --------------------------- Inicio --------------------------- */
(async function iniciar() {
    await Promise.all([cargarClientes(), cargarServicios()]);
    await cargarCitas();
})();

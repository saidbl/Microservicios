const API_CUENTAS = "/api/cuentas";
const API_HEALTH = "/api/health";
const API_ESTADO_SERVICIOS = "/api/estado-servicios";
const API_MOVIMIENTOS = "/api/movimientos";
const API_NOTIFICACIONES = "/api/notificaciones";
const CLAVE_CUENTAS_LOCAL = "banco-ipn-cuentas-v1";

const formularioCrear = document.getElementById("form-crear-cuenta");
const formularioDeposito = document.getElementById("form-deposito");
const formularioRetiro = document.getElementById("form-retiro");
const formulariosOperacion = [formularioCrear, formularioDeposito, formularioRetiro];

const tablaCuentas = document.getElementById("tabla-cuentas");
const totalCuentas = document.getElementById("total-cuentas");
const saldoTotal = document.getElementById("saldo-total");
const botonActualizar = document.getElementById("boton-actualizar");
const botonInstalar = document.getElementById("boton-instalar");

const indicadorServidor = document.getElementById("indicador-servidor");
const textoServidor = document.getElementById("texto-servidor");
const bannerConexion = document.getElementById("banner-conexion");
const estadoPwa = document.getElementById("estado-pwa");
const fuenteDatos = document.getElementById("fuente-datos");
const notificacion = document.getElementById("notificacion");
const estadoCuentas = document.getElementById("estado-cuentas");
const estadoMovimientos = document.getElementById("estado-movimientos");
const estadoNotificaciones = document.getElementById("estado-notificaciones");
const formularioActividad = document.getElementById("form-actividad");
const cuentaActividad = document.getElementById("cuenta-actividad");
const tablaMovimientos = document.getElementById("tabla-movimientos");
const listaNotificaciones = document.getElementById("lista-notificaciones");

let eventoInstalacion = null;
let servidorDisponible = false;

function formatearMoneda(valor) {
    return new Intl.NumberFormat("es-MX", {
        style: "currency",
        currency: "MXN"
    }).format(Number(valor) || 0);
}

function formatearFecha(fecha) {
    if (!fecha) {
        return "Sin fecha";
    }

    return new Intl.DateTimeFormat("es-MX", {
        dateStyle: "medium",
        timeStyle: "short"
    }).format(new Date(fecha));
}

function escaparHTML(texto) {
    const elemento = document.createElement("div");
    elemento.textContent = texto ?? "";
    return elemento.innerHTML;
}

function mostrarNotificacion(mensaje, tipo = "exito") {
    notificacion.textContent = mensaje;
    notificacion.className = `notificacion visible ${tipo}`;
    window.clearTimeout(mostrarNotificacion.temporizador);
    mostrarNotificacion.temporizador = window.setTimeout(() => {
        notificacion.className = "notificacion";
    }, 3800);
}

function guardarCuentasLocalmente(cuentas) {
    localStorage.setItem(CLAVE_CUENTAS_LOCAL, JSON.stringify({
        guardadoEn: new Date().toISOString(),
        cuentas
    }));
}

function obtenerCuentasLocales() {
    try {
        const copia = JSON.parse(localStorage.getItem(CLAVE_CUENTAS_LOCAL));
        return copia && Array.isArray(copia.cuentas) ? copia : null;
    } catch {
        return null;
    }
}

function configurarControlesSegunConexion() {
    const operacionesPermitidas = navigator.onLine && servidorDisponible;

    formulariosOperacion.forEach(formulario => {
        formulario.querySelectorAll("input, button").forEach(control => {
            control.disabled = !operacionesPermitidas;
        });
    });

    bannerConexion.hidden = operacionesPermitidas;

    if (!navigator.onLine) {
        bannerConexion.innerHTML = "<strong>Modo sin conexión.</strong> Puedes consultar la última información guardada, pero las operaciones bancarias están deshabilitadas.";
    } else if (!servidorDisponible) {
        bannerConexion.innerHTML = "<strong>Servidor no disponible.</strong> La aplicación está abierta, pero las operaciones bancarias permanecen deshabilitadas.";
    }
}

async function realizarPeticion(url, opciones = {}) {
    const configuracion = {
        cache: "no-store",
        ...opciones,
        headers: {
            ...(opciones.body ? { "Content-Type": "application/json" } : {}),
            ...opciones.headers
        }
    };

    const respuesta = await fetch(url, configuracion);
    const texto = await respuesta.text();
    let datos = null;

    if (texto) {
        try {
            datos = JSON.parse(texto);
        } catch {
            datos = { message: texto };
        }
    }

    if (!respuesta.ok) {
        const mensaje = datos?.message || datos?.error || `La operación falló con código ${respuesta.status}`;
        throw new Error(mensaje);
    }

    return datos;
}

function actualizarPunto(elemento, status) {
    elemento.className = `micro-punto ${status === "UP" ? "up" : "down"}`;
}

async function comprobarMicroservicios() {
    try {
        const estado = await realizarPeticion(API_ESTADO_SERVICIOS);
        actualizarPunto(estadoCuentas, estado.cuentas?.status);
        actualizarPunto(estadoMovimientos, estado.movimientos?.status);
        actualizarPunto(estadoNotificaciones, estado.notificaciones?.status);
    } catch {
        [estadoCuentas, estadoMovimientos, estadoNotificaciones].forEach(
            elemento => elemento.className = "micro-punto down"
        );
    }
}

async function comprobarServidor() {
    if (!navigator.onLine) {
        servidorDisponible = false;
        indicadorServidor.className = "indicador inactivo";
        textoServidor.textContent = "Modo sin conexión";
        configurarControlesSegunConexion();
        return false;
    }

    try {
        await realizarPeticion(API_HEALTH);
        servidorDisponible = true;
        indicadorServidor.className = "indicador activo";
        textoServidor.textContent = "Servidor disponible";
    } catch {
        servidorDisponible = false;
        indicadorServidor.className = "indicador inactivo";
        textoServidor.textContent = "Servidor no disponible";
    }

    configurarControlesSegunConexion();
    return servidorDisponible;
}

function renderizarCuentas(cuentas, origen = "servidor") {
    totalCuentas.textContent = cuentas.length;
    const total = cuentas.reduce((acumulado, cuenta) => acumulado + Number(cuenta.saldo), 0);
    saldoTotal.textContent = formatearMoneda(total);

    if (origen === "local") {
        fuenteDatos.textContent = "Última copia local";
        fuenteDatos.className = "fuente-datos local";
    } else {
        fuenteDatos.textContent = "Datos en línea";
        fuenteDatos.className = "fuente-datos";
    }

    if (cuentas.length === 0) {
        tablaCuentas.innerHTML = `
            <tr>
                <td colspan="5" class="tabla-vacia">Todavía no hay cuentas registradas.</td>
            </tr>
        `;
        return;
    }

    tablaCuentas.innerHTML = cuentas.map(cuenta => `
        <tr>
            <td>#${cuenta.id}</td>
            <td>${escaparHTML(cuenta.titular)}</td>
            <td class="saldo">${formatearMoneda(cuenta.saldo)}</td>
            <td>${formatearFecha(cuenta.fechaCreacion)}</td>
            <td>
                <button
                    type="button"
                    class="boton boton-usar"
                    onclick="seleccionarCuenta(${cuenta.id})"
                    ${navigator.onLine && servidorDisponible ? "" : "disabled"}
                >
                    Usar cuenta
                </button>
            </td>
        </tr>
    `).join("");
}

async function cargarCuentas() {
    botonActualizar.disabled = true;
    tablaCuentas.innerHTML = `
        <tr>
            <td colspan="5" class="tabla-vacia">Cargando cuentas...</td>
        </tr>
    `;

    try {
        if (!navigator.onLine) {
            throw new Error("Sin conexión");
        }

        const cuentas = await realizarPeticion(API_CUENTAS);
        guardarCuentasLocalmente(cuentas);
        renderizarCuentas(cuentas, "servidor");
    } catch (error) {
        const copia = obtenerCuentasLocales();

        if (copia) {
            renderizarCuentas(copia.cuentas, "local");
            mostrarNotificacion("Se muestra la última copia guardada en este dispositivo.", "aviso");
        } else {
            totalCuentas.textContent = "0";
            saldoTotal.textContent = formatearMoneda(0);
            fuenteDatos.textContent = "Sin datos guardados";
            fuenteDatos.className = "fuente-datos local";
            tablaCuentas.innerHTML = `
                <tr>
                    <td colspan="5" class="tabla-vacia">No hay una copia local disponible.</td>
                </tr>
            `;
            mostrarNotificacion(error.message, "error");
        }
    } finally {
        botonActualizar.disabled = false;
    }
}

function seleccionarCuenta(id) {
    if (!navigator.onLine || !servidorDisponible) {
        mostrarNotificacion("La cuenta puede consultarse, pero las operaciones requieren conexión.", "aviso");
        return;
    }

    document.getElementById("cuenta-deposito").value = id;
    document.getElementById("cuenta-retiro").value = id;
    cuentaActividad.value = id;
    mostrarNotificacion(`La cuenta ${id} fue seleccionada para las operaciones.`, "exito");
    window.scrollTo({ top: 250, behavior: "smooth" });
}

async function ejecutarOperacion(operacion) {
    if (!navigator.onLine || !servidorDisponible) {
        mostrarNotificacion("Esta operación requiere conexión con el servidor.", "error");
        return null;
    }
    return operacion();
}

formularioCrear.addEventListener("submit", async evento => {
    evento.preventDefault();
    const titular = document.getElementById("titular").value.trim();

    await ejecutarOperacion(async () => {
        try {
            const cuenta = await realizarPeticion(API_CUENTAS, {
                method: "POST",
                body: JSON.stringify({ titular })
            });
            formularioCrear.reset();
            mostrarNotificacion(`Cuenta ${cuenta.id} creada correctamente.`, "exito");
            await cargarCuentas();
            cuentaActividad.value = cuenta.id;
            await cargarActividad(cuenta.id);
        } catch (error) {
            mostrarNotificacion(error.message, "error");
        }
    });
});

formularioDeposito.addEventListener("submit", async evento => {
    evento.preventDefault();
    const id = document.getElementById("cuenta-deposito").value;
    const monto = Number(document.getElementById("monto-deposito").value);

    await ejecutarOperacion(async () => {
        try {
            const cuenta = await realizarPeticion(`${API_CUENTAS}/${id}/depositos`, {
                method: "POST",
                body: JSON.stringify({ monto })
            });
            formularioDeposito.reset();
            mostrarNotificacion(`Depósito realizado. Nuevo saldo: ${formatearMoneda(cuenta.saldo)}`, "exito");
            await cargarCuentas();
            cuentaActividad.value = cuenta.id;
            await cargarActividad(cuenta.id);
        } catch (error) {
            mostrarNotificacion(error.message, "error");
        }
    });
});

formularioRetiro.addEventListener("submit", async evento => {
    evento.preventDefault();
    const id = document.getElementById("cuenta-retiro").value;
    const monto = Number(document.getElementById("monto-retiro").value);

    await ejecutarOperacion(async () => {
        try {
            const cuenta = await realizarPeticion(`${API_CUENTAS}/${id}/retiros`, {
                method: "POST",
                body: JSON.stringify({ monto })
            });
            formularioRetiro.reset();
            mostrarNotificacion(`Retiro realizado. Nuevo saldo: ${formatearMoneda(cuenta.saldo)}`, "exito");
            await cargarCuentas();
            cuentaActividad.value = cuenta.id;
            await cargarActividad(cuenta.id);
        } catch (error) {
            mostrarNotificacion(error.message, "error");
        }
    });
});

async function cargarActividad(id) {
    if (!id) return;

    tablaMovimientos.innerHTML = `<tr><td colspan="4" class="tabla-vacia">Cargando...</td></tr>`;
    listaNotificaciones.innerHTML = `<p class="tabla-vacia">Cargando...</p>`;

    try {
        const [movimientos, notificaciones] = await Promise.all([
            realizarPeticion(`${API_MOVIMIENTOS}/cuenta/${id}`),
            realizarPeticion(`${API_NOTIFICACIONES}/cuenta/${id}`)
        ]);

        tablaMovimientos.innerHTML = movimientos.length
            ? movimientos.map(movimiento => `
                <tr>
                    <td>${escaparHTML(movimiento.tipo)}</td>
                    <td>${formatearMoneda(movimiento.monto)}</td>
                    <td>${formatearMoneda(movimiento.saldoNuevo)}</td>
                    <td>${formatearFecha(movimiento.fecha)}</td>
                </tr>`).join("")
            : `<tr><td colspan="4" class="tabla-vacia">No hay movimientos.</td></tr>`;

        listaNotificaciones.innerHTML = notificaciones.length
            ? notificaciones.map(item => `
                <article class="notificacion-item">
                    <strong>${escaparHTML(item.evento)}</strong>
                    <p>${escaparHTML(item.mensaje)}</p>
                    <small>${formatearFecha(item.fecha)}</small>
                </article>`).join("")
            : `<p class="tabla-vacia">No hay notificaciones.</p>`;
    } catch (error) {
        tablaMovimientos.innerHTML = `<tr><td colspan="4" class="tabla-vacia">No se pudo consultar.</td></tr>`;
        listaNotificaciones.innerHTML = `<p class="tabla-vacia">No se pudo consultar.</p>`;
        mostrarNotificacion(error.message, "error");
    }
}

formularioActividad.addEventListener("submit", async evento => {
    evento.preventDefault();
    await cargarActividad(cuentaActividad.value);
});

botonActualizar.addEventListener("click", async () => {
    await comprobarServidor();
    await comprobarMicroservicios();
    await cargarCuentas();
});

window.addEventListener("online", async () => {
    mostrarNotificacion("La conexión se restableció.", "exito");
    await comprobarServidor();
    await comprobarMicroservicios();
    await cargarCuentas();
});

window.addEventListener("offline", () => {
    servidorDisponible = false;
    indicadorServidor.className = "indicador inactivo";
    textoServidor.textContent = "Modo sin conexión";
    configurarControlesSegunConexion();
    cargarCuentas();
});

window.addEventListener("beforeinstallprompt", evento => {
    evento.preventDefault();
    eventoInstalacion = evento;
    botonInstalar.hidden = false;
});

botonInstalar.addEventListener("click", async () => {
    if (!eventoInstalacion) {
        mostrarNotificacion("La aplicación ya está instalada o el navegador no mostró la instalación.", "aviso");
        return;
    }

    eventoInstalacion.prompt();
    const resultado = await eventoInstalacion.userChoice;
    eventoInstalacion = null;
    botonInstalar.hidden = true;

    if (resultado.outcome === "accepted") {
        mostrarNotificacion("Banco IPN se instaló correctamente.", "exito");
    }
});

window.addEventListener("appinstalled", () => {
    eventoInstalacion = null;
    botonInstalar.hidden = true;
    estadoPwa.textContent = "Aplicación instalada y lista para trabajar";
});

async function registrarServiceWorker() {
    if (!("serviceWorker" in navigator)) {
        estadoPwa.textContent = "El navegador no admite service workers";
        return;
    }

    try {
        const registro = await navigator.serviceWorker.register("/service-worker.js", { scope: "/" });
        await navigator.serviceWorker.ready;
        estadoPwa.textContent = "Interfaz disponible sin conexión";
        console.info("Service worker activo:", registro.scope);
    } catch (error) {
        estadoPwa.textContent = "No se pudo activar el modo PWA";
        console.error("Error al registrar el service worker:", error);
    }
}

async function iniciarAplicacion() {
    await registrarServiceWorker();
    await comprobarServidor();
    await comprobarMicroservicios();
    await cargarCuentas();
}

window.seleccionarCuenta = seleccionarCuenta;
iniciarAplicacion();

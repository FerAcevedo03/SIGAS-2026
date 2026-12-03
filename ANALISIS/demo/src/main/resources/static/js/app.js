let tamanoFuenteActual = parseInt(localStorage.getItem("sigasFontSize")) || 100;

document.addEventListener("DOMContentLoaded", function () {
    // Aplicar preferencias de accesibilidad guardadas
    document.documentElement.style.fontSize = tamanoFuenteActual + "%";
    if (localStorage.getItem("sigasHighContrast") === "true") {
        document.body.classList.add("high-contrast");
    }

    // Inyectar botón flotante de accesibilidad en todas las vistas
    crearWidgetAccesibilidad();

    // Mostrar modal de confirmación si se registró una solicitud
    if (typeof codigoGenerado !== "undefined" && codigoGenerado !== null && codigoGenerado !== "") {
        var modalElement = document.getElementById("modalConfirmacion");
        if (modalElement) {
            var modalInstancia = new bootstrap.Modal(modalElement, {
                backdrop: "static",
                keyboard: false
            });
            modalInstancia.show();
        }
    }
});

function crearWidgetAccesibilidad() {
    if (document.getElementById("a11yWidget")) return;

    const widget = document.createElement("div");
    widget.id = "a11yWidget";
    widget.className = "a11y-widget";
    widget.innerHTML = `
        <div id="a11yMenu" class="a11y-menu" role="dialog" aria-label="Opciones de accesibilidad">
            <div class="a11y-menu-title">Accesibilidad SIGAS</div>
            <div class="d-grid gap-2">
                <div class="btn-group" role="group" aria-label="Tamaño de texto">
                    <button type="button" class="btn btn-sm btn-outline-secondary" onclick="cambiarTamanoTexto(-1)">A- Menos</button>
                    <button type="button" class="btn btn-sm btn-outline-secondary" onclick="cambiarTamanoTexto(1)">A+ Más</button>
                </div>
                <button type="button" class="btn btn-sm btn-outline-dark" onclick="toggleContraste()">◐ Alto Contraste</button>
                <button type="button" class="btn btn-sm btn-outline-primary" id="btnLeer" onclick="leerPagina()">🔊 Leer página</button>
                <button type="button" class="btn btn-sm btn-outline-secondary" onclick="restablecerAccesibilidad()">↺ Restablecer</button>
            </div>
        </div>
        <button type="button" id="a11yToggle" class="a11y-toggle" aria-expanded="false" aria-controls="a11yMenu" aria-label="Abrir menú de accesibilidad">
            <span>♿</span> <span>Accesibilidad</span>
        </button>
    `;
    document.body.appendChild(widget);

    const toggleBtn = document.getElementById("a11yToggle");
    const menu = document.getElementById("a11yMenu");

    toggleBtn.addEventListener("click", function (e) {
        e.stopPropagation();
        const abierto = menu.classList.toggle("open");
        toggleBtn.setAttribute("aria-expanded", abierto);
    });

    document.addEventListener("click", function (e) {
        if (!widget.contains(e.target)) {
            menu.classList.remove("open");
            toggleBtn.setAttribute("aria-expanded", "false");
        }
    });
}

function copiarCodigo() {
    var codigoText = document.getElementById("codigoGeneradoTexto").innerText;
    navigator.clipboard.writeText(codigoText).then(function () {
        var btn = document.getElementById("btnCopiar");
        btn.innerHTML = "<span class='me-1'>✅</span> ¡Copiado!";
        btn.classList.replace("btn-outline-secondary", "btn-success");
        btn.classList.add("text-white");

        setTimeout(function () {
            btn.innerHTML = "<span class='me-1'>📋</span> Copiar";
            btn.classList.replace("btn-success", "btn-outline-secondary");
            btn.classList.remove("text-white");
        }, 2000);
    });
}

function abrirModalAtencion(boton) {
    document.getElementById("modalIdSolicitud").value = boton.getAttribute("data-id");
    document.getElementById("modalCodigoTitulo").innerText = boton.getAttribute("data-codigo");

    var area = boton.getAttribute("data-area");
    if (area) {
        document.getElementById("modalArea").value = area;
    }
}

function cambiarTamanoTexto(cambio) {
    tamanoFuenteActual = Math.min(130, Math.max(90, tamanoFuenteActual + cambio * 10));
    document.documentElement.style.fontSize = tamanoFuenteActual + "%";
    localStorage.setItem("sigasFontSize", tamanoFuenteActual);
}

function toggleContraste() {
    document.body.classList.toggle("high-contrast");
    localStorage.setItem("sigasHighContrast", document.body.classList.contains("high-contrast"));
}

function restablecerAccesibilidad() {
    tamanoFuenteActual = 100;
    document.documentElement.style.fontSize = "100%";
    document.body.classList.remove("high-contrast");
    localStorage.removeItem("sigasFontSize");
    localStorage.removeItem("sigasHighContrast");
    if ("speechSynthesis" in window && window.speechSynthesis.speaking) {
        window.speechSynthesis.cancel();
        var btn = document.getElementById("btnLeer");
        if (btn) btn.innerText = "🔊 Leer página";
    }
}

function leerPagina() {
    if (!("speechSynthesis" in window)) return;

    var btn = document.getElementById("btnLeer");
    if (window.speechSynthesis.speaking) {
        window.speechSynthesis.cancel();
        btn.innerText = "🔊 Leer página";
        return;
    }

    var contenedor = document.getElementById("contenidoPrincipal");
    var texto = contenedor ? contenedor.innerText : document.body.innerText;
    var voz = new SpeechSynthesisUtterance(texto);
    voz.lang = "es-PE";
    voz.onend = function () {
        btn.innerText = "🔊 Leer página";
    };

    btn.innerText = "⏹ Detener lectura";
    window.speechSynthesis.speak(voz);
}
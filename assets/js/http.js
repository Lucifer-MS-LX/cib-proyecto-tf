(function (global) {
    "use strict";

    function getMeta(name) {
        const el = document.querySelector(`meta[name="${name}"]`);
        return el ? (el.getAttribute("content") || "") : "";
    }

    async function apiFetch(rutaRelativa, options = {}) {
        const ctx = getMeta("context-path");
        const csrf = getMeta("csrf-token");

        const headers = Object.assign(
            {
                "Accept": "application/json",
                "X-Requested-With": "XMLHttpRequest"
            },
            options.headers || {}
        );

        const method = (options.method || "GET").toUpperCase();
        if (method !== "GET" && method !== "HEAD" && csrf) {
            headers["X-CSRF-Token"] = csrf;
        }

        const resp = await fetch(`${ctx}${rutaRelativa}`, Object.assign({}, options, { headers }));

        if (resp.status === 401) {
            window.location.href = `${ctx}/LoginServlet?expired=1`;
            throw new Error("Sesion no valida o expirada.");
        }

        const payload = await resp.json().catch(() => ({
            ok: false,
            error: "Respuesta JSON no valida del servidor."
        }));

        if (resp.status === 403) {
            throw new Error(payload.error || "No cuenta con permisos para realizar esta solicitud (HTTP 403).");
        }

        if (!resp.ok || payload.ok === false) {
            throw new Error(payload.error || `Error HTTP ${resp.status}`);
        }

        return payload;
    }

    global.AppHttp = { apiFetch, getMeta };
})(window);

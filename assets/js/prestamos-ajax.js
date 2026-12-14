(() => {
    "use strict";

    if (!window.AppHttp) {
        return;
    }

    function crearDebouncer(fn, esperaMs) {
        let timerId = null;
        return (...args) => {
            if (timerId !== null) {
                clearTimeout(timerId);
            }
            timerId = setTimeout(() => fn(...args), esperaMs);
        };
    }

    function mostrarEstado(contenedor, tipo, texto) {
        contenedor.replaceChildren();
        const div = document.createElement("div");
        div.className = "small px-2 py-2 rounded " + tipo;
        div.textContent = texto;
        contenedor.appendChild(div);
    }

    // -------------------------------------------------------------------------
    // 1. Busqueda dinamica AJAX de lectores elegibles (ACTIVO sin vencidos)
    // -------------------------------------------------------------------------
    const inputLector = document.getElementById("ajaxBuscarLector");
    const boxLector = document.getElementById("ajaxResultadosLector");
    const selectLector = document.getElementById("lectorId");
    const btnLimpiarLector = document.getElementById("btnLimpiarAjaxLector");

    if (inputLector && boxLector && selectLector) {
        let lectorSeq = 0;
        let lectorAbort = null;

        const buscarLectores = async (texto) => {
            const q = texto.trim();
            if (lectorAbort) {
                lectorAbort.abort();
            }
            if (q.length === 0) {
                boxLector.replaceChildren();
                boxLector.classList.add("d-none");
                return;
            }
            if (q.length > 100) {
                boxLector.classList.remove("d-none");
                mostrarEstado(boxLector, "bg-danger-subtle text-danger", "La busqueda no puede superar 100 caracteres.");
                return;
            }

            const reqSeq = ++lectorSeq;
            lectorAbort = new AbortController();
            boxLector.classList.remove("d-none");
            mostrarEstado(boxLector, "bg-light text-muted", "Buscando lectores elegibles...");

            try {
                const params = new URLSearchParams({ type: "buscarLectoresAjax", q });
                const payload = await window.AppHttp.apiFetch(`/PrestamoServlet?${params.toString()}`, {
                    signal: lectorAbort.signal
                });
                if (reqSeq !== lectorSeq) {
                    return;
                }

                const datos = Array.isArray(payload.data) ? payload.data : [];
                boxLector.replaceChildren();

                if (datos.length === 0) {
                    mostrarEstado(boxLector, "bg-light text-muted", "No se encontraron lectores activos elegibles para '" + q + "'.");
                    return;
                }

                const lista = document.createElement("div");
                lista.className = "list-group list-group-flush border rounded";

                datos.forEach((lec) => {
                    const btn = document.createElement("button");
                    btn.type = "button";
                    btn.className = "list-group-item list-group-item-action py-2 px-3 d-flex justify-content-between align-items-center gap-2";

                    const info = document.createElement("div");
                    const linea1 = document.createElement("div");
                    linea1.className = "fw-semibold small text-dark";
                    linea1.textContent = `${lec.codigo} — ${lec.nombreCompleto}`;

                    const linea2 = document.createElement("div");
                    linea2.className = "small text-muted";
                    linea2.textContent = `DNI: ${lec.dni} · ${lec.email}`;

                    info.appendChild(linea1);
                    info.appendChild(linea2);

                    const badge = document.createElement("span");
                    badge.className = "badge bg-primary-subtle text-primary";
                    badge.textContent = "Seleccionar";

                    btn.appendChild(info);
                    btn.appendChild(badge);

                    btn.addEventListener("click", () => {
                        let option = selectLector.querySelector(`option[value="${lec.id}"]`);
                        if (!option) {
                            option = document.createElement("option");
                            option.value = String(lec.id);
                            option.textContent = `${lec.codigo} — ${lec.nombreCompleto} (DNI: ${lec.dni})`;
                            selectLector.appendChild(option);
                        }
                        selectLector.value = String(lec.id);
                        selectLector.dispatchEvent(new Event("change", { bubbles: true }));
                        boxLector.replaceChildren();
                        mostrarEstado(boxLector, "bg-success-subtle text-success",
                            `Lector seleccionado: ${lec.codigo} — ${lec.nombreCompleto}`);
                    });

                    lista.appendChild(btn);
                });

                boxLector.appendChild(lista);
            } catch (err) {
                if (err && err.name === "AbortError") {
                    return;
                }
                if (reqSeq !== lectorSeq) {
                    return;
                }
                mostrarEstado(boxLector, "bg-danger-subtle text-danger", err.message || "Error al consultar lectores.");
            }
        };

        const buscarLectoresDebounced = crearDebouncer(buscarLectores, 250);
        inputLector.addEventListener("input", () => buscarLectoresDebounced(inputLector.value));

        if (btnLimpiarLector) {
            btnLimpiarLector.addEventListener("click", () => {
                if (lectorAbort) {
                    lectorAbort.abort();
                }
                inputLector.value = "";
                boxLector.replaceChildren();
                boxLector.classList.add("d-none");
            });
        }
    }

    // -------------------------------------------------------------------------
    // 2. Busqueda dinamica AJAX de libros disponibles (stock_disponible > 0)
    // -------------------------------------------------------------------------
    const inputLibro = document.getElementById("ajaxBuscarLibro");
    const boxLibro = document.getElementById("ajaxResultadosLibro");
    const selectLibro = document.getElementById("libroAgregarId");
    const formAgregar = document.getElementById("formAgregarLibro");
    const btnLimpiarLibro = document.getElementById("btnLimpiarAjaxLibro");

    if (inputLibro && boxLibro && selectLibro) {
        let libroSeq = 0;
        let libroAbort = null;

        const buscarLibros = async (texto) => {
            const q = texto.trim();
            if (libroAbort) {
                libroAbort.abort();
            }
            if (q.length === 0) {
                boxLibro.replaceChildren();
                boxLibro.classList.add("d-none");
                return;
            }
            if (q.length > 100) {
                boxLibro.classList.remove("d-none");
                mostrarEstado(boxLibro, "bg-danger-subtle text-danger", "La busqueda no puede superar 100 caracteres.");
                return;
            }

            const reqSeq = ++libroSeq;
            libroAbort = new AbortController();
            boxLibro.classList.remove("d-none");
            mostrarEstado(boxLibro, "bg-light text-muted", "Buscando libros disponibles...");

            try {
                const params = new URLSearchParams({ type: "buscarLibrosAjax", q });
                const payload = await window.AppHttp.apiFetch(`/PrestamoServlet?${params.toString()}`, {
                    signal: libroAbort.signal
                });
                if (reqSeq !== libroSeq) {
                    return;
                }

                const datos = Array.isArray(payload.data) ? payload.data : [];
                boxLibro.replaceChildren();

                if (datos.length === 0) {
                    mostrarEstado(boxLibro, "bg-light text-muted", "No se encontraron libros disponibles para '" + q + "'.");
                    return;
                }

                const limiteAlcanzado = selectLibro.disabled;
                const lista = document.createElement("div");
                lista.className = "list-group list-group-flush border rounded";

                datos.forEach((lib) => {
                    const item = document.createElement("div");
                    item.className = "list-group-item py-2 px-3 d-flex justify-content-between align-items-center gap-2";

                    const info = document.createElement("div");
                    const titulo = document.createElement("div");
                    titulo.className = "fw-semibold small text-dark";
                    titulo.textContent = lib.titulo;

                    const meta = document.createElement("div");
                    meta.className = "small text-muted";
                    meta.textContent = `ISBN: ${lib.isbn} · ${lib.autor} · ${lib.categoria} (Disp: ${lib.stockDisponible}/${lib.stockTotal})`;

                    info.appendChild(titulo);
                    info.appendChild(meta);

                    const acciones = document.createElement("div");
                    acciones.className = "d-flex align-items-center gap-1 flex-shrink-0";

                    const optExistente = selectLibro.querySelector(`option[value="${lib.id}"]`);
                    const yaEnDetalle = optExistente && optExistente.disabled;

                    const btnSel = document.createElement("button");
                    btnSel.type = "button";
                    btnSel.className = "btn btn-sm " + (yaEnDetalle ? "btn-outline-secondary" : "btn-outline-primary");
                    btnSel.disabled = Boolean(yaEnDetalle || limiteAlcanzado);
                    btnSel.textContent = yaEnDetalle ? "En detalle" : (limiteAlcanzado ? "Maximo" : "Seleccionar");

                    btnSel.addEventListener("click", () => {
                        let option = selectLibro.querySelector(`option[value="${lib.id}"]`);
                        if (!option) {
                            option = document.createElement("option");
                            option.value = String(lib.id);
                            option.textContent = `[${lib.isbn}] ${lib.titulo} — ${lib.autor} (Disp: ${lib.stockDisponible}/${lib.stockTotal})`;
                            selectLibro.appendChild(option);
                        }
                        selectLibro.value = String(lib.id);
                        selectLibro.focus();
                        boxLibro.replaceChildren();
                        mostrarEstado(boxLibro, "bg-success-subtle text-success",
                            `Libro seleccionado: ${lib.titulo}. Pulse 'Agregar' para incorporarlo al detalle.`);
                    });

                    acciones.appendChild(btnSel);
                    item.appendChild(info);
                    item.appendChild(acciones);
                    lista.appendChild(item);
                });

                boxLibro.appendChild(lista);
            } catch (err) {
                if (err && err.name === "AbortError") {
                    return;
                }
                if (reqSeq !== libroSeq) {
                    return;
                }
                mostrarEstado(boxLibro, "bg-danger-subtle text-danger", err.message || "Error al consultar libros.");
            }
        };

        const buscarLibrosDebounced = crearDebouncer(buscarLibros, 250);
        inputLibro.addEventListener("input", () => buscarLibrosDebounced(inputLibro.value));

        if (btnLimpiarLibro) {
            btnLimpiarLibro.addEventListener("click", () => {
                if (libroAbort) {
                    libroAbort.abort();
                }
                inputLibro.value = "";
                boxLibro.replaceChildren();
                boxLibro.classList.add("d-none");
            });
        }

        if (formAgregar) {
            formAgregar.addEventListener("submit", () => {
                if (libroAbort) {
                    libroAbort.abort();
                }
            });
        }
    }
})();

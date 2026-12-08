(() => {
    "use strict";

    // 1. Validacion HTML5 + Bootstrap 5.3 y bloqueo de doble envio en formularios
    document.querySelectorAll("form.needs-validation").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
                form.classList.add("was-validated");
                return;
            }
            form.classList.add("was-validated");
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn && !submitBtn.dataset.noLock) {
                submitBtn.disabled = true;
                const original = submitBtn.textContent.trim();
                submitBtn.dataset.originalText = original;
                submitBtn.textContent = "Procesando...";
            }
        });
    });

    // 2. Modal de confirmacion reutilizable para acciones POST con token CSRF
    const confirmModalEl = document.getElementById("modalConfirmacion");
    if (confirmModalEl) {
        const confirmForm = document.getElementById("formConfirmacion");
        const confirmFields = document.getElementById("confirmacionCamposDinamicos");
        const confirmTitle = document.getElementById("modalConfirmacionTitulo");
        const confirmMessage = document.getElementById("modalConfirmacionMensaje");
        const confirmBtn = document.getElementById("btnConfirmacionAceptar");

        document.querySelectorAll("[data-confirm-action]").forEach((trigger) => {
            trigger.addEventListener("click", () => {
                const action = trigger.getAttribute("data-confirm-action") || "";
                const title = trigger.getAttribute("data-confirm-title") || "Confirmar accion";
                const message = trigger.getAttribute("data-confirm-message") || "¿Desea continuar con esta operacion?";
                const btnText = trigger.getAttribute("data-confirm-btn") || "Confirmar";
                const btnClass = trigger.getAttribute("data-confirm-btn-class") || "btn-primary";
                const fieldsJson = trigger.getAttribute("data-confirm-fields") || "{}";

                confirmForm.setAttribute("action", action);
                confirmTitle.textContent = title;
                confirmMessage.textContent = message;
                confirmBtn.textContent = btnText;
                confirmBtn.className = "btn " + btnClass;
                confirmBtn.disabled = false;

                // Reconstruir campos ocultos de forma segura sin innerHTML
                while (confirmFields.firstChild) {
                    confirmFields.removeChild(confirmFields.firstChild);
                }

                try {
                    const fields = JSON.parse(fieldsJson);
                    Object.keys(fields).forEach((key) => {
                        const input = document.createElement("input");
                        input.type = "hidden";
                        input.name = key;
                        input.value = String(fields[key]);
                        confirmFields.appendChild(input);
                    });
                } catch (e) {
                    console.error("Error al leer campos de confirmacion:", e);
                }

                const modal = bootstrap.Modal.getOrCreateInstance(confirmModalEl);
                modal.show();
            });
        });

        confirmForm.addEventListener("submit", () => {
            confirmBtn.disabled = true;
            confirmBtn.textContent = "Procesando...";
        });
    }

    // 3. Mostrar/ocultar contraseña en pantalla de login
    document.querySelectorAll("[data-toggle-password]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-toggle-password");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const icon = btn.querySelector("i");
            const visible = input.type === "text";
            input.type = visible ? "password" : "text";
            if (icon) {
                icon.className = visible ? "bi bi-eye" : "bi bi-eye-slash";
            }
        });
    });

    // 4. Auto-ocultar alertas de exito despues de 5 segundos
    document.querySelectorAll(".alert-auto-dismiss").forEach((alertEl) => {
        setTimeout(() => {
            if (window.bootstrap && window.bootstrap.Alert) {
                const instance = bootstrap.Alert.getOrCreateInstance(alertEl);
                instance.close();
            }
        }, 5000);
    });
})();

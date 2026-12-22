const GRAPH_CONFIG = {
    rPx: 140
};

const PAGE_SIZE = 5;

function showError(errorBox, message) {
    errorBox.textContent = message;
    errorBox.classList.remove("hidden");
}

function clearError(errorBox) {
    errorBox.textContent = "";
    errorBox.classList.add("hidden");
}

function getContextPath() {
    const canvas = document.getElementById("areaCanvas");
    return canvas.dataset.contextPath || "";
}

function getSavedPointsFromTable() {
    return Array.from(document.querySelectorAll(".point-row")).map(row => ({
        x: Number(row.dataset.x),
        y: Number(row.dataset.y),
        r: Number(row.dataset.r),
        hit: row.dataset.hit === "true"
    }));
}

function getCheckedXValues() {
    return Array.from(document.querySelectorAll('input[name="x"]:checked'))
        .map(cb => cb.value);
}

function getActiveRadius() {
    const selected = document.querySelector('input[name="r"]:checked');
    return selected ? Number(selected.value) : null;
}

function drawGraph(canvas, activeR, points) {
    const ctx = canvas.getContext("2d");
    const cx = canvas.width / 2;
    const cy = canvas.height / 2;

    ctx.clearRect(0, 0, canvas.width, canvas.height);
    drawAreaShapes(ctx, cx, cy, GRAPH_CONFIG.rPx);
    drawAxes(ctx, canvas.width, canvas.height, cx, cy);
    drawTicksAndLabels(ctx, canvas.width, cx, cy, GRAPH_CONFIG.rPx, activeR);
    drawPoints(ctx, cx, cy, GRAPH_CONFIG.rPx, activeR, points);
}

function drawAreaShapes(ctx, cx, cy, rPx) {
    ctx.fillStyle = "rgba(47, 128, 237, 0.8)";
    drawTriangle(ctx, cx, cy, rPx);
    drawQuarterCircle(ctx, cx, cy, rPx);
    drawSquare(ctx, cx, cy, rPx);
}

function drawTriangle(ctx, cx, cy, rPx) {
    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.lineTo(cx + rPx, cy);
    ctx.lineTo(cx, cy - rPx / 2);
    ctx.closePath();
    ctx.fill();
}

function drawQuarterCircle(ctx, cx, cy, rPx) {
    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.arc(cx, cy, rPx / 2, Math.PI, 1.5 * Math.PI, false);
    ctx.closePath();
    ctx.fill();
}

function drawSquare(ctx, cx, cy, rPx) {
    ctx.fillRect(cx - rPx, cy, rPx, rPx);
}

function drawAxes(ctx, width, height, cx, cy) {
    ctx.strokeStyle = "#111";
    ctx.lineWidth = 1.5;
    drawXAxis(ctx, width, cy);
    drawYAxis(ctx, height, cx);
}

function drawXAxis(ctx, width, cy) {
    const right = width - 15;
    ctx.beginPath();
    ctx.moveTo(15, cy);
    ctx.lineTo(right, cy);
    ctx.lineTo(right - 8, cy - 5);
    ctx.moveTo(right, cy);
    ctx.lineTo(right - 8, cy + 5);
    ctx.stroke();
}

function drawYAxis(ctx, height, cx) {
    ctx.beginPath();
    ctx.moveTo(cx, height - 15);
    ctx.lineTo(cx, 15);
    ctx.lineTo(cx - 5, 23);
    ctx.moveTo(cx, 15);
    ctx.lineTo(cx + 5, 23);
    ctx.stroke();
}

function drawTicksAndLabels(ctx, width, cx, cy, rPx, activeR) {
    ctx.fillStyle = "#111";
    ctx.font = "13px Arial";

    const ticks = buildTicks(rPx, activeR);
    ticks.forEach(tick => {
        drawXTick(ctx, cx + tick.pos, cy, tick.label);
        drawYTick(ctx, cx, cy - tick.pos, tick.label);
    });

    ctx.fillText("x", width - 22, cy - 10);
    ctx.fillText("y", cx + 10, 22);
}

function buildTicks(rPx, activeR) {
    const full = activeR !== null ? String(activeR) : "R";
    const half = activeR !== null ? String(activeR / 2) : "R/2";
    return [
        { pos: -rPx, label: "-" + full },
        { pos: -rPx / 2, label: "-" + half },
        { pos: rPx / 2, label: half },
        { pos: rPx, label: full }
    ];
}

function drawXTick(ctx, x, cy, label) {
    ctx.beginPath();
    ctx.moveTo(x, cy - 4);
    ctx.lineTo(x, cy + 4);
    ctx.stroke();
    ctx.fillText(label, x - 10, cy - 10);
}

function drawYTick(ctx, cx, y, label) {
    ctx.beginPath();
    ctx.moveTo(cx - 4, y);
    ctx.lineTo(cx + 4, y);
    ctx.stroke();
    ctx.fillText(label, cx + 8, y + 4);
}

function drawPoints(ctx, cx, cy, rPx, activeR, points) {
    points.forEach(point => {
        const scaleR = activeR !== null ? activeR : point.r;
        drawPoint(ctx, cx, cy, rPx, point, scaleR);
    });
}

function drawPoint(ctx, cx, cy, rPx, point, scaleR) {
    const px = cx + (point.x / scaleR) * rPx;
    const py = cy - (point.y / scaleR) * rPx;

    ctx.beginPath();
    ctx.arc(px, py, 4.5, 0, 2 * Math.PI);
    ctx.fillStyle = point.hit ? "#1b7e3c" : "#c62828";
    ctx.fill();
    ctx.lineWidth = 1;
    ctx.strokeStyle = "#fff";
    ctx.stroke();
}

function parseDecimalParts(raw) {
    const isNegative = raw.startsWith("-");
    const unsigned = (raw.startsWith("+") || raw.startsWith("-")) ? raw.slice(1) : raw;
    const [intRaw = "", fracRaw = ""] = unsigned.split(".");
    return {
        isNegative,
        intPart: intRaw.replace(/^0+/, ""),
        fracPart: fracRaw.replace(/0+$/, "")
    };
}

function isStrictlyBetweenMinus3And5(raw) {
    const { isNegative, intPart, fracPart } = parseDecimalParts(raw);
    if (intPart.length === 0 && fracPart.length === 0) {
        return true;
    }
    if (intPart.length === 0) {
        return true;
    }
    if (intPart.length > 1) {
        return false;
    }
    const digit = Number(intPart);
    return isNegative ? digit < 3 : digit < 5;
}

function validateY(yInput) {
    const raw = yInput.value.trim().replace(",", ".");
    if (!/^[+-]?(\d+(\.\d+)?|\.\d+)$/.test(raw)) {
        return "Координата Y должна быть корректным числом.";
    }
    if (!isStrictlyBetweenMinus3And5(raw)) {
        return "Координата Y должна находиться строго в интервале (-3 ... 5).";
    }
    yInput.value = raw;
    return null;
}

function validateRadius(prefix) {
    if (getActiveRadius() === null) {
        return prefix + "выберите значение радиуса R.";
    }
    return null;
}

function validateForm(yInput) {
    if (getCheckedXValues().length === 0) {
        return "Выберите хотя бы одно значение координаты X.";
    }
    return validateY(yInput) || validateRadius("");
}

function getCanvasCoordinates(canvas, event, r) {
    const rect = canvas.getBoundingClientRect();
    const clickX = (event.clientX - rect.left) * (canvas.width / rect.width);
    const clickY = (event.clientY - rect.top) * (canvas.height / rect.height);
    const cx = canvas.width / 2;
    const cy = canvas.height / 2;

    return {
        x: ((clickX - cx) / GRAPH_CONFIG.rPx) * r,
        y: ((cy - clickY) / GRAPH_CONFIG.rPx) * r
    };
}

function sendPointRequest(x, y, r) {
    const url = getContextPath() + "/controller"
        + "?x=" + encodeURIComponent(x.toFixed(4))
        + "&y=" + encodeURIComponent(y.toFixed(4))
        + "&r=" + encodeURIComponent(r)
        + "&fromGraph=true";
    window.location.href = url;
}

function handleFormSubmit(event, yInput, errorBox) {
    clearError(errorBox);
    const error = validateForm(yInput);
    if (error) {
        event.preventDefault();
        showError(errorBox, error);
    }
}

function handleCanvasClick(event, canvas, errorBox) {
    clearError(errorBox);
    const radiusError = validateRadius("Невозможно определить координаты: ");
    if (radiusError) {
        showError(errorBox, radiusError);
        return;
    }

    const r = getActiveRadius();
    const coords = getCanvasCoordinates(canvas, event, r);
    sendPointRequest(coords.x, coords.y, r);
}

function showTablePage(rows, page, pageSize) {
    const start = (page - 1) * pageSize;
    const end = start + pageSize;
    rows.forEach((row, index) => {
        row.style.display = (index >= start && index < end) ? "" : "none";
    });
}

function createPageButton(label, targetPage, isActive, isDisabled, onPageSelect) {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.textContent = label;
    btn.className = "page-btn" + (isActive ? " active" : "");
    btn.disabled = isDisabled;
    if (!isDisabled && !isActive) {
        btn.addEventListener("click", () => onPageSelect(targetPage));
    }
    return btn;
}

function renderPaginationControls(container, totalPages, currentPage, onPageSelect) {
    container.innerHTML = "";
    container.appendChild(createPageButton("«", currentPage - 1, false, currentPage === 1, onPageSelect));

    for (let page = 1; page <= totalPages; page++) {
        container.appendChild(createPageButton(String(page), page, page === currentPage, false, onPageSelect));
    }

    container.appendChild(createPageButton("»", currentPage + 1, false, currentPage === totalPages, onPageSelect));
}

function initPagination(pageSize) {
    const container = document.getElementById("pagination");
    const rows = Array.from(document.querySelectorAll(".point-row"));
    if (!container || rows.length === 0) {
        return;
    }

    const totalPages = Math.max(1, Math.ceil(rows.length / pageSize));
    const goToPage = (page) => {
        showTablePage(rows, page, pageSize);
        renderPaginationControls(container, totalPages, page, goToPage);
    };

    goToPage(1);
}

function initApp() {
    const form = document.getElementById("pointForm");
    const yInput = document.getElementById("yInput");
    const errorBox = document.getElementById("errorBox");
    const canvas = document.getElementById("areaCanvas");
    const points = getSavedPointsFromTable();

    const redraw = () => drawGraph(canvas, getActiveRadius(), points);

    form.addEventListener("submit", e => handleFormSubmit(e, yInput, errorBox));
    canvas.addEventListener("click", e => handleCanvasClick(e, canvas, errorBox));
    document.querySelectorAll('input[name="r"]').forEach(radio => {
        radio.addEventListener("change", () => {
            clearError(errorBox);
            redraw();
        });
    });

    initPagination(PAGE_SIZE);
    redraw();
}

document.addEventListener("DOMContentLoaded", initApp);
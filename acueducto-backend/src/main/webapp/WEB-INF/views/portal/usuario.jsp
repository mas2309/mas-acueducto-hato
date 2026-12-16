<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Portal del usuario: se abre desde el QR del recibo impreso, en el celular y sin iniciar sesión --%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="robots" content="noindex, nofollow">
    <title>Mis facturas - Acueducto El Hato</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body { background: #f1f5f9; font-family: system-ui, sans-serif; }
        .portal { max-width: 560px; margin: 0 auto; padding: 1rem; }
        .encabezado { background: linear-gradient(135deg, #1e3a5f 0%, #2563eb 100%); color: #fff; border-radius: 1rem; }
        .encabezado img { width: 56px; height: 56px; background: #fff; border-radius: 50%; padding: 4px; }
        .total { font-size: 1.75rem; font-weight: 700; }
        .factura + .factura { border-top: 1px solid #e2e8f0; }
    </style>
</head>
<body>
<main class="portal">
    <header class="encabezado d-flex align-items-center gap-3 p-3 mb-3">
        <img src="${pageContext.request.contextPath}/static/img/logo.png" alt="">
        <div>
            <div class="fw-bold">Junta Administradora Acueducto El Hato</div>
            <div class="small opacity-75">NIT 900003723 &middot; Tibasosa, Boyacá</div>
        </div>
    </header>

    <section class="card border-0 shadow-sm mb-3">
        <div class="card-body">
            <div class="text-muted small">Usuario N.&deg; <c:out value="${portal.id}"/></div>
            <h1 class="h5 mb-0"><c:out value="${portal.nombreCompleto}"/></h1>
            <c:if test="${not portal.activo}">
                <span class="badge text-bg-secondary mt-2">Usuario inactivo</span>
            </c:if>
        </div>
    </section>

    <c:set var="ultima" value="${portal.ultimaFactura}"/>
    <c:choose>
        <c:when test="${empty ultima}">
            <div class="alert alert-info">Aún no tiene facturas registradas.</div>
        </c:when>
        <c:otherwise>
            <section class="card border-0 shadow-sm mb-3">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="text-muted small">Última factura</div>
                            <div class="fw-semibold"><c:out value="${ultima.mes}"/> <c:out value="${ultima.anio}"/></div>
                        </div>
                        <c:set var="f" value="${ultima}"/>
                        <%@ include file="estado.jspf" %>
                    </div>
                    <div class="total my-2"><c:out value="${ultima.valorTotal}"/></div>
                    <div class="row text-center small text-muted mb-3">
                        <div class="col">Lectura anterior<br><strong class="text-body"><c:out value="${ultima.lecturaAnterior}"/></strong></div>
                        <div class="col">Lectura actual<br><strong class="text-body"><c:out value="${ultima.lecturaActual}"/></strong></div>
                        <div class="col">Consumo<br><strong class="text-body"><c:out value="${ultima.consumo}"/> m&sup3;</strong></div>
                    </div>
                    <a class="btn btn-primary w-100"
                       href="${pageContext.request.contextPath}/portal/${token}/facturas/${ultima.id}/pdf">
                        <i class="bi bi-file-earmark-pdf"></i> Descargar factura en PDF
                    </a>
                </div>
            </section>

            <section class="card border-0 shadow-sm mb-3">
                <div class="card-body">
                    <h2 class="h6 mb-2">Historial de facturas</h2>
                    <c:forEach var="factura" items="${portal.facturas}">
                        <c:set var="f" value="${factura}"/>
                        <div class="factura d-flex align-items-center gap-2 py-2">
                            <div class="flex-grow-1">
                                <div class="fw-semibold"><c:out value="${factura.mes}"/> <c:out value="${factura.anio}"/></div>
                                <div class="small text-muted"><c:out value="${factura.consumo}"/> m&sup3; &middot; <c:out value="${factura.valorTotal}"/></div>
                            </div>
                            <%@ include file="estado.jspf" %>
                            <a class="btn btn-outline-primary btn-sm" title="Descargar PDF" aria-label="Descargar PDF de ${factura.mes} ${factura.anio}"
                               href="${pageContext.request.contextPath}/portal/${token}/facturas/${factura.id}/pdf">
                                <i class="bi bi-download"></i>
                            </a>
                        </div>
                    </c:forEach>
                </div>
            </section>
        </c:otherwise>
    </c:choose>

    <p class="small text-muted text-center">
        Pago por consignación: cuenta 415073002899 del Banco Agrario sede Duitama
        o corresponsales bancarios a nivel nacional.
    </p>
</main>
</body>
</html>

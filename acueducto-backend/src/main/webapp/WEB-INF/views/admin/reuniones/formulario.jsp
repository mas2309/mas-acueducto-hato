<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<script>
    document.getElementById('pageTitle').textContent = 'Nueva Reunión';
    document.getElementById('nav-reuniones').classList.add('active');
</script>

<nav class="mb-3" style="font-size:.8rem;">
    <a href="<s:url namespace='/admin' action='reuniones'/>" class="text-decoration-none">
        <i class="bi bi-arrow-left me-1"></i> Volver al listado
    </a>
</nav>

<s:if test="mensajeExito != null && mensajeExito != ''">
    <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill"></i>
        <s:property value="mensajeExito"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</s:if>
<s:if test="mensajeError != null && mensajeError != ''">
    <div class="alert alert-danger alert-dismissible fade show" role="alert">
        <i class="bi bi-exclamation-circle-fill"></i>
        <s:property value="mensajeError"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</s:if>

<div class="card form-card fade-in-item">
    <div class="card-body p-4">
        <h5 class="fw-semibold mb-4 text-center">
            <i class="bi bi-calendar-plus me-2 text-primary"></i>Programar Reuni&oacute;n
        </h5>

        <form action="<s:url namespace='/admin' action='reunion-guardar'/>" method="post">
            <div class="mb-3">
                <label for="titulo" class="form-label">T&iacute;tulo <span class="text-danger">*</span></label>
                <input type="text" name="titulo" id="titulo" class="form-control" required maxlength="150"
                       placeholder="Ej: Asamblea ordinaria" value="<s:property value='titulo'/>"/>
            </div>
            <div class="mb-3">
                <label for="fecha" class="form-label">Fecha <span class="text-danger">*</span></label>
                <input type="date" name="fecha" id="fecha" class="form-control" required value="<s:property value='fecha'/>"/>
            </div>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <label for="valorMulta" class="form-label">Multa por inasistencia ($)</label>
                    <input type="text" inputmode="numeric" name="valorMulta" id="valorMulta" class="form-control"
                           placeholder="Ej: 20.000" value="<s:property value='valorMulta'/>"/>
                    <div class="form-text">Vac&iacute;a o 0 si esta reuni&oacute;n no cobra multa.</div>
                </div>
                <div class="col-md-6 mb-3">
                    <label for="porcentajeQuorum" class="form-label">Qu&oacute;rum: m&aacute;s del (%) <span class="text-danger">*</span></label>
                    <input type="number" name="porcentajeQuorum" id="porcentajeQuorum" class="form-control"
                           required min="0" max="99" value="<s:property value='porcentajeQuorum'/>"/>
                    <div class="form-text">De los usuarios activos. 50 equivale a la mitad m&aacute;s uno.</div>
                </div>
            </div>

            <hr class="my-4">
            <div class="d-flex justify-content-between">
                <a href="<s:url namespace='/admin' action='reuniones'/>" class="btn btn-light">Cancelar</a>
                <button type="submit" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i> Programar</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

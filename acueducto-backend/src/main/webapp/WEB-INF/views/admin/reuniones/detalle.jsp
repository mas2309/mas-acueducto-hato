<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<script>
    document.getElementById('pageTitle').textContent = 'Reunión';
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

<%-- Resumen y quórum --%>
<div class="card fade-in-item mb-4">
    <div class="card-body p-4">
        <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
            <div>
                <h5 class="fw-semibold mb-1"><s:property value="reunion.titulo"/></h5>
                <p class="text-muted mb-0" style="font-size:.85rem;">
                    <i class="bi bi-calendar3 me-1"></i><s:property value="reunion.fecha"/>
                    &mdash; Multa por inasistencia: <s:property value="reunion.multaFormateada"/>
                </p>
            </div>
            <s:push value="reunion"><%@ include file="estado.jspf" %></s:push>
        </div>

        <s:if test="reunion.estado == 'CANCELADA'">
            <div class="alert alert-secondary mb-3">Motivo: <s:property value="reunion.motivoCancelacion"/></div>
        </s:if>

        <div class="row g-3">
            <div class="col-sm-6 col-lg-3">
                <label class="form-label text-muted" style="font-size:.75rem;">ASISTENTES</label>
                <p class="fw-semibold mb-0" id="asistentes"><s:property value="reunion.asistentes"/> de <s:property value="reunion.convocados"/></p>
            </div>
            <div class="col-sm-6 col-lg-3">
                <label class="form-label text-muted" style="font-size:.75rem;">QU&Oacute;RUM (M&Aacute;S DEL <s:property value="reunion.porcentajeQuorum"/>%)</label>
                <s:if test="reunion.hayQuorum">
                    <p class="fw-semibold mb-0 text-success"><i class="bi bi-check-circle me-1"></i>Hay qu&oacute;rum</p>
                </s:if>
                <s:else>
                    <p class="fw-semibold mb-0 text-danger"><i class="bi bi-x-circle me-1"></i>Sin qu&oacute;rum</p>
                </s:else>
                <small class="text-muted">Se necesitan <s:property value="reunion.quorumRequerido"/> asistentes</small>
            </div>
            <div class="col-sm-6 col-lg-3">
                <label class="form-label text-muted" style="font-size:.75rem;">EXCUSAS</label>
                <p class="fw-semibold mb-0"><s:property value="reunion.excusasPendientes"/> pendientes</p>
                <small class="text-muted">
                    <s:property value="reunion.excusasAprobadas"/> aprobadas, <s:property value="reunion.excusasRechazadas"/> rechazadas
                </small>
            </div>
            <div class="col-sm-6 col-lg-3">
                <label class="form-label text-muted" style="font-size:.75rem;">
                    <s:if test="reunion.estado == 'LIQUIDADA'">MULTADOS</s:if><s:else>INASISTENTES</s:else>
                </label>
                <p class="fw-semibold mb-0">
                    <s:if test="reunion.estado == 'LIQUIDADA'"><s:property value="reunion.multados"/></s:if>
                    <s:else><s:property value="inasistentes.size()"/></s:else>
                </p>
            </div>
        </div>

        <sec:authorize access="hasRole('ESCRITURA')">
            <s:if test="reunion.estado != 'LIQUIDADA' && reunion.estado != 'CANCELADA'">
                <hr>
                <div class="d-flex flex-wrap gap-2 align-items-center">
                    <s:if test="reunion.estado == 'PROGRAMADA'">
                        <form action="<s:url namespace='/admin' action='reunion-abrir'/>" method="post">
                            <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                            <button class="btn btn-primary btn-sm"><i class="bi bi-unlock me-1"></i> Abrir llamado a lista</button>
                        </form>
                    </s:if>
                    <s:elseif test="reunion.estado == 'ABIERTA'">
                        <form action="<s:url namespace='/admin' action='reunion-cerrar'/>" method="post"
                              onsubmit="return confirm('&iquest;Cerrar el llamado a lista? Ya no se podr&aacute; registrar asistencia ni volver a abrirlo.')">
                            <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                            <button class="btn btn-warning btn-sm"><i class="bi bi-lock me-1"></i> Cerrar llamado a lista</button>
                        </form>
                    </s:elseif>
                    <s:else>
                        <form action="<s:url namespace='/admin' action='reunion-liquidar'/>" method="post"
                              onsubmit="return confirm('<s:if test="!reunion.hayQuorum">LA REUNI&Oacute;N NO TUVO QU&Oacute;RUM. </s:if>Inasistentes: <s:property value="inasistentes.size()"/>. Multa para cada uno en su pr&oacute;xima factura: <s:property value="reunion.multaFormateada"/>. &iquest;Liquidar?')">
                            <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                            <input type="hidden" name="confirmarSinQuorum" value="<s:property value='!reunion.hayQuorum'/>"/>
                            <button class="btn btn-success btn-sm" <s:if test="reunion.excusasPendientes > 0">disabled</s:if>>
                                <i class="bi bi-cash-coin me-1"></i> Liquidar multas
                            </button>
                        </form>
                        <s:if test="reunion.excusasPendientes > 0">
                            <small class="text-muted">Resuelva las excusas pendientes para liquidar.</small>
                        </s:if>
                    </s:else>
                    <form action="<s:url namespace='/admin' action='reunion-cancelar'/>" method="post" class="d-flex gap-2 ms-auto"
                          onsubmit="return confirm('&iquest;Cancelar la reuni&oacute;n? No generar&aacute; multas y no se puede deshacer.')">
                        <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                        <input type="text" name="motivo" class="form-control form-control-sm" required maxlength="500" placeholder="Motivo de cancelaci&oacute;n" aria-label="Motivo de cancelaci&oacute;n"/>
                        <button class="btn btn-outline-danger btn-sm text-nowrap">Cancelar reuni&oacute;n</button>
                    </form>
                </div>
            </s:if>
        </sec:authorize>
    </div>
</div>

<%-- Llamado a lista --%>
<s:if test="reunion.estado != 'LIQUIDADA' && reunion.estado != 'CANCELADA'">
    <div class="row g-4 mb-4">
        <s:if test="reunion.estado == 'ABIERTA'">
            <div class="col-lg-6">
                <div class="card h-100"><div class="card-body p-4">
                    <h6 class="fw-semibold"><i class="bi bi-qr-code-scan me-2"></i>Escanear recibo</h6>
                    <form action="<s:url namespace='/admin' action='reunion-registrar-qr'/>" method="post" class="d-flex gap-2">
                        <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                        <input type="text" name="codigo" class="form-control" required maxlength="500" autofocus
                               autocomplete="off" placeholder="Pase el lector por el QR" aria-label="C&oacute;digo QR"/>
                        <button class="btn btn-primary">Registrar</button>
                    </form>
                    <div class="form-text">Con un lector de c&oacute;digos conectado al computador.</div>
                </div></div>
            </div>
        </s:if>
        <div class="col-lg-6">
            <div class="card h-100"><div class="card-body p-4">
                <h6 class="fw-semibold"><i class="bi bi-pencil-square me-2"></i>Sin recibo o con excusa</h6>
                <form action="<s:url namespace='/admin' action='reunion-registrar-excusa'/>" method="post">
                    <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                    <select name="usuarioId" class="form-control mb-2" required aria-label="Usuario">
                        <option value="">-- Usuario --</option>
                        <s:iterator value="usuariosSinAsistencia">
                            <option value="<s:property value='id'/>"><s:property value="nombre"/> <s:property value="apellidos"/> (#<s:property value="id"/>)</option>
                        </s:iterator>
                    </select>
                    <input type="text" name="observacion" class="form-control mb-2" required maxlength="500"
                           placeholder="Observaci&oacute;n o motivo de la excusa" aria-label="Observaci&oacute;n"/>
                    <div class="d-flex gap-2">
                        <s:if test="reunion.estado == 'ABIERTA'">
                            <button class="btn btn-primary btn-sm" formaction="<s:url namespace='/admin' action='reunion-registrar-manual'/>">Registrar asistencia</button>
                        </s:if>
                        <button class="btn btn-outline-secondary btn-sm">Registrar excusa</button>
                    </div>
                </form>
            </div></div>
        </div>
    </div>
</s:if>

<%-- Asistentes y excusas --%>
<div class="table-container fade-in-item mb-4">
    <div class="table-header"><h5><i class="bi bi-people me-2"></i>Asistentes y excusas</h5></div>
    <div class="table-responsive">
        <table class="table">
            <thead><tr><th>Usuario</th><th>Registro</th><th>Observaci&oacute;n</th><th>Registrado por</th><th class="text-center">Excusa</th></tr></thead>
            <tbody>
                <s:iterator value="asistencias">
                    <tr>
                        <td><s:property value="usuarioNombre"/> <small class="text-muted">#<s:property value="usuarioId"/></small></td>
                        <td>
                            <s:if test="tipo == 'ASISTIO'"><span class="badge-status badge-active">Asisti&oacute;</span></s:if>
                            <s:else><span class="badge-status badge-pending">Excusa</span></s:else>
                            <small class="text-muted"><s:property value="metodo"/> / <s:property value="canal"/></small>
                        </td>
                        <td><s:property value="observacion"/></td>
                        <td><s:property value="registradaPor"/></td>
                        <td class="text-center">
                            <s:if test="tipo == 'EXCUSA'">
                                <div><s:property value="estadoExcusa"/></div>
                                <s:if test="reunion.estado != 'LIQUIDADA' && reunion.estado != 'CANCELADA'">
                                    <sec:authorize access="hasRole('ESCRITURA')">
                                        <form action="<s:url namespace='/admin' action='reunion-revisar-excusa'/>" method="post" class="d-inline-flex gap-1">
                                            <input type="hidden" name="id" value="<s:property value='reunion.id'/>"/>
                                            <input type="hidden" name="asistenciaId" value="<s:property value='id'/>"/>
                                            <s:if test="estadoExcusa != 'APROBADA'"><button name="aprobada" value="true" class="btn btn-outline-success btn-sm">Aprobar</button></s:if>
                                            <s:if test="estadoExcusa != 'RECHAZADA'"><button name="aprobada" value="false" class="btn btn-outline-danger btn-sm">Rechazar</button></s:if>
                                        </form>
                                    </sec:authorize>
                                </s:if>
                            </s:if>
                        </td>
                    </tr>
                </s:iterator>
                <s:if test="asistencias.size() == 0">
                    <tr><td colspan="5"><div class="empty-state"><i class="bi bi-people"></i><p>A&uacute;n no hay registros.</p></div></td></tr>
                </s:if>
            </tbody>
        </table>
    </div>
</div>

<%-- Inasistentes: solo cuando ya terminó el llamado a lista --%>
<s:if test="reunion.estado == 'CERRADA' || reunion.estado == 'LIQUIDADA'">
    <div class="table-container fade-in-item">
        <div class="table-header"><h5><i class="bi bi-person-x me-2"></i>Inasistentes sin excusa aprobada (<s:property value="inasistentes.size()"/>)</h5></div>
        <div class="table-responsive">
            <table class="table">
                <tbody>
                    <s:iterator value="inasistentes">
                        <tr><td><s:property value="usuarioNombre"/> <small class="text-muted">#<s:property value="usuarioId"/></small></td></tr>
                    </s:iterator>
                </tbody>
            </table>
        </div>
    </div>
</s:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

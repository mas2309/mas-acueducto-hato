<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<script>
    document.getElementById('pageTitle').textContent = 'Reuniones';
    document.getElementById('nav-reuniones').classList.add('active');
</script>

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

<div class="table-container fade-in-item">
    <div class="table-header">
        <div class="d-flex align-items-center gap-3 flex-grow-1 flex-wrap">
            <h5><i class="bi bi-qr-code-scan me-2"></i>Reuniones</h5>
        </div>
        <sec:authorize access="hasRole('ESCRITURA')">
            <a href="<s:url namespace='/admin' action='reunion-formulario'/>" class="btn btn-primary btn-sm">
                <i class="bi bi-plus-lg me-1"></i> Nueva Reuni&oacute;n
            </a>
        </sec:authorize>
    </div>

    <div class="table-responsive">
        <table class="table">
            <thead>
                <tr>
                    <th>Fecha</th>
                    <th>Reuni&oacute;n</th>
                    <th>Multa</th>
                    <th>Asistentes</th>
                    <th>Qu&oacute;rum</th>
                    <th>Estado</th>
                    <th class="text-center">Acciones</th>
                </tr>
            </thead>
            <tbody>
                <s:if test="reuniones != null && reuniones.size() > 0">
                    <s:iterator value="reuniones">
                        <tr>
                            <td class="text-nowrap"><s:property value="fecha"/></td>
                            <td class="fw-semibold"><s:property value="titulo"/></td>
                            <td><s:property value="multaFormateada"/></td>
                            <td><s:property value="asistentes"/> de <s:property value="convocados"/></td>
                            <td>
                                <s:if test="estado == 'PROGRAMADA' || estado == 'CANCELADA'"><span class="text-muted">&mdash;</span></s:if>
                                <s:elseif test="hayQuorum"><span class="text-success"><i class="bi bi-check-circle me-1"></i>S&iacute;</span></s:elseif>
                                <s:else><span class="text-danger"><i class="bi bi-x-circle me-1"></i>No</span></s:else>
                            </td>
                            <td><%@ include file="estado.jspf" %></td>
                            <td class="text-center">
                                <a href="<s:url namespace='/admin' action='reunion-detalle'>
                                            <s:param name='id' value='id'/>
                                         </s:url>"
                                   class="btn-action btn-action-view" title="Ver reuni&oacute;n">
                                    <i class="bi bi-eye"></i>
                                </a>
                            </td>
                        </tr>
                    </s:iterator>
                </s:if>
                <s:else>
                    <tr>
                        <td colspan="7">
                            <div class="empty-state">
                                <i class="bi bi-calendar-x"></i>
                                <p>No hay reuniones registradas.</p>
                            </div>
                        </td>
                    </tr>
                </s:else>
            </tbody>
        </table>
    </div>

    <s:if test="totalPages > 1">
        <div class="table-footer">
            <span class="table-info">
                P&aacute;gina <strong><s:property value="page + 1"/></strong> de
                <strong><s:property value="totalPages"/></strong> &mdash; <s:property value="totalElements"/> reuniones
            </span>
            <div class="d-flex gap-2">
                <s:if test="page > 0">
                    <a class="btn btn-light btn-sm" href="<s:url namespace='/admin' action='reuniones'><s:param name='page' value='%{page - 1}'/></s:url>">Anterior</a>
                </s:if>
                <s:if test="page < totalPages - 1">
                    <a class="btn btn-light btn-sm" href="<s:url namespace='/admin' action='reuniones'><s:param name='page' value='%{page + 1}'/></s:url>">Siguiente</a>
                </s:if>
            </div>
        </div>
    </s:if>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

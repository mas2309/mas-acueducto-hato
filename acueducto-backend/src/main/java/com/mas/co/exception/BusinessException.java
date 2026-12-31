package com.mas.co.exception;

/**
 * Excepción para errores de lógica de negocio.
 * 
 * @author MAS Development Team
 * @version 1.0
 */
public class BusinessException extends BaseException {

    public static final String INVOICE_ALREADY_EXISTS = "INVOICE_ALREADY_EXISTS";
    public static final String INVALID_READING = "INVALID_READING";
    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String INVOICE_NOT_FOUND = "INVOICE_NOT_FOUND";
    public static final String QUOTA_NOT_FOUND = "QUOTA_NOT_FOUND";
    public static final String QUOTA_NOT_ACTIVE = "QUOTA_NOT_ACTIVE";
    public static final String QUOTA_NOT_PREPAID = "QUOTA_NOT_PREPAID";
    public static final String GLOBAL_CHARGE_NOT_FOUND = "GLOBAL_CHARGE_NOT_FOUND";
    public static final String GLOBAL_CHARGE_NOT_ACTIVE = "GLOBAL_CHARGE_NOT_ACTIVE";
    public static final String GLOBAL_CHARGE_ALREADY_INVOICED = "GLOBAL_CHARGE_ALREADY_INVOICED";
    public static final String GLOBAL_CHARGE_WITHOUT_USERS = "GLOBAL_CHARGE_WITHOUT_USERS";
    public static final String USER_ALREADY_IN_GLOBAL_CHARGE = "USER_ALREADY_IN_GLOBAL_CHARGE";
    public static final String VALUES_NOT_CONFIGURED = "VALUES_NOT_CONFIGURED";
    public static final String CONSECUTIVE_NO_PAYMENTS = "CONSECUTIVE_NO_PAYMENTS";
    public static final String INVOICE_ALREADY_PAID = "INVOICE_ALREADY_PAID";
    public static final String INVOICE_NOT_PAID = "INVOICE_NOT_PAID";
    public static final String INVOICE_HAS_LATER_READING = "INVOICE_HAS_LATER_READING";
    public static final String INVALID_PAYMENT_METHOD = "INVALID_PAYMENT_METHOD";
    public static final String NON_SEQUENTIAL_INVOICE_PERIOD = "NON_SEQUENTIAL_INVOICE_PERIOD";

    public static final String USER_NOT_ACTIVE = "USER_NOT_ACTIVE";
    public static final String MEETING_NOT_FOUND = "MEETING_NOT_FOUND";
    public static final String INVALID_MEETING_STATE = "INVALID_MEETING_STATE";
    public static final String MEETING_PENDING_EXCUSES = "MEETING_PENDING_EXCUSES";
    public static final String MEETING_WITHOUT_QUORUM = "MEETING_WITHOUT_QUORUM";
    public static final String MEETING_RECORD_EXISTS = "MEETING_RECORD_EXISTS";
    public static final String EXCUSE_NOT_FOUND = "EXCUSE_NOT_FOUND";
    public static final String RECEIPT_QR_NOT_FOUND = "RECEIPT_QR_NOT_FOUND";

    public BusinessException(String errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(String errorCode, String message, Object... args) {
        super(errorCode, message, args);
    }

    public BusinessException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    // Factory methods for common business exceptions
    public static BusinessException invoiceAlreadyExists(String month, Integer year, Long userId) {
        return new BusinessException(
            INVOICE_ALREADY_EXISTS,
            String.format("Ya existe una factura para el mes %s del año %d para el usuario %d", month, year, userId),
            month, year, userId
        );
    }

    public static BusinessException invalidReading(Integer currentReading, Integer previousReading) {
        return new BusinessException(
            INVALID_READING,
            String.format("La lectura actual (%d) debe ser mayor a la anterior (%d)", currentReading, previousReading),
            currentReading, previousReading
        );
    }

    public static BusinessException userNotFound(Long userId) {
        return new BusinessException(
            USER_NOT_FOUND,
            String.format("Usuario con ID %d no encontrado o inactivo", userId),
            userId
        );
    }

    public static BusinessException invoiceNotFound(Long invoiceId) {
        return new BusinessException(
            INVOICE_NOT_FOUND,
            String.format("Factura con ID %d no encontrada", invoiceId),
            invoiceId
        );
    }

    public static BusinessException quotaNotFound(Long quotaId) {
        return new BusinessException(
            QUOTA_NOT_FOUND,
            String.format("Cuota con ID %d no encontrada o inactiva", quotaId),
            quotaId
        );
    }

    public static BusinessException quotaNotActive(Long quotaId) {
        return new BusinessException(
            QUOTA_NOT_ACTIVE,
            String.format("La cuota con ID %d no está activa para procesar pagos", quotaId),
            quotaId
        );
    }

    public static BusinessException quotaNotPrepaid(Long quotaId) {
        return new BusinessException(
            QUOTA_NOT_PREPAID,
            String.format("La cuota con ID %d no tiene un pago anticipado registrado", quotaId),
            quotaId
        );
    }

    public static BusinessException globalChargeNotFound(Long globalChargeId) {
        return new BusinessException(
            GLOBAL_CHARGE_NOT_FOUND,
            String.format("Cobro global con ID %d no encontrado", globalChargeId),
            globalChargeId
        );
    }

    public static BusinessException globalChargeNotActive(Long globalChargeId) {
        return new BusinessException(
            GLOBAL_CHARGE_NOT_ACTIVE,
            String.format("El cobro global con ID %d está cancelado", globalChargeId),
            globalChargeId
        );
    }

    public static BusinessException globalChargeAlreadyInvoiced(Long globalChargeId) {
        return new BusinessException(
            GLOBAL_CHARGE_ALREADY_INVOICED,
            String.format("El cobro global con ID %d ya tiene cuotas facturadas o pagos anticipados y no se puede eliminar. Puede cancelarlo", globalChargeId),
            globalChargeId
        );
    }

    public static BusinessException globalChargeWithoutUsers() {
        return new BusinessException(
            GLOBAL_CHARGE_WITHOUT_USERS,
            "No hay usuarios activos a los que aplicar el cobro global"
        );
    }

    public static BusinessException userAlreadyInGlobalCharge(Long userId, Long globalChargeId) {
        return new BusinessException(
            USER_ALREADY_IN_GLOBAL_CHARGE,
            String.format("El usuario %d ya tiene cuota en el cobro global %d", userId, globalChargeId),
            userId, globalChargeId
        );
    }

    public static BusinessException invoiceAlreadyPaid(Long invoiceId) {
        return new BusinessException(
            INVOICE_ALREADY_PAID,
            String.format("La factura con ID %d ya ha sido pagada", invoiceId),
            invoiceId
        );
    }

    public static BusinessException userNotActive(String name) {
        return new BusinessException(USER_NOT_ACTIVE, String.format("El usuario %s está inactivo", name), name);
    }

    public static BusinessException meetingNotFound(Long meetingId) {
        return new BusinessException(
            MEETING_NOT_FOUND, String.format("La reunión con ID %d no fue encontrada", meetingId), meetingId);
    }

    public static BusinessException invalidMeetingState(String message) {
        return new BusinessException(INVALID_MEETING_STATE, message);
    }

    public static BusinessException meetingWithPendingExcuses(long pending) {
        return new BusinessException(
            MEETING_PENDING_EXCUSES,
            String.format("Apruebe o rechace las excusas pendientes (%d) antes de liquidar", pending),
            pending
        );
    }

    public static BusinessException meetingWithoutQuorum() {
        return new BusinessException(
            MEETING_WITHOUT_QUORUM,
            "La reunión no tuvo quórum. Confirme que desea liquidarla y multar a los inasistentes, o cancélela");
    }

    public static BusinessException meetingRecordExists(String name, boolean attended) {
        return new BusinessException(
            MEETING_RECORD_EXISTS,
            String.format(attended ? "%s ya asistió a esta reunión" : "%s ya tiene una excusa en esta reunión", name),
            name
        );
    }

    public static BusinessException excuseNotFound(Long excuseId) {
        return new BusinessException(
            EXCUSE_NOT_FOUND, String.format("La excusa con ID %d no fue encontrada", excuseId), excuseId);
    }

    public static BusinessException receiptQrNotFound() {
        return new BusinessException(
            RECEIPT_QR_NOT_FOUND, "El código no es el QR de un recibo de este acueducto. Registre la asistencia a mano");
    }

    public static BusinessException invoiceNotPaid(Long invoiceId) {
        return new BusinessException(
            INVOICE_NOT_PAID,
            String.format("La factura con ID %d no tiene un pago registrado", invoiceId),
            invoiceId
        );
    }

    public static BusinessException invoiceHasLaterReading(
            String month, Integer year, String laterMonth, Integer laterYear) {
        return new BusinessException(
            INVOICE_HAS_LATER_READING,
            String.format("No se puede modificar el pago de %s %d porque ya existe una lectura registrada en %s %d",
                month, year, laterMonth, laterYear),
            month, year, laterMonth, laterYear
        );
    }

    public static BusinessException invalidPaymentMethod(String method) {
        return new BusinessException(
            INVALID_PAYMENT_METHOD,
            String.format("El método de pago '%s' no es válido. Use 'EFECTIVO' o 'BANCO'", method),
            method
        );
    }

    public static BusinessException nonSequentialInvoicePeriod(String providedMonth, Integer providedYear, String expectedMonth, Integer expectedYear) {
        return new BusinessException(
            NON_SEQUENTIAL_INVOICE_PERIOD,
            String.format("El período de la factura (%s %d) no es consecutivo. Se esperaba el período (%s %d).", providedMonth, providedYear, expectedMonth, expectedYear),
            providedMonth, providedYear, expectedMonth, expectedYear
        );
    }
}
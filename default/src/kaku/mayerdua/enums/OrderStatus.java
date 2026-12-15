package kaku.mayerdua.enums;

/** Statuses used by the customer-order approval and delivery workflow. */
public enum OrderStatus {
    SUBMITTED,
    APPROVED,
    ISSUED,
    IN_PROGRESS,
    ON_HOLD,
    COMPLETED,
    REJECTED,
    CANCELLED
}

/**
 * JPMS module definition for the {@code festival-tap} API wire contract.
 *
 * <p>Exports generated Java data-transfer records derived from {@code openapi.yaml}
 * with zero framework or reflection-serialization dependencies.
 */
module com.festivaltap.contract {
    requires java.base;
    exports com.festivaltap.contract.dto;
}
package pe.edu.inventech.model;

/** Tipos de movimiento del kardex (CHECK ck_movimiento_tipo). */
public enum TipoMovimiento {
    ENTRADA_COMPRA(true),
    SALIDA(false),
    DEVOLUCION(true),
    TRASLADO_SALIDA(false),
    TRASLADO_ENTRADA(true),
    AJUSTE_POSITIVO(true),
    AJUSTE_NEGATIVO(false);

    private final boolean entrada;

    TipoMovimiento(boolean entrada) {
        this.entrada = entrada;
    }

    /** true si suma stock; false si lo resta. */
    public boolean esEntrada() {
        return entrada;
    }
}

package pe.edu.inventech.service;

/** Utilidades para normalizar los textos que llegan en los request. */
final class Textos {

    private Textos() {
    }

    /** Quita espacios al inicio y al final. */
    static String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }

    /** Igual que limpiar, pero un texto vacío se guarda como null (campos opcionales). */
    static String opcional(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}

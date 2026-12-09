package es.ilerna.psp.gmm.entorno;

/** Enumeracion de sistemas operativos reconocidos por GMM-Java. */

public enum SistemaOperativo {
    WINDOWS("Windows"),
    LINUX("Linux"),
    OTRO("Otro (No soportado)");

    private final String nombreVisible;

    SistemaOperativo(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    /**  Detecta el sistema operativo actual a partir de la propiedad {@code os.name}.

        @return categoria de sistema operativo */
    public static SistemaOperativo detectar() {
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (osName.contains("win")) {
            return WINDOWS;
        }
        if (osName.contains("nux") || osName.contains("nix") || osName.contains("aix")) {
            return LINUX;
        }
        return OTRO;
    }

    /** Indica si el sistema operativo esta soportado para comandos especificos de plataforma.

        @return true si es Windows o Linux */

    public boolean esSoportado() {
        return this == WINDOWS || this == LINUX;
    }
}

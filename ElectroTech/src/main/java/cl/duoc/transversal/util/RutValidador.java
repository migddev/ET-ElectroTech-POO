package cl.duoc.transversal.util;

import java.util.regex.Pattern;

/**
 * Validación y normalización de RUT chileno (módulo 11).
 */
public final class RutValidador {

    private static final Pattern FORMATO = Pattern.compile("\\d{7,8}[0-9K]");

    private RutValidador() {
    }

    public static boolean esValido(String rut) {
        try {
            normalizar(rut);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * @return el RUT sin puntos y con guion (ej.: 12345678-5).
     * @throws IllegalArgumentException si está vacío, tiene formato inválido o el dígito verificador no corresponde.
     */
    public static String normalizar(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        if (!FORMATO.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido (ej.: 12.345.678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        if (calcularDigito(cuerpo) != digito) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no corresponde.");
        }
        return cuerpo + "-" + digito;
    }

    /** @return dígito verificador del cuerpo del RUT (0-9 o K). */
    public static char calcularDigito(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        return resto == 10 ? 'K' : (char) ('0' + resto);
    }

    /** Sobrecarga: dígito verificador a partir del cuerpo numérico. */
    public static char calcularDigito(int cuerpo) {
        return calcularDigito(String.valueOf(cuerpo));
    }
}

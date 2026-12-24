package es.urjc.abii.comun;

import java.util.Locale;

/** Utilidades de formato con coma decimal, como en el documento. */
public final class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private Formato() {
    }

    /** Número con d decimales y coma decimal. */
    public static String num(double valor, int d) {
        if (Math.abs(valor) < 0.5 * Math.pow(10, -d)) {
            valor = 0.0;   // evita imprimir "-0,000"
        }
        return String.format(ES, "%." + d + "f", valor);
    }

    /** Lista de números separados por "; ". */
    public static String lista(double[] valores, int d) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valores.length; i++) {
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(num(valores[i], d));
        }
        return sb.toString();
    }

    /** Probabilidades acumuladas de una lista de probabilidades. */
    public static double[] acumuladas(double[] prob) {
        double[] acc = new double[prob.length];
        double s = 0;
        for (int i = 0; i < prob.length; i++) {
            s += prob[i];
            acc[i] = s;
        }
        return acc;
    }

    public static void titulo(String texto) {
        String linea = "=".repeat(texto.length() + 4);
        System.out.println();
        System.out.println(linea);
        System.out.println("  " + texto);
        System.out.println(linea);
    }

    public static void subtitulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }
}

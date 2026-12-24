package es.urjc.abii.gp;

import es.urjc.abii.comun.FuenteAleatoria;

import java.util.ArrayList;
import java.util.List;

import static es.urjc.abii.comun.Formato.num;

/**
 * Programación genética generacional con elitismo (apuntes, capítulo 13).
 * Población inicial ramped half-and-half; cruce o mutación (elegido de forma probabilista);
 * torneo; límite de profundidad; parada por evaluaciones o por 10 hits.
 */
public class ProgramacionGenetica {

    private final int tamPoblacion;
    private final int maxEvaluaciones;
    private final double probCruce;
    private final int profIniMin;
    private final int profIniMax;
    private final int profMax;
    private final int tamTorneo;

    public ProgramacionGenetica(int tamPoblacion, int maxEvaluaciones, double probCruce,
                                int profIniMin, int profIniMax, int profMax, int tamTorneo) {
        this.tamPoblacion = tamPoblacion;
        this.maxEvaluaciones = maxEvaluaciones;
        this.probCruce = probCruce;
        this.profIniMin = profIniMin;
        this.profIniMax = profIniMax;
        this.profMax = profMax;
        this.tamTorneo = tamTorneo;
    }

    /** Resultado de una ejecución. */
    public record Resultado(Nodo mejor, Evaluacion.Aptitud aptitud, int generaciones, int evaluaciones) {
    }

    public Resultado ejecutar(FuenteAleatoria rnd, boolean verGeneraciones) {
        // Ramped half-and-half: profundidades repartidas y la mitad full, la mitad grow
        int nProf = profIniMax - profIniMin + 1;
        List<Nodo> pob = new ArrayList<>();
        for (int i = 0; i < tamPoblacion; i++) {
            pob.add(Operadores.generar(rnd, profIniMin + i % nProf, i % 2 == 1));
        }
        Evaluacion.Aptitud[] apt = evaluar(pob, null);
        int evaluaciones = tamPoblacion;
        int gen = 0;
        while (true) {
            int b = 0;
            for (int i = 1; i < tamPoblacion; i++) {
                if (apt[i].ecm() < apt[b].ecm()) {
                    b = i;
                }
            }
            if (verGeneraciones) {
                double tamMedio = pob.stream().mapToInt(Nodo::tamano).average().orElse(0);
                System.out.printf("Gen %2d (%5d eval.): ECM = %s, hits = %d, tamaño medio = %s%n", gen,
                        evaluaciones, num(apt[b].ecm(), 4), apt[b].hits(), num(tamMedio, 1));
            }
            if (apt[b].hits() == Evaluacion.DATOS.length
                    || evaluaciones + tamPoblacion - 1 > maxEvaluaciones) {
                return new Resultado(pob.get(b), apt[b], gen, evaluaciones);
            }
            List<Nodo> hijos = new ArrayList<>();
            hijos.add(pob.get(b));                                    // elitismo
            while (hijos.size() < tamPoblacion) {
                Nodo[] nuevos;
                if (rnd.siguiente() < probCruce) {
                    Nodo p1 = pob.get(Operadores.torneo(apt, tamTorneo, rnd));
                    Nodo p2 = pob.get(Operadores.torneo(apt, tamTorneo, rnd));
                    nuevos = Operadores.cruce(p1, p2, rnd);
                } else {
                    nuevos = new Nodo[]{Operadores.mutacion(pob.get(Operadores.torneo(apt, tamTorneo, rnd)), rnd)};
                }
                for (Nodo h : nuevos) {
                    // Límite de profundidad: los hijos demasiado profundos se descartan
                    if (h.profundidad() <= profMax && hijos.size() < tamPoblacion) {
                        hijos.add(h);
                    }
                }
            }
            apt = evaluar(hijos, apt[b]);
            pob = hijos;
            evaluaciones += tamPoblacion - 1;
            gen++;
        }
    }

    /** Evalúa la población; si se da la aptitud de la élite (posición 0), no se reevalúa. */
    private static Evaluacion.Aptitud[] evaluar(List<Nodo> pob, Evaluacion.Aptitud elite) {
        Evaluacion.Aptitud[] apt = new Evaluacion.Aptitud[pob.size()];
        for (int i = 0; i < pob.size(); i++) {
            apt[i] = (i == 0 && elite != null) ? elite : Evaluacion.evaluar(pob.get(i));
        }
        return apt;
    }
}

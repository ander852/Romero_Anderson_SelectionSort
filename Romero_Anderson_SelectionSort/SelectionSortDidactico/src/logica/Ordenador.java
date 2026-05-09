package logica;

import java.util.ArrayList;
import java.util.List;

public class Ordenador {

    /**
     * Ejecuta Selection Sort y devuelve todos los pasos para visualización.
     */
    public static List<Paso> selectionSortConPasos(int[] arreglo) {
        List<Paso> pasos = new ArrayList<>();
        int[] arr = arreglo.clone();
        int n = arr.length;

        for (int i = 0; i < n - 1; i++) {
            int indiceMinimo = i;
            // Avisamos que comenzamos a buscar el mínimo desde i
            pasos.add(new Paso(Paso.Tipo.BUSCAR_MIN, i, -1, arr));

            for (int j = i + 1; j < n; j++) {
                // Comparación: se compara arr[j] con arr[indiceMinimo]
                pasos.add(new Paso(Paso.Tipo.COMPARAR, indiceMinimo, j, arr));
                if (arr[j] < arr[indiceMinimo]) {
                    indiceMinimo = j;
                    pasos.add(new Paso(Paso.Tipo.MIN_ENCONTRADO, indiceMinimo, -1, arr));
                }
            }

            // Intercambio si el mínimo no es el actual
            if (indiceMinimo != i) {
                int temp = arr[i];
                arr[i] = arr[indiceMinimo];
                arr[indiceMinimo] = temp;
                pasos.add(new Paso(Paso.Tipo.INTERCAMBIO, i, indiceMinimo, arr));
            } else {
                // Si ya está en su lugar, igualmente registramos que no hubo intercambio
                pasos.add(new Paso(Paso.Tipo.INTERCAMBIO, i, i, arr));
            }
        }
        return pasos;
    }

    /**
     * Versión sin registro de pasos para medir tiempo.
     */
    public static void selectionSortSimple(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                }
            }
            // Intercambio
            int temp = arr[i];
            arr[i] = arr[minIdx];
            arr[minIdx] = temp;
        }
    }
}
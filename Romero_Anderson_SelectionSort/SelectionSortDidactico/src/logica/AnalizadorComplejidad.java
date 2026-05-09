package logica;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorComplejidad {
    public static class Resultado {
        public int n;
        public long tiempoMs;
        public Resultado(int n, long t) { this.n = n; this.tiempoMs = t; }
    }

    public static List<Resultado> analizar(int[] tamanos, int repeticiones) {
        List<Resultado> resultados = new ArrayList<>();
        for (int n : tamanos) {
            long total = 0;
            for (int r = 0; r < repeticiones; r++) {
                int[] arr = new int[n];
                for (int i = 0; i < n; i++) arr[i] = (int)(Math.random() * n);
                long inicio = System.nanoTime();
                Ordenador.selectionSortSimple(arr);
                long fin = System.nanoTime();
                total += (fin - inicio);
            }
            long promedioNs = total / repeticiones;
            resultados.add(new Resultado(n, promedioNs / 1_000)); // microsegundos
        }
        return resultados;
    }
}
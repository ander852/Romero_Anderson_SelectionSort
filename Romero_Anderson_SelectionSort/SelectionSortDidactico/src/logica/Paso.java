package logica;

public class Paso {
    public enum Tipo {
        BUSCAR_MIN,     // se está recorriendo para encontrar el mínimo
        COMPARAR,       // se compara arr[j] con el mínimo actual
        MIN_ENCONTRADO, // se ha encontrado un nuevo mínimo
        INTERCAMBIO     // se intercambia el mínimo con la posición actual
    }
    public Tipo tipo;
    public int indiceA;      // posición actual o índice del mínimo
    public int indiceB;      // índice con el que se compara o destino del intercambio
    public int[] estadoArreglo;

    public Paso(Tipo tipo, int a, int b, int[] estado) {
        this.tipo = tipo;
        this.indiceA = a;
        this.indiceB = b;
        this.estadoArreglo = estado.clone();
    }
}
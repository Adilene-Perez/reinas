import java.util.Arrays;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Clase Reina que implementa la solucion al problema de las n-reinas utilizando backtracking.
 */
public class ReinaParalela {

    //Actividad 2
    private static class TrabajadorReinas implements Runnable{
        private int idHilo;  //Identifica el hilo actual
        private int totalHilos;  //Indica cuantos hilos se crearon
        private int soluciones;  //Almacena la soluciones encontradas por ese hilo

        //Contructor 
        public TrabajadorReinas(int idHilo, int totalHilos){
            this.idHilo = idHilo;
            this.totalHilos = totalHilos;
            this.soluciones = 0;
        }

        //Metodo para recueperar el resultado parcial
        public int getSoluciones(){
            return soluciones;
        }

        //Actividad 3
        private int calcularDesde(Tablero inicial){
            int numSol = 0;
            LinkedList<Tablero> lista = new LinkedList<>();

            lista.add(inicial);

            Tablero elem; 
            Tablero nuevo; 
            int r;
            int[] tab;

            //Instanciamos un objeto Reina temporal para usar el metodo esComida
            Reina validador = new Reina();

            try{
                while ((elem = lista.removeLast()) != null){
                    r = elem.getRenglon();
                    tab = elem.getTablero();

                    if (r < Tablero.TAM){
                        for (int col = 0; col < Tablero.TAM; col ++){
                            if (!validador.esComida(col, elem)){
                                tab[r] = col;
                                nuevo = new Tablero(tab.clone(), r + 1);
                                tab[r] = -1;
                                lista.add(nuevo);
                            }
                        }
                    } else{
                        numSol += 1;
                    }
                }
            } catch (NoSuchElementException e){

            }

            return numSol;
        }

        //Actividad 4
        @Override
        public void run(){
            int totalLocal = 0;

            //Reparto ciclico de columnas del primer renglon entre hilos
            for(int col = idHilo; col < Tablero.TAM; col += totalHilos){
                int[] tab = new int[Tablero.TAM];

                for(int i = 0; i < Tablero.TAM; i++){
                    tab[i] = -1;
                }

                tab[0] = col;
                Tablero inicial = new Tablero(tab, 1);

                totalLocal +=calcularDesde(inicial);
            }

            soluciones = totalLocal;
        }
    }

    // Lista enlazada para almacenar los diferentes estados del tablero durante la busqueda de soluciones.
    private LinkedList<Tablero> L = new LinkedList<Tablero>();

    /**
     * Constructor por defecto de la clase Reina.
     */
    public ReinaParalela() {
        // Inicializacion vacia.
    }

    /**
     * Constructor que inicializa la lista con un tablero inicial.
     * 
     * @param t Tablero inicial con el que se comienza la solucion.
     */
    public ReinaParalela(Tablero t) {
        L.add(t);
    }

    /**
     * Verifica si una reina en la columna especificada seria comida por otra reina
     * ya colocada en el tablero.
     * 
     * @param col     Columna donde se intenta colocar la reina.
     * @param tablero El estado actual del tablero.
     * @return true si la reina seria comida, false en caso contrario.
     */
    boolean esComida(int col, Tablero tablero) {
        boolean comida = true; // Inicialmente asumimos que la reina seria comida.
        int i, j = 0;
        int reng = tablero.getRenglon(); // Obtener el renglon actual del tablero.
        i = reng - 1;
        int[] tab = tablero.getTablero(); // Obtener el arreglo que representa el tablero.

        // Verificar si hay una reina en la misma columna en filas anteriores.
        while ((i >= 0) && (tab[i] != col)) {
            i--;
        }

        if (i < 0) {
            // Verificar la diagonal izquierda hacia arriba.
            i = reng - 1;
            j = col - 1;
            while ((i >= 0) && (j >= 0) && (tab[i] != j)) {
                i--;
                j--;
            }

            if ((i < 0) || (j < 0)) {
                // Verificar la diagonal derecha hacia arriba.
                i = reng - 1;
                j = col + 1;
                while ((i >= 0) && (j < Tablero.TAM) && (tab[i] != j)) {
                    i--;
                    j++;
                }

                if ((i < 0) || (j >= Tablero.TAM)) {
                    comida = false; // Si no hay ninguna amenaza, la reina no seria comida.
                }
            }
        }

        return comida;
    }
    

    /**
     * Calcula el numero de soluciones posibles para el problema de las n-reinas.
     * 
     * @return El numero de soluciones encontradas.
     */
    int calcularReinas() {
        int num_sol = 0; // Contador para el numero de soluciones encontradas.
        Tablero elem;
        Tablero nuevo;
        int r;
        int[] tab;

        try {
            // Mientras haya tableros en la lista, seguir procesando.
            while ((elem = L.removeLast()) != null) {
                r = elem.getRenglon(); // Obtener el renglon actual.
                tab = elem.getTablero(); // Obtener el estado actual del tablero.

                // Si el tablero no esta completo, intentar colocar una reina en cada columna.
                if (r < Tablero.TAM) {
                    for (int col = 0; col < Tablero.TAM; col++) {
                        if (!esComida(col, elem)) { // Si no hay amenazas, colocar la reina.
                            tab[r] = col; // Colocar la reina en la columna actual.
                            nuevo = new Tablero(tab.clone(), r + 1); // Crear un nuevo tablero con esta colocacion.
                            tab[r] = -1; // Restaurar el tablero original.
                            L.add(nuevo); // Agregar el nuevo tablero a la lista.
                        }
                    }
                } else {
                    // Si el tablero esta completo y valido, incrementa el contador de soluciones.
                    num_sol += 1;
                }
            }
        } catch (NoSuchElementException e) {
            // Capturar la excepcion si la lista esta vacia, finalizando la busqueda.
        }

        return num_sol;
    }

    /**
     * Metodo principal para ejecutar el programa.
     * 
     * @param n Dimension del tablero (n x n).
     */
    public static void main(String[] args) {

        //Actividad 5
        int procesadores = Runtime.getRuntime().availableProcessors();
        int numHilos = Math.min(procesadores, Tablero.TAM);

        Thread[] hilos = new Thread[numHilos];
        TrabajadorReinas[] trabajadores = new TrabajadorReinas[numHilos];

        System.out.println("Reinas Parelelo");
        System.out.println("Tablero: " + Tablero.TAM);
        System.out.println("Procesadores disponibles: " + procesadores);
        System.out.println("Hilos a crear: " + numHilos);

        //Actividad 6
        long inicio = System.nanoTime();

        //Listing 8
        for (int i = 0; i < numHilos; i++) {
            trabajadores[i] = new TrabajadorReinas(i, numHilos);
            hilos[i] = new Thread(trabajadores[i], "Hilo-Reinas-" + i);
            hilos[i].start();
        }

        //Listing 9
        int totalSoluciones = 0;


        //Me pidio agregar la excepcion
        try {
            for (int i = 0; i < numHilos; i++) {
                hilos[i].join(); 
                totalSoluciones += trabajadores[i].getSoluciones(); 
            }
        } catch (InterruptedException e) {
            System.err.println("Error: Ejecución interrumpida.");
        }

        long fin = System.nanoTime();
        double tiempoSegundos = (fin - inicio) / 1_000_000_000.0;

        System.out.println("Tiempo: " + tiempoSegundos + " segundos");        
    }
}
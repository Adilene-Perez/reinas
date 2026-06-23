# Uso de hilos con Rennable en el problema de las N-Reinas

Comparacion entre la version secuencial y la version paralela 

Al ejecutar ambas versiones, se puede observar que el rendimiento depende directamente del tamaño del tablero y de la infraestructura del Hardware (Cantidad de nucleos). 

1. Para tableros chicos (TAM <= 8) 
    La version secuencial puede llegar a ser ligeramente mas rapidad o empatar con la version paralela. Esto es por el costo de procesamiento que le toma al Sistema Operativo instanciar los hilos, repartir las tareas y sincronizarlos. 

# Secuencial Pequeña

![Secuencial Pequeña](imagenes/ReinasSecuencialP.png)

# Paralelo Pequeña

![Paralelo Pequeña](imagenes/ReinasParaleloP.png)

2. Para tableros grandes (TAM >= 12)
    La version paralela nos muestra una aceleracion considerable. Mientras que la version secuencial procesa una sola columna del primer renglon a la vez, la version concuerrente distribuye de forma ciclica estas ramas entre los procesadores. 

# Secuencial grande

![Secuencial Grande](imagenes/ReinasSecuencialG.png)

# Paralelo Grande 
![Paralelo Grande](imagenes/ReinasParaleloG.png)

# Preguntas de analisis

    1. ¿Que parte del algoritmo se paralelizo?
    Se paralelizo la exploracion inicial del arbol. El espacio de busquedad se dividio distribuyendo las posibles columnas validas del primer renglon.

    2. ¿Por que se eligio repartir el primer renglon?
    Al asignar cada columna del primer renglon a subproblemas independientes, el arbol de busquedad jerarquico se rompe de manera equitativa.

    3. ¿Cada hilo comparte la misma lista de tablero o tiene su propia lista?
    Cada hilo instancia y manipula su propia lista local dentro del metodo. No existe ninguna lista global ni compartidas en memoria.

    4. ¿Porque se usa join()?
    Es una primitiva de sincronizacion provista por el Sistema Operativo que suspende la ejecucion del hilo que lo invoca hasta que el hilo objetivo sobre el cual se llama complete totalmente su ejecucion.

    5. ¿Que pasaria si el programa principal no esperara a los hilos?
    Continuaria ejecutandose de forma asincrona en paralelo con los hilos trabajadores. 

    6. ¿Por qué no se necesita synchronized en esta versión?
    No se requiere la palabra clave porque el diseño implementa el principio de concurrencia sin estado compartido.

    7. ¿El numero de hilos debe ser siempre igual al numero de procesadores? 
    No necesariamente. Para tareas limitadas por CPU, lo óptimo es que el número de hilos coincida con el número de procesadores lógicos para aprovechar al máximo el hardware sin saturarlo.

    8. ¿La version paralela siempre sera mas rapida que la secuencial? 
    NO necesariamente. Para cargas de trabajo muy pequeñas, la versión secuencial suele ser más rápida. Esto se debe a que el tiempo requerido por el Sistema Operativo para la creación, planificación, administración y posterior sincronización de los hilos supera por mucho al brevísimo tiempo que toma resolver el problema secuencialmente.
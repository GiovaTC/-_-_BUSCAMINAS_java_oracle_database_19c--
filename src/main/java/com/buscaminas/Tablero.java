package com.buscaminas;

import java.util.Random;

public class Tablero {

    private final int TAMANO = 9;
    private final int TOTAL_MINAS = 10;

    private final int[][] tablero = new int[TAMANO][TAMANO];

    private final boolean[][] visible = new boolean[TAMANO][TAMANO];    
    
    public Tablero()
    {
        generarMinas();
        calcularNumeros();
    }

    private void generarMinas() {

        Random random = new Random();
        int minas = 0;

        while (minas < TOTAL_MINAS)
        {
            int fila = random.nextInt(TAMANO);
            int columna = random.nextInt(TAMANO);

            if (tablero[fila][columna] != -1)
            {
                tablero[fila][columna] = -1;

                minas++;
            }
        }
    }   

    private void calcularNumeros() {
    }
}

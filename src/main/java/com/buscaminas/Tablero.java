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

        for (int f = 0; f < TAMANO; f++)
        {
            for (int c = 0; c < TAMANO; c++)
            {
                if (tablero[f][c] == -1)
                {
                    continue;
                }

                int contador = 0;
                for (int i = -1; i <= 1; i++)
                {
                    for (int j = -1; j <= 1; j++)
                    {
                        int nf = f + i;
                        int nc = c + j;

                        if (nf >= 0 && nf < TAMANO &&
                            nc >= 0 && nc < TAMANO &&
                            tablero[nf][nc] == -1)
                            {
                                contador++;
                            }
                    }
                }
                tablero[f][c] = contador++;
            }
        }
    }

    public int revelar(int fila, int columna)
    {
        visible[fila][columna] = true;

        return tablero[fila][columna];
    }      
}

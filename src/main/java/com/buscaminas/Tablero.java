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

    private void calcularNumeros() {
    }

    private void generarMinas() {
        
    }
}

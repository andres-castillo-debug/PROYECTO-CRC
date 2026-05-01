/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package control;

import entidades.Direccion;
import entidades.Fantasma;
import entidades.Pacman;
import estructura.Laberinto;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TARJETA CRC: IA del Fantasma
 * Tipo: Controlador
 *
 * RESPONSABILIDADES:
 *   - Calcular la siguiente posicion del Fantasma
 *   - Implementar el algoritmo de persecucion (pathfinding)
 *   - Implementar movimiento de huida cuando el Fantasma esta asustado
 *   - Determinar la mejor direccion segun el estado del fantasma
 *
 * COLABORADORES:
 *   - Fantasma  (al que le indica el movimiento)
 *   - Laberinto (para conocer los movimientos validos)
 *   - Pacman    (como objetivo de persecucion o huida)
 *
 * ANALOGIA SynapseLogic:
 *   La IA del Fantasma buscando a Pacman es equivalente al
 *   Analizador de Resiliencia buscando caminos cortos entre neuronas.
 */
public class IAFantasma {

    // -------------------------------------------------------------------------
    // ATRIBUTOS
    // -------------------------------------------------------------------------
    private final Laberinto laberinto;
    private final Random    aleatorio;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public IAFantasma(Laberinto laberinto) {
        this.laberinto = laberinto;
        this.aleatorio = new Random();
        System.out.println("[IAFantasma] Sistema de IA inicializado.");
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad PRINCIPAL: Calcular y ejecutar el movimiento del fantasma.
     * La estrategia depende del estado del fantasma.
     *
     * @param fantasma el fantasma a mover
     * @param pacman   el objetivo (para perseguir o huir)
     */
    public void actualizarMovimiento(Fantasma fantasma, Pacman pacman) {
        int[] siguientePosicion = switch (fantasma.getEstado()) {
            case CAZADOR   -> calcularMovimientoPersecucion(fantasma, pacman);
            case ASUSTADO  -> calcularMovimientoHuida(fantasma, pacman);
            case MUERTO    -> new int[]{ fantasma.getX(), fantasma.getY() };
        };

        fantasma.moverHacia(siguientePosicion[0], siguientePosicion[1]);
    }

    /**
     * Responsabilidad: Calcular el movimiento optimo para perseguir a Pacman.
     * Algoritmo: Greedy Heuristic (minimiza distancia Manhattan a Pacman)
     *
     * @param fantasma el fantasma perseguidor
     * @param pacman   el objetivo
     * @return array [x, y] de la siguiente posicion
     */
    private int[] calcularMovimientoPersecucion(Fantasma fantasma, Pacman pacman) {
        List<int[]> movimientosValidos = obtenerMovimientosValidos(fantasma.getX(), fantasma.getY());

        if (movimientosValidos.isEmpty()) {
            return new int[]{ fantasma.getX(), fantasma.getY() };
        }

        // Seleccionar el movimiento que minimiza la distancia a Pacman
        int[] mejorMovimiento = movimientosValidos.get(0);
        int   menorDistancia  = Integer.MAX_VALUE;

        for (int[] movimiento : movimientosValidos) {
            int distancia = distanciaManhattan(movimiento[0], movimiento[1], pacman.getX(), pacman.getY());
            if (distancia < menorDistancia) {
                menorDistancia  = distancia;
                mejorMovimiento = movimiento;
            }
        }

        System.out.println("[IAFantasma] Perseguir: mejor movimiento -> ("
                + mejorMovimiento[0] + "," + mejorMovimiento[1] + ")");
        return mejorMovimiento;
    }

    /**
     * Responsabilidad: Calcular el movimiento de huida (inverso a la persecucion).
     *
     * @param fantasma el fantasma asustado
     * @param pacman   el enemigo a evadir
     * @return array [x, y] de la siguiente posicion
     */
    private int[] calcularMovimientoHuida(Fantasma fantasma, Pacman pacman) {
        List<int[]> movimientosValidos = obtenerMovimientosValidos(fantasma.getX(), fantasma.getY());

        if (movimientosValidos.isEmpty()) {
            return new int[]{ fantasma.getX(), fantasma.getY() };
        }

        // Seleccionar el movimiento que MAXIMIZA la distancia a Pacman
        int[] mejorMovimiento = movimientosValidos.get(0);
        int   mayorDistancia  = -1;

        for (int[] movimiento : movimientosValidos) {
            int distancia = distanciaManhattan(movimiento[0], movimiento[1], pacman.getX(), pacman.getY());
            if (distancia > mayorDistancia) {
                mayorDistancia  = distancia;
                mejorMovimiento = movimiento;
            }
        }

        System.out.println("[IAFantasma] Huida: mejor movimiento -> ("
                + mejorMovimiento[0] + "," + mejorMovimiento[1] + ")");
        return mejorMovimiento;
    }

    /**
     * Responsabilidad: Obtener todos los movimientos validos desde una posicion.
     * COLABORADOR: Laberinto (valida cada candidato)
     *
     * @param x columna actual
     * @param y fila actual
     * @return lista de posiciones [x, y] accesibles
     */
    private List<int[]> obtenerMovimientosValidos(int x, int y) {
        List<int[]> validos = new ArrayList<>();

        for (Direccion dir : Direccion.values()) {
            if (dir == Direccion.NINGUNA) continue;
            int nx = x + dir.getDeltaX();
            int ny = y + dir.getDeltaY();
            if (laberinto.esMovimientoValido(nx, ny)) {
                validos.add(new int[]{ nx, ny });
            }
        }
        return validos;
    }

    /**
     * Responsabilidad: Calcular distancia Manhattan entre dos puntos.
     * Heuristica usada para el pathfinding.
     */
    private int distanciaManhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }
}


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructura;

import entidades.Punto;

import java.util.ArrayList;
import java.util.List;

/**
 * TARJETA CRC: Laberinto
 * Tipo: Entidad (Estructura)
 *
 * RESPONSABILIDADES:
 *   - Almacenar la disposicion de paredes y pasillos
 *   - Validar si un movimiento es posible (deteccion de muros)
 *   - Almacenar y proveer los Puntos del nivel
 *   - Reponer los puntos al reiniciar el nivel
 *   - Verificar si el nivel ha sido completado
 *
 * COLABORADORES:
 *   - Punto (gestiona la coleccion de puntos del nivel)
 *
 * ANALOGIA SynapseLogic:
 *   El Laberinto es al Pacman lo que el Grafo es a la Neurona.
 */
public class Laberinto {

    // -------------------------------------------------------------------------
    // REPRESENTACION INTERNA DEL MAPA
    // 1 = pared  |  0 = pasillo libre
    // -------------------------------------------------------------------------
    private static final int PARED   = 1;
    private static final int PASILLO = 0;

    // Atributos
    private final int[][] mapa;
    private final int anchoColumnas;
    private final int altoFilas;
    private final List<Punto> puntos;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR: Laberinto de 10x10 por defecto
    // -------------------------------------------------------------------------
    public Laberinto() {
        this.mapa = construirMapaDefecto();
        this.altoFilas    = mapa.length;
        this.anchoColumnas = mapa[0].length;
        this.puntos = new ArrayList<>();
        inicializarPuntos();
        System.out.println("[Laberinto] Construido. Dimensiones: " + anchoColumnas + "x" + altoFilas);
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES (lo que el Laberinto HACE)
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad PRINCIPAL: Validar si un movimiento es posible.
     * Este metodo es el SERVIDOR en la relacion cliente-servidor con Pacman.
     *
     * @param x columna objetivo
     * @param y fila objetivo
     * @return true si la celda es un pasillo transitable
     */
    public boolean esMovimientoValido(int x, int y) {
        // Verificar limites del mapa
        if (x < 0 || x >= anchoColumnas || y < 0 || y >= altoFilas) {
            System.out.println("[Laberinto] Posicion (" + x + "," + y + ") fuera de limites.");
            return false;
        }

        boolean valido = mapa[y][x] == PASILLO;
        System.out.println("[Laberinto] Validacion (" + x + "," + y + "): " + (valido ? "LIBRE" : "PARED"));
        return valido;
    }

    /**
     * Responsabilidad: Obtener el Punto que existe en una posicion dada.
     * Colabora con Pacman para la deteccion de consumo.
     *
     * @param x columna
     * @param y fila
     * @return Punto en esa posicion, o null si no existe
     */
    public Punto obtenerPuntoEn(int x, int y) {
        return puntos.stream()
                .filter(p -> p.getX() == x && p.getY() == y)
                .findFirst()
                .orElse(null);
    }

    /**
     * Responsabilidad: Reponer todos los puntos al iniciar un nuevo nivel.
     * COLABORADOR: Punto (cada punto se reinicia a si mismo)
     */
    public void reponerPuntos() {
        puntos.forEach(Punto::reiniciar);
        System.out.println("[Laberinto] Todos los puntos repuestos para nuevo nivel.");
    }

    /**
     * Responsabilidad: Verificar si el nivel ha sido completado
     * (todos los puntos consumidos).
     *
     * @return true si no quedan puntos por consumir
     */
    public boolean nivelCompletado() {
        boolean completado = puntos.stream().allMatch(Punto::isConsumido);
        if (completado) {
            System.out.println("[Laberinto] Nivel completado! Todos los puntos consumidos.");
        }
        return completado;
    }

    /**
     * Responsabilidad: Contar puntos restantes.
     */
    public long contarPuntosRestantes() {
        return puntos.stream().filter(p -> !p.isConsumido()).count();
    }

    // -------------------------------------------------------------------------
    // METODOS PRIVADOS DE CONSTRUCCION
    // -------------------------------------------------------------------------

    /**
     * Construye el mapa del laberinto.
     * 1 = pared, 0 = pasillo
     */
    private int[][] construirMapaDefecto() {
        return new int[][] {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 1},
            {1, 0, 1, 0, 1, 0, 1, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 0, 1, 1, 1, 0, 1},
            {1, 0, 0, 1, 0, 0, 0, 1, 0, 1},
            {1, 0, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
    }

    /**
     * Coloca Puntos en todas las celdas de pasillo.
     * El punto en posicion (1,1) es un power-up.
     */
    private void inicializarPuntos() {
        for (int fila = 0; fila < altoFilas; fila++) {
            for (int col = 0; col < anchoColumnas; col++) {
                if (mapa[fila][col] == PASILLO) {
                    boolean esPowerUp = (col == 1 && fila == 1) ||
                                        (col == 8 && fila == 1) ||
                                        (col == 1 && fila == 8) ||
                                        (col == 8 && fila == 8);
                    puntos.add(new Punto(col, fila, esPowerUp));
                }
            }
        }
        System.out.println("[Laberinto] " + puntos.size() + " puntos inicializados.");
    }

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------
    public int getAncho()       { return anchoColumnas; }
    public int getAlto()        { return altoFilas; }
    public List<Punto> getPuntos() { return puntos; }

    public int[][] getMapa()    { return mapa; }
}


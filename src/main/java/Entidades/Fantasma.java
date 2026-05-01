/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

import estructura.Laberinto;

/**
 * TARJETA CRC: Fantasma
 * Tipo: Entidad
 *
 * RESPONSABILIDADES:
 *   - Mantener su posicion y estado (CAZADOR/ASUSTADO/MUERTO)
 *   - Moverse segun la IA que lo controla
 *   - Cambiar de estado ante power-ups de Pacman
 *   - Ser eliminado y regresar a base
 *
 * COLABORADORES:
 *   - Laberinto   (valida movimientos)
 *   - IAFantasma  (determina la siguiente posicion)
 */
public class Fantasma {

    // -------------------------------------------------------------------------
    // ATRIBUTOS (lo que el Fantasma SABE)
    // -------------------------------------------------------------------------
    private final String nombre;
    private int x;
    private int y;
    private final int xBase;
    private final int yBase;
    private EstadoFantasma estado;

    // Colaboradores
    private final Laberinto laberinto;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public Fantasma(String nombre, int xInicial, int yInicial, Laberinto laberinto) {
        this.nombre    = nombre;
        this.x         = xInicial;
        this.y         = yInicial;
        this.xBase     = xInicial;
        this.yBase     = yInicial;
        this.laberinto = laberinto;
        this.estado    = EstadoFantasma.CAZADOR;
        System.out.println("[Fantasma:" + nombre + "] Inicializado en (" + x + "," + y + ")");
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Moverse a una posicion indicada por la IA.
     * COLABORADOR: IAFantasma (quien calcula la posicion objetivo)
     *
     * @param nuevoX posicion X calculada por la IA
     * @param nuevoY posicion Y calculada por la IA
     */
    public boolean moverHacia(int nuevoX, int nuevoY) {
        if (estado == EstadoFantasma.MUERTO) {
            regresarABase();
            return false;
        }

        // Valida con el Laberinto (COLABORACION)
        if (laberinto.esMovimientoValido(nuevoX, nuevoY)) {
            this.x = nuevoX;
            this.y = nuevoY;
            System.out.println("[Fantasma:" + nombre + "] Movido a (" + x + "," + y + ") [" + estado + "]");
            return true;
        }
        return false;
    }

    /**
     * Responsabilidad: Cambiar a estado ASUSTADO cuando Pacman activa power-up.
     */
    public void asustarse() {
        if (estado == EstadoFantasma.CAZADOR) {
            estado = EstadoFantasma.ASUSTADO;
            System.out.println("[Fantasma:" + nombre + "] Cambiado a estado ASUSTADO.");
        }
    }

    /**
     * Responsabilidad: Recuperarse del estado asustado.
     */
    public void recuperarse() {
        if (estado == EstadoFantasma.ASUSTADO) {
            estado = EstadoFantasma.CAZADOR;
            System.out.println("[Fantasma:" + nombre + "] Recuperado, volviendo a modo CAZADOR.");
        }
    }

    /**
     * Responsabilidad: Ser eliminado por Pacman en modo poder.
     */
    public void serEliminado() {
        estado = EstadoFantasma.MUERTO;
        System.out.println("[Fantasma:" + nombre + "] Eliminado! Regresando a base...");
        regresarABase();
    }

    /**
     * Responsabilidad: Regresar a la posicion base.
     */
    private void regresarABase() {
        this.x  = xBase;
        this.y  = yBase;
        this.estado = EstadoFantasma.CAZADOR;
        System.out.println("[Fantasma:" + nombre + "] Regresado a base en (" + xBase + "," + yBase + ")");
    }

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------
    public String getNombre()         { return nombre; }
    public int getX()                 { return x; }
    public int getY()                 { return y; }
    public EstadoFantasma getEstado() { return estado; }
}


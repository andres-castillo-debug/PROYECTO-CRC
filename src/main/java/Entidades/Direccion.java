/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 * Enumeración de direcciones posibles de movimiento.
 */
public enum Direccion {
    ARRIBA, ABAJO, IZQUIERDA, DERECHA, NINGUNA;

    /**
     * Obtiene el delta X asociado a una dirección.
     */
    public int getDeltaX() {
        return switch (this) {
            case IZQUIERDA -> -1;
            case DERECHA   ->  1;
            default        ->  0;
        };
    }

    /**
     * Obtiene el delta Y asociado a una dirección.
     */
    public int getDeltaY() {
        return switch (this) {
            case ARRIBA -> -1;
            case ABAJO  ->  1;
            default     ->  0;
        };
    }
}

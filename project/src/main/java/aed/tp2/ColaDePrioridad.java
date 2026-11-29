package aed.tp2;

import java.util.ArrayList;

interface ColaDePrioridad <T>{    
    /**
     * Ubica el elemento respetando el orden de prioridad
     * 
     * 
     */
    public Handle<T> insertar(T elem);
    /**
     * Reemplaza el máximo por el "último" elemento
     * respetando el orden de prioridad y devuelve el máximo
     * 
     */
    public Handle<T> eliminarMaximo();
    /**
     * Devuelve un ArrayList con los valores de los nMax
     * mejores, siguiendo el orden de prioridad (mayor a menor)
     * 
     */
    public ArrayList<T> nMejores(int nMax);

    
}

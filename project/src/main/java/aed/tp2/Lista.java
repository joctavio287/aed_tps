package aed.tp2;

public interface Lista <T> {

    /**
     * Devuelve la cantidad de elementos en la lista
     */
    public int tamaño();
    

    /**
     * Agrega un elemento al final de la lista y devuelve un Handle
     */
    public Handle<T> agregarAtras(T elem);

    /**
     * Elimina el elemento en el índice i
     * y devuelve el valor 
     */
    public T eliminar(int i);
    
    /**
     * Devuelve un iterador sobre la lista
     */
    public Iterador<T> iterador();

} 

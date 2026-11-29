package aed.tp2;
import static java.lang.Math.min;

import java.util.ArrayList;

class MaxHeap <T extends Comparable<T>> implements ColaDePrioridad<T>{
    private ArrayList<HandleMH> _arreglo_handles;

    public MaxHeap() {
        _arreglo_handles = new ArrayList<HandleMH>();
    }

    private class HandleMH implements Handle<T>{
        private int indice;
        private T valor;

        private HandleMH(int ind, T val){
            this.indice = ind;
            this.valor = val;
        }

        public T valor(){
            return this.valor;
        }

        public void eliminar(){ // O(logN) peor caso
            int n = MaxHeap.this._arreglo_handles.size();
            int indice_a_eliminar = this.getIndice();

            if (indice_a_eliminar==n-1){
                MaxHeap.this._arreglo_handles.remove(n-1);        
            }
            else{
                intercambio(indice_a_eliminar, n-1);
                MaxHeap.this._arreglo_handles.remove(n-1);        
                // En verdad tiene que subir ó bajar, pero sea cual sea el caso
                // la  operación complementaria es gratis (solo una comparación)
                //  O(logN) peor caso estas dos operaciones
                subir(indice_a_eliminar); 
                bajar(indice_a_eliminar); 
            }
            return ;
        }

        public void modificar(T valor_a_modificar){ // O(logN) peor caso
            int indice_actual = this.getIndice();
            this.valor = valor_a_modificar;
            // En verdad tiene que subir ó bajar, pero sea cual sea el caso
            // la  operación complementaria es gratis (solo una comparación)
            // O(logN) promedio estas dos operaciones
            subir(indice_actual); 
            bajar(indice_actual); 
            return;
        }

        public void setIndice(int indice){
            this.indice = indice;
        }
        
        public int getIndice(){
            return this.indice;
        }
        
        public boolean equals(Handle<T> handle_a_comparar){
            return this.valor().equals(handle_a_comparar.valor());
        }

        public String toString(){
            return this.valor().toString();
        }
    }
    
    private void intercambio(int indice1, int indice2){
        HandleMH handle1 = this._arreglo_handles.get(indice1);
        HandleMH handle2 = this._arreglo_handles.get(indice2);
        this._arreglo_handles.set(indice1, handle2);
        this._arreglo_handles.set(indice2, handle1);
        handle1.setIndice(indice2);
        handle2.setIndice(indice1);
    }
    private int comparacion(int indice1, int indice2){
        return this._arreglo_handles.get(indice1).valor().compareTo(this._arreglo_handles.get(indice2).valor());
    }
    private void subir(int indice_a_subir){ // O(logN) peor caso
        // El índice del padre es siempre (indice_a_subir-1)/2
        while (indice_a_subir>0 && comparacion(indice_a_subir, (int) (indice_a_subir-1)/2)>0){
            intercambio(indice_a_subir, (int)(indice_a_subir-1)/2);
            indice_a_subir = (int) (indice_a_subir-1)/2;
        }
        return;
    }
    private void bajar(int indice_a_bajar){ // O(logN) peor caso
        // Hacemos un while hasta llegar al borde del arreglo
        // si se rompe es porque tenía que bajar hasta abajo de todo
        // Los hijos de un nodo están en 2*indice_a_bajar+1 y 2*indice_a_bajar+2
        int n = this._arreglo_handles.size();

        // Lo chequeamos con el hijo izquierdo para ver si tiene que baja o no
        // porque si lo hicieramos con el derecho la comparación con el izquierdo quedaría afuera
        while (2*indice_a_bajar+1<n){
            // Lo definimos como el hijo izquierdo, y si el derecho es mayor, lo cambiamos al derech
            int indice_hijo_mayor = 2*indice_a_bajar+1;
            if (indice_hijo_mayor+1<n && comparacion(indice_hijo_mayor+1, indice_hijo_mayor)>0){
                indice_hijo_mayor++;
            }
            // Si el mayor es más grande que el padre se cambian
            if (comparacion(indice_hijo_mayor, indice_a_bajar)>0){
                intercambio(indice_a_bajar, indice_hijo_mayor);
                indice_a_bajar = indice_hijo_mayor;
            } 
            else {
                break;
            }
        }
        // En caso de que 2*indice_a_bajar+1>=n es que no tiene hijos y no se puede bajar más
    }

    public Handle<T> insertar(T elem){
        int n = this._arreglo_handles.size();

        HandleMH handle_nuevo = new HandleMH(n, elem);
        this._arreglo_handles.add(handle_nuevo);
        subir(n); // O(logN) peor caso
        return handle_nuevo;
    };

    public ArrayList<T> nMejores(int nMax){ // O(nMax*logU) peor caso
        int m = min(nMax, this._arreglo_handles.size());
        ArrayList<HandleMH> contenedor_handles = new ArrayList<HandleMH>();
        ArrayList<T> ranking = new ArrayList<T>();
        for (int i=0; i<m; i++){ // O(nMax) peor caso
            HandleMH handle = this._arreglo_handles.get(0);
            handle.eliminar(); // O(logN)
            contenedor_handles.add(i, handle);
            ranking.add(i, handle.valor());
        }
        // reinsertamos los elementos eliminados exactamente en el mismo orden
        for (int i=m-1; i>=0; i--){ // O(nMax) peor caso
            this._arreglo_handles.add(contenedor_handles.get(i));
            subir(this._arreglo_handles.size()-1); // O(logN)
        }
        return ranking;
    }

    public Handle<T> eliminarMaximo(){ // O(logN) peor caso
        if (this._arreglo_handles.isEmpty()) {
            return null;
        }
        Handle<T> maximo = this._arreglo_handles.get(0);
        maximo.eliminar();
        return maximo;
    };

}

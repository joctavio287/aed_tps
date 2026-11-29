package aed.tp2;

public class ListaEnlazada <T extends Comparable<T>> implements Lista<T>{
    private Nodo _primero;
    private Nodo _ultimo;
    private int _tamaño;
    
    private class Nodo {
        T dato;
        Nodo prev;
        Nodo sig;

        Nodo(T v) {
            dato = v;
            prev = null;
            sig = null;
        }
    }

    private class HandleLE implements Handle<T>{
        private Nodo puntero;

        private HandleLE(Nodo n){
            this.puntero = n;
        }

        public T valor(){
            return this.puntero.dato;
        }

        public void eliminar(){
            ListaEnlazada.this.eliminarNodo(this.puntero);
            this.puntero=null;
        }

        public void modificar(T valor_a_modificar){ 
            this.puntero.dato = valor_a_modificar;
        }

        public boolean equals(Handle<T> handle_a_comparar){
            int comparacion = this.valor().compareTo(handle_a_comparar.valor());
            if (comparacion==0){
                return true;
            }
            else{
                return false;
            }
        }

        public String toString(){
            return this.valor().toString();
        }
    }

    public ListaEnlazada() {
        _tamaño = 0;
        _primero = null;
        _ultimo = null;
    }

    public int tamaño() {
        return _tamaño;
    }

    public Handle<T> agregarAtras(T elem) {
        Nodo nuevo = new Nodo(elem);

        if (_tamaño == 0) {
            _primero = nuevo;
        } else {
            nuevo.prev = _ultimo;
            _ultimo.sig = nuevo;
        }
        _ultimo = nuevo;
        _tamaño++;
        return new HandleLE(nuevo);
    }
    
    public T eliminar(int i) {
        Nodo actual = _primero;
        for (int j = 0; j < i; j++) {
            actual = actual.sig;
        }
        T valor = actual.dato; 
        if (i == 0) {
            _primero = actual.sig;
        } else {
            actual.prev.sig = actual.sig;
        }
        if (i == _tamaño - 1) {
            _ultimo = actual.prev;
        } else {
            actual.sig.prev = actual.prev;
        }
        _tamaño--;
        return valor;
    }

    private void eliminarNodo(Nodo nodo) {
        if (nodo == _primero) {
            _primero = nodo.sig;
        } else {
            nodo.prev.sig = nodo.sig;
        }
        if (nodo == _ultimo) {
            _ultimo = nodo.prev;
        } else {
            nodo.sig.prev = nodo.prev;
        }
        _tamaño--;
    }

    public class ListaIterador implements Iterador<T>{
        private Nodo actual = _primero;
        private int indiceProx = 0;

        public boolean haySiguiente() {
            return indiceProx < _tamaño;
        }
        
        public boolean hayAnterior(){
            return indiceProx > 0;
        }

        public T siguiente() {
            T data = actual.dato;
            actual = actual.sig;
            indiceProx++;
            return data;
        }

        public T anterior(){
            if (actual == null) {
                actual = _ultimo;
            } else {
                actual = actual.prev;
            }
            indiceProx--;
            return actual.dato;
        }
    }

    public Iterador<T> iterador() {
        return new ListaIterador();
    }
}

package aed.tp2;

//TODO: revisar que sea correcta la sintaxis de "implements"
//TODO: revisar código interno para nombrar variables _variable variable_

public class Trie <T> implements Diccionario<String, T>{ 
    private int _extension_alfabeto = 256;
    private Nodo _raiz;
    private int _tamaño;

    private class Nodo {
        int cantHijos;
        T valor; 
        Nodo[] hijos;
        boolean finDePalabra;

        Nodo() {
            this.valor = null;
            this.cantHijos = 0;
            this.finDePalabra = false;
            this.hijos = null;
        }
       
        Nodo crearHijo(char character) {
            if (this.hijos == null) {
                this.hijos = new Trie.Nodo[_extension_alfabeto];
            }
            Nodo nuevo = new Nodo();
            // character - "a" castea a índices relativos a la posición que se le asigno a "a"
            this.hijos[(int) character] = nuevo;
            this.cantHijos ++;
            return nuevo;

        }
        boolean tieneHijo(char character){
            if (this.hijos == null) {
                return false;
            }
            else{
                return this.hijos[(int) character] != null;
            }
        }
        
        T obtenerValor(){
            return this.valor;
        }
        boolean terminaPalabra(){
            return this.finDePalabra;
        }
        void terminarPalabra(){
            this.finDePalabra = true;
        }
        void noTerminarPalabra(){
            this.finDePalabra = false;
        }
        void asignarValor(T v){
            this.valor = v;
        }
        
    }

    public Trie(){
        this._raiz = new Nodo();
    }

    public void insertar(String clave, T valor){
        Nodo nodo_actual = this._raiz;
        for (int i=0; i < clave.length(); i++){
            char character = clave.charAt(i);
            if (nodo_actual.tieneHijo(character)){
                nodo_actual = nodo_actual.hijos[(int) character];
            }
            else{
                nodo_actual = nodo_actual.crearHijo(character);
            }
        }
        // Solamente si la palabra no existía se suma al tamaño
        if (!nodo_actual.terminaPalabra()){
            this._tamaño ++; 
        }
        nodo_actual.terminarPalabra();
        nodo_actual.asignarValor(valor);
        return;
    }
    
    public boolean pertenece(String clave){
        Nodo nodo_actual = this._raiz;
        for (int i=0; i < clave.length(); i++){
            char character = clave.charAt(i);
            if (nodo_actual.tieneHijo(character)){
                nodo_actual = nodo_actual.hijos[(int) character];
            }
            else{
                return false;
            }
        }
        return nodo_actual.terminaPalabra();
    }
    
    private Nodo obtenerNodo(String clave){
        Nodo nodo_actual = this._raiz;
        for (int i=0; i < clave.length(); i++){
            char character = clave.charAt(i);
            if (nodo_actual.tieneHijo(character)){
                nodo_actual = nodo_actual.hijos[(int) character];
            }
            else{
                return null;
            }
        }
        if (nodo_actual.terminaPalabra()){
            return nodo_actual;
        }
        else{
            return null;
        }
    }
    
    public T obtener(String clave){
        Nodo nodoObtenido = obtenerNodo(clave);
        if (nodoObtenido == null){
            return null;
        }
        else{
            return nodoObtenido.obtenerValor();
        }
    }

    public void eliminar(String clave){
        Nodo nodoObtenido = obtenerNodo(clave);
        if (nodoObtenido != null){ 
            nodoObtenido.noTerminarPalabra();
            nodoObtenido.asignarValor(null);
            this._tamaño --;
        }
    }
    public int tamaño(){
        return this._tamaño;
    }
}

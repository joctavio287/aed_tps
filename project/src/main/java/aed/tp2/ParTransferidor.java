package aed.tp2;

class ParTransferidor implements Comparable<ParTransferidor> {
    private Usuario _usuario1; 
    private Usuario _usuario2; 

    public ParTransferidor(Usuario us1, Usuario us2){
        this._usuario1 = us1; 
        this._usuario2 = us2; 
    }
    public Usuario usuario1(){
        return this._usuario1;
    }
    public Usuario usuario2(){
        return this._usuario2;
    }
    
    @Override
    public int compareTo(ParTransferidor par){
        boolean comparacionA = (par.usuario1().equals(this._usuario1)&&par.usuario2().equals(this._usuario2));
        boolean comparacionB = (par.usuario2().equals(this._usuario1)&&par.usuario1().equals(this._usuario2));
        if (comparacionA||comparacionB){
            return 0;
        }
        else{
            return 1;
        }
    }

    public boolean pertenece(Usuario u){
        return (u.equals(this._usuario1)||u.equals(this._usuario2));
    }
    
    public int[] toArreglo(){
        int[] arreglo = new int[2];
        arreglo[0] = this._usuario1.ID();
        arreglo[1] = this._usuario2.ID();
        return arreglo;
    }
    public void eliminarPar(){
        this._usuario1.cambiarYaNoPuedeEstarEnPares();
        this._usuario2.cambiarYaNoPuedeEstarEnPares();
        
        Handle<ParTransferidor> handle_1 = this._usuario1.obtenerHandle();
        if (handle_1!=null){
            this._usuario1.obtenerHandle().eliminar();
        }
        // Una vez eliminado un usuario, hay que forzar que el otro Handle
        // sea null, porque eso es lo que garantiza que se pueda "borrar"
        // dos veces
        this._usuario1.definirParTransferidor(null);
        this._usuario2.definirParTransferidor(null);
    }

}

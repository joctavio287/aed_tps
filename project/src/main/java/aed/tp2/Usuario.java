package aed.tp2;

class Usuario implements Comparable<Usuario>{
    private int _ID;
    private double _millasDisponibles;
    private double _millasCanjeadas;
    private double _millasTotales;
    
    private Handle<ParTransferidor> _handleTransferidor;
    
    // imposibilidad de estar en transferidoresExclusivos ya sea porque estuve
    // o porque transferí a dos o mas que estaban en esta condicion
    private boolean _yaNoPuedeEstarEnPares;

    public Usuario(int ID){
        this._ID = ID;
        this._millasCanjeadas = 0;
        this._millasDisponibles = 0;
        this._millasTotales = 0;
        this._handleTransferidor = null;
        this._yaNoPuedeEstarEnPares = false;
    }
    public boolean yaNoPuedeEstarEnPares(){
        return this._yaNoPuedeEstarEnPares;
    }
    public void cambiarYaNoPuedeEstarEnPares(){
        this._yaNoPuedeEstarEnPares = true;
    }
    public void eliminarParTransferidor(){
        if (this._handleTransferidor==null){
            this.cambiarYaNoPuedeEstarEnPares();
        }
        else{
            this._handleTransferidor.valor().eliminarPar();
        }
        return;
    }
    public void definirParTransferidor(Handle<ParTransferidor> handle_exclusivo){
        this._handleTransferidor = handle_exclusivo;
        return;
    }
    public Handle<ParTransferidor> obtenerHandle(){
        return this._handleTransferidor;
    }

    public double MillasDisponibles(){
        return this._millasDisponibles;
    }
    public double MillasCanjeadas(){
        return this._millasCanjeadas;
    }
    public double MillasTotales(){
        return this._millasTotales;
    }
    public int ID(){
        return this._ID;
    }

    public void sumarMillasDisponibles(double millas){
        this._millasDisponibles+=millas;
    }
    public void sumarMillasCanjeadas(double millas){
        this._millasCanjeadas+=millas;
    }
    public void sumarMillasTotales(double millas){
        this._millasTotales+=millas;
    }

    @Override
    public int compareTo(Usuario otroUsuario){
        if (this._millasDisponibles>otroUsuario.MillasDisponibles()){
            return 1;
        }
        else if (this._millasDisponibles==otroUsuario.MillasDisponibles()){
            return 0;
        }
        else{
            return -1;
        }
    }

    @Override
    public boolean equals(Object otroUsuario){
		boolean otroEsNull = (otroUsuario == null);
        if (otroEsNull){
            return false;
        }
        boolean claseDistinta = otroUsuario.getClass() != this.getClass();
        if (claseDistinta) {
			return false;
		}
        Usuario UsuarioComparacion = (Usuario) otroUsuario;
        return this._ID == UsuarioComparacion.ID();
    }
}
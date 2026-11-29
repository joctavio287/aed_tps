package aed.tp2;

class Promocion {
    private String _NombrePromo; 
    private double _acumulado;
    private double _factorP;
    private double _tope;

    public Promocion(String NombreP, double acum, double factorp, double top){
        this._NombrePromo = NombreP; 
        this._acumulado = acum;
        this._factorP = factorp;
        this._tope = top;
    }

    public String NombrePromo(){
        return this._NombrePromo;
    }
    public double acumulado(){
        return this._acumulado;
    }
    public double factorP(){
        return this._factorP;
    }
    public double tope(){
        return this._tope;
    }
    
    public void sumarAcumulado(double millas){
        this._acumulado+=millas;
    }
}

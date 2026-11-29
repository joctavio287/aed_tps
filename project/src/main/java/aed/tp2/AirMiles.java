package aed.tp2;
import java.util.ArrayList;

public class AirMiles implements SistemaAirMiles {

    private ListaEnlazada<ParTransferidor> _paresTransferidoresExclusivos; 
    private ABB<Integer, Handle<Usuario>> _usuarios; 
    private Trie<Promocion> _promociones;
    private MaxHeap<Usuario> _ranking; 
    private Usuario _acumulador;
    private Usuario _canjeador;
    

    private void actualizarAcumulador(Usuario usuario_competidor){
        if (this._acumulador==null||usuario_competidor.MillasTotales()>=this._acumulador.MillasTotales()){
            this._acumulador = usuario_competidor;
        }
    }
    private void actualizarCanjeador(Usuario usuario_competidor){
        if (this._canjeador==null||usuario_competidor.MillasCanjeadas()>=this._canjeador.MillasCanjeadas()){
            this._canjeador = usuario_competidor;
        }
    }
    
    public AirMiles() {
        this._promociones = new Trie<Promocion>();
        iniciarPromocion("NoPromo", 1.0);
        this._ranking = new MaxHeap<Usuario>();
        this._usuarios = new ABB<Integer, Handle<Usuario>>();
        this._paresTransferidoresExclusivos = new ListaEnlazada<ParTransferidor>();

        // Los metodos de consulta ahora van a devolver 0 hasta que se llene de verdad
        this._canjeador = new Usuario(0);
        this._acumulador = new Usuario(0);
    }

    private Handle<Usuario> registrarUsuarioConOutput(int id) {
        Usuario usuario = new Usuario(id);
        Handle<Usuario> handle_usuario = this._ranking.insertar(usuario);
        this._usuarios.insertar(id, handle_usuario);
        actualizarAcumulador(usuario);
        actualizarCanjeador(usuario);
        return handle_usuario;
    }

    public void registrarUsuario(int id) {
        registrarUsuarioConOutput(id);
    }

    public void registrarUsuarioConReferidor(int id, int ref) {
        Handle<Usuario> referidor = this._usuarios.obtener(ref);
        Usuario referidor_modificado = referidor.valor();
        referidor_modificado.sumarMillasDisponibles(500);
        referidor_modificado.sumarMillasTotales(500);
        actualizarAcumulador(referidor_modificado);
        referidor.modificar(referidor_modificado);
        
        Handle<Usuario> handle_usuario = registrarUsuarioConOutput(id);
        Usuario usuario_modificado = handle_usuario.valor();
        usuario_modificado.sumarMillasDisponibles(500);
        usuario_modificado.sumarMillasTotales(500);
        handle_usuario.modificar(usuario_modificado);
    }
    
    public String consultarCategoria(int id) {
       double millasTotales = this._usuarios.obtener(id).valor().MillasTotales();
       if (millasTotales>=1000000){
        return "Platino";
       }
       else if (millasTotales>=50000){
        return "Oro";
       }
       else if (millasTotales>=10000){
        return "Plata";
       }
       else{
        return "Bronce";
       }
    }

    private double factorCategoria(int id){
        String categoria = consultarCategoria(id);
        if (categoria.equals("Platino")){
            return 0.0;
        }
        else if (categoria.equals("Oro")){
            return 2.0;
        }
        else if (categoria.equals("Plata")){
            return 1.5;
        }
        else{
            return 1.0;
        }

    }

    public void acumularMillas(int id, double distancia, String nombrePromo) {
        Handle<Usuario> handle_usuario = this._usuarios.obtener(id);
        Usuario usuario_modificado = handle_usuario.valor();

        Promocion promocion = this._promociones.obtener(nombrePromo); 
        if (promocion==null){
            promocion = this._promociones.obtener("NoPromo");
        }
        double factorP = promocion.factorP();
        double ganancia = distancia * factorCategoria(id) * factorP;

        if (promocion.tope()!=0){
            if (promocion.acumulado()+ganancia >= promocion.tope()){
                finalizarPromocion(nombrePromo);
            }
            else{
                promocion.sumarAcumulado(ganancia);
            }
        }
        usuario_modificado.sumarMillasDisponibles(ganancia);
        usuario_modificado.sumarMillasTotales(ganancia);
        handle_usuario.modificar(usuario_modificado);
        actualizarAcumulador(usuario_modificado);
        
    }

    public void canjearMillas(int id, double cantidad) {
        Handle<Usuario> handle_usuario = this._usuarios.obtener(id);
        Usuario usuario_modificado = handle_usuario.valor();
        if (usuario_modificado.MillasDisponibles()>=cantidad){
            usuario_modificado.sumarMillasDisponibles(-cantidad);
            usuario_modificado.sumarMillasCanjeadas(cantidad);
            handle_usuario.modificar(usuario_modificado);
            actualizarCanjeador(usuario_modificado);
        }
        return;
    }

    public double consultarSaldo(int id) {
        return this._usuarios.obtener(id).valor().MillasDisponibles();
    }

    public int[] rankingMillas(int n) {
        ArrayList<Usuario> ranking_de_usuarios = this._ranking.nMejores(n);
        int m = ranking_de_usuarios.size();
        int[] ranking_de_IDs = new int[m];
        for (int i=0; i<m; i++){
            ranking_de_IDs[i] = ranking_de_usuarios.get(i).ID();
        }
        return ranking_de_IDs;
    }
    
    public int elMasAcumulador() {
        return this._acumulador.ID();
    }

    public int elMasCanjeador() {
        return this._canjeador.ID();
    }

    public void transferirMillas(int origen, int destino, double cantidad) {
        Handle<Usuario> handle_destino = this._usuarios.obtener(destino);
        Handle<Usuario> handle_origen = this._usuarios.obtener(origen);
        Usuario destino_modificado = handle_destino.valor();
        Usuario origen_modificado = handle_origen.valor();

        // Acorde a la aclaración del TP también se modifican las Canjeadas para el que pierde
        destino_modificado.sumarMillasDisponibles(cantidad);
        origen_modificado.sumarMillasDisponibles(-cantidad);
        origen_modificado.sumarMillasCanjeadas(cantidad);

        // Actualización de ParesTransferidoresExclusivos
                
        // True si se fueron de la lista
        boolean dft = destino_modificado.yaNoPuedeEstarEnPares();
        boolean oft = origen_modificado.yaNoPuedeEstarEnPares();

        Handle<ParTransferidor> hd = destino_modificado.obtenerHandle();
        Handle<ParTransferidor> od = origen_modificado.obtenerHandle();
        if (dft || oft){
            origen_modificado.eliminarParTransferidor();
            destino_modificado.eliminarParTransferidor();
        }
        // si los dos son exclusivos
        else if (!(hd==null&&od==null)){
            // ambos con alguien más (modifica 4 usuarios)
            if (hd!=od){
                origen_modificado.eliminarParTransferidor();
                destino_modificado.eliminarParTransferidor();
            }
            else{
                return;
            }            
        } 
        // si uno de los dos es exclusivo con alguien más
        else if (hd!=null||od!=null){
            origen_modificado.eliminarParTransferidor();
            destino_modificado.eliminarParTransferidor();
        }
        // si ninguno es exclusivo con alguien más
        else{
            ParTransferidor nuevo_par = new ParTransferidor(
                destino_modificado, origen_modificado
            );
            Handle<ParTransferidor> handle_nuevo = this._paresTransferidoresExclusivos.agregarAtras(
                nuevo_par
            );
            destino_modificado.definirParTransferidor(handle_nuevo);
            origen_modificado.definirParTransferidor(handle_nuevo);
        }

        // Una vez modificados los handles de los usuarios, actualizamos el heap y más canj.
        handle_destino.modificar(destino_modificado);
        handle_origen.modificar(origen_modificado);
        actualizarCanjeador(origen_modificado);
        return;
        }
    
    public int[][] paresTransferidoresExclusivos() {
        Iterador<ParTransferidor> iterador = this._paresTransferidoresExclusivos.iterador();
        int n = this._paresTransferidoresExclusivos.tamaño();
        int[][] res = new int[n][2];
        int i = 0;
        while (iterador.haySiguiente()){
            res[i] = iterador.siguiente().toArreglo();
            i ++;
        }
        return res;
    }

    public void iniciarPromocion(String nombre, double factor) {
        Promocion promoNueva = new Promocion(nombre, 0, factor, 0);
        this._promociones.insertar(nombre, promoNueva);
    }

    public void iniciarPromocionConTope(String nombre, double factor, double tope) {
        Promocion promoNueva = new Promocion(nombre, 0, factor, tope);
        this._promociones.insertar(nombre, promoNueva);
    }

    public void finalizarPromocion(String nombre) {
        this._promociones.eliminar(nombre);
    }
}

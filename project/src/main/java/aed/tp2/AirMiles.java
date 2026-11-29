package aed.tp2;
import java.util.ArrayList;

public class AirMiles implements SistemaAirMiles {

    private ListaEnlazada<ParTransferidor> _paresTransferidoresExclusivos; 
    private ABB<Integer, Handle<Usuario>> _usuarios; 
    private Trie<Promocion> _promociones;
    private MaxHeap<Usuario> _ranking; 
    private Usuario _acumulador;
    private Usuario _canjeador;
    
    public AirMiles() { // O(1)
        this._paresTransferidoresExclusivos = new ListaEnlazada<ParTransferidor>();
        this._usuarios = new ABB<Integer, Handle<Usuario>>();
        this._promociones = new Trie<Promocion>();
        this._ranking = new MaxHeap<Usuario>();
    }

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
    private Handle<Usuario> registrarUsuarioConOutput(int id) { // O(U) peor caso, O(logU) promedio
        Usuario usuario = new Usuario(id);
        Handle<Usuario> handle_usuario = this._ranking.insertar(usuario); // O(logU) peor caso
        this._usuarios.insertar(id, handle_usuario); // O(U) peor caso, O(logU) promedio
        actualizarAcumulador(usuario);
        actualizarCanjeador(usuario);
        return handle_usuario;
    }
    public void registrarUsuario(int id) { // O(U) peor caso, O(logU) promedio
        registrarUsuarioConOutput(id);
    }

    public void registrarUsuarioConReferidor(int id, int ref) { // O(U) peor caso, O(logU) promedio
        Handle<Usuario> referidor = this._usuarios.obtener(ref);
        Usuario referidor_modificado = referidor.valor();
        referidor_modificado.sumarMillasDisponibles(500);
        referidor_modificado.sumarMillasTotales(500);
        actualizarAcumulador(referidor_modificado);
        referidor.modificar(referidor_modificado);  // O(logU) peor caso
        
        Handle<Usuario> handle_usuario = registrarUsuarioConOutput(id); // O(U) peor caso, O(logU) promedio
        Usuario usuario_modificado = handle_usuario.valor();
        usuario_modificado.sumarMillasDisponibles(500);
        usuario_modificado.sumarMillasTotales(500);
        handle_usuario.modificar(usuario_modificado); // O(logU) peor caso
    }
    
    public void acumularMillas(int id, double distancia, String nombrePromo) { // O(U + |L|) peor caso, O(logU + |L|) promedio 
        Handle<Usuario> handle_usuario = this._usuarios.obtener(id); // O(U) peor caso, O(logU) promedio
        Usuario usuario_modificado = handle_usuario.valor();

        Promocion promocion = this._promociones.obtener(nombrePromo); // O(|L|)
        double ganancia;
        if (promocion==null){
            ganancia = distancia * factorCategoria(id); // O(U) peor caso, O(logU) promedio
        }
        else{
            ganancia = distancia * factorCategoria(id) * promocion.factorP(); // O(U) peor caso, O(logU) promedio
            if (promocion.tope()!=0){
                if (promocion.acumulado()+ganancia >= promocion.tope()){
                    finalizarPromocion(nombrePromo); // O(|L|) 
                }
                else{
                    promocion.sumarAcumulado(ganancia);
                }
            }
        }
        usuario_modificado.sumarMillasDisponibles(ganancia);
        usuario_modificado.sumarMillasTotales(ganancia);
        handle_usuario.modificar(usuario_modificado); // O(logU) peor caso
        actualizarAcumulador(usuario_modificado);
        
    }

    public void canjearMillas(int id, double cantidad) { // O(U) peor caso, O(logU) promedio
        Handle<Usuario> handle_usuario = this._usuarios.obtener(id); // O(U) peor caso, O(logU) promedio
        Usuario usuario_modificado = handle_usuario.valor();
        if (usuario_modificado.MillasDisponibles()>=cantidad){
            usuario_modificado.sumarMillasDisponibles(-cantidad);
            usuario_modificado.sumarMillasCanjeadas(cantidad);
            handle_usuario.modificar(usuario_modificado); // O(logU) peor caso
            actualizarCanjeador(usuario_modificado);
        }
        return;
    }

    public String consultarCategoria(int id) { // O(U) peor caso, O(logU) promedio
       double millasTotales = this._usuarios.obtener(id).valor().MillasTotales(); // O(U) peor caso, O(logU) promedio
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

    private double factorCategoria(int id){ // O(U) peor caso, O(logU) promedio
        String categoria = consultarCategoria(id); // O(U) peor caso, O(logU) promedio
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

    public void transferirMillas(int origen, int destino, double cantidad) { // O(U) peor caso, O(logU) promedio
        Handle<Usuario> handle_destino = this._usuarios.obtener(destino); // O(U) peor caso, O(logU) promedio
        Handle<Usuario> handle_origen = this._usuarios.obtener(origen); // O(U) peor caso, O(logU) promedio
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
            origen_modificado.eliminarParTransferidor(); // O(1) porque es lista enlazada con Handle
            destino_modificado.eliminarParTransferidor(); // O(1)
        }
        // si los dos son exclusivos
        else if (!(hd==null&&od==null)){
            // ambos con alguien más (modifica 4 usuarios)
            if (hd!=od){
                origen_modificado.eliminarParTransferidor(); // O(1)
                destino_modificado.eliminarParTransferidor(); // O(1)
            }
            else{
                return;
            }            
        } 
        // si uno de los dos es exclusivo con alguien más
        else if (hd!=null||od!=null){
            origen_modificado.eliminarParTransferidor();  // O(1)
            destino_modificado.eliminarParTransferidor();  // O(1)
        }
        // si ninguno es exclusivo con alguien más
        else{
            ParTransferidor nuevo_par = new ParTransferidor(
                destino_modificado, origen_modificado
            );
            Handle<ParTransferidor> handle_nuevo = this._paresTransferidoresExclusivos.agregarAtras(
                nuevo_par  // O(1)
            );
            destino_modificado.definirParTransferidor(handle_nuevo);  // O(1)
            origen_modificado.definirParTransferidor(handle_nuevo);
        }

        // Una vez modificados los handles de los usuarios, actualizamos el heap y más canj.
        handle_destino.modificar(destino_modificado); // O(logU) peor caso
        handle_origen.modificar(origen_modificado); // O(logU) peor caso
        actualizarCanjeador(origen_modificado);
        return;
    }

    public double consultarSaldo(int id) { // O(U) peor caso, O(logU) promedio
        return this._usuarios.obtener(id).valor().MillasDisponibles(); // O(U) peor caso, O(logU) promedio
    }

    public void iniciarPromocion(String nombre, double factor) { // O(|L|) peor caso
        Promocion promoNueva = new Promocion(nombre, 0, factor, 0);
        this._promociones.insertar(nombre, promoNueva); // O(|L|) peor caso
    }

    public void iniciarPromocionConTope(String nombre, double factor, double tope) { // O(|L|) peor caso
        Promocion promoNueva = new Promocion(nombre, 0, factor, tope);
        this._promociones.insertar(nombre, promoNueva); // O(|L|) peor caso
    }

    public void finalizarPromocion(String nombre) { // O(|L|) 
        this._promociones.eliminar(nombre); // O(|L|) 
    }

    public int elMasAcumulador() { // O(1)
        return this._acumulador.ID();
    }

    public int elMasCanjeador() { // O(1)
        return this._canjeador.ID();
    }

    public int[] rankingMillas(int n) { // O(nLogU) peor caso
        ArrayList<Usuario> ranking_de_usuarios = this._ranking.nMejores(n); // O(nLogU) peor caso
        int m = ranking_de_usuarios.size();
        int[] ranking_de_IDs = new int[m];
        for (int i=0; i<m; i++){ // hasta acá es O(nLogU) + O(n) --> O(nLogU)
            ranking_de_IDs[i] = ranking_de_usuarios.get(i).ID();
        }
        return ranking_de_IDs;
    }
    
    public int[][] paresTransferidoresExclusivos() { //O(U)
        Iterador<ParTransferidor> iterador = this._paresTransferidoresExclusivos.iterador();
        int n = this._paresTransferidoresExclusivos.tamaño();
        int[][] res = new int[n][2];
        int i = 0;
        while (iterador.haySiguiente()){ // en el peor caso estan todos los usuarios en la lista O(U/2) pares
            res[i] = iterador.siguiente().toArreglo();
            i ++;
        }
        return res;
    }
}

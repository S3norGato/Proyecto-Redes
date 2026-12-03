package uc4.servidores;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import org.json.JSONObject;

// /pedidos: con POST registra la solicitud que llega en el cuerpo; con GET responde las registradas
public class ManejadorPedidos implements HttpHandler {

    public void handle(HttpExchange intercambio) throws IOException {
        String metodo = intercambio.getRequestMethod();
        System.out.println("HTTP: " + metodo + " " + intercambio.getRequestURI());

        if (metodo.equals("POST")) {
            String texto = Respuesta.leerCuerpo(intercambio);
            System.out.println("      Cuerpo recibido: " + texto);
            JSONObject pedido = new JSONObject(texto);
            Negocio.pedidos.put(pedido);
            JSONObject resultado = new JSONObject();
            resultado.put("mensaje", "Solicitud registrada");
            resultado.put("numero", Negocio.pedidos.length());
            Respuesta.enviar(intercambio, 201, "application/json", resultado.toString());
        } else if (metodo.equals("GET")) {
            Respuesta.enviar(intercambio, 200, "application/json", Negocio.pedidos.toString());
        } else {
            Respuesta.enviar(intercambio, 405, "text/plain", "Usa GET o POST");
        }
    }
}

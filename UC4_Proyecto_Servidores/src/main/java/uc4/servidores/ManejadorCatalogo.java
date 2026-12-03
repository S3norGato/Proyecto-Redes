package uc4.servidores;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

// GET /catalogo: responde el catálogo del negocio como arreglo JSON
public class ManejadorCatalogo implements HttpHandler {

    public void handle(HttpExchange intercambio) throws IOException {
        System.out.println("HTTP: " + intercambio.getRequestMethod() + " " + intercambio.getRequestURI());
        Respuesta.enviar(intercambio, 200, "application/json", Negocio.catalogo.toString());
    }
}

package uc4.proyecto;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Clase que da el profesor. Se encarga de las dos conexiones de FTP
// para que tú solo te preocupes por los comandos del protocolo.
public class ConexionFtp {

    private String servidor;
    private Socket control;
    private BufferedReader entrada;
    private OutputStream salida;
    private Socket datos;

    // Abre la conexión de control y muestra el saludo del servidor
    public ConexionFtp(String servidor, int puerto) throws Exception {
        this.servidor = servidor;
        control = new Socket(servidor, puerto);
        entrada = new BufferedReader(new InputStreamReader(control.getInputStream(), StandardCharsets.UTF_8));
        salida = control.getOutputStream();
        leerRespuesta();
    }

    // Manda un comando por la conexión de control y devuelve la respuesta (tres dígitos y un texto)
    public String enviar(String comando) throws Exception {
        System.out.println("C: " + comando);
        // Todo comando termina con \r\n, como pide el protocolo
        salida.write((comando + "\r\n").getBytes(StandardCharsets.UTF_8));
        salida.flush();
        return leerRespuesta();
    }

    // Manda PASV, calcula el puerto de datos con los dos últimos números y abre la segunda conexión
    public void pasivo() throws Exception {
        String respuesta = enviar("PASV");
        if (!respuesta.startsWith("227")) {
            System.out.println("   (el servidor no abrio la conexion de datos)");
            return;
        }
        String numeros = respuesta.substring(respuesta.indexOf('(') + 1, respuesta.indexOf(')'));
        String[] partes = numeros.split(",");
        int p1 = Integer.parseInt(partes[4]);
        int p2 = Integer.parseInt(partes[5]);
        int puerto = p1 * 256 + p2;
        System.out.println("   (puerto de datos: " + p1 + " * 256 + " + p2 + " = " + puerto + ")");
        datos = new Socket(servidor, puerto);
    }

    // Manda un comando que usa la conexión de datos (RETR, LIST o NLST)
    // y devuelve lo que llegó por ella. Antes hay que llamar a pasivo().
    public String recibirDatos(String comando) throws Exception {
        if (datos == null) {
            System.out.println("   (primero hay que mandar PASV)");
            return "";
        }
        String respuesta = enviar(comando);
        if (!respuesta.startsWith("150") && !respuesta.startsWith("125")) {
            datos.close();
            datos = null;
            return "";
        }
        BufferedReader lector = new BufferedReader(new InputStreamReader(datos.getInputStream(), StandardCharsets.UTF_8));
        String texto = "";
        String linea = lector.readLine();
        while (linea != null) {
            System.out.println("   | " + linea);
            texto = texto + linea + "\n";
            linea = lector.readLine();
        }
        datos.close();
        datos = null;
        leerRespuesta();   // el 226 que avisa que terminó la transferencia
        return texto;
    }

    // Cierra la conexión de control
    public void cerrar() throws Exception {
        control.close();
    }

    // Lee una respuesta. Si es de varias líneas ("230-..."), sigue hasta la que empieza con "230 "
    private String leerRespuesta() throws Exception {
        String linea = entrada.readLine();
        System.out.println("S: " + linea);
        if (linea.length() > 3 && linea.charAt(3) == '-') {
            String fin = linea.substring(0, 3) + " ";
            while (!linea.startsWith(fin)) {
                linea = entrada.readLine();
                System.out.println("S: " + linea);
            }
        }
        return linea;
    }
}

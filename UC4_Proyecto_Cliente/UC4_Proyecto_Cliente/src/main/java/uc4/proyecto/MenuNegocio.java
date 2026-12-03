package uc4.proyecto;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import org.json.JSONArray;
import org.json.JSONObject;

// Proyecto final de la UC4: el menú de servicios de tu negocio.
// El menú ya funciona. Tu trabajo es llenar los cuatro métodos de abajo
// y escribir el método pedirNumero, como dice el enunciado.
public class MenuNegocio {

    // El teclado se comparte: úsalo en cualquier método para pedir datos
    static Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        String opcion = "";

        while (!opcion.equals("0")) {
            System.out.println();
            System.out.println("=== Biblioteca La Intelectual ===");
            
            //INTEGRANTES
            System.out.println("Equipo 7: Jesus Omar Ballesteros Mendoza"
                    + "\n Juan Jose Encina Zuniga"
                    + "\n Jesus Rafael Lopez Campas"
                    + "\n Avril Sanchez Salazar"
                    + "\n Elisa Santana Valdez"
                    + "\n Gladys Patricia Garcia Yepiz");
            
            System.out.println("1. Ver catalogo        (HTTP GET)");
            System.out.println("2. Registrar libro    (HTTP POST)");
            System.out.println("3. leer libro        (POP3)");
            System.out.println("4. descargar libro       (FTP)");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");
            opcion = teclado.nextLine().trim();

            if (opcion.equals("1")) {
                verCatalogo();
            } else if (opcion.equals("2")) {
                registrarPedido();
            } else if (opcion.equals("3")) {
                leerCorreos();
            } else if (opcion.equals("4")) {
                bajarArchivo();
            } else if (!opcion.equals("0")) {
                System.out.println("Esa opcion no existe");
            }
        }
        System.out.println("Hasta luego");
    }

    // F1. GET a http://localhost:8000/catalogo: muestra el catálogo y busca un elemento por su id.
    //     Parte de tu Práctica 1.
    public static void verCatalogo() throws Exception {
        
      HttpClient cliente = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .build();
      HttpRequest peticion;
        peticion = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8000/catalogo"))
                .GET()
                .build();
      HttpResponse<String> respuesta = cliente.send(peticion,
      HttpResponse.BodyHandlers.ofString());
      System.out.println("Codigo: " + respuesta.statusCode());

    JSONArray catalogo = new JSONArray(respuesta.body());
    // idea
       for (int i = 0; i < catalogo.length(); i++) {
    JSONObject elemento1 = catalogo.getJSONObject(i); 
           System.out.println(elemento1.getInt("id") + ". " +
        elemento1.getString("nombre"));
       }
       //
    int num = pedirNumero("Ingrese el id del libro:");
    
    boolean sino = false;
     
    for (int i = 0; i < catalogo.length(); i++) {
    JSONObject elemento = catalogo.getJSONObject(i);
 
    if(elemento.getInt("id") == num) {
        sino = true;
        System.out.println("Libro encontrado: "
        );
         System.out.println
   (elemento.getInt("id") + ". " +
        elemento.getString("nombre")
     + ": " + elemento.getString("autor") +
     ", genero " + elemento.getString("genero")
     + ", paginas " + elemento.getInt("paginas") +
        ", sinopsis " + elemento.getString("sinopsis"));
    }
  } 

    if(!sino){
         System.out.println("No se encontro un libro con ese id.");  
    }
    
  }

    // F2. POST a http://localhost:8000/pedidos con una solicitud que se pide por teclado.
    //     Parte de tu tarea A01.
    public static void registrarPedido() throws Exception {
        // codigo avril
        //4. Los datos de la solicitud se piden al usuario: los números con pedirNumero y 
        //los textos con teclado.nextLine(). Al menos uno es número y al menos uno es texto
        int producto= pedirNumero("Id del Libro:");
        int cantidad= pedirNumero("Dias de prestamo:");
        System.out.print("Correo del cliente: ");
        String cliente= teclado.nextLine().trim();

        //1. Armar el JSONObject con al menos tres datos
        JSONObject solicitud= new JSONObject();
        solicitud.put("Libro", producto);
        solicitud.put("Dias", cantidad);
        solicitud.put("cliente", cliente);

        //2. POST con la cabecera Content-Type: application/json
        HttpClient clienteHttp= HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        HttpRequest peticion= HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8000/pedidos"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(solicitud.toString()))
                .build();

        HttpResponse<String> respuesta= clienteHttp.send(peticion,
                HttpResponse.BodyHandlers.ofString());

        //3. Mostrar el código y el cuerpo de la respuesta :D
        System.out.println("Codigo: "+respuesta.statusCode());
        System.out.println("Cuerpo: "+respuesta.body());

        //5. Si es 201, sacamos el numero del cuerpo, si no, avisamos
        if (respuesta.statusCode() == 201) {
            JSONObject cuerpo= new JSONObject(respuesta.body());
            int numero= cuerpo.getInt("numero");
            System.out.println("Solicitud registrada con el numero "+numero);
        } else {
            System.out.println("No se pudo registrar la solicitud.");
        }
    }


    // F3. POP3 en localhost, puerto 110: cuenta los correos y los lee todos.
    //     Parte de ClientePop3, de la demostración de POP3.
    public static void leerCorreos() throws Exception {
        // conectarse a localhost puerto 110 parte de Jesus Omar
        Conexion pop3 = new Conexion("localhost", 110);
        // iniciar sesion con el usuario de nuestro equipo (biblioteca) y nuestra contraseña redes2026
        pop3.enviar("USER biblioteca");
        String respPass = pop3.enviar("PASS redes2026");
        // Si la contraseña falla (-ERR), avisar, mandar QUIT, cerrar y salir del método
        if (respPass.startsWith("-ERR")) {
            System.out.println("No se pudo entrar al correo: usuario o contrasena incorrectos.");
            pop3.enviar("QUIT");
            pop3.cerrar();
            return;
        }
       
        String respStat = pop3.enviar("STAT");
        String[] partes = respStat.split(" ");
        int totalCorreos = Integer.parseInt(partes[1]);
        System.out.println("Hay " + totalCorreos + " correos");
        
        // leer todos los correos del 1 hasta totalCorreos con enviarYLeerVarias
        for (int i = 1; i <= totalCorreos; i++) {
            pop3.enviarYLeerVarias("RETR " + i);
        }
        // terminar sesion y cerrar conexion
        pop3.enviar("QUIT");
        pop3.cerrar();
    }

    // F4. FTP en localhost, puerto 21: muestra la lista y baja el archivo que escriba el usuario.
    //     Parte de ClienteFtp, de la demostración de FTP.
    public static void bajarArchivo() throws Exception {
        // codigo juan
        // 1. Me conecto al servidor de archivos (conexión de control)
        ConexionFtp ftp = new ConexionFtp("localhost", 21);

        // 2. Me identifico
        ftp.enviar("USER biblioteca");
        ftp.enviar("PASS redes2026");

        // 3. Pido la lista de archivos (llega por la conexión de datos)
        ftp.pasivo();
        ftp.recibirDatos("NLST");
        
        System.out.println("Ingrese el nombre del archivo que desea bajar");
        String nomArchivo = teclado.nextLine().trim();

        // 4. Bajo un archivo (también llega por la conexión de datos)
        ftp.pasivo();
        String contenido = ftp.recibirDatos("RETR "+nomArchivo);
        
        if (contenido.equals("")){
            System.out.println("No se pudo bajar "+nomArchivo+": revisa que este en la lista");
        } else{
            System.out.println("Se bajo "+nomArchivo+", con "+contenido.trim().split("\n").length+" lineas");
        }
        
        // 5. Me despido
        ftp.enviar("QUIT");
        ftp.cerrar();        
    }

    public static int pedirNumero(String mensaje){
        while(true){
            System.out.println(mensaje+"");
            String texto = teclado.nextLine().trim();
        try {
            return Integer.parseInt(texto);
        } catch(NumberFormatException e){
            System.out.println("Solo se permiten numeros");
        }
        }
    }
    // Escribe aquí el método pedirNumero (lo piden F1 y F2).
}

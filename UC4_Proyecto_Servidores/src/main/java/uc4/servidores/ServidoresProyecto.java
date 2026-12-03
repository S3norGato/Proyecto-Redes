package uc4.servidores;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetup;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.net.InetSocketAddress;
import java.util.Scanner;
import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.apache.ftpserver.usermanager.impl.BaseUser;

// Los tres servidores del proyecto final. Lo da el profesor: el código no se modifica.
// Lo que cambia cada equipo son los archivos de la carpeta "datos".
// Ejecútalo primero (clic derecho > Run File) y déjalo abierto.
public class ServidoresProyecto {

    public static void main(String[] args) throws Exception {
        // 1. Leo los datos del negocio de la carpeta datos
        if (!Negocio.cargar()) {
            return;
        }

        // 2. Servidor web (HTTP) en el puerto 8000
        HttpServer web = HttpServer.create(new InetSocketAddress(8000), 0);
        web.createContext("/catalogo", new ManejadorCatalogo());
        web.createContext("/pedidos", new ManejadorPedidos());
        web.start();

        // 3. Servidor de correo (POP3) en el puerto 110, con los correos del negocio
        ServerSetup pop3 = new ServerSetup(110, null, ServerSetup.PROTOCOL_POP3);
        ServerSetup smtp = ServerSetupTest.SMTP;
        GreenMail correo = new GreenMail(new ServerSetup[] { pop3, smtp });
        correo.start();
        String direccion = Negocio.usuario + "@negocio.mx";
        correo.setUser(direccion, Negocio.usuario, Negocio.CONTRASENA);
        for (String[] c : Negocio.correos) {
            GreenMailUtil.sendTextEmail(direccion, c[0], c[1], c[2], smtp);
        }

        // 4. Servidor de archivos (FTP) en el puerto 21, con la carpeta datos/archivos (solo lectura)
        File archivoUsuarios = new File("usuarios_ftp.properties");
        archivoUsuarios.delete();
        archivoUsuarios.createNewFile();
        PropertiesUserManagerFactory fabricaUsuarios = new PropertiesUserManagerFactory();
        fabricaUsuarios.setFile(archivoUsuarios);
        UserManager usuarios = fabricaUsuarios.createUserManager();
        BaseUser usuario = new BaseUser();
        usuario.setName(Negocio.usuario);
        usuario.setPassword(Negocio.CONTRASENA);
        usuario.setHomeDirectory(Negocio.carpetaArchivos.getAbsolutePath());
        usuarios.save(usuario);
        FtpServerFactory fabrica = new FtpServerFactory();
        ListenerFactory escucha = new ListenerFactory();
        escucha.setPort(21);
        fabrica.addListener("default", escucha.createListener());
        fabrica.setUserManager(usuarios);
        FtpServer archivos = fabrica.createServer();
        archivos.start();

        // 5. Resumen para el equipo
        System.out.println();
        System.out.println("Servidores listos para: " + Negocio.nombre);
        System.out.println("  Web (HTTP):      http://localhost:8000/catalogo  (GET), " + Negocio.catalogo.length() + " elementos");
        System.out.println("                   http://localhost:8000/pedidos   (POST y GET)");
        System.out.println("  Correo (POP3):   localhost, puerto 110, " + Negocio.correos.size() + " correos");
        System.out.println("  Archivos (FTP):  localhost, puerto 21, " + Negocio.nombresArchivos);
        System.out.println("  Usuario: " + Negocio.usuario + "   Contrasena: " + Negocio.CONTRASENA);
        System.out.println("Presiona Enter para apagarlos.");
        System.out.println();
        Scanner teclado = new Scanner(System.in);
        teclado.nextLine();
        web.stop(0);
        correo.stop();
        archivos.stop();
    }
}

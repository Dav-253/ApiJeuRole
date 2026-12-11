package apijeurole;

import apijeurole.config.ConfigurationApplication;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.net.URI;

public class Main {

    private static final int PORT_PAR_DEFAUT = 8080;

    public static void main(String[] args) {
        int port = lirePort();
        HttpServer server = demarrer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> arreter(server)));
        System.out.println("Serveur démarré sur http://localhost:" + port);
        System.out.println("Ctrl+C pour arrêter.");
    }

    public static HttpServer demarrer(int port) {
        return GrizzlyHttpServerFactory.createHttpServer(
                URI.create("http://localhost:" + port + "/"), new ConfigurationApplication().creer());
    }

    private static void arreter(HttpServer server) {
        System.out.println("Arrêt du serveur...");
        server.shutdownNow();
    }

    private static int lirePort() {
        String port = System.getenv("PORT");
        return port != null ? Integer.parseInt(port) : PORT_PAR_DEFAUT;
    }
}

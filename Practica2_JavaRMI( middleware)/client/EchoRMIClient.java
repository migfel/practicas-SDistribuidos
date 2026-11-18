package client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import rmi.EchoInterface;

/**
 * Cliente que localiza el objeto Echo en el Registry e invoca echo()
 * mediante la referencia remota (proxy/Stub) entregada por RMI.
 *
 * Uso:
 *   java client.EchoRMIClient
 *   java client.EchoRMIClient localhost
 */
public class EchoRMIClient {

    public static void main(String[] args) {
        String host = (args.length >= 1) ? args[0] : "localhost";
        int registryPort = 1099;

        try {
            // 1. Obtener una referencia al Registry.
            Registry registry =
                    LocateRegistry.getRegistry(host, registryPort);

            // 2. Buscar el objeto remoto publicado como "Echo".
            EchoInterface remote =
                    (EchoInterface) registry.lookup("Echo");

            System.out.println("Conectado al servidor RMI: "
                    + host + ":" + registryPort);
            System.out.println("Escribe 'salir' para terminar.");

            // 3. Leer mensajes e invocar remotamente el método echo().
            BufferedReader keyboard =
                    new BufferedReader(
                            new InputStreamReader(System.in));

            while (true) {
                System.out.print("Mensaje: ");
                String message = keyboard.readLine();

                if (message == null
                        || message.equalsIgnoreCase("salir")) {
                    break;
                }

                // Esta llamada parece local, pero se ejecuta en el servidor.
                String response = remote.echo(message);
                System.out.println("Respuesta: " + response);
            }

        } catch (Exception e) {
            System.err.println("Error en el cliente RMI:");
            e.printStackTrace();
        }
    }
}

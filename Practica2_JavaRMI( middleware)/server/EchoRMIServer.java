package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Inicia el Registry RMI y publica el objeto remoto Echo.
 *
 * Uso:
 *   java server.EchoRMIServer
 *   java server.EchoRMIServer 1099
 *
 * Para clientes en otras computadoras, configura también la propiedad
 * java.rmi.server.hostname con la IP o nombre DNS alcanzable del servidor.
 */
public class EchoRMIServer {

    public static void main(String[] args) {
        int registryPort = 1099;

        if (args.length >= 1) {
            registryPort = Integer.parseInt(args[0]);
        }

        try {
            // 1. Crear el servicio de registro RMI.
            Registry registry =
                    LocateRegistry.createRegistry(registryPort);

            System.out.println(
                    "Registry RMI iniciado en el puerto " + registryPort);

            // 2. Crear y exportar el objeto remoto.
            EchoObject remoteObject = new EchoObject();

            // 3. Publicar el objeto con el nombre "Echo".
            registry.rebind("Echo", remoteObject);

            System.out.println("Objeto remoto 'Echo' registrado.");
            System.out.println("Servidor RMI listo para recibir invocaciones.");
            System.out.println("Presiona Ctrl+C para detener el servidor.");

        } catch (Exception e) {
            System.err.println("Error al iniciar el servidor RMI:");
            e.printStackTrace();
        }
    }
}

package server;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

import rmi.EchoInterface;

/**
 * Implementación del objeto remoto.
 *
 * UnicastRemoteObject exporta el objeto para que pueda recibir
 * invocaciones remotas mediante Java RMI.
 */
public class EchoObject extends UnicastRemoteObject
        implements EchoInterface {

    private final String hostName;

    public EchoObject() throws RemoteException {
        // Puerto 0: RMI asigna automáticamente un puerto disponible
        // para exportar este objeto remoto.
        super(0);

        String name;
        try {
            name = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            name = "localhost";
        }
        hostName = name;
    }

    @Override
    public String echo(String input) throws RemoteException {
        Date now = new Date();
        String time = DateFormat
                .getTimeInstance(DateFormat.MEDIUM, Locale.getDefault())
                .format(now);

        String result = hostName + ":" + time + "> " + input;

        System.out.println("Procesando: '" + input + "'");

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RemoteException("La ejecución fue interrumpida", e);
        }

        System.out.println("Procesamiento terminado: '" + input + "'");
        return result + " (procesada en aproximadamente 3 segundos)";
    }
}

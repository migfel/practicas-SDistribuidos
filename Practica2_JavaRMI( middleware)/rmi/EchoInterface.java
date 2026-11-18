package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Contrato del objeto remoto Echo.
 */
public interface EchoInterface extends Remote {
    String echo(String input) throws RemoteException;
}

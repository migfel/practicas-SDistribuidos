# Práctica 2 — Java RMI (versión completa)

Esta versión conserva el ejemplo `Echo` y su operación principal, pero reemplaza
la comunicación manual mediante sockets, Stub y Skeleton por Java RMI.

## Estructura

```text
Practica2_JavaRMI/
├── client/
│   └── EchoRMIClient.java
├── rmi/
│   └── EchoInterface.java
└── server/
    ├── EchoObject.java
    └── EchoRMIServer.java
```

## Requisitos

- JDK instalado (Java 8 o posterior).
- Terminal ubicada en la carpeta raíz `Practica2_JavaRMI`.

No se requiere `rmic`: las versiones modernas de Java RMI utilizan proxies
dinámicos y el runtime gestiona el despacho de las invocaciones.

## Compilar

Desde la carpeta raíz:

```bash
javac rmi/EchoInterface.java server/EchoObject.java server/EchoRMIServer.java client/EchoRMIClient.java
```

## Ejecutar en una sola computadora

Terminal 1 — iniciar el servidor:

```bash
java server.EchoRMIServer
```

Terminal 2 — iniciar el cliente:

```bash
java client.EchoRMIClient
```

Escribe mensajes y observa que el servidor tarda aproximadamente tres segundos
en procesar cada invocación. Escribe `salir` para terminar el cliente.

## Ejecutar en dos computadoras

1. Compila el proyecto en ambas computadoras.
2. En la computadora servidor, inicia el proceso indicando una IP o nombre DNS
   alcanzable por los clientes. Por ejemplo:

   ```bash
   java -Djava.rmi.server.hostname=192.168.1.50 server.EchoRMIServer
   ```

   Sustituye `192.168.1.50` por la dirección real del servidor.
3. En el cliente, ejecuta:

   ```bash
   java client.EchoRMIClient 192.168.1.50
   ```

4. Configura el firewall para permitir el puerto del Registry (1099) y el puerto
   de exportación del objeto remoto. En este ejemplo, `EchoObject` usa `super(0)`,
   por lo que RMI asigna un puerto dinámico. Para una práctica en una red con
   firewall, puede convenir fijar un puerto de exportación, por ejemplo usando
   `super(1100)` en `EchoObject`, y permitir TCP 1100 además de TCP 1099.

## Qué demuestra cada archivo

- `EchoInterface`: contrato remoto; extiende `java.rmi.Remote` y declara
  `RemoteException`.
- `EchoObject`: implementación del objeto remoto; extiende
  `UnicastRemoteObject`, por lo que se exporta para recibir llamadas RMI.
- `EchoRMIServer`: crea el Registry y publica el objeto mediante `rebind`.
- `EchoRMIClient`: obtiene el Registry, localiza el objeto con `lookup` e
  invoca `remote.echo(...)`.

## Comparación con la versión de sockets de la práctica

En la versión manual, el programador implementa la conexión, lectura y escritura
con `Socket`, `ServerSocket`, streams, Stub y Skeleton. En esta versión, el
programador utiliza el Registry y una referencia remota; el runtime RMI se
encarga del proxy, la serialización de parámetros/resultados, el transporte y
el despacho de la invocación.

**Importante:** RMI sigue utilizando comunicación de red (TCP); lo que cambia
es que la aplicación ya no programa directamente los sockets para cada llamada.

## Nota sobre concurrencia

Esta versión demuestra Java RMI, no una comparación completa entre servidor
secuencial y multihilo. El runtime RMI puede atender invocaciones concurrentes;


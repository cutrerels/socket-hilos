/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hilos;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    
   public static void main(String[] args) {
    try {
        Socket socket = new Socket("localhost", 2000);
        DataInputStream entrada = new DataInputStream(socket.getInputStream());
        DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
        Scanner sn = new Scanner(System.in);

        // 1. LEER la solicitud de nombre que manda el servidor
        System.out.println(entrada.readUTF()); 
        
        // 2. ENVIAR el nombre
        String nombre = sn.nextLine();
        salida.writeUTF(nombre);

        // 3. AHORA SÍ, creamos el objeto ClienteHilos
        ClienteHilos clienteHilos = new ClienteHilos(entrada, salida);

        // 4. INICIAMOS el hilo de escucha (el que tiene el while(true))
        clienteHilos.start();

        // 5. LANZAMOS el menú en el hilo principal
        clienteHilos.ejecutarMenu();

    } catch (IOException e) {
        e.printStackTrace();
    }
}
}
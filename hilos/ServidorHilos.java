/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hilos;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServidorHilos extends Thread {

    private DataInputStream entrada;
    private DataOutputStream salida;
    private String nombreCliente;

    public ServidorHilos(DataInputStream entrada, DataOutputStream salida, String nombreCliente) {
        this.entrada = entrada;
        this.salida = salida;
        this.nombreCliente = nombreCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    // Método auxiliar para que otros hilos nos pidan enviar un mensaje a NUESTRO cliente
    public void enviarMensaje(String msg) throws IOException {
        salida.writeUTF(msg);
        salida.flush();
    }

    public void run() {
        // 🔥 AGREGAR CLIENTE
        Servidor.listaNombres.add(this.nombreCliente);
        Servidor.clientes.add(this);

        System.out.println("Lista actualizada: " + Servidor.listaNombres);

        int opc;

        while (true) {
            try {
                opc = entrada.readInt();

                switch (opc) {
                    case 1:
                        enviarMensaje(obtenerFechaHora());
                        break;

                    case 2: 
                        int n1 = entrada.readInt();
                        int n2 = entrada.readInt();
                        int n3 = entrada.readInt();
                        int resultado = n1 * n2 * n3;

                        // Usamos enviarMensaje para que sea consistente con el hilo de escucha del cliente
                        enviarMensaje("Resultado de la multiplicación: " + resultado);
                        break;

                    case 3:
                        enviarMensaje("Conectados: " + Servidor.listaNombres);
                        break;

                    case 4: // NUEVA OPCIÓN: Enviar mensajes a otros
                       
                        String destinatarioInput = entrada.readUTF(); 
                        String mensajeAEnviar = entrada.readUTF();

                        String formatoMensaje = "[" + nombreCliente + " dice]: " + mensajeAEnviar;

                        if (destinatarioInput.equalsIgnoreCase("TODOS")) {
                            for (ServidorHilos cliente : Servidor.clientes) {
                                cliente.enviarMensaje(formatoMensaje);
                            }
                            
                            // ✅ CONFIRMACIÓN AGREGADA: Mensaje a TODOS
                            this.enviarMensaje("SISTEMA: Mensaje enviado a TODOS.");
                            
                        } else {
                            // Separamos los nombres por coma
                            String[] nombres = destinatarioInput.split(",");

                            for (String nombre : nombres) {
                                String nombreLimpio = nombre.trim();
                                boolean encontrado = false;

                                // Buscamos a este destinatario específico
                                for (ServidorHilos cliente : Servidor.clientes) {
                                    if (cliente.getNombreCliente().equalsIgnoreCase(nombreLimpio)) {
                                        cliente.enviarMensaje(formatoMensaje);
                                        encontrado = true;
                                        
                                        // ✅ CONFIRMACIÓN AGREGADA: Mensaje a usuario específico
                                        this.enviarMensaje("SISTEMA: Mensaje enviado a " + nombreLimpio);
                                        
                                        break; // Ya lo encontramos, salimos del bucle interno
                                    }
                                }

                                // Si este nombre en particular no se encontró, le avisamos al emisor
                                if (!encontrado) {
                                    this.enviarMensaje("SISTEMA: El usuario '" + nombreLimpio + "' no existe o está desconectado.");
                                }
                            }
                        }
                        break;

                    case 5:
                        System.out.println("Cliente desconectado: " + nombreCliente);
                        Servidor.eliminarCliente(this);
                        return;

                    default:
                        System.out.println("Opción inválida");
                }

            } catch (IOException ex) {
                System.out.println("Cliente desconectado por error: " + nombreCliente);
                Servidor.eliminarCliente(this);
                break;
            }
        }
    }

    public static String obtenerFechaHora() {
        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return ahora.format(formato);
    }
}































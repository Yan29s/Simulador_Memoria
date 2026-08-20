import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

// Clase para representar cada proceso con hilos
class Proceso extends Thread {
    private int pid;
    private String nombre;
    private int ramRequerida; // en MB
    private int tiempo; // en segundos
    private SimuladorMemoria controlador;

    public Proceso(int pid, String nombre, int ramRequerida, int tiempo, SimuladorMemoria controlador) {
        this.pid = pid;
        // Si no mandan nombre, lo asignamos dinámicamente con el ID
        this.nombre = (nombre == null || nombre.equals("")) ? "Proceso_Id_" + pid : nombre;
        this.ramRequerida = ramRequerida;
        this.tiempo = tiempo;
        this.controlador = controlador;
    }
    public int getPid() { return pid; }
    public String getNombreProceso() { return nombre; }
    public int getRamRequerida() { return ramRequerida; }

    @Override
    public void run() {
        try {
            // Dormimos el hilo el tiempo que dura el proceso (segundos a milisegundos)
            Thread.sleep(tiempo * 1000);
        } catch (InterruptedException e) {
            System.out.println("Error en el proceso: " + nombre);
        } finally {
            // Al terminar, le avisamos al simulador para limpiar la RAM
            controlador.liberarMemoriaProceso(this);
        }
    }
}

public class SimuladorMemoria {
    // 1 GB total = 1024 MB
    private int ramDisponible = 1024;
    private final int RAM_MAXIMA = 1024;
    
    // Listas que controla los estados
    private ArrayList<Proceso> ejecutandose = new ArrayList<>();
    private Queue<Proceso> colaEspera = new LinkedList<>();
    private int idContador = 1;

    // Crear un proceso y meterlo al flujo del sistema
    public synchronized void agregarProceso(String nombre, int memoria, int duracion) {
        Proceso p = new Proceso(idContador++, nombre, memoria, duracion, this);
        System.out.println("\n[+] Creado: " + p.getNombreProceso() + " | RAM: " + memoria + "MB | Tiempo: " + duracion + "s");
        
        colaEspera.add(p);
        verificarEspacio();
    }

    // Comprobar si los procesos en cola ya caben en la memoria
    private synchronized void verificarEspacio() {
        while (!colaEspera.isEmpty()) {
            Proceso sig = colaEspera.peek();

            // Si hay RAM suficiente, lo sacamos de la cola y lo corremos
            if (sig.getRamRequerida() <= ramDisponible) {
                colaEspera.poll();
                ramDisponible -= sig.getRamRequerida();
                ejecutandose.add(sig);
                
                System.out.println("-> Ejecutando: " + sig.getNombreProceso() + " (Ocupa " + sig.getRamRequerida() + "MB)");
                sig.start(); // Lanza el hilo de forma concurrente
            } else {
                // Si el primero no cabe, los de atrás esperan
                break; 
            }
        }
        imprimirConsola();
    }

    // Devolver la RAM cuando el hilo termina su tiempo
    public synchronized void liberarMemoriaProceso(Proceso p) {
        ejecutandose.remove(p);
        ramDisponible += p.getRamRequerida();
        System.out.println("\n[-] Terminado: " + p.getNombreProceso() + " (Liberó " + p.getRamRequerida() + "MB)");
        
        // Revisar si ahora sí caben los de la cola
        verificarEspacio();
    }

    // Mostrar el reporte por consola de forma limpia
    public synchronized void imprimirConsola() {
        System.out.println("==================================================");
        System.out.println("ESTADO DEL SIMULADOR");
        System.out.println("RAM Libre: " + ramDisponible + " MB / " + RAM_MAXIMA + " MB");
        
        System.out.print("En Ejecucion: ");
        if (ejecutandose.isEmpty()) System.out.print("Ninguno");
        for (Proceso p : ejecutandose) {
            System.out.print("[" + p.getNombreProceso() + " (" + p.getRamRequerida() + "MB)] ");
        }
        System.out.println();

        System.out.print("En Espera: ");
        if (colaEspera.isEmpty()) System.out.print("Vacia");
        for (Proceso p : colaEspera) {
            System.out.print("[" + p.getNombreProceso() + " (" + p.getRamRequerida() + "MB)] ");
        }
        System.out.println("\n==================================================");
    }

    public static void main(String[] args) {
        SimuladorMemoria simulador = new SimuladorMemoria();
        Random rnd = new Random();

        System.out.println("--- SIMULADOR GESTION DE MEMORIA RAM ---");

        // Creamos 4 procesos de prueba con datos aleatorios
        for (int i = 1; i <= 6; i++) {
            int ramRandom = 200 + rnd.nextInt(250); // Entre 200 y 450 MB
            int tiempoRandom = 3 + rnd.nextInt(5);  // Entre 3 y 7 segundos
            
            // Mandamos nombre vacío para que se genere solo
            simulador.agregarProceso("", ramRandom, tiempoRandom);

            try {
                // Espera de segundo y medio antes de meter el siguiente proceso
                Thread.sleep(1500); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
# Práctica de Sistemas Operativos - Simulador de Memoria

Este proyecto es un programa en Java que simula cómo un Sistema Operativo administra la memoria RAM (con un límite de 1 GB) cuando entran varios procesos a la vez.

## Cómo funciona
- El programa crea procesos de forma automática con un ID único, memoria aleatoria (en MB) y un tiempo de ejecución (en segundos).
- Si la RAM del simulador está llena, los procesos nuevos se guardan en una cola de espera (`Queue`).
- Se usan hilos de Java (`Threads`) para que los procesos se ejecuten al mismo tiempo (de forma concurrente).
- Cuando un proceso termina su tiempo, libera los megabytes que estaba usando y el sistema revisa si el siguiente proceso de la cola ya puede entrar a la memoria.

## Requisitos de ejecución
1. Tener instalado Java (JDK 11 o superior).
2. Tener instalado Visual Studio Code con el paquete de extensiones de Java.

## Cómo correr el proyecto
1. Abrir la carpeta del proyecto en VS Code.
2. Abrir el archivo `SimuladorMemoria.java`.
3. Darle al botón **Run** que sale en el código (arriba de `public static void main`) o presionar `F5`.

## Capturas de pantalla del funcionamiento

### 1. Procesos corriendo y cola de espera activa
Aquí se ve cuando la memoria se llena y los procesos empiezan a quedarse formados en la cola de espera:
![procesos en cola](image-1.png)

### 2. Liberación de RAM y entrada de nuevos procesos
Aquí se nota cuando un proceso finaliza, la RAM disponible aumenta y el proceso en cola entra a ejecutarse automáticamente:
![Liberación de memoria](image-2.png)
![Liberación de memoria](image-3.png)

Autor: Abner Obed Yancoba Secay

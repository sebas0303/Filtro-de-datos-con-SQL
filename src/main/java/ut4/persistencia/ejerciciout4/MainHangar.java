package ut4.persistencia.ejerciciout4;

import java.util.List;

/**
 * Orquestador principal de pruebas del Sistema de Control de Hangares "Death Star".
 */
public class MainHangar {

    public static void main(String[] args) {
        System.out.println("========= SISTEMA DE CONTROL DE HANGARES 'DEATH STAR' =========");

        HangarControl control = new HangarControl();

        try {
            // 1. Instanciar y registrar una nueva nave en estado transitorio
            System.out.println("\n1. Registrando nuevo caza imperial en el hangar...");
            Nave cazaTie = new Nave("TIE Interceptor", "TI-v2", 1, "Critico");
            control.registrarNuevaNave(cazaTie);

            // 2. Simular una reparación buscando la nave recién creada por su ID y actualizando su estado a "Estable"
            int idGenerado = cazaTie.getId();
            System.out.println("\n2. Iniciando protocolo de reparación para la nave con ID " + idGenerado + "...");
            control.actualizarEstadoNave(idGenerado, "Estable");

            // 3. Lanzar un escaneo HQL general para listar todos los cazas del modelo "TI-v2"
            String modeloObjetivo = "TI-v2";
            System.out.println("\n3. Ejecutando escaneo táctico HQL para el modelo [" + modeloObjetivo + "]...");
            List<Nave> cazasLocalizados = control.obtenerCazasPorModelo(modeloObjetivo);

            System.out.println("--- Cazas localizados del modelo " + modeloObjetivo + " (" + cazasLocalizados.size() + ") ---");
            if (cazasLocalizados.isEmpty()) {
                System.out.println("ℹ No se encontraron cazas registrados con ese modelo.");
            } else {
                for (Nave nave : cazasLocalizados) {
                    System.out.println(nave);
                }
            }
        } finally {
            // Cierre seguro de la SessionFactory al finalizar la ejecución
            HibernateUtil.shutdown();
            System.out.println("===============================================================");
        }
    }
}

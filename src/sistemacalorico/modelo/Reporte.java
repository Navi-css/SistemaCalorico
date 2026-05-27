package sistemacalorico.modelo;

import java.util.ArrayList;

public class Reporte {
    private Usuario usuario;
    private ArrayList<AnalisisSemanal> analisis;

    public Reporte(Usuario usuario) {
        this.usuario = usuario;
        this.analisis = new ArrayList<AnalisisSemanal>();
    }

    public void agregarAnalisis(AnalisisSemanal a) {
        analisis.add(a);
    }

    // RF7: Reporte de progreso con tabla de promedios semanales e historial de ajustes
    public void generarReporte() {
        System.out.println("===========================================");
        System.out.println("  REPORTE DE PROGRESO - " + usuario.getNombre());
        System.out.println("===========================================");
        System.out.printf("Peso inicial          : %.1f kg%n", usuario.getPesoInicial());
        System.out.printf("Peso objetivo         : %.1f kg%n", usuario.getPesoObjetivo());
        System.out.printf("Calorias diarias act. : %.0f kcal%n", usuario.getCaloriasActuales());
        System.out.println();

        if (analisis.isEmpty()) {
            System.out.println("No hay analisis semanales registrados.");
        } else {
            System.out.println("--- Historial semanal ---");
            System.out.printf("%-8s  %-12s  %-12s  %-10s  %-30s%n",
                    "Semana", "Prom. Peso", "Prom. Ant.", "Variacion", "Recomendacion");
            System.out.println("---------------------------------------------------------------------" +
                               "-------------------");
            for (AnalisisSemanal a : analisis) {
                double prom = a.getPromedio();
                double ant  = a.getPromedioAnterior();
                String var  = ant > 0
                        ? String.format("%+.3f%%", ((ant - prom) / ant) * 100)
                        : "ninguna";
                String rec  = ant > 0
                        ? (((ant - prom) / ant) >= 0.005 ? "Mantener calorias" : "Reducir 5%")
                        : "Primera semana";
                System.out.printf("%-8d  %-12.2f  %-12s  %-10s  %-30s%n",
                        a.getNumeroSemana(),
                        prom,
                        ant > 0 ? String.format("%.2f", ant) : "N/A",
                        var,
                        rec);
            }
        }

        System.out.println();
        System.out.println("===========================================");
    }

    // RF8: Estado del objetivo con % de avance y estimacion de semanas restantes
    public void consultarObjetivo() {
        ArrayList<RegistroDiario> registros = usuario.getRegistros();

        double pesoActual = usuario.getPesoInicial();
        if (!registros.isEmpty()) {
            pesoActual = registros.get(registros.size() - 1).getPesoDia();
        }

        double pesoInicial  = usuario.getPesoInicial();
        double pesoObjetivo = usuario.getPesoObjetivo();
        double totalAPeder  = pesoInicial - pesoObjetivo;

        System.out.println("===========================================");
        System.out.println("       ESTADO DEL OBJETIVO");
        System.out.println("===========================================");
        System.out.printf("Peso actual   : %.1f kg%n", pesoActual);
        System.out.printf("Peso objetivo : %.1f kg%n", pesoObjetivo);
        System.out.printf("Diferencia    : %.1f kg%n", pesoActual - pesoObjetivo);

        if (totalAPeder <= 0) {
            System.out.println("Atencion: El peso objetivo es mayor o igual al peso actual.");
            System.out.println("Revisa tu objetivo en el perfil.");
            return;
        }

        double perdido = pesoInicial - pesoActual;
        double porcentajeAvance = Math.min(Math.max((perdido / totalAPeder) * 100, 0), 100);

        // Estimacion de semanas restantes
        int semanasTranscurridas = (int) Math.ceil(registros.size() / 7.0);
        if (semanasTranscurridas > 0 && perdido > 0) {
            double ritmoSemanal    = perdido / semanasTranscurridas;
            double pesoRestante    = pesoActual - pesoObjetivo;
            if (pesoRestante <= 0) {
                System.out.println("\n¡Felicitaciones! Ya alcanzaste tu peso objetivo.");
            } else if (ritmoSemanal > 0) {
                int semanasRestantes = (int) Math.ceil(pesoRestante / ritmoSemanal);
                System.out.printf("%nRitmo actual          : %.2f kg/semana%n", ritmoSemanal);
                System.out.println("Semanas restantes est.: " + semanasRestantes + " semana(s)");
            }
        } else {
            System.out.println("Ingresa mas registros para obtener una estimacion de tiempo.");
        }

        // Mensaje motivacional
        System.out.println();
        if (porcentajeAvance >= 75) {
            System.out.println("¡Excelente! Estas muy cerca de alcanzar tu meta. ¡No pares ahora!");
        } else if (porcentajeAvance >= 50) {
            System.out.println("¡Vas a mitad de camino! Cada dia cuenta. Sigue adelante.");
        } else if (porcentajeAvance >= 25) {
            System.out.println("Buen comienzo. La consistencia es la clave del exito.");
        } else {
            System.out.println("Cada pequeño paso cuenta. Mantén el rumbo y confía en el proceso.");
        }
        System.out.println("===========================================");
    }

    public Usuario getUsuario() { return usuario; }
    public ArrayList<AnalisisSemanal> getAnalisis() { return analisis; }
}

package sistemacalorico.modelo;

import java.util.ArrayList;

public class AnalisisSemanal {
    private int numeroSemana;
    private ArrayList<RegistroDiario> registrosSemana;
    private double promedioAnterior;   // promedio de peso de la semana previa (0 si no existe)

    public AnalisisSemanal(int numeroSemana, ArrayList<RegistroDiario> registrosSemana, double promedioAnterior) {
        this.numeroSemana = numeroSemana;
        this.registrosSemana = registrosSemana;
        this.promedioAnterior = promedioAnterior;
    }

    // RF5: Calcula el promedio de peso de los registros de esta semana
    public double calcularPromedio() {
        if (registrosSemana.isEmpty()) return 0;
        double suma = 0;
        for (RegistroDiario r : registrosSemana) {
            suma += r.getPesoDia();
        }
        return suma / registrosSemana.size();
    }

    // RF6: Evalua si hay que ajustar calorias (-0.5% de peso = mantener; <0.5% = reducir 5%)
    public String evaluarAjuste(double caloriasActuales) {
        double promedioActual = calcularPromedio();
        if (promedioActual == 0) {
            return "No hay datos suficientes para evaluar.";
        }
        if (promedioAnterior <= 0) {
            return "No hay semana anterior para comparar. Mantén tus calorias: "
                    + String.format("%.0f", caloriasActuales) + " kcal.";
        }
        double variacion = (promedioAnterior - promedioActual) / promedioAnterior;
        if (variacion >= 0.005) {
            return "ssigue asi Mantén tus calorias actuales: "
                    + String.format("%.0f", caloriasActuales) + " kcal.";
        } else {
            double nuevasCalorias = caloriasActuales * 0.95;
            return "Se recomienda reducir tus calorias diarias a "
                    + String.format("%.0f", nuevasCalorias) + " kcal (-5%).";
        }
    }

    public void mostrarAnalisis(double caloriasActuales) {
        double promedioActual = calcularPromedio();
        System.out.println("     ANALISIS SEMANAL - SEMANA " + numeroSemana);
        System.out.println("Registros incluidos (" + registrosSemana.size() + "):");
        for (RegistroDiario r : registrosSemana) {
            r.mostrarRegistro();
        }
        System.out.printf("Promedio de peso esta semana : %.2f kg%n", promedioActual);
        if (promedioAnterior > 0) {
            System.out.printf("Promedio semana anterior     : %.2f kg%n", promedioAnterior);
            double variacion = ((promedioAnterior - promedioActual) / promedioAnterior) * 100;
            System.out.printf("Variacion porcentual         : %.3f%%%n", variacion);
        } else {
            System.out.println("Promedio semana anterior     : (no disponible)");
        }
        System.out.println("Recomendacion: " + evaluarAjuste(caloriasActuales));
    }

    public double getPromedio() { return calcularPromedio(); }
    public int getNumeroSemana() { return numeroSemana; }
    public double getPromedioAnterior() { return promedioAnterior; }
    public ArrayList<RegistroDiario> getRegistrosSemana() { return registrosSemana; }
}
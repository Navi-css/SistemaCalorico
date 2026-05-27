package sistemacalorico.modelo;

import java.util.ArrayList;

public class Usuario {
    private String nombre;
    private double pesoInicial;
    private double pesoObjetivo;
    private double altura;           // en centimetros
    private int edad;
    private String sexo;             // "M" o "F"
    private String nivelActividad;
    private double caloriasMantenimiento;
    private double caloriasActuales;
    private ArrayList<RegistroDiario> registros;

    public Usuario(String nombre, double pesoInicial, double pesoObjetivo,
                   double altura, int edad, String sexo, String nivelActividad) {
        this.nombre = nombre;
        this.pesoInicial = pesoInicial;
        this.pesoObjetivo = pesoObjetivo;
        this.altura = altura;
        this.edad = edad;
        this.sexo = sexo;
        this.nivelActividad = nivelActividad;
        this.registros = new ArrayList<RegistroDiario>();
        this.caloriasMantenimiento = calcularCalorias();
        // Deficit inicial de 500 kcal para perder peso; minimo 1200 kcal
        this.caloriasActuales = Math.max(this.caloriasMantenimiento - 500, 1200);
    }

    // RF1: Formula de Harris-Benedict para calcular calorias de mantenimiento
    public double calcularCalorias() {
        double bmr;
        if (sexo.equalsIgnoreCase("M")) {
            // Hombres: 88.362 + (13.397 x peso kg) + (4.799 x altura cm) - (5.677 x edad)
            bmr = 88.362 + (13.397 * pesoInicial) + (4.799 * altura) - (5.677 * edad);
        } else {
            // Mujeres: 447.593 + (9.247 x peso kg) + (3.098 x altura cm) - (4.330 x edad)
            bmr = 447.593 + (9.247 * pesoInicial) + (3.098 * altura) - (4.330 * edad);
        }
        return Math.round(bmr * obtenerFactorActividad() * 10.0) / 10.0;
    }

    private double obtenerFactorActividad() {
        if (nivelActividad.equalsIgnoreCase("SEDENTARIO"))  return 1.200;
        else if (nivelActividad.equalsIgnoreCase("LIGERO")) return 1.375;
        else if (nivelActividad.equalsIgnoreCase("MODERADO")) return 1.550;
        else if (nivelActividad.equalsIgnoreCase("ACTIVO")) return 1.725;
        else if (nivelActividad.equalsIgnoreCase("MUY ACTIVO")) return 1.900;
        else return 1.200;
    }

    public void agregarRegistro(RegistroDiario registro) {
        registros.add(registro);
    }

    public void mostrarPerfil() {
        System.out.println("===========================================");
        System.out.println("         PERFIL DE USUARIO");
        System.out.println("===========================================");
        System.out.println("Nombre            : " + nombre);
        System.out.printf("Peso inicial      : %.1f kg%n", pesoInicial);
        System.out.printf("Peso objetivo     : %.1f kg%n", pesoObjetivo);
        System.out.printf("Altura            : %.0f cm%n", altura);
        System.out.println("Edad              : " + edad + " anos");
        System.out.println("Sexo              : " + (sexo.equalsIgnoreCase("M") ? "Masculino" : "Femenino"));
        System.out.println("Nivel actividad   : " + nivelActividad);
        System.out.printf("Cal. mantenimiento: %.0f kcal/dia%n", caloriasMantenimiento);
        System.out.printf("Cal. actuales     : %.0f kcal/dia%n", caloriasActuales);
        System.out.println("Registros diarios : " + registros.size());
        System.out.println("===========================================");
    }

    public void mostrarHistorial() {
        System.out.println("===========================================");
        System.out.println("   HISTORIAL DE REGISTROS - " + nombre);
        System.out.println("===========================================");
        if (registros.isEmpty()) {
            System.out.println("No hay registros diarios para este usuario.");
            return;
        }
        for (int i = 0; i < registros.size(); i++) {
            System.out.print("Dia " + String.format("%3d", (i + 1)) + ": ");
            registros.get(i).mostrarRegistro();
        }
        System.out.println("Total de registros: " + registros.size());
        System.out.println("===========================================");
    }

    // Getters
    public String getNombre() { return nombre; }
    public double getPesoInicial() { return pesoInicial; }
    public double getPesoObjetivo() { return pesoObjetivo; }
    public double getAltura() { return altura; }
    public int getEdad() { return edad; }
    public String getSexo() { return sexo; }
    public String getNivelActividad() { return nivelActividad; }
    public double getCaloriasMantenimiento() { return caloriasMantenimiento; }
    public double getCaloriasActuales() { return caloriasActuales; }
    public ArrayList<RegistroDiario> getRegistros() { return registros; }

    // Setters
    public void setNombre(String nombre) { this.nombre = nombre; }

    public void setPesoObjetivo(double pesoObjetivo) {
        this.pesoObjetivo = pesoObjetivo;
    }

    public void setNivelActividad(String nivelActividad) {
        this.nivelActividad = nivelActividad;
        this.caloriasMantenimiento = calcularCalorias();
        this.caloriasActuales = Math.max(this.caloriasMantenimiento - 500, 1200);
    }

    public void setCaloriasActuales(double caloriasActuales) {
        this.caloriasActuales = Math.max(caloriasActuales, 1200);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "nombre='" + nombre + '\'' + ", pesoInicial=" + pesoInicial +", pesoObjetivo=" + pesoObjetivo +
                ", caloriasActuales=" + String.format("%.0f", caloriasActuales) + " kcal" +
                ", registros=" + registros.size() +
                '}';
    }
}
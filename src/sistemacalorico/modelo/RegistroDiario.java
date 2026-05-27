package sistemacalorico.modelo;

public class RegistroDiario {
    private String fecha;
    private double pesoDia;
    private double caloriasConsumidas;

    public RegistroDiario(String fecha, double pesoDia, double caloriasConsumidas) {
        this.fecha = fecha;
        this.pesoDia = pesoDia;
        this.caloriasConsumidas = caloriasConsumidas;
    }

    public String getFecha() {
        return fecha;
    }

    public double getPesoDia() {
        return pesoDia;
    }

    public double getCaloriasConsumidas() {
        return caloriasConsumidas;
    }

    public void mostrarRegistro() {
        System.out.printf("  Fecha: %-12s | Peso: %6.1f kg | Calorias: %7.0f kcal%n",
                fecha, pesoDia, caloriasConsumidas);
    }

    @Override
    public String toString() {
        return "RegistroDiario{" +
                "fecha='" + fecha + '\'' +
                ", pesoDia=" + pesoDia +
                ", caloriasConsumidas=" + caloriasConsumidas +
                '}';
    }
}
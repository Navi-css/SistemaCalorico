package sistemacalorico.negocio;

import sistemacalorico.modelo.*;
import java.util.ArrayList;

public class SistemaCalorico {
    private ArrayList<Usuario> usuarios;
    private int usuarioActivo;   // indice del usuario seleccionado; -1 si ninguno

    public SistemaCalorico() {
        usuarios      = new ArrayList<Usuario>();
        usuarioActivo = -1;
    }

    // Carga datos de ejemplo al arrancar el sistema
    public void cargarDatosIniciales() {
        // Usuario 1: hombre con 2 semanas de registros
        Usuario u1 = new Usuario("Carlos Mendoza", 85.0, 75.0, 175.0, 28, "M", "MODERADO");
        // Semana 1
        u1.agregarRegistro(new RegistroDiario("2026-04-01", 85.0, 2050));
        u1.agregarRegistro(new RegistroDiario("2026-04-02", 84.8, 1980));
        u1.agregarRegistro(new RegistroDiario("2026-04-03", 84.9, 2030));
        u1.agregarRegistro(new RegistroDiario("2026-04-04", 84.7, 1970));
        u1.agregarRegistro(new RegistroDiario("2026-04-05", 84.5, 2000));
        u1.agregarRegistro(new RegistroDiario("2026-04-06", 84.6, 1920));
        u1.agregarRegistro(new RegistroDiario("2026-04-07", 84.4, 2010));
        // Semana 2
        u1.agregarRegistro(new RegistroDiario("2026-04-08", 84.2, 2000));
        u1.agregarRegistro(new RegistroDiario("2026-04-09", 84.0, 1960));
        u1.agregarRegistro(new RegistroDiario("2026-04-10", 83.9, 2020));
        u1.agregarRegistro(new RegistroDiario("2026-04-11", 83.8, 1980));
        u1.agregarRegistro(new RegistroDiario("2026-04-12", 83.7, 2000));
        u1.agregarRegistro(new RegistroDiario("2026-04-13", 83.6, 1950));
        u1.agregarRegistro(new RegistroDiario("2026-04-14", 83.5, 2010));
        usuarios.add(u1);

        // Usuario 2: mujer con 1 semana de registros
        Usuario u2 = new Usuario("Laura Jimenez", 68.0, 60.0, 162.0, 25, "F", "LIGERO");
        u2.agregarRegistro(new RegistroDiario("2026-04-01", 68.0, 1600));
        u2.agregarRegistro(new RegistroDiario("2026-04-02", 67.9, 1580));
        u2.agregarRegistro(new RegistroDiario("2026-04-03", 67.8, 1620));
        u2.agregarRegistro(new RegistroDiario("2026-04-04", 67.8, 1590));
        u2.agregarRegistro(new RegistroDiario("2026-04-05", 67.7, 1610));
        u2.agregarRegistro(new RegistroDiario("2026-04-06", 67.6, 1580));
        u2.agregarRegistro(new RegistroDiario("2026-04-07", 67.5, 1600));
        usuarios.add(u2);

        // Seleccionar el primer usuario por defecto
        usuarioActivo = 0;
    }

    //  CRUD USUARIOS

    // RF1: Registrar perfil de usuario con calculo automatico de Harris-Benedict
    public void agregarUsuario(String nombre, double pesoInicial, double pesoObjetivo,
                                double altura, int edad, String sexo, String nivelActividad) {
        if (buscarUsuarioPorNombre(nombre) != null) {
            System.out.println("Error: ya existe un usuario con el nombre \"" + nombre + "\".");
            return;
        }
        if (pesoInicial <= 0 || pesoObjetivo <= 0 || altura <= 0 || edad <= 0) {
            System.out.println("Datos invalidos. Todos los valores numericos deben ser mayores a 0.");
            return;
        }
        if (!validarSexo(sexo)) {
            System.out.println("Sexo invalido. Use M o F.");
            return;
        }
        if (!validarNivelActividad(nivelActividad)) {
            System.out.println("Nivel de actividad invalido.");
            return;
        }
        usuarios.add(new Usuario(nombre, pesoInicial, pesoObjetivo, altura, edad, sexo, nivelActividad));
        System.out.println("Perfil registrado correctamente.");
    }

    public Usuario buscarUsuarioPorNombre(String nombre) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getNombre().equalsIgnoreCase(nombre)) {
                return usuarios.get(i);
            }
        }
        return null;
    }

    public Usuario buscarUsuarioPorIndice(int indice) {
        if (indice >= 0 && indice < usuarios.size()) {
            return usuarios.get(indice);
        }
        return null;
    }

    // RF2: Actualizar perfil (peso objetivo y nivel de actividad)
    public void actualizarUsuario(Usuario u, double pesoObjetivo, String nivelActividad) {
        if (pesoObjetivo <= 0) {
            System.out.println("El peso objetivo debe ser mayor a 0.");
            return;
        }
        if (!validarNivelActividad(nivelActividad)) {
            System.out.println("Nivel de actividad invalido.");
            return;
        }
        u.setPesoObjetivo(pesoObjetivo);
        u.setNivelActividad(nivelActividad);
        System.out.println("Perfil actualizado correctamente.");
        System.out.printf("Nuevas calorias de mantenimiento: %.0f kcal | Actuales: %.0f kcal%n",
                u.getCaloriasMantenimiento(), u.getCaloriasActuales());
    }

    public void eliminarUsuario(Usuario u) {
        usuarios.remove(u);
        if (usuarioActivo >= usuarios.size()) {
            usuarioActivo = usuarios.isEmpty() ? -1 : usuarios.size() - 1;
        }
        System.out.println("Usuario \"" + u.getNombre() + "\" eliminado correctamente.");
    }

    // REGISTRO DIARIO

    // RF3: Registrar peso y calorias diarias (sin duplicados por fecha)
    public void registrarDiario(Usuario u, String fecha, double pesoDia, double calorias) {
        for (RegistroDiario r : u.getRegistros()) {
            if (r.getFecha().equalsIgnoreCase(fecha)) {
                System.out.println("Error: ya existe un registro para la fecha " + fecha + ".");
                return;
            }
        }
        if (pesoDia <= 0 || calorias < 0) {
            System.out.println("Datos invalidos. El peso debe ser mayor a 0.");
            return;
        }
        u.agregarRegistro(new RegistroDiario(fecha, pesoDia, calorias));
        System.out.println("Registro del dia guardado exitosamente.");
    }

    // ANALISIS SEMANAL

    // RF5: Calcular promedio de peso semanal (cada grupo de 7 registros = 1 semana)
    public AnalisisSemanal calcularAnalisisSemanal(Usuario u, int numeroSemana) {
        ArrayList<RegistroDiario> todos = u.getRegistros();
        int inicio = (numeroSemana - 1) * 7;

        if (inicio >= todos.size()) {
            System.out.println("No hay registros para la semana " + numeroSemana + ".");
            return null;
        }

        int fin = Math.min(inicio + 7, todos.size());
        ArrayList<RegistroDiario> registrosSemana = new ArrayList<RegistroDiario>();
        for (int i = inicio; i < fin; i++) {
            registrosSemana.add(todos.get(i));
        }

        if (registrosSemana.size() < 3) {
            System.out.println("Se requieren al menos 3 registros esta semana para calcular el promedio.");
            return null;
        }

        // Calcular promedio de la semana anterior (si existe)
        double promedioAnterior = 0;
        if (numeroSemana > 1) {
            int inicioAnt = (numeroSemana - 2) * 7;
            int finAnt    = Math.min(inicioAnt + 7, todos.size());
            if (inicioAnt < todos.size()) {
                double suma = 0;
                int count = 0;
                for (int i = inicioAnt; i < finAnt; i++) {
                    suma += todos.get(i).getPesoDia();
                    count++;
                }
                if (count > 0) promedioAnterior = suma / count;
            }
        }

        return new AnalisisSemanal(numeroSemana, registrosSemana, promedioAnterior);
    }

    // RF6: Evaluar ajuste calórico y aplicarlo si corresponde
    public void aplicarAjuste(Usuario u, AnalisisSemanal analisis) {
        double promedioActual   = analisis.getPromedio();
        double promedioAnterior = analisis.getPromedioAnterior();

        if (promedioAnterior <= 0) {
            System.out.println("No hay semana anterior para comparar.");
            System.out.println("Mantén tus calorias actuales: "
                    + String.format("%.0f", u.getCaloriasActuales()) + " kcal.");
            return;
        }

        double variacion = (promedioAnterior - promedioActual) / promedioAnterior;

        if (variacion >= 0.005) {
            System.out.println("¡Vas bien, sigue asi! Mantén tus calorias actuales: "
                    + String.format("%.0f", u.getCaloriasActuales()) + " kcal.");
        } else {
            double nuevasCalorias = u.getCaloriasActuales() * 0.95;
            System.out.println("Se recomienda reducir tus calorias diarias a "
                    + String.format("%.0f", nuevasCalorias) + " kcal (-5%).");
            u.setCaloriasActuales(nuevasCalorias);
            System.out.println("Calorias actualizadas correctamente en el perfil.");
        }
    }

    // RF7: Generar reporte de progreso con N semanas
    public Reporte generarReporte(Usuario u, int numSemanas) {
        Reporte reporte = new Reporte(u);
        for (int i = 1; i <= numSemanas; i++) {
            AnalisisSemanal a = calcularAnalisisSemanal(u, i);
            if (a != null) {
                reporte.agregarAnalisis(a);
            }
        }
        return reporte;
    }

    // VALIDACIONES

    public boolean validarSexo(String sexo) {
        return sexo.equalsIgnoreCase("M") || sexo.equalsIgnoreCase("F");
    }

    public boolean validarNivelActividad(String nivel) {
        return nivel.equalsIgnoreCase("SEDENTARIO")  ||
               nivel.equalsIgnoreCase("LIGERO")      ||
               nivel.equalsIgnoreCase("MODERADO")    ||
               nivel.equalsIgnoreCase("ACTIVO")      ||
               nivel.equalsIgnoreCase("MUY ACTIVO");
    }

    // MOSTRAR COLECCIONES

    public String mostrarUsuarios() {
        if (usuarios.isEmpty()) return "No hay usuarios registrados.";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < usuarios.size(); i++) {
            sb.append(String.format("%2d. ", i + 1))
              .append(usuarios.get(i))
              .append("\n");
        }
        return sb.toString();
    }

    // GETTERS / SETTERS

    public ArrayList<Usuario> getUsuarios() { return usuarios; }

    public int getUsuarioActivo() { return usuarioActivo; }

    public void setUsuarioActivo(int indice) { this.usuarioActivo = indice; }

    public Usuario getUsuarioActivoObj() {
        if (usuarioActivo >= 0 && usuarioActivo < usuarios.size()) {
            return usuarios.get(usuarioActivo);
        }
        return null;
    }
}

package sistemacalorico.interfaz;

import sistemacalorico.modelo.*;
import sistemacalorico.negocio.SistemaCalorico;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SistemaCalorico sistema = new SistemaCalorico();
        sistema.cargarDatosIniciales();
        int op = 0;

        System.out.println("Bienvenido al Sistema Inteligente de Control Calorico.");
        System.out.println("Usuario activo por defecto: " +
                (sistema.getUsuarioActivoObj() != null
                        ? sistema.getUsuarioActivoObj().getNombre()
                        : "ninguno"));

        do {
            menu();
            try {
                op = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                op = -1;
            }

            switch (op) {

                // ─── GESTION DE USUARIOS ─────────────────────────────────────
                case 1: {
                    // RF1: Registrar nuevo usuario
                    System.out.print("Nombre completo: ");
                    String nombre = sc.nextLine().trim();
                    double pesoInicial  = leerDoublePositivo(sc, "Peso inicial (kg): ");
                    double pesoObjetivo = leerDoublePositivo(sc, "Peso objetivo (kg): ");
                    double altura       = leerDoublePositivo(sc, "Altura (cm): ");
                    int    edad         = leerEntero(sc, "Edad (anos): ");
                    String sexo         = leerSexo(sc);
                    String nivel        = leerNivelActividad(sc);
                    sistema.agregarUsuario(nombre, pesoInicial, pesoObjetivo, altura, edad, sexo, nivel);
                } break;

                case 2: {
                    // Mostrar todos los usuarios
                    System.out.println("\n--- LISTA DE USUARIOS ---");
                    System.out.println(sistema.mostrarUsuarios());
                } break;

                case 3: {
                    // RF2: Buscar y ver perfil de usuario
                    System.out.print("Ingrese nombre del usuario a buscar: ");
                    String nombre = sc.nextLine().trim();
                    Usuario u = sistema.buscarUsuarioPorNombre(nombre);
                    if (u != null) {
                        u.mostrarPerfil();
                    } else {
                        System.out.println("Usuario no encontrado.");
                    }
                } break;

                case 4: {
                    // Seleccionar usuario activo
                    System.out.println(sistema.mostrarUsuarios());
                    if (sistema.getUsuarios().isEmpty()) break;
                    int idx = leerEntero(sc, "Seleccione numero de usuario: ") - 1;
                    if (sistema.buscarUsuarioPorIndice(idx) != null) {
                        sistema.setUsuarioActivo(idx);
                        System.out.println("Usuario activo seleccionado: " +
                                sistema.getUsuarioActivoObj().getNombre());
                    } else {
                        System.out.println("Numero de usuario invalido.");
                    }
                } break;

                case 5: {
                    // RF2: Actualizar perfil del usuario activo
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    System.out.println("Actualizando perfil de: " + u.getNombre());
                    double pesoObjetivo = leerDoublePositivo(sc, "Nuevo peso objetivo (kg): ");
                    String nivel        = leerNivelActividad(sc);
                    sistema.actualizarUsuario(u, pesoObjetivo, nivel);
                } break;

                case 6: {
                    // Eliminar usuario
                    System.out.print("Ingrese nombre del usuario a eliminar: ");
                    String nombre = sc.nextLine().trim();
                    Usuario u = sistema.buscarUsuarioPorNombre(nombre);
                    if (u != null) {
                        sistema.eliminarUsuario(u);
                    } else {
                        System.out.println("Usuario no encontrado.");
                    }
                } break;

                // ─── REGISTRO DIARIO ─────────────────────────────────────────
                case 7: {
                    // RF3: Registrar peso y calorias del dia
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    System.out.println("Registrando dia para: " + u.getNombre());
                    String fecha    = leerFecha(sc);
                    double peso     = leerDoublePositivo(sc, "Peso del dia (kg): ");
                    double calorias = leerDoublePositivo(sc, "Calorias consumidas (kcal): ");
                    sistema.registrarDiario(u, fecha, peso, calorias);
                } break;

                case 8: {
                    // RF4: Consultar historial de registros del usuario activo
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    u.mostrarHistorial();
                } break;

                // ─── ANALISIS SEMANAL ─────────────────────────────────────────
                case 9: {
                    // RF5: Calcular y mostrar analisis semanal
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    System.out.println("Usuario activo: " + u.getNombre() +
                            " | Registros totales: " + u.getRegistros().size());
                    int numSemana = leerEntero(sc, "Numero de semana a analizar (1, 2, 3...): ");
                    AnalisisSemanal analisis = sistema.calcularAnalisisSemanal(u, numSemana);
                    if (analisis != null) {
                        analisis.mostrarAnalisis(u.getCaloriasActuales());
                    }
                } break;

                case 10: {
                    // RF6: Evaluar ajuste calorico automatico
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    int numSemana = leerEntero(sc, "Numero de semana a evaluar: ");
                    AnalisisSemanal analisis = sistema.calcularAnalisisSemanal(u, numSemana);
                    if (analisis != null) {
                        System.out.println("\n--- EVALUACION DE AJUSTE CALORICO ---");
                        sistema.aplicarAjuste(u, analisis);
                    }
                } break;

                // ─── REPORTES Y SEGUIMIENTO ───────────────────────────────────
                case 11: {
                    // RF7: Generar reporte de progreso semanal
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    int numSemanas = leerEntero(sc, "Numero de semanas a incluir en el reporte: ");
                    Reporte reporte = sistema.generarReporte(u, numSemanas);
                    reporte.generarReporte();
                } break;

                case 12: {
                    // RF8: Consultar estado del objetivo
                    Usuario u = sistema.getUsuarioActivoObj();
                    if (u == null) { mensajeUsuarioNoActivo(); break; }
                    Reporte reporte = new Reporte(u);
                    reporte.consultarObjetivo();
                } break;

                case 0: {
                    System.out.println("Saliendo del sistema...");
                } break;

                default: {
                    System.out.println("Opcion invalida. Ingrese un numero del menu.");
                }
            }

        } while (op != 0);

        sc.close();
    }

    // ─── MENU ─────────────────────────────────────────────────────────────────

    public static void menu() {
        System.out.println("\n========================================");
        System.out.println("   SISTEMA DE CONTROL CALORICO Y");
        System.out.println("   AJUSTE METABOLICO");
        System.out.println("========================================");
        System.out.println("--- Gestion de Usuarios ---");
        System.out.println(" 1.  Registrar nuevo usuario");
        System.out.println(" 2.  Mostrar todos los usuarios");
        System.out.println(" 3.  Buscar usuario / Ver perfil");
        System.out.println(" 4.  Seleccionar usuario activo");
        System.out.println(" 5.  Actualizar perfil del usuario activo");
        System.out.println(" 6.  Eliminar usuario");
        System.out.println("--- Registro Diario ---");
        System.out.println(" 7.  Registrar peso y calorias del dia");
        System.out.println(" 8.  Consultar historial de registros");
        System.out.println("--- Analisis Semanal ---");
        System.out.println(" 9.  Calcular analisis semanal");
        System.out.println("10.  Evaluar ajuste calorico automatico");
        System.out.println("--- Reportes y Seguimiento ---");
        System.out.println("11.  Generar reporte de progreso");
        System.out.println("12.  Consultar estado del objetivo");
        System.out.println(" 0.  Salir");
        System.out.println("========================================");
        System.out.print("Ingrese una opcion: ");
    }

    // ─── METODOS AUXILIARES DE LECTURA ────────────────────────────────────────

    public static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    public static double leerDoublePositivo(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val > 0) return val;
                System.out.println("El valor debe ser mayor a 0.");
            } catch (Exception e) {
                System.out.println("Ingrese un numero valido (ej: 75.5).");
            }
        }
    }

    public static String leerTexto(Scanner sc, String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine().trim();
    }

    public static String leerFecha(Scanner sc) {
        while (true) {
            System.out.print("Ingrese la fecha (AAAA-MM-DD): ");
            String fecha = sc.nextLine().trim();
            if (fecha.length() == 10 && fecha.charAt(4) == '-' && fecha.charAt(7) == '-') {
                return fecha;
            }
            System.out.println("Formato invalido. Use AAAA-MM-DD (ejemplo: 2026-05-01).");
        }
    }

    public static String leerSexo(Scanner sc) {
        while (true) {
            System.out.print("Sexo (M = Masculino / F = Femenino): ");
            String sexo = sc.nextLine().trim();
            if (sexo.equalsIgnoreCase("M") || sexo.equalsIgnoreCase("F")) {
                return sexo.toUpperCase();
            }
            System.out.println("Ingrese M para masculino o F para femenino.");
        }
    }

    public static String leerNivelActividad(Scanner sc) {
        System.out.println("Niveles disponibles: SEDENTARIO | LIGERO | MODERADO | ACTIVO | MUY ACTIVO");
        while (true) {
            System.out.print("Nivel de actividad fisica: ");
            String nivel = sc.nextLine().trim().toUpperCase();
            if (nivel.equals("SEDENTARIO") || nivel.equals("LIGERO") ||
                nivel.equals("MODERADO")   || nivel.equals("ACTIVO")  ||
                nivel.equals("MUY ACTIVO")) {
                return nivel;
            }
            System.out.println("Opcion invalida. Elija una de las opciones mostradas.");
        }
    }

    private static void mensajeUsuarioNoActivo() {
        System.out.println("No hay usuario activo seleccionado.");
        System.out.println("Use la opcion 4 para seleccionar un usuario primero.");
    }
}

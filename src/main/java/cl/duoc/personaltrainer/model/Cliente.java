package cl.duoc.personaltrainer.model;

public abstract class Cliente {
    public static final int EDAD_MINIMA = 10;
    public static final int EDAD_ADULTO_MAYOR = 60;
    public static final int EDAD_MAXIMA = 110;

    private String rut;
    private String nombreCompleto;
    private int edad;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, int edad, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setEdad(edad);
        setTelefono(telefono);
    }

    public static Cliente crear(String rut, String nombre, int edad, String telefono) {
        validarEdad(edad);
        if (edad >= EDAD_ADULTO_MAYOR) {
            return new ClienteAdultoMayor(rut, nombre, edad, telefono);
        }
        return new ClienteRegular(rut, nombre, edad, telefono);
    }

    public static void validarEdad(int edad) {
        if (edad < EDAD_MINIMA) {
            throw new ReglaNegocioException("Los menores de 10 años no pueden contratar.");
        }
        if (edad > EDAD_MAXIMA) {
            throw new ReglaNegocioException("Ingrese una edad de hasta 110 años.");
        }
    }

    public static boolean rutValido(String rut) {
        if (rut == null || !rut.matches("[0-9]{7,8}-[0-9Kk]")) return false;
        String[] partes = rut.toUpperCase().split("-");
        int suma = 0;
        int factor = 2;
        for (int i = partes[0].length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(partes[0].charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resultado = 11 - suma % 11;
        String digito = resultado == 11 ? "0" : resultado == 10 ? "K" : String.valueOf(resultado);
        return digito.equals(partes[1]);
    }

    public abstract String getTipoCliente();

    public int calcularTarifaMensual(int valorBasePlan, int sesionesSemanales) {
        int recargoSesiones = (sesionesSemanales > 2) ? (sesionesSemanales - 2) * 10000 : 0;
        return Math.addExact(valorBasePlan, recargoSesiones);
    }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || !rutValido(rut.trim())) {
            throw new ReglaNegocioException("Ingrese un RUT válido, sin puntos y con guion.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3 ||
                nombreCompleto.trim().length() > 100) {
            throw new ReglaNegocioException("El nombre debe tener entre 3 y 100 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public int getEdad() { return edad; }
    public void setEdad(int edad) {
        validarEdad(edad);
        boolean adultoMayor = edad >= EDAD_ADULTO_MAYOR;
        if (adultoMayor != "ADULTO_MAYOR".equals(getTipoCliente())) {
            throw new ReglaNegocioException("La edad no corresponde al tipo de cliente.");
        }
        this.edad = edad;
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[+]?[0-9]{8,15}")) {
            throw new ReglaNegocioException("Ingrese un teléfono de 8 a 15 dígitos, con + opcional.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

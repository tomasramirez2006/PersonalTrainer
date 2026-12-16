package cl.duoc.personaltrainer.model;

public class ClienteRegular extends Cliente {

    public ClienteRegular(String rut, String nombreCompleto, int edad, String telefono) {
        super(rut, nombreCompleto, edad, telefono);
    }

    @Override
    public String getTipoCliente() {
        return "REGULAR";
    }

    @Override
    public int calcularTarifaMensual(int valorBasePlan, int sesionesSemanales) {
        return super.calcularTarifaMensual(valorBasePlan, sesionesSemanales);
    }
}

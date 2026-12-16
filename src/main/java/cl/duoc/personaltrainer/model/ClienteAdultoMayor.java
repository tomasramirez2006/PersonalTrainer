package cl.duoc.personaltrainer.model;

public class ClienteAdultoMayor extends Cliente implements ConDescuento {

    public ClienteAdultoMayor(String rut, String nombreCompleto, int edad, String telefono) {
        super(rut, nombreCompleto, edad, telefono);
    }

    @Override
    public String getTipoCliente() {
        return "ADULTO_MAYOR";
    }

    @Override
    public int calcularMontoFinal(int montoBruto) {
        return (int) Math.round(montoBruto * (1.0 - PORCENTAJE_DESCUENTO_ADULTO_MAYOR));
    }

    @Override
    public int calcularTarifaMensual(int valorBasePlan, int sesionesSemanales) {
        int tarifaBase = super.calcularTarifaMensual(valorBasePlan, sesionesSemanales);
        return calcularMontoFinal(tarifaBase);
    }
}

package cl.duoc.personaltrainer.model;

public class PlanEntrenamiento {
    private int idPlan;
    private String nombrePlan;
    private String descripcion;
    private int valorBaseMensual;

    public PlanEntrenamiento(int idPlan, String nombrePlan, String descripcion, int valorBaseMensual) {
        this.idPlan = idPlan;
        setNombrePlan(nombrePlan);
        setDescripcion(descripcion);
        setValorBaseMensual(valorBaseMensual);
    }

    public int getIdPlan() { return idPlan; }
    public void setIdPlan(int idPlan) { this.idPlan = idPlan; }

    public String getNombrePlan() { return nombrePlan; }
    public void setNombrePlan(String nombrePlan) {
        if (nombrePlan == null || nombrePlan.isBlank() || nombrePlan.length() > 80) {
            throw new ReglaNegocioException("El nombre del plan no es válido.");
        }
        this.nombrePlan = nombrePlan;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank() || descripcion.length() > 255) {
            throw new ReglaNegocioException("La descripción del plan no es válida.");
        }
        this.descripcion = descripcion;
    }

    public int getValorBaseMensual() { return valorBaseMensual; }
    public void setValorBaseMensual(int valorBaseMensual) {
        if (valorBaseMensual <= 0) {
            throw new ReglaNegocioException("El valor del plan debe ser mayor a cero.");
        }
        this.valorBaseMensual = valorBaseMensual;
    }

    @Override
    public String toString() {
        return nombrePlan + " ($" + valorBaseMensual + "/mes)";
    }
}

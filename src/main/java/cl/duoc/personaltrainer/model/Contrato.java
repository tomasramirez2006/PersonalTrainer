package cl.duoc.personaltrainer.model;

public class Contrato {
    private int idContrato;
    private Cliente cliente;
    private PlanEntrenamiento plan;
    private int sesionesSemanales;
    private int mesesDuracion;
    private int montoTotal;
    private String estado;

    public Contrato(int idContrato, Cliente cliente, PlanEntrenamiento plan, int sesionesSemanales, int mesesDuracion) {
        this.idContrato = idContrato;
        setCliente(cliente);
        setPlan(plan);
        setSesionesSemanales(sesionesSemanales);
        setMesesDuracion(mesesDuracion);
        this.estado = "ACTIVO";
        this.montoTotal = calcularTotalContrato();
    }

    public int calcularTotalContrato() {
        if (cliente == null || plan == null) return 0;
        int tarifaMensual = cliente.calcularTarifaMensual(plan.getValorBaseMensual(), sesionesSemanales);
        return Math.multiplyExact(tarifaMensual, mesesDuracion);
    }

    public int calcularTotalContrato(double descuentoPromocional) {
        int totalNormal = calcularTotalContrato();
        if (descuentoPromocional <= 0 || descuentoPromocional >= 1) {
            return totalNormal;
        }
        return (int) Math.round(totalNormal * (1.0 - descuentoPromocional));
    }

    public int getIdContrato() { return idContrato; }
    public void setIdContrato(int idContrato) { this.idContrato = idContrato; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) {
        if (cliente == null) throw new ReglaNegocioException("Debe indicar un cliente.");
        Cliente.validarEdad(cliente.getEdad());
        this.cliente = cliente;
    }

    public PlanEntrenamiento getPlan() { return plan; }
    public void setPlan(PlanEntrenamiento plan) {
        if (plan == null || plan.getValorBaseMensual() <= 0) {
            throw new ReglaNegocioException("Seleccione un plan válido.");
        }
        this.plan = plan;
    }

    public int getSesionesSemanales() { return sesionesSemanales; }
    public void setSesionesSemanales(int sesionesSemanales) {
        if (sesionesSemanales < 1 || sesionesSemanales > 7) {
            throw new ReglaNegocioException("Las sesiones deben estar entre 1 y 7.");
        }
        this.sesionesSemanales = sesionesSemanales;
    }

    public int getMesesDuracion() { return mesesDuracion; }
    public void setMesesDuracion(int mesesDuracion) {
        if (mesesDuracion < 1 || mesesDuracion > 24) {
            throw new ReglaNegocioException("La duración debe estar entre 1 y 24 meses.");
        }
        this.mesesDuracion = mesesDuracion;
    }

    public int getMontoTotal() { return montoTotal; }
    public void setMontoTotal(int montoTotal) {
        if (montoTotal <= 0) throw new ReglaNegocioException("El monto debe ser mayor a cero.");
        this.montoTotal = montoTotal;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (!"ACTIVO".equals(estado) && !"PAUSADO".equals(estado) && !"FINALIZADO".equals(estado)) {
            throw new ReglaNegocioException("Seleccione un estado válido.");
        }
        this.estado = estado;
    }

    public String getRutCliente() { return cliente != null ? cliente.getRut() : ""; }
    public String getNombreCliente() { return cliente != null ? cliente.getNombreCompleto() : ""; }
    public String getTipoCliente() { return cliente != null ? cliente.getTipoCliente() : ""; }
    public String getNombrePlan() { return plan != null ? plan.getNombrePlan() : ""; }
}

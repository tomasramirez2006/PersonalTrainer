package cl.duoc.personaltrainer.model;

import java.util.ArrayList;
import java.util.List;

public class ReporteContratos {
    private final List<Contrato> contratos;

    public ReporteContratos() {
        this.contratos = new ArrayList<>();
    }

    public ReporteContratos(List<Contrato> contratosIniciales) {
        this.contratos = new ArrayList<>(contratosIniciales);
    }

    public void agregarContrato(Contrato contrato) {
        if (contrato != null) {
            contratos.add(contrato);
        }
    }

    public boolean eliminarContratoPorId(int idContrato) {
        return contratos.removeIf(c -> c.getIdContrato() == idContrato);
    }

    public long calcularIngresosTotales() {
        long total = 0;
        for (Contrato c : contratos) {
            total += c.getMontoTotal();
        }
        return total;
    }

    public long contarClientesAdultoMayor() {
        return contratos.stream()
                .filter(c -> c.getCliente() instanceof ClienteAdultoMayor)
                .count();
    }

    public List<Contrato> getContratos() {
        return new ArrayList<>(contratos);
    }
}

package cl.duoc.personaltrainer.repository;

import cl.duoc.personaltrainer.dao.ContratoDAO;
import cl.duoc.personaltrainer.dao.ContratoDAOImpl;
import cl.duoc.personaltrainer.dao.PersistenciaException;
import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.PlanEntrenamiento;
import java.util.List;

public class ContratoRepository {
    private final ContratoDAO contratoDAO;

    public ContratoRepository() {
        this.contratoDAO = new ContratoDAOImpl();
    }

    public ContratoRepository(ContratoDAO contratoDAO) {
        this.contratoDAO = contratoDAO;
    }

    public List<Contrato> obtenerTodosLosContratos() throws PersistenciaException {
        return contratoDAO.listarTodos();
    }

    public List<PlanEntrenamiento> obtenerPlanesDisponibles() throws PersistenciaException {
        return contratoDAO.listarPlanes();
    }

    public boolean guardarContrato(Contrato contrato) throws PersistenciaException {
        contrato.setMontoTotal(contrato.calcularTotalContrato());
        return contratoDAO.insertar(contrato);
    }

    public boolean modificarContrato(Contrato contrato) throws PersistenciaException {
        contrato.setMontoTotal(contrato.calcularTotalContrato());
        return contratoDAO.actualizar(contrato);
    }

    public boolean eliminarContrato(int idContrato) throws PersistenciaException {
        return contratoDAO.eliminar(idContrato);
    }
}

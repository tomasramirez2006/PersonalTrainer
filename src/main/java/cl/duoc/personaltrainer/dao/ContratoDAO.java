package cl.duoc.personaltrainer.dao;

import cl.duoc.personaltrainer.model.Contrato;
import cl.duoc.personaltrainer.model.PlanEntrenamiento;
import java.util.List;

public interface ContratoDAO {
    List<Contrato> listarTodos() throws PersistenciaException;
    List<PlanEntrenamiento> listarPlanes() throws PersistenciaException;
    boolean insertar(Contrato contrato) throws PersistenciaException;
    boolean actualizar(Contrato contrato) throws PersistenciaException;
    boolean eliminar(int idContrato) throws PersistenciaException;
}

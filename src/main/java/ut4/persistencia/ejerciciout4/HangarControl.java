package ut4.persistencia.ejerciciout4;

import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 * Controlador operativo del Sistema de Control de Hangares "Death Star".
 * Gestiona el registro, mantenimiento y consulta táctica de los Cazas TIE mediante Hibernate 6.
 */
public class HangarControl {

    /**
     * Abre una transacción, persiste una nueva nave en PostgreSQL y confirma la operación.
     * Si ocurre algún fallo, deshace la transacción mediante rollback.
     *
     * @param nave Instancia de Nave en estado transitorio a registrar.
     */
    public void registrarNuevaNave(Nave nave) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(nave);
            tx.commit();
            System.out.println("✔ [HangarControl] Nave registrada correctamente con ID: " + nave.getId());
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("❌ [HangarControl] Error al registrar la nave. Se ejecutó rollback: " + e.getMessage());
        }
    }

    /**
     * Recupera una nave por su clave primaria y actualiza su estado de sistema
     * aprovechando el estado persistente (dirty checking) gestionado por Hibernate.
     *
     * @param idNave Identificador primario de la nave.
     * @param nuevoEstado Nuevo estado operativo del sistema (ej. "Estable").
     */
    public void actualizarEstadoNave(int idNave, String nuevoEstado) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Nave nave = session.get(Nave.class, idNave);

            if (nave != null) {
                String estadoAnterior = nave.getEstadoSistema();
                // Al estar en estado persistente, Hibernate sincronizará el cambio al hacer commit
                nave.setEstadoSistema(nuevoEstado);
                tx.commit();
                System.out.println("✔ [HangarControl] Nave ID " + idNave + " reparada: ["
                        + estadoAnterior + "] -> [" + nuevoEstado + "].");
            } else {
                tx.rollback();
                System.out.println("⚠ [HangarControl] No existe ninguna nave registrada con ID: " + idNave);
            }
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("❌ [HangarControl] Error al actualizar el estado de la nave: " + e.getMessage());
        }
    }

    /**
     * Realiza una consulta HQL parametrizada para obtener todas las naves
     * que coincidan exactamente con el modelo buscado.
     *
     * @param modeloBuscado Modelo exacto del caza (ej. "TI-v2").
     * @return Lista de objetos Nave coincidentes.
     */
    public List<Nave> obtenerCazasPorModelo(String modeloBuscado) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Nave n WHERE n.modelo = :modeloParam";
            Query<Nave> query = session.createQuery(hql, Nave.class);
            query.setParameter("modeloParam", modeloBuscado);
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("❌ [HangarControl] Error en la consulta HQL por modelo: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}

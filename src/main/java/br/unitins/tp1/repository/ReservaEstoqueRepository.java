package br.unitins.tp1.repository;
import java.time.LocalDateTime;
import java.util.List;
import br.unitins.tp1.model.ReservaEstoque;
import br.unitins.tp1.model.StatusReserva;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
@ApplicationScoped public class ReservaEstoqueRepository implements PanacheRepository<ReservaEstoque>{
 public ReservaEstoque findByPedidoForUpdate(Long pedidoId){return find("pedido.id",pedidoId).withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();}
 public List<Long> findExpiredIds(LocalDateTime now){return getEntityManager().createQuery("select r.id from ReservaEstoque r where r.status = :status and r.dataExpiracao <= :now",Long.class).setParameter("status",StatusReserva.ATIVA).setParameter("now",now).setMaxResults(100).getResultList();}
}

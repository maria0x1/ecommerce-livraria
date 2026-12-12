package br.unitins.tp1.repository;
import br.unitins.tp1.model.Pagamento;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
@ApplicationScoped public class PagamentoRepository implements PanacheRepository<Pagamento>{
 public Pagamento findByPedidoForUpdate(Long pedidoId){return find("pedido.id",pedidoId).withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();}
}

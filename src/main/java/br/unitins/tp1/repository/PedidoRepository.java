package br.unitins.tp1.repository;
import java.util.List;
import br.unitins.tp1.model.Pedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.persistence.LockModeType;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped public class PedidoRepository implements PanacheRepository<Pedido>{
 public Pedido findOwned(Long id,Long clienteId){return find("id = ?1 and cliente.id = ?2",id,clienteId).firstResult();}
 public List<Pedido> listOwned(Long clienteId,int page,int size){return find("cliente.id = ?1 order by dataPedido desc",clienteId).page(Page.of(page,size)).list();}
 public long countOwned(Long clienteId){return count("cliente.id",clienteId);}
 public Pedido findOwnedForUpdate(Long id,Long clienteId){return find("id = ?1 and cliente.id = ?2",id,clienteId).withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();}
 public Pedido findForUpdate(Long id){return findById(id,LockModeType.PESSIMISTIC_WRITE);}
}

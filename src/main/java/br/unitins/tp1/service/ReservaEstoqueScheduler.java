package br.unitins.tp1.service;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
@ApplicationScoped public class ReservaEstoqueScheduler {
 @Inject ReservaEstoqueService service;
 @Scheduled(every="1m") void expirar(){service.expirarVencidas();}
}

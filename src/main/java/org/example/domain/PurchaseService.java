package org.example.domain;
import java.util.UUID;
public class PurchaseService {
    private final TraceabilityRepository traceabilityRepository;
    private final DisputeRepository disputeRepository;
    private final NotificationService notificationService;

    public PurchaseService(TraceabilityRepository traceabilityRepository,
                           DisputeRepository disputeRepository,
                           NotificationService notificationService) {
        this.traceabilityRepository = traceabilityRepository;
        this.disputeRepository = disputeRepository;
        this.notificationService = notificationService;
    }

    public TraceabilityRecord processPurchase(PurchaseRequest request) {
        Buyer buyer = request.getBuyer();
        EcologicalProduct product = request.getProduct();
        Producer producer = product.getProducer();

        if (buyer.getInfractions() >= 3 && buyer.getAccountStatus() == AccountStatus.ACTIVE) {
            buyer.suspendAccount();
        }
        if (buyer.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new BusinessException("Cuenta de comprador suspendida por incumplimientos.");
        }
        if (disputeRepository.hasUnresolvedDispute(buyer, producer)) {
            throw new BusinessException("Transacción bloqueada: Existe una disputa comercial activa.");
        }
        if (producer.getCertificationStatus() == CertificationStatus.EXPIRED) {
            throw new BusinessException("El productor no cuenta con certificación ecológica vigente.");
        }
        if (request.getRequestedQuantity() < product.getMinWholesaleQuantity()) {
            throw new BusinessException("La cantidad solicitada no cumple el mínimo mayorista.");
        }
        if (request.getRequestedQuantity() > product.getStock()) {
            throw new BusinessException("Stock insuficiente para cubrir la demanda.");
        }

        product.reduceStock(request.getRequestedQuantity());
        String newLotNumber = "LOTE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        TraceabilityRecord record = new TraceabilityRecord(newLotNumber, request);

        traceabilityRepository.save(record);
        notificationService.notifyProducer(producer, "Nueva compra confirmada de lote " + newLotNumber);

        return record;
    }
}
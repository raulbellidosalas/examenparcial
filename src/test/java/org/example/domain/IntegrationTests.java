package org.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTests {

    private PurchaseService purchaseService;
    private TraceabilityRepository fakeTraceRepository;
    private DisputeRepository fakeDisputeRepository;
    private NotificationService fakeNotificationService;

    private List<TraceabilityRecord> savedRecords;

    @BeforeEach
    void setUp(TestInfo testInfo) {
        System.out.println("\n=======================================================================");
        System.out.println("🌐 INICIANDO PRUEBA DE INTEGRACIÓN: " + testInfo.getDisplayName());
        System.out.println("=======================================================================");

        savedRecords = new ArrayList<>();

        // Fakes in-memory para evidenciar la persistencia en las aserciones
        fakeTraceRepository = record -> {
            savedRecords.add(record);
            System.out.println("   [Base de Datos Emulada] -> Registro guardado: " + record.getLotNumber());
        };
        fakeDisputeRepository = (buyer, producer) -> false;
        fakeNotificationService = (producer, msg) -> {
            System.out.println("   [Sistema de Notificación] -> Enviando Email a " + producer.name + ": " + msg);
        };

        purchaseService = new PurchaseService(fakeTraceRepository, fakeDisputeRepository, fakeNotificationService);
    }

    /**
     * Propósito: Valida el flujo completo de compra asegurando que los objetos de dominio muten correctamente y se persistan.
     * Valor de Negocio: Garantiza que los componentes independientes colaboren correctamente.
     */
    @Test
    @DisplayName("Integración End-to-End - Ciclo completo de compra con persistencia y notificaciones")
    void testEndToEndSuccessfulPurchase() {
        System.out.println("✔️ Paso 1: Instanciando Entidades de Dominio Reales (Productor, Comprador, Producto)");
        Producer producer = new Producer("201111", "Granja Norte", CertificationStatus.VALID);
        Buyer buyer = new Buyer("202222", "Supermercado Bio", AccountStatus.ACTIVE, 0);
        EcologicalProduct product = new EcologicalProduct("CAF-01", 500, 100, producer);
        PurchaseRequest request = new PurchaseRequest(buyer, product, 200);

        System.out.println("✔️ Paso 2: Orquestando servicio principal...");
        TraceabilityRecord record = purchaseService.processPurchase(request);

        System.out.println("✔️ Paso 3: Validando mutación global de estado e integración de componentes");
        assertNotNull(record);
        assertEquals(300, product.getStock());
        assertEquals(1, savedRecords.size());
        assertEquals(record.getLotNumber(), savedRecords.get(0).getLotNumber());
        System.out.println("✔️ Resultado Final -> Integración correcta. Stock persistido: 300, Registros en DB: " + savedRecords.size());
    }

    /**
     * Propósito: Prueba de integración del estado transicional con múltiples peticiones secuenciales.
     * Valor de Negocio: Protege contra sobreventas.
     */
    @Test
    @DisplayName("Integración Transicional - Agotamiento de inventario por compras secuenciales")
    void testSequentialPurchasesDrainingInventory() {
        Producer producer = new Producer("201111", "Granja Sur", CertificationStatus.VALID);
        Buyer buyer = new Buyer("202222", "Boutique Bio", AccountStatus.ACTIVE, 0);
        EcologicalProduct product = new EcologicalProduct("CAC-01", 200, 50, producer);

        System.out.println("✔️ Paso 1: Procesando Primera Compra (Cantidad: 100). Stock Inicial: 200");
        purchaseService.processPurchase(new PurchaseRequest(buyer, product, 100));
        assertEquals(1, savedRecords.size());
        assertEquals(100, product.getStock());
        System.out.println("   -> Compra 1 exitosa. Stock restante: " + product.getStock());

        System.out.println("✔️ Paso 2: Procesando Segunda Compra (Cantidad: 100). Stock Actual: 100");
        purchaseService.processPurchase(new PurchaseRequest(buyer, product, 100));
        assertEquals(2, savedRecords.size());
        assertEquals(0, product.getStock());
        System.out.println("   -> Compra 2 exitosa. Stock agotado (0).");

        System.out.println("✔️ Paso 3: Procesando Tercera Compra (Cantidad: 50). Debería ser rechazada por el estado real actualizado.");
        PurchaseRequest impossibleRequest = new PurchaseRequest(buyer, product, 50);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> purchaseService.processPurchase(impossibleRequest));

        assertEquals("Stock insuficiente para cubrir la demanda.", ex.getMessage());
        System.out.println("   -> Compra 3 rechazada exitosamente por protección transicional: " + ex.getMessage());
    }
}
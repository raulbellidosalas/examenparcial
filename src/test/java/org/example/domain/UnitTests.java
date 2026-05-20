package org.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UnitTests {

    @Mock
    private TraceabilityRepository traceabilityRepository;
    @Mock
    private DisputeRepository disputeRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PurchaseService purchaseService;

    private Producer validProducer;
    private Buyer activeBuyer;
    private EcologicalProduct validProduct;

    @BeforeEach
    void setUp(TestInfo testInfo) {
        System.out.println("\n=======================================================================");
        System.out.println("🧪 INICIANDO PRUEBA UNITARIA: " + testInfo.getDisplayName());
        System.out.println("=======================================================================");

        validProducer = new Producer("20111111111", "Finca Verde", CertificationStatus.VALID);
        activeBuyer = new Buyer("20222222222", "Tienda Eco", AccountStatus.ACTIVE, 0);
        validProduct = new EcologicalProduct("P-01", 1000, 50, validProducer);
    }

    /**
     * Propósito: Verifica que una solicitud que cumple todas las reglas reduce el stock y guarda la trazabilidad.
     * Valor de Negocio: Garantiza que el flujo principal ("Happy Path") opere sin bloqueos, asegurando la integridad del inventario y la emisión de certificados de origen (lotes).
     */
    @Test
    @DisplayName("Flujo Feliz - Compra exitosa reduce stock y genera trazabilidad")
    void processPurchase_Successful_ReducesStockAndSavesTraceability() {
        System.out.println("✔️ Paso 1: Configurando solicitud válida (Cantidad: 100, Stock Inicial: 1000)");
        PurchaseRequest request = new PurchaseRequest(activeBuyer, validProduct, 100);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, validProducer)).thenReturn(false);

        System.out.println("✔️ Paso 2: Ejecutando motor de compras...");
        TraceabilityRecord record = purchaseService.processPurchase(request);

        System.out.println("✔️ Paso 3: Validando aserciones de negocio. Stock Final: " + validProduct.getStock() + " | Lote Generado: " + record.getLotNumber());
        assertNotNull(record.getLotNumber());
        assertEquals(900, validProduct.getStock());
        verify(traceabilityRepository, times(1)).save(any(TraceabilityRecord.class));
        verify(notificationService, times(1)).notifyProducer(eq(validProducer), anyString());
    }

    /**
     * Propósito: Evalúa el rechazo de la transacción si el comprador ingresa con estado SUSPENDIDO.
     * Valor de Negocio: Mitiga el riesgo comercial impidiendo que entidades con malos antecedentes operen en el mercado.
     */
    @Test
    @DisplayName("Regla de Acceso - Rechazo por cuenta de comprador suspendida")
    void processPurchase_SuspendedBuyer_ThrowsBusinessException() {
        System.out.println("✔️ Paso 1: Configurando comprador con estado SUSPENDIDO");
        Buyer suspendedBuyer = new Buyer("20222222222", "Tienda Eco", AccountStatus.SUSPENDED, 3);
        PurchaseRequest request = new PurchaseRequest(suspendedBuyer, validProduct, 100);

        System.out.println("✔️ Paso 2: Interceptando excepción esperada de negocio...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Excepción capturada exitosamente: " + ex.getMessage());
        assertEquals("Cuenta de comprador suspendida por incumplimientos.", ex.getMessage());
    }

    /**
     * Propósito: Comprueba la auto-suspensión de un comprador activo que ha acumulado 3 infracciones comerciales.
     * Valor de Negocio: Automatiza las políticas de gobernanza de la plataforma.
     */
    @Test
    @DisplayName("Regla de Gobernanza - Auto-suspensión por acumulación de 3 infracciones")
    void processPurchase_BuyerWithThreeInfractions_AutoSuspendsAndThrowsException() {
        System.out.println("✔️ Paso 1: Configurando comprador ACTIVO pero con 3 infracciones previas");
        Buyer buyerWithInfractions = new Buyer("20222222222", "Tienda Eco", AccountStatus.ACTIVE, 3);
        PurchaseRequest request = new PurchaseRequest(buyerWithInfractions, validProduct, 100);

        System.out.println("✔️ Paso 2: Procesando solicitud y validando auto-suspensión automática...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Estado actual del comprador tras la evaluación: " + buyerWithInfractions.getAccountStatus());
        assertEquals("Cuenta de comprador suspendida por incumplimientos.", ex.getMessage());
        assertEquals(AccountStatus.SUSPENDED, buyerWithInfractions.getAccountStatus());
    }

    /**
     * Propósito: Rechaza la compra si el productor tiene su certificación caducada.
     * Valor de Negocio: Protege la promesa de valor de "EcoMarket".
     */
    @Test
    @DisplayName("Regla de Calidad - Rechazo por certificación ecológica caducada")
    void processPurchase_ExpiredCertification_ThrowsBusinessException() {
        System.out.println("✔️ Paso 1: Inyectando producto de un productor con certificación EXPIRED");
        Producer invalidProducer = new Producer("20111111111", "Finca Roja", CertificationStatus.EXPIRED);
        EcologicalProduct product = new EcologicalProduct("P-02", 1000, 50, invalidProducer);
        PurchaseRequest request = new PurchaseRequest(activeBuyer, product, 100);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, invalidProducer)).thenReturn(false);

        System.out.println("✔️ Paso 2: Evaluando regla de certificación...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Regla aplicada correctamente. Motivo: " + ex.getMessage());
        assertEquals("El productor no cuenta con certificación ecológica vigente.", ex.getMessage());
    }

    /**
     * Propósito: Bloquea la transacción cuando existe una disputa comercial activa.
     * Valor de Negocio: Reduce el fraude y problemas operativos.
     */
    @Test
    @DisplayName("Regla Operativa - Bloqueo preventivo por disputa activa")
    void processPurchase_UnresolvedDispute_ThrowsBusinessException() {
        System.out.println("✔️ Paso 1: Simulando disputa activa en el repositorio entre comprador y productor");
        PurchaseRequest request = new PurchaseRequest(activeBuyer, validProduct, 100);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, validProducer)).thenReturn(true);

        System.out.println("✔️ Paso 2: Ejecutando intento de compra...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Transacción bloqueada preventivamente: " + ex.getMessage());
        assertEquals("Transacción bloqueada: Existe una disputa comercial activa.", ex.getMessage());
    }

    /**
     * Propósito: Valida la restricción de cantidad mínima para compras mayoristas.
     * Valor de Negocio: Mantiene el enfoque de la plataforma B2B/Mayorista.
     */
    @Test
    @DisplayName("Regla de Modelo de Negocio - Rechazo por volumen inferior al mínimo mayorista")
    void processPurchase_BelowMinimumWholesale_ThrowsBusinessException() {
        System.out.println("✔️ Paso 1: Solicitud de 40 unidades (Mínimo requerido: 50)");
        PurchaseRequest request = new PurchaseRequest(activeBuyer, validProduct, 40);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, validProducer)).thenReturn(false);

        System.out.println("✔️ Paso 2: Verificando umbral mínimo comercial...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Rechazo validado: " + ex.getMessage());
        assertEquals("La cantidad solicitada no cumple el mínimo mayorista.", ex.getMessage());
    }

    /**
     * Propósito: Verifica que no se pueda comprar más allá del inventario disponible.
     * Valor de Negocio: Evita quiebres de stock.
     */
    @Test
    @DisplayName("Regla de Inventario - Rechazo por stock insuficiente")
    void processPurchase_ExceedsStock_ThrowsBusinessException() {
        System.out.println("✔️ Paso 1: Solicitud excede capacidad (Demanda: 1500, Stock: 1000)");
        PurchaseRequest request = new PurchaseRequest(activeBuyer, validProduct, 1500);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, validProducer)).thenReturn(false);

        System.out.println("✔️ Paso 2: Calculando viabilidad de inventario...");
        BusinessException ex = assertThrows(BusinessException.class, () -> purchaseService.processPurchase(request));

        System.out.println("✔️ Paso 3: Operación denegada. Motivo: " + ex.getMessage());
        assertEquals("Stock insuficiente para cubrir la demanda.", ex.getMessage());
    }

    /**
     * Propósito: Valida un caso límite operativo consumiendo exactamente el 100% del stock.
     * Valor de Negocio: Asegura que el motor logístico permita agotar completamente un lote.
     */
    @Test
    @DisplayName("Análisis de Límite (Boundary) - Compra por el 100% del stock exacto")
    void processPurchase_ExactStock_ApprovesAndClearsInventory() {
        System.out.println("✔️ Paso 1: Solicitud igual al límite exacto del stock (Demanda: 1000, Stock: 1000)");
        PurchaseRequest request = new PurchaseRequest(activeBuyer, validProduct, 1000);
        when(disputeRepository.hasUnresolvedDispute(activeBuyer, validProducer)).thenReturn(false);

        System.out.println("✔️ Paso 2: Ejecutando vaciado de inventario...");
        purchaseService.processPurchase(request);

        System.out.println("✔️ Paso 3: Stock agotado exitosamente. Stock restante: " + validProduct.getStock());
        assertEquals(0, validProduct.getStock());
    }
}
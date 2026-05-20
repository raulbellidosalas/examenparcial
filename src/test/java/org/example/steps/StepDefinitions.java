package org.example.steps;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.example.domain.*;

import static org.junit.jupiter.api.Assertions.*;

public class StepDefinitions {

    private Buyer buyer;
    private Producer producer;
    private EcologicalProduct product;
    private PurchaseRequest request;
    private String actualResult;
    private PurchaseService purchaseService;

    public StepDefinitions() {
        // Inicialización del servicio in-memory para las pruebas de aceptación
        purchaseService = new PurchaseService(
                record -> {}, // Mock transaccional in-memory
                (b, p) -> false, // Mock de disputas (por defecto sin disputas activas)
                (p, m) -> {} // Mock de notificaciones
        );
    }

    /**
     * Hook de configuración que se ejecuta automáticamente ANTES de cada escenario de Gherkin.
     * Captura los metadatos del escenario para estructurar la salida en la consola.
     */
    @Before
    public void iniciarEscenarioBDD(Scenario scenario) {
        System.out.println("\n=======================================================================");
        System.out.println("🎬 INICIANDO ESCENARIO BDD: " + scenario.getName());
        System.out.println("   ID Único: " + scenario.getId());
        System.out.println("=======================================================================");
    }

    @Dado("que el comprador tiene una cuenta en estado {word} y {int} infracciones")
    public void queElCompradorTieneUnaCuentaEnEstadoYInfracciones(String status, int infractions) {
        String cleanStatus = status.replace("\"", "");
        System.out.println("🔸 [Dado] Configurando Comprador -> Estado: " + cleanStatus + " | Infracciones: " + infractions);

        AccountStatus accountStatus = AccountStatus.valueOf(cleanStatus);
        buyer = new Buyer("20000000000", "Comprador Especializado BDD", accountStatus, infractions);
    }

    @Y("el productor tiene el producto con certificación {word}, stock {int} y mínimo mayorista {int}")
    public void elProductorTieneElProductoConCertificacionStockYMinimoMayorista(String cert, int stock, int minimo) {
        String cleanCert = cert.replace("\"", "");
        System.out.println("🔸 [Y] Configurando Productor y Producto -> Certificación: " + cleanCert + " | Stock: " + stock + " | Mín. Mayorista: " + minimo);

        CertificationStatus certStatus = CertificationStatus.valueOf(cleanCert);
        producer = new Producer("10000000000", "Productor Ecológico BDD", certStatus);
        product = new EcologicalProduct("PROD-BDD", stock, minimo, producer);
    }

    @Cuando("el comprador solicita comprar {int} unidades")
    public void elCompradorSolicitaComprarUnidades(int cantidad) {
        System.out.println("🔹 [Cuando] Evaluando en el motor logístico la compra de: " + cantidad + " unidades");
        request = new PurchaseRequest(buyer, product, cantidad);

        try {
            purchaseService.processPurchase(request);
            actualResult = "APROBADO";
        } catch (BusinessException ex) {
            // Mapeo preciso de las excepciones del Core al glosario del Data Table del examen
            if (ex.getMessage().contains("suspendida")) {
                actualResult = "RECHAZADO_SUSPENDIDO";
            } else if (ex.getMessage().contains("vigente")) {
                actualResult = "RECHAZADO_CERTIFICACION";
            } else if (ex.getMessage().contains("mínimo mayorista")) {
                actualResult = "RECHAZADO_MINIMO_MAYORISTA";
            } else if (ex.getMessage().contains("Stock insuficiente")) {
                actualResult = "RECHAZADO_STOCK";
            } else {
                actualResult = "RECHAZADO_DESCONOCIDO";
            }
        }
        System.out.println("   -> Decisión del Motor Interno EcoMarket: " + actualResult);
    }

    @Entonces("el resultado del procesamiento es {word}")
    public void elResultadoDelProcesamientoEs(String resultadoEsperado) {
        String cleanExpectedResult = resultadoEsperado.replace("\"", "");
        System.out.println("🔹 [Entonces] Verificando aserción de negocio -> Esperado: " + cleanExpectedResult + " | Obtenido: " + actualResult);

        assertEquals(cleanExpectedResult, actualResult,
                "La regla de negocio evaluada en el Feature no coincide con la respuesta del Core.");
    }

    /**
     * Hook de cierre que se ejecuta inmediatamente DESPUÉS de cada escenario.
     * Muestra en la consola si el flujo de comportamiento de negocio pasó con éxito o falló.
     */
    @After
    public void finalizarEscenarioBDD(Scenario scenario) {
        System.out.println("🏁 FIN DEL ESCENARIO. Resultado de Aceptación: " + (scenario.isFailed() ? "❌ RECHAZADO / FALLIDO" : "✅ EXITOSO / PASSED"));
        System.out.println("=======================================================================\n");
    }
}
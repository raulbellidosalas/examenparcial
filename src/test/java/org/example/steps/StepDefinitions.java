package org.example.steps;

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
        // Inicialización manual para emular inyección de dependencias en BDD
        purchaseService = new PurchaseService(
                record -> {}, // Mock in-memory trace repo
                (b, p) -> false, // Mock in-memory dispute repo
                (p, m) -> {} // Mock in-memory notification
        );
    }
    // Cambiamos {string} por {word}
    @Dado("que el comprador tiene una cuenta en estado {word} y {int} infracciones")
    public void queElCompradorTieneUnaCuentaEnEstadoYInfracciones(String status, int infractions) {
        AccountStatus accountStatus = AccountStatus.valueOf(status.replace("\"", "")); // Limpiamos comillas por si acaso
        buyer = new Buyer("20000000000", "Comprador Test", accountStatus, infractions);
    }

    // Cambiamos {string} por {word}
    @Y("el productor tiene el producto con certificación {word}, stock {int} y mínimo mayorista {int}")
    public void elProductorTieneElProductoConCertificacionStockYMinimoMayorista(String cert, int stock, int minimo) {
        CertificationStatus certStatus = CertificationStatus.valueOf(cert.replace("\"", ""));
        producer = new Producer("10000000000", "Productor Test", certStatus);
        product = new EcologicalProduct("PROD-01", stock, minimo, producer);
    }

    @Cuando("el comprador solicita comprar {int} unidades")
    public void elCompradorSolicitaComprarUnidades(int cantidad) {
        // Este se mantiene igual porque ya usa {int}
        request = new PurchaseRequest(buyer, product, cantidad);
        try {
            purchaseService.processPurchase(request);
            actualResult = "APROBADO";
        } catch (BusinessException ex) {
            if (ex.getMessage().contains("suspendida")) actualResult = "RECHAZADO_SUSPENDIDO";
            else if (ex.getMessage().contains("vigente")) actualResult = "RECHAZADO_CERTIFICACION";
            else if (ex.getMessage().contains("mínimo mayorista")) actualResult = "RECHAZADO_MINIMO_MAYORISTA";
            else if (ex.getMessage().contains("Stock insuficiente")) actualResult = "RECHAZADO_STOCK";
            else actualResult = "RECHAZADO_DESCONOCIDO";
        }
    }

    // Cambiamos {string} por {word}
    @Entonces("el resultado del procesamiento es {word}")
    public void elResultadoDelProcesamientoEs(String resultadoEsperado) {
        // Limpiamos comillas del feature si las tuviera para hacer el assert limpio
        String cleanExpectedResult = resultadoEsperado.replace("\"", "");
        assertEquals(cleanExpectedResult, actualResult,
                "El motor de reglas de negocio no retornó el resultado esperado.");
    }
}
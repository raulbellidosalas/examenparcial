# language: es
Característica: Procesamiento de Órdenes de Compra y Validación de Reglas de Negocio
  Como sistema EcoMarket
  Quiero validar el estado, certificaciones y stock al momento de procesar compras
  Para garantizar transacciones seguras, mayoristas y trazables

  Esquema del escenario: Evaluación de solicitudes de compra ecológica
    Dado que el comprador tiene una cuenta en estado "<estado_comprador>" y <infracciones> infracciones
    Y el productor tiene el producto con certificación <cert_productor>, stock <stock_actual> y mínimo mayorista <minimo>
    Cuando el comprador solicita comprar <cantidad_solicitada> unidades
    Entonces el resultado del procesamiento es <resultado_esperado>

    Ejemplos:
      | estado_comprador | infracciones | cert_productor | stock_actual | minimo | cantidad_solicitada | resultado_esperado          |
      | ACTIVE           | 0            | VALID          | 1000         | 100    | 200                 | APROBADO                    |
      | SUSPENDED        | 3            | VALID          | 1000         | 100    | 200                 | RECHAZADO_SUSPENDIDO        |
      | ACTIVE           | 3            | VALID          | 1000         | 100    | 200                 | RECHAZADO_SUSPENDIDO        |
      | ACTIVE           | 0            | EXPIRED        | 1000         | 100    | 200                 | RECHAZADO_CERTIFICACION     |
      | ACTIVE           | 0            | VALID          | 1000         | 100    | 50                  | RECHAZADO_MINIMO_MAYORISTA  |
      | ACTIVE           | 0            | VALID          | 100          | 50     | 150                 | RECHAZADO_STOCK             |
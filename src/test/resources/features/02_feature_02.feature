# language: es
Característica: Gestión de cotizaciones de insumos sustentables
  Como Productor Ecológico
  Quiero solicitar y comparar cotizaciones de distintos proveedores
  Para adquirir empaques biodegradables seleccionando la opción más conveniente

  Esquema del escenario: Comparación automática y selección óptima de proveedor
    Dado que el productor solicita una cotización para "Cajas Biodegradables"
    Y recibe cotizaciones de los siguientes proveedores:
      | Proveedor | Precio_Unitario | Tiempo_Entrega_Dias |
      | Prov_A    | <precio_A>      | <tiempo_A>          |
      | Prov_B    | <precio_B>      | <tiempo_B>          |
    Cuando el productor configura el motor de decisión por prioridad "<prioridad>"
    Entonces la plataforma sugiere automáticamente al proveedor "<proveedor_elegido>"

    Ejemplos:
      | precio_A | tiempo_A | precio_B | tiempo_B | prioridad        | proveedor_elegido |
      | 1.50     | 5        | 1.80     | 2        | MENOR_PRECIO     | Prov_A            |
      | 1.50     | 5        | 1.80     | 2        | TIEMPO_ENTREGA   | Prov_B            |
      | 2.00     | 7        | 2.00     | 4        | TIEMPO_ENTREGA   | Prov_B            |
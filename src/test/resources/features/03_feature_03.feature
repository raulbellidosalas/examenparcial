# language: es
Característica: Actualización de Inventarios de Proveedores
  Como Proveedor de Insumos Sostenibles
  Quiero que la plataforma actualice mi inventario en tiempo real
  Para evitar procesar pedidos de empaques que no poseo físicamente

  Esquema del escenario: Procesamiento concurrente de inventario de empaques
    Dado que un proveedor tiene en catálogo "Fertilizante Orgánico" con <stock_inicial> sacos
    Cuando dos productores diferentes solicitan pedidos simultáneos de <pedido_1> y <pedido_2> sacos respectivamente
    Entonces la plataforma aprueba los pedidos según disponibilidad y deja un stock final de <stock_final>

    Ejemplos:
      | stock_inicial | pedido_1 | pedido_2 | stock_final |
      | 500           | 200      | 150      | 150         |
      | 100           | 80       | 50       | 20          | # El pedido 2 es rechazado, stock baja solo 80
      | 200           | 200      | 10       | 0           | # El pedido 1 agota inventario, el 2 es rechazado
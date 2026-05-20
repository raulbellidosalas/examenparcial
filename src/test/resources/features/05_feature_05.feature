# language: es
Característica: Búsqueda avanzada con Trazabilidad
  Como Comprador Especializado
  Quiero buscar productos orgánicos aplicando filtros geográficos y de temporada
  Para encontrar exactamente el suministro de la calidad y periodo que requiero

  Escenario: Descubrimiento de café orgánico por temporada
    Dado que existen los siguientes productos ecológicos registrados en la plataforma:
      | Producto          | Ubicacion | Temporada  | Certificacion |
      | Café Orgánico     | Cajamarca | Junio 2026 | VALID         |
      | Cacao Sostenible  | Piura     | Junio 2026 | VALID         |
      | Café Orgánico     | Cusco     | Enero 2026 | VALID         |
    Cuando el comprador busca "Café orgánico" con filtros "Ubicación: Cajamarca" y "Temporada: Junio 2026"
    Entonces el catálogo muestra únicamente 1 resultado
    Y el resultado enlaza directamente a la ficha técnica con la ubicación y métodos de producción
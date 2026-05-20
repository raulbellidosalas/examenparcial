# language: es
Característica: Alertas de Vencimiento de Certificación Ecológica
  Como Productor Ecológico
  Quiero recibir notificaciones proactivas de la plataforma
  Para renovar mis certificaciones ecológicas a tiempo y no perder ventas

  Escenario: Envío de alerta amarilla a 30 días de caducidad
    Dado que un productor tiene una "Certificación Orgánica USDA" registrada
    Y la fecha de caducidad está programada para dentro de 30 días
    Cuando se ejecuta el proceso diario de revisión de cumplimiento de EcoMarket
    Entonces el sistema envía una alerta de nivel "AMARILLO" al correo del productor
    Y bloquea la capacidad de publicar nuevos lotes con proyección de cosecha posterior a la caducidad
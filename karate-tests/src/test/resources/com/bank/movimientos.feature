Feature: Validacion de movimientos bancarios, idempotencia y saldo disponible

  Background:
    * url 'http://localhost:8080'
    * def rutaMovimientos = '/api/movimientos'

  Scenario: Registrar un movimiento valido y reintentar con la misma clave de idempotencia
    * def claveUnica = 'idem-test-001'
    * def cuerpo =
      """
      {
        "numeroCuenta": "478758",
        "tipoMovimiento": "DEPOSITO",
        "valor": 100.00
      }
      """

    # Primera llamada: debe crear el movimiento
    Given path rutaMovimientos
    And header Idempotency-Key = claveUnica
    And request cuerpo
    When method post
    Then status 201
    And match response.idempotencyKey == claveUnica
    * def saldoTrasPrimero = response.saldo

    # Reintento con la misma clave: no debe duplicar ni alterar el saldo
    Given path rutaMovimientos
    And header Idempotency-Key = claveUnica
    And request cuerpo
    When method post
    Then status 201
    And match response.idempotencyKey == claveUnica
    And match response.saldo == saldoTrasPrimero

  Scenario: Rechazar movimiento sin clave de idempotencia
    Given path rutaMovimientos
    And request
      """
      {
        "numeroCuenta": "478758",
        "tipoMovimiento": "RETIRO",
        "valor": 20.00
      }
      """
    When method post
    Then status 400

  Scenario: Rechazar retiro cuando no hay saldo disponible
    * def claveSinSaldo = 'idem-sin-saldo-001'
    Given path rutaMovimientos
    And header Idempotency-Key = claveSinSaldo
    And request
      """
      {
        "numeroCuenta": "478758",
        "tipoMovimiento": "RETIRO",
        "valor": 999999.00
      }
      """
    When method post
    Then status 400
    And match response.message == 'Saldo no disponible'
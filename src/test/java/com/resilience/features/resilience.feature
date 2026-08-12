Feature: Resilience patterns API

  Background:
    * url baseUrl
    * header Content-Type = 'application/json'
    * header correlationId = java.util.UUID.randomUUID().toString()

  Scenario Outline: Execute known resilience pattern returns expected status
    Given path '/api/resilience/execute'
    And request { id: '<patternId>' }
    When method post
    Then status 200
    And match response == { patternId: '<patternId>', status: '<expectedStatus>' }

    Examples:
      | patternId       | expectedStatus   |
      | circuit-breaker | CLOSED           |
      | bulkhead        | AVAILABLE        |
      | rate-limiter    | ALLOWED          |
      | fallback        | FALLBACK_READY   |

  Scenario Outline: Retry pattern variants may succeed or exhaust retries depending on remote failures
    Given path '/api/resilience/execute'
    And request { id: '<patternId>' }
    When method post
    Then assert responseStatus == 200 || responseStatus == 503
    And assert response.status == 'READY' || response.status == 'RETRY_EXHAUSTED'

    Examples:
      | patternId          |
      | retry               |
      | retry-exponential   |
      | retry-jitter        |

  Scenario: Timeout pattern may complete or return 503 depending on remote delay
    Given path '/api/resilience/execute'
    And request { id: 'timeout' }
    When method post
    Then assert responseStatus == 200 || responseStatus == 503
    And assert response.status == 'COMPLETED' || response.status == 'TIMEOUT'

  Scenario Outline: Fallback patterns return investment table data from remote service when healthy
    Given path '/api/resilience/execute'
    And request { id: '<patternId>' }
    When method post
    Then status 200
    And assert response.status.startsWith('<expectedPrefix>')
    And assert response.status.includes('"period":1')
    And assert response.status.includes('"amount":1000.0')
    And assert response.status.includes('"rate":0.05')

    Examples:
      | patternId              | expectedPrefix |
      | fallback-cache-manual  | REMOTE_OK      |
      | fallback-config-spring | REMOTE_OK      |

  Scenario: Unknown pattern id returns UNKNOWN_PATTERN
    Given path '/api/resilience/execute'
    And request { id: 'not-a-pattern' }
    When method post
    Then status 200
    And match response == { patternId: 'not-a-pattern', status: 'UNKNOWN_PATTERN' }

  Scenario: Blank pattern id returns INVALID_PATTERN
    Given path '/api/resilience/execute'
    And request { id: ' ' }
    When method post
    Then status 200
    And match response.status == 'INVALID_PATTERN'

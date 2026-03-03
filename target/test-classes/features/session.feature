Feature: Session API testing

  @Session
  Scenario: To verify that creating new Session
    Given I generate request body using "generateSession"
    When I send a "POST" request to endpoint "/sessions"
    Then The response status code should be 201
    Then I capture DB snapshot for collection "session"
    Then Validate API DB for db "form-persistence_piqa" collection "session" excludingEverywhere "_class,_links.session.href,_links.self.href,sessionId" excludeFromRequest "id,_id,deleted,createDate,lastupdate"

  @Session
  Scenario: To verify that faetched all data
    When I send a "GETALL" request to endpoint "/sessions"
    Then The response status code should be 200

  @Session
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/sessions"
    Then The response status code should be 200

  @Session
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateSession"
    When I send a "PUT" request to endpoint "/sessions"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "session"
    Then Validate API DB for db "form-persistence_piqa" collection "session" excludingEverywhere "_class,_links.session.href,_links.self.href,sessionId" excludeFromRequest "id,_id,deleted,createDate,lastupdate"

  @Session
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateSession"
    When I send a "PATCH" request to endpoint "/sessions"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "session"
    Then Validate API DB for db "form-persistence_piqa" collection "session" excludingEverywhere "_class,_links.session.href,_links.self.href,sessionId" excludeFromRequest "id,_id,deleted,createDate,lastupdate"

  @Session
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/sessions"
    Then The response status code should be 200

  @Negative_Scenarios_for_Session_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/sessions"
    Then The response status code should be 200

  @Negative_Scenarios_for_Session_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/sessions"
    Then The response status code should be 200

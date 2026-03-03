Feature: ApplicationRepeaters API testing

  @ApplicationRepeaters
  Scenario: To verify that POST rwquest new ApplicationRepeaters should create
    Given I generate request body using "generateApplicationRepeaters"
    When I send a "POST" request to endpoint "/applicationRepeaters"
    Then I capture DB snapshot for collection "applicationRepeater"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "applicationRepeater" excludingEverywhere "_class,_links.applicationRepeater.href,_links.self.href,applicationrepeaterid" excludeFromRequest "id,_id,deleted,createDate"

  @ApplicationRepeaters
  Scenario: To verify that GET request fetched all data
    When I send a "GETALL" request to endpoint "/applicationRepeaters"
    Then The response status code should be 200

  @ApplicationRepeaters
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/applicationRepeaters"
    Then The response status code should be 200

  @ApplicationRepeaters
  Scenario: To verify that after PUT request data should get update in Database
    Given I generate request body using "generateApplicationRepeaters"
    When I send a "PUT" request to endpoint "/applicationRepeaters"
    Then I capture DB snapshot for collection "applicationRepeater"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "applicationRepeater" excludingEverywhere "_class,_links.applicationRepeater.href,_links.self.href,applicationrepeaterid" excludeFromRequest "id,_id,deleted,createDate"

  @ApplicationRepeaters
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateApplicationRepeaters"
    When I send a "PATCH" request to endpoint "/applicationRepeaters"
    Then I capture DB snapshot for collection "applicationRepeater"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "applicationRepeater" excludingEverywhere "_class,_links.applicationRepeater.href,_links.self.href,applicationrepeaterid" excludeFromRequest "id,_id,deleted,createDate"

  @ApplicationRepeaters
  Scenario: To verify that after DELETE request data should get removed from Database
    When I send a "DELETE" request to endpoint "/applicationRepeaters"
    Then The response status code should be 200

  @Negative_Scenarioes_for_ApplicationRepeaters_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/applicationRepeaters"
    Then The response status code should be 200

  @Negative_Scenarioes_for_ApplicationRepeaters_entity
  Scenario: To verify that after DELETE request data should get removed from Database (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/applicationRepeaters"
    Then The response status code should be 200

Feature: FormGuidance API testing

  @FormGuidance
  Scenario: To verify that after POST New FormGuidance should create
    Given I generate request body using "generateFormGuidance"
    When I send a "POST" request to endpoint "/formGuidances"
    Then I capture DB snapshot for collection "formGuidance"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formGuidance" excludingEverywhere "_class,_links.formGuidance.href,_links.self.href,formGuidanceId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormGuidance
  Scenario: To verify that GET request  fetched all data
    When I send a "GETALL" request to endpoint "/formGuidances"
    Then The response status code should be 200

  @FormGuidance
  Scenario: To verify that GET wit ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/formGuidances"
    Then The response status code should be 200

  @FormGuidance
  Scenario: To verify that after PUT request
    Given I generate request body using "generateFormGuidance"
    When I send a "PUT" request to endpoint "/formGuidances"
    Then I capture DB snapshot for collection "formGuidance"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formGuidance" excludingEverywhere "_class,_links.formGuidance.href,_links.self.href,formGuidanceId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormGuidance
  Scenario: To verify that after PATCH request data shoul get udpate in DataBase
    Given I generate request body using "generateFormGuidance"
    When I send a "PATCH" request to endpoint "/formGuidances"
    Then I capture DB snapshot for collection "formGuidance"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formGuidance" excludingEverywhere "_class,_links.formGuidance.href,_links.self.href,formGuidanceId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormGuidance
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/formGuidances"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "formGuidance"

  @Negative_Scenarioes_for_FormGuidance_entity
  Scenario: To verify that GET wit ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formGuidances"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormGuidance_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/formGuidances"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "formGuidance"

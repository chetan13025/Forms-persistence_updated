Feature: FormHistoricalValue API testing

  @FormHistoricalValue
  Scenario: To verify that after POST request creating new FormHistoricalValue
    Given I generate request body using "generateFormHistoricalValue"
    When I send a "POST" request to endpoint "/formHistoricalValues"
    Then I capture DB snapshot for collection "formHistoricalValue"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formHistoricalValue" excludingEverywhere "_class,_links.formHistoricalValue.href,_links.self.href,historyId,generatedId" excludeFromRequest "id,_id,deleted,createDate,lastupdate,history.timestamp"

  @FormHistoricalValue
  Scenario: To verify that GET request fetched all data
    When I send a "GETALL" request to endpoint "/formHistoricalValues"
    Then The response status code should be 200

  @FormHistoricalValue
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/formHistoricalValues"
    Then The response status code should be 200

  @FormHistoricalValue
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateFormHistoricalValue"
    When I send a "PUT" request to endpoint "/formHistoricalValues"
    Then I capture DB snapshot for collection "formHistoricalValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formHistoricalValue" excludingEverywhere "_class,_links.formHistoricalValue.href,_links.self.href,historyId,generatedId" excludeFromRequest "id,_id,deleted,createDate,lastupdate,history.timestamp"

  @FormHistoricalValue
  Scenario: To verify that after PATCH requet data should get update in DataBase
    Given I generate request body using "generateFormHistoricalValue"
    When I send a "PATCH" request to endpoint "/formHistoricalValues"
    Then I capture DB snapshot for collection "formHistoricalValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formHistoricalValue" excludingEverywhere "_class,_links.formHistoricalValue.href,_links.self.href,historyId,generatedId" excludeFromRequest "id,_id,deleted,createDate,lastupdate,history.timestamp"

  @FormHistoricalValue
  Scenario: To verify that after DELETE data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/formHistoricalValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormHistoricalValue_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formHistoricalValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormHistoricalValue_entity
  Scenario: To verify that after DELETE data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/formHistoricalValues"
    Then The response status code should be 200

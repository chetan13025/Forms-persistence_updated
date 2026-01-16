Feature: NodePropertyValue API testing

  @NodePropertyValue
  Scenario: To verify that creating new NodePropertyValue
    Given I generate request body using "generateNodePropertyValue"
    When I send a "POST" request to endpoint "/nodePropertyValues"
    Then I capture DB snapshot for collection "nodePropertyValue"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "nodePropertyValue" excludingEverywhere "_class,_links.nodePropertyValue.href,_links.self.href,generatedId,propertyValueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @NodePropertyValue
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/nodePropertyValues"
    Then The response status code should be 200

  @NodePropertyValue
  Scenario: To verify that GET with ID fetched Correct data
    When I send a "GETWITHID" request to endpoint "/nodePropertyValues"
    Then The response status code should be 200

  @NodePropertyValue
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateNodePropertyValue"
    When I send a "PUT" request to endpoint "/nodePropertyValues"
    Then I capture DB snapshot for collection "nodePropertyValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "nodePropertyValue" excludingEverywhere "_class,_links.nodePropertyValue.href,_links.self.href,generatedId,propertyValueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @NodePropertyValue
  Scenario: To verify that after PATCH request data should get udpate in DatBase
    Given I generate request body using "generateNodePropertyValue"
    When I send a "PATCH" request to endpoint "/nodePropertyValues"
    Then I capture DB snapshot for collection "nodePropertyValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "nodePropertyValue" excludingEverywhere "_class,_links.nodePropertyValue.href,_links.self.href,generatedId,propertyValueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @NodePropertyValue
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/nodePropertyValues"
    Then The response status code should be 200

  @Negative_for_NodePropertyValue
  Scenario: To verify that GET with ID fetched Correct data
    When I send a "GETWITHID" request to endpoint "/nodePropertyValues"
    Then The response status code should be 200

  @Negative_for_NodePropertyValue
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/nodePropertyValues"
    Then The response status code should be 200

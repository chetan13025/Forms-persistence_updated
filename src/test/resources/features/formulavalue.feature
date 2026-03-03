Feature: FormValue API testing

  @FormulaValue
  Scenario: To verify that after POST request new FormulaValue should create
    Given I generate request body using "generateFormulaValue"
    When I send a "POST" request to endpoint "/formulaValues"
    Then I capture DB snapshot for collection "formulaValue"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formulaValue" excludingEverywhere "_class,_links.formulaValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormulaValue
  Scenario: To verify that GET requst Fetched all data
    When I send a "GETALL" request to endpoint "/formulaValues"
    Then The response status code should be 200

  @FormulaValue
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/formulaValues"
    Then The response status code should be 200

  @FormulaValue
  Scenario: To verify that frer PUT request dats should get update in DataBase
    Given I generate request body using "generateFormValue"
    When I send a "PUT" request to endpoint "/formulaValues"
    Then I capture DB snapshot for collection "formulaValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formulaValue" excludingEverywhere "_class,_links.formulaValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormulaValue
  Scenario: To verify that afrer PATCH request data should get update in DataBase
    Given I generate request body using "generateFormulaValue"
    When I send a "PATCH" request to endpoint "/formulaValues"
    Then I capture DB snapshot for collection "formulaValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formulaValue" excludingEverywhere "_class,_links.formulaValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormulaValue
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/formulaValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormulaValue_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formulaValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormulaValue_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/formulaValues"
    Then The response status code should be 200

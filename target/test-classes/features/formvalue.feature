Feature: FormValue API testing

  @FormValue
  Scenario: To verify that after POST new FormValue should create
    Given I generate request body using "generateFormValue"
    When I send a "POST" request to endpoint "/formValues"
    Then I capture DB snapshot for collection "formValue"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formValue" excludingEverywhere "_class,_links.formValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormValue
  Scenario: To verify that GET Fetched all data
    When I send a "GETALL" request to endpoint "/formValues"
    Then The response status code should be 200

  @FormValue
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/formValues"
    Then The response status code should be 200

  @FormValue
  Scenario: To verify that frer PUT request dats should get update in DataBase
    Given I generate request body using "generateFormValue"
    When I send a "PUT" request to endpoint "/formValues"
    Then I capture DB snapshot for collection "formValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formValue" excludingEverywhere "_class,_links.formValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormValue
  Scenario: To verify that afrer PATCH request data should get update in DataBase
    Given I generate request body using "generateFormValue"
    When I send a "PATCH" request to endpoint "/formValues"
    Then I capture DB snapshot for collection "formValue"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formValue" excludingEverywhere "_class,_links.formValue.href,_links.self.href,valueId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

  @FormValue
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/formValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormValue_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formValues"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormValue_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)ssss
    When I send a "DELETE" request to endpoint "/formValues"
    Then The response status code should be 200

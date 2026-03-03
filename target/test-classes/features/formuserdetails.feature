Feature: FormUserDetails API testing

  @FormUserDetails
  Scenario: To verify that after POST request new FormUserDetails
    Given I generate request body using "generateFormUserDetails"
    When I send a "POST" request to endpoint "/formUserDetails"
    Then I capture DB snapshot for collection "formUserDetail"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formUserDetail" excludingEverywhere "_class,_links.formUserDetail.href,_links.self.href,userid" excludeFromRequest "id,_id,deleted,createDate"

  @FormUserDetails
  Scenario: To verify that GET fetched all data
    When I send a "GETALL" request to endpoint "/formUserDetails"
    Then The response status code should be 200

  @FormUserDetails
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/formUserDetails"
    Then The response status code should be 200

  @FormUserDetails
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateFormUserDetails"
    When I send a "PUT" request to endpoint "/formUserDetails"
    Then I capture DB snapshot for collection "formUserDetail"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formUserDetail" excludingEverywhere "_class,_links.formUserDetail.href,_links.self.href,userid" excludeFromRequest "id,_id,deleted,createDate"

  @FormUserDetails
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateFormUserDetails"
    When I send a "PATCH" request to endpoint "/formUserDetails"
    Then I capture DB snapshot for collection "formUserDetail"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formUserDetail" excludingEverywhere "_class,_links.formUserDetail.href,_links.self.href,userid" excludeFromRequest "id,_id,deleted,createDate"

  @FormUserDetails
  Scenario: To verify that after DELETE request data should get removed form DataBase
    When I send a "DELETE" request to endpoint "/formUserDetails"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormUserDetails_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formUserDetails"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormUserDetails_entity
  Scenario: To verify that after DELETE request data should get removed form DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/formUserDetails"
    Then The response status code should be 200

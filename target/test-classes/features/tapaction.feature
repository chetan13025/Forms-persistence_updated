Feature: TapAction API testing

  @TapAction
  Scenario: To verify that creating new TapAction
    Given I generate request body using "generateTapAction"
    When I send a "POST" request to endpoint "/tapActions"
    Then The response status code should be 201
    Then I capture DB snapshot for collection "tapAction"
    Then Validate API DB for db "form-persistence_piqa" collection "tapAction" excludingEverywhere "_class,_links.tapAction.href,_links.self.href,actionId,generatedId" excludeFromRequest "id,_id,deleted,createdOn,expirationDate"

  @TapAction
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/tapActions"
    Then The response status code should be 200

  @TapAction
  Scenario: To verify that GET with ID fetched Correct Data
    When I send a "GETWITHID" request to endpoint "/tapActions"
    Then The response status code should be 200

  @TapAction
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateTapAction"
    When I send a "PUT" request to endpoint "/tapActions"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "tapAction"
    Then Validate API DB for db "form-persistence_piqa" collection "tapAction" excludingEverywhere "_class,_links.tapAction.href,_links.self.href,actionId,generatedId" excludeFromRequest "id,_id,deleted,createdOn,expirationDate"

  @TapAction
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateTapAction"
    When I send a "PATCH" request to endpoint "/tapActions"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "tapAction"
    Then Validate API DB for db "form-persistence_piqa" collection "tapAction" excludingEverywhere "_class,_links.tapAction.href,_links.self.href,actionId,generatedId" excludeFromRequest "id,_id,deleted,createdOn,expirationDate"

  @TapAction
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/tapActions"
    Then The response status code should be 200

  @Negative_Scenarioes_for_TapAction_entity
  Scenario: To verify that GET with ID fetched Correct Data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/tapActions"
    Then The response status code should be 200

  @Negative_Scenarioes_for_TapAction_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/tapActions"
    Then The response status code should be 200

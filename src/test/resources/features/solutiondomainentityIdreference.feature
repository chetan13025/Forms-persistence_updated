Feature: SolutionDomainEntityIdReference API tetsing

  @SolutionDomainEntityIdReference
  Scenario: To verify that creating SolutionDomainEntityIdReference
    Given I generate request body using "generateSolutionDomainEntityIdReference"
    When I send a "POST" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 201
    Then I capture DB snapshot for collection "solutionDomainEntityIdReference"
    Then Validate API DB for db "form-persistence_piqa" collection "solutionDomainEntityIdReference" excludingEverywhere "_class,_links.solutionDomainEntityIdReference.href,_links.self.href,solutionDomainEntityIdReferenceId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SolutionDomainEntityIdReference
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200

  @SolutionDomainEntityIdReference
  Scenario: To verify that GET with ID fetched Correct data
    When I send a "GETWITHID" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200

  @SolutionDomainEntityIdReference
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateSolutionDomainEntityIdReference"
    When I send a "PUT" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "solutionDomainEntityIdReference"
    Then Validate API DB for db "form-persistence_piqa" collection "solutionDomainEntityIdReference" excludingEverywhere "_class,_links.solutionDomainEntityIdReference.href,_links.self.href,solutionDomainEntityIdReferenceId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SolutionDomainEntityIdReference
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateSolutionDomainEntityIdReference"
    When I send a "PATCH" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "solutionDomainEntityIdReference"
    Then Validate API DB for db "form-persistence_piqa" collection "solutionDomainEntityIdReference" excludingEverywhere "_class,_links.solutionDomainEntityIdReference.href,_links.self.href,solutionDomainEntityIdReferenceId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SolutionDomainEntityIdReference
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200

  @Negative_Scenarioes_for_SolutionDomainEntityIdReference_entity
  Scenario: To verify that GET with ID fetched Correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200

  @Negative_Scenarioes_for_SolutionDomainEntityIdReference_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/solutionDomainEntityIdReferences"
    Then The response status code should be 200

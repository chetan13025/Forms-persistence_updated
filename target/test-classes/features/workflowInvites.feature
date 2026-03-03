Feature: WorkflowInvites API testing

  @WorkflowInvites
  Scenario: To verify that creating new WorkflowInvites
    Given I generate request body using "generateWorkflowInvites"
    When I send a "POST" request to endpoint "/workflowInvites"
    Then The response status code should be 201
    Then I capture DB snapshot for collection "workflowInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "workflowInvite" excludingEverywhere "_class,_links.workflowInvite.href,_links.self.href,workflowInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @WorkflowInvites
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/workflowInvites"
    Then The response status code should be 200

  @WorkflowInvites
  Scenario: To verify that Get with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/workflowInvites"
    Then The response status code should be 200

  @WorkflowInvites
  Scenario: To  verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateWorkflowInvites"
    When I send a "PUT" request to endpoint "/workflowInvites"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "workflowInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "workflowInvite" excludingEverywhere "_class,_links.workflowInvite.href,_links.self.href,workflowInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @WorkflowInvites
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateWorkflowInvites"
    When I send a "PUT" request to endpoint "/workflowInvites"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "workflowInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "workflowInvite" excludingEverywhere "_class,_links.workflowInvite.href,_links.self.href,workflowInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @WorkflowInvites
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/workflowInvites"
    Then The response status code should be 200

  @Negative_Scenarioes_for_WorkflowInvites_entity
  Scenario: To verify that Get with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/workflowInvites"
    Then The response status code should be 200

  @Negative_Scenarioes_for_WorkflowInvites_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/workflowInvites"
    Then The response status code should be 200

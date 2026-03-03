Feature: FormCollaborators API testing

  @FormCollaborators
  Scenario: To verify that POST new FormCollaborators should create
    Given I generate request body using "generateFormCollaborators"
    When I send a "POST" request to endpoint "/formCollaborators"
    Then I capture DB snapshot for collection "formCollaborator"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "formCollaborator" excludingEverywhere "_class,_links.formCollaborator.href,_links.self.href,formCollaboratorId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormCollaborators
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/formCollaborators"
    Then The response status code should be 200

  @FormCollaborators
  Scenario: To verify that GET with ID fetched Correct data
    When I send a "GETWITHID" request to endpoint "/formCollaborators"
    Then The response status code should be 200

  @FormCollaborators
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateFormCollaborators"
    When I send a "PUT" request to endpoint "/formCollaborators"
    Then I capture DB snapshot for collection "formCollaborator"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formCollaborator" excludingEverywhere "_class,_links.formCollaborator.href,_links.self.href,formCollaboratorId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormCollaborators
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateFormCollaborators"
    When I send a "PATCH" request to endpoint "/formCollaborators"
    Then I capture DB snapshot for collection "formCollaborator"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "formCollaborator" excludingEverywhere "_class,_links.formCollaborator.href,_links.self.href,formCollaboratorId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @FormCollaborators
  Scenario: To verify that after DELETE requuest data should get removed from Database
    When I send a "DELETE" request to endpoint "/formCollaborators"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormCollaborators_entity
  Scenario: To verify that GET with ID fetched Correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/formCollaborators"
    Then The response status code should be 200

  @Negative_Scenarioes_for_FormCollaborators_entity
  Scenario: To verify that after DELETE requuest data should get removed from Database (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/formCollaborators"
    Then The response status code should be 200

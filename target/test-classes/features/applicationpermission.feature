Feature: ApplicationPermission API testing

  @ApplicationPermission
  Scenario: To verify that POST request new ApplicationPermission should create
    Given I generate request body using "generateApplicationPermission"
    When I send a "POST" request to endpoint "/applicationPermissions"
    Then I capture DB snapshot for collection "applicationPermission"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "applicationPermission" excludingEverywhere "_class,_links.applicationpermission.href,_links.self.href,permissionid" excludeFromRequest "id,_id,deleted,createDate,lastUpdate,applicationupdateddate"

  @ApplicationPermission
  Scenario: To verify that GET request  fetched all data
    When I send a "GETALL" request to endpoint "/applicationPermissions"
    Then The response status code should be 200

  @ApplicationPermission
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/applicationPermissions"
    Then The response status code should be 200

  @ApplicationPermission
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateApplicationPermission"
    When I send a "PUT" request to endpoint "/applicationPermissions"
    Then I capture DB snapshot for collection "applicationPermission"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "applicationPermission" excludingEverywhere "_class,_links.applicationpermission.href,_links.self.href,permissionid" excludeFromRequest "id,_id,deleted,createDate,lastUpdate,applicationupdateddate"

  @ApplicationPermission
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateApplicationPermission"
    When I send a "PATCH" request to endpoint "/applicationPermissions"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "applicationPermission" excludingEverywhere "_class,_links.applicationpermission.href,_links.self.href,permissionid" excludeFromRequest "id,_id,deleted,createDate,lastUpdate,applicationupdateddate"

  @ApplicationPermission
  Scenario: To verify that after DELETE requet data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/applicationPermissions"
    Then The response status code should be 200

  @Negative_Scenarioes_for_ApplicationPermission_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/applicationPermissions"
    Then The response status code should be 200

  @Negative_Scenarioes_for_ApplicationPermission_entity
  Scenario: To verify that after DELETE requet data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/applicationPermissions"
    Then The response status code should be 200

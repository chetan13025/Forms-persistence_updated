Feature: DataSourcePropertyValues API testing

  @DataSourcePropertyValues
  Scenario: To verify that creating new DataSourcePropertyValues
    Given I generate request body using "generateDataSourcePropertyValues"
    When I send a "POST" request to endpoint "/dataSourcePropertyValues"
    Then I capture DB snapshot for collection "dataSourcePropertyValue"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "dataSourcePropertyValue" excludingEverywhere "_class,_links.dataSourcePropertyValue.href,_links.self.href,dataSourcePropertyValueId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @DataSourcePropertyValues
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/dataSourcePropertyValues"
    Then The response status code should be 200

  @DataSourcePropertyValues
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/dataSourcePropertyValues"
    Then The response status code should be 200

  @DataSourcePropertyValues
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateDataSourcePropertyValues"
    When I send a "PUT" request to endpoint "/dataSourcePropertyValues"
    Then I capture DB snapshot for collection "dataSourcePropertyValue"
    Then Validate API DB for db "form-persistence_piqa" collection "dataSourcePropertyValue" excludingEverywhere "_class,_links.dataSourcePropertyValue.href,_links.self.href,dataSourcePropertyValueId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @DataSourcePropertyValues
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateDataSourcePropertyValues"
    When I send a "PATCH" request to endpoint "/dataSourcePropertyValues"
    Then I capture DB snapshot for collection "dataSourcePropertyValue"
    Then Validate API DB for db "form-persistence_piqa" collection "dataSourcePropertyValue" excludingEverywhere "_class,_links.dataSourcePropertyValue.href,_links.self.href,dataSourcePropertyValueId,generatedid" excludeFromRequest "id,_id,deleted,createDate"

  @DataSourcePropertyValues
  Scenario: To verify that after DELETE request data should get removed form dataBase
    When I send a "DELETE" request to endpoint "/dataSourcePropertyValues"
    Then The response status code should be 200

  @Negative_for_DataSourcePropertyValues
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/dataSourcePropertyValues"
    Then The response status code should be 200

  @Negative_for_DataSourcePropertyValues
  Scenario: To verify that after DELETE request data should get removed form dataBase
    When I send a "DELETE" request to endpoint "/dataSourcePropertyValues"
    Then The response status code should be 200

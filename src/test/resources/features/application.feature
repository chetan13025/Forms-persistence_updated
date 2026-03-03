Feature: Application API testing

@Application
Scenario: To verify that after POST request new Application should create
Given I generate request body using "generateApplication"
When I send a "POST" request to endpoint "/applications"
Then I capture DB snapshot for collection "application"
And The response status code should be 201
Then Validate API DB for db "form-persistence_piqa" collection "application" excludingEverywhere "_class,_links.application.href,_links.self.href,applicationinstanceid" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

@Application
Scenario: To verify that after GET request fetched all data
When I send a "GETALL" request to endpoint "/applications"
Then The response status code should be 200
@Application
Scenario: To verify that GET with ID correct data 
When I send a "GETWITHID" request to endpoint "/applications"
Then The response status code should be 200


@Application
Scenario: To verify that after PUT request data should get update in DataBase
Given I generate request body using "generateApplication"
When I send a "PUT" request to endpoint "/applications"
Then I capture DB snapshot for collection "application"
Then The response status code should be 200
Then Validate API DB for db "form-persistence_piqa" collection "application" excludingEverywhere "_class,_links.application.href,_links.self.href,applicationInstanceId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

@Application
Scenario: To verify that after PATCH request data should get update in DataBase
Given I generate request body using "generateApplication"
When I send a "PATCH" request to endpoint "/applications"
Then I capture DB snapshot for collection "application"
Then The response status code should be 200
Then Validate API DB for db "form-persistence_piqa" collection "application" excludingEverywhere "_class,_links.application.href,_links.self.href,applicationInstanceId" excludeFromRequest "id,_id,deleted,createDate,lastUpdate"

@Application
Scenario: To verify that after DELETE request data should get removed from DataBase
When I send a "DELETE" request to endpoint "/applications"
Then The response status code should be 204

@Negative_Scenarioes_for_Application_entity
Scenario: To verify that GET with ID correct data (Which is  already deleted) 
When I send a "GETWITHID" request to endpoint "/applications"
Then The response status code should be 200

@Negative_Scenarioes_for_Application_entity
Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
When I send a "DELETE" request to endpoint "/applications"
Then The response status code should be 204







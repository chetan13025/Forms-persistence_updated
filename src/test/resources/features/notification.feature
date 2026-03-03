Feature: Notification API testing

  @Notification
  Scenario: To verify that after POST new Notification should create
    Given I generate request body using "generateNotification"
    When I send a "POST" request to endpoint "/notifications"
    Then I capture DB snapshot for collection "notification"
    Then The response status code should be 201
    Then Validate API DB for db "form-persistence_piqa" collection "notification" excludingEverywhere "_class,_links.notification.href,_links.self.href,notificationId,generatedId" excludeFromRequest "id,_id,deleted,createDate"

  @Notification
  Scenario: To verify that  GET fetched all data
    When I send a "GETALL" request to endpoint "/notifications"
    Then The response status code should be 200

  @Notification
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/notifications"
    Then The response status code should be 200

  @Notification
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateNotification"
    When I send a "PUT" request to endpoint "/notifications"
    Then I capture DB snapshot for collection "notification"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "notification" excludingEverywhere "_class,_links.notification.href,_links.self.href,notificationId,generatedId" excludeFromRequest "id,_id,deleted,createDate"

  @Notification
  Scenario: To verify that fter PATCH request data should get update in DatBase
    Given I generate request body using "generateNotification"
    When I send a "PATCH" request to endpoint "/notifications"
    Then I capture DB snapshot for collection "notification"
    Then The response status code should be 200
    Then Validate API DB for db "form-persistence_piqa" collection "notification" excludingEverywhere "_class,_links.notification.href,_links.self.href,notificationId,generatedId" excludeFromRequest "id,_id,deleted,createDate"

  @Notification
  Scenario: To verify that after DELETE request data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/notifications"
    Then The response status code should be 200

  @Negative_Scenarios_for_Notification_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/notifications"
    Then The response status code should be 200

  @Negative_Scenarios_for_Notification_entity
  Scenario: To verify that after DELETE request data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/notifications"
    Then The response status code should be 200

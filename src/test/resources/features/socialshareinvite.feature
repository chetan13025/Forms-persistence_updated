Feature: SocialShareInvite API testing

  @SocialShareInvite
  Scenario: To verify that creating new SocialShareInvite
    Given I generate request body using "generateSocialShareInvite"
    When I send a "POST" request to endpoint "/socialShareInvites"
    Then The response status code should be 201
    Then I capture DB snapshot for collection "socialShareInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "socialShareInvite" excludingEverywhere "_class,_links.socialShareInvite.href,_links.self.href,shareInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SocialShareInvite
  Scenario: To verify that fetched all data
    When I send a "GETALL" request to endpoint "/socialShareInvites"
    Then The response status code should be 200

  @SocialShareInvite
  Scenario: To verify that GET with ID fetched correct data
    When I send a "GETWITHID" request to endpoint "/socialShareInvites"
    Then The response status code should be 200

  @SocialShareInvite
  Scenario: To verify that after PUT request data should get update in DataBase
    Given I generate request body using "generateSocialShareInvite"
    When I send a "PUT" request to endpoint "/socialShareInvites"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "socialShareInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "socialShareInvite" excludingEverywhere "_class,_links.socialShareInvite.href,_links.self.href,shareInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SocialShareInvite
  Scenario: To verify that after PATCH request data should get update in DataBase
    Given I generate request body using "generateSocialShareInvite"
    When I send a "PATCH" request to endpoint "/socialShareInvites"
    Then The response status code should be 200
    Then I capture DB snapshot for collection "socialShareInvite"
    Then Validate API DB for db "form-persistence_piqa" collection "socialShareInvite" excludingEverywhere "_class,_links.socialShareInvite.href,_links.self.href,shareInviteId,generatedId" excludeFromRequest "id,_id,deleted,createDate,expirationDate"

  @SocialShareInvite
  Scenario: To verify that after DELETE data should get removed from DataBase
    When I send a "DELETE" request to endpoint "/socialShareInvites"
    Then The response status code should be 200

  @Negative_Scenarioes_for_SocialShareInvite_entity
  Scenario: To verify that GET with ID fetched correct data (Which is  already deleted)
    When I send a "GETWITHID" request to endpoint "/socialShareInvites"
    Then The response status code should be 200

  @Negative_Scenarioes_for_SocialShareInvite_entity
  Scenario: To verify that after DELETE data should get removed from DataBase (Which is  already deleted)
    When I send a "DELETE" request to endpoint "/socialShareInvites"
    Then The response status code should be 200

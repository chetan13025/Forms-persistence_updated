package DataCreate;

import java.time.Instant;
import java.util.UUID;

import com.github.javafaker.Faker;

public class DataCreate {
	
	private static final Faker faker = new Faker();	
	
	
	
	public static String generateApplicationJson() {
	    String applicationInstanceId = UUID.randomUUID().toString();
	    String parentApplicationId = UUID.randomUUID().toString();
	    String workflowDefinitionId = faker.commerce().productName(); // meaningful workflow name
	    String compiledThemePackageId = faker.internet().uuid();
	    String repeaterGroupNodeId = UUID.randomUUID().toString();

	    // Meaningful description
	    String description = "This workflow handles " + faker.company().buzzword() + " operations for " 
	            + faker.company().name() + ".";

	    // Meaningful title
	    String title = faker.job().position() + " Workflow";

	    String externalLinkKey = faker.internet().domainWord();
	    String parentCreatorUserId = faker.internet().uuid();
	    boolean firstOpen = faker.bool().bool();

	    // Meaningful custom property
	    String customKey = faker.options().option(
	            "approvalRequired",
	            "maxRetryLimit",
	            "slaTimeoutMinutes",
	            "priorityLevel",
	            "autoAssign"
	    );

	    String customValue = faker.options().option(
	            "true",
	            "false",
	            String.valueOf(faker.number().numberBetween(1, 10)),
	            "HIGH",
	            "LOW",
	            "MEDIUM"
	    );

	    // creatorUser meaningful
	    String creatorUserName = faker.name().username();
	    String creatorUserId = faker.internet().uuid();

	    String meta = "Version-" + faker.number().digit();
	    String tableId = UUID.randomUUID().toString();
	    String applicationId = UUID.randomUUID().toString();
	    String workflowInstanceId = UUID.randomUUID().toString();
	    String parentApplicationInstanceId = UUID.randomUUID().toString();
	    String status = faker.options().option("ACTIVE", "INACTIVE", "PENDING", "ON_HOLD");
	    String activeSectionId = UUID.randomUUID().toString();

	    // Build JSON
	    String json =
	            "{\n" +
	            "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
	            "  \"parentApplicationId\": \"" + parentApplicationId + "\",\n" +
	            "  \"workflowDefinitionId\": \"" + workflowDefinitionId + "\",\n" +
	            "  \"compiledThemePackageId\": \"" + compiledThemePackageId + "\",\n" +
	            "  \"repeaterGroupNodeId\": \"" + repeaterGroupNodeId + "\",\n" +
	            "  \"description\": \"" + description + "\",\n" +
	            "  \"title\": \"" + title + "\",\n" +
	            "  \"externalLinkKey\": \"" + externalLinkKey + "\",\n" +
	            "  \"parentCreatorUserId\": \"" + parentCreatorUserId + "\",\n" +
	            "  \"firstOpen\": " + firstOpen + ",\n" +
	            "  \"customProperties\": [\n" +
	            "    {\n" +
	            "      \"key\": \"" + customKey + "\",\n" +
	            "      \"value\": \"" + customValue + "\"\n" +
	            "    }\n" +
	            "  ],\n" +
	            "  \"creatorUser\": {\n" +
	            "    \"userName\": \"" + creatorUserName + "\",\n"+
	            "    \"userId\": \"" + creatorUserId + "\"\n" +
	            "  },\n" +
	            "  \"meta\": \"" + meta + "\",\n" +
	            "  \"tableId\": \"" + tableId + "\",\n" +
	            "  \"applicationId\": \"" + applicationId + "\",\n" +
	            "  \"workflowInstanceId\": \"" + workflowInstanceId + "\",\n" +
	            "  \"parentApplicationInstanceId\": \"" + parentApplicationInstanceId + "\",\n" +
	            "  \"status\": \"" + status + "\",\n" +
	            "  \"activeSectionId\": \"" + activeSectionId + "\"\n" +
	            "}";

	    return json;
	}
	
	
	
	
	
	public static String generateApplicationPermissionJson() {
	    String permissionId = UUID.randomUUID().toString();
	    String addedBy = faker.name().fullName();
	    String groupId = UUID.randomUUID().toString();
	    String roles = faker.options().option("ADMIN", "EDITOR", "VIEWER", "APPROVER");
	    String workflowActivityName = faker.company().buzzword() + " Activity";
	    String externalLinkKey = faker.internet().domainWord();
	    String userId = UUID.randomUUID().toString();
	    String collaboratorType = faker.options().option("MIXED", "SHARE", "WORKFLOW","OWNER");
	    String applicationInstanceId = UUID.randomUUID().toString();
	    String creatorName = faker.name().fullName();
	    String creatorEmail = faker.internet().emailAddress();
	    String stats = faker.options().option("ACTIVE", "INACTIVE", "PENDING_REVIEW","PENDING");
	    String meta = "Version-" + faker.number().numberBetween(1, 10);
	    String applicationId = UUID.randomUUID().toString();
	    String collab1 = faker.name().fullName();
	    String collab2 = faker.name().fullName();

	    String json =
	            "{\n" +
	            "  \"permissionId\": \"" + permissionId + "\",\n" +
	            "  \"addedBy\": \"" + addedBy + "\",\n" +
	            "  \"groupId\": \"" + groupId + "\",\n" +
	            "  \"roles\": \"" + roles + "\",\n" +
	            "  \"workflowActivityName\": \"" + workflowActivityName + "\",\n" +
	            "  \"externalLinkKey\": \"" + externalLinkKey + "\",\n" +
	            "  \"userId\": \"" + userId + "\",\n" +
	            "  \"collaboratorType\": \"" + collaboratorType + "\",\n" +
	            "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
	            "  \"creatorUser\": {\n" +
	            "    \"name\": \"" + creatorName + "\",\n" +
	            "    \"email\": \"" + creatorEmail + "\"\n" +
	            "  },\n" +
	            "  \"stats\": \"" + stats + "\",\n" +
	            "  \"meta\": \"" + meta + "\",\n" +
	            "  \"applicationId\": \"" + applicationId + "\",\n" +
	            "  \"collaboratorsNeedingIntroduction\": [\n" +
	            "    \"" + collab1 + "\",\n" +
	            "    \"" + collab2 + "\"\n" +
	            "  ]\n" +
	            "}";

	    return json;
	}
	
	public static String generateApplicationRepeatersJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String applicationRepeaterId = UUID.randomUUID().toString();
        String nodeId = faker.letterify("node_??");

        String completed = faker.options().option("true", "false");
        String required = faker.options().option("true", "false");

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"applicationRepeaterId\": \"" + applicationRepeaterId + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"repeaterStatData\": {\n" +
                "    \"completed\": \"" + completed + "\",\n" +
                "    \"required\": \"" + required + "\"\n" +
                "  }\n" +
                "}";
    }
	
	public static String generateDataSourcePropertyValuesJson() {

        String dataSourcePropertyValueId = UUID.randomUUID().toString();
        String dataSourceId = "ds_" + faker.number().digits(6);
        String propertyName = faker.options().option(
                "apiKey", "timeout", "baseUrl", "retryCount", "env"
        );
        String propertyValue = faker.internet().url();
        String applicationInstanceId = UUID.randomUUID().toString();

        return "{\n" +
                "  \"dataSourcePropertyValueId\": \"" + dataSourcePropertyValueId + "\",\n" +
                "  \"dataSourceId\": \"" + dataSourceId + "\",\n" +
                "  \"propertyName\": \"" + propertyName + "\",\n" +
                "  \"propertyValue\": \"" + propertyValue + "\",\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\"\n" +
                "}";
    }

	
	public static String generateFormCollaboratorsJson() {

        String addedBy = "usr_" + faker.number().digits(5);
        String applicationInstanceId = UUID.randomUUID().toString();
        String collaboratorUserId = "usr_" + faker.number().digits(5);
        String formCollaboratorId = UUID.randomUUID().toString();
        String collaboratorRole = faker.options().option(
                "OWNER", "EDITOR", "REVIEWER", "VIEWER"
        );
        String nodeType = faker.options().option(
                "FORM", "SECTION", "FIELD"
        );
        String nodeId = "node_" + faker.letterify("????");
        String parentApplicationInstanceId = UUID.randomUUID().toString();
        String collaboratorType= faker.options().option("SHARE","WORKFLOW","OWNER");

        return "{\n" +
                "  \"addedBy\": \"" + addedBy + "\",\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"collaboratorUserId\": \"" + collaboratorUserId + "\",\n" +
                "  \"collaboratorRole\": \"" + collaboratorRole + "\",\n" +
                "  \"nodeType\": \"" + nodeType + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"parentApplicationInstanceId\": \"" + parentApplicationInstanceId + "\",\n" +
                "  \"collaboratorType\": \""+collaboratorType+"\"\n" +
                "}";
    }


	public static String generateFormGuidanceJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String userId = "usr_" + faker.number().digits(5);
        String activityId = "act_" + faker.number().digits(6);
        String creatorUserId = "usr_" + faker.number().digits(5);
        String role = faker.options().option("OWNER", "EDITOR", "VIEWER");
        String guidanceType= faker.options().option("EXTERNAL_GUIDANCE", "GUIDANCE_BY_ROLE","GUIDANCE_BY_SHARE",
                "GUIDANCE_BY_SHARE_RESPONSE");
        String sourceGuidanceType=faker.options().option( "WORKFLOW","SHARE",
                "SHARE_RESPONSE");
        
        String content = faker.options().option(
        		"API request was processed successfully.",
        		"User authorization token is validated.",
        		"Request payload schema is verified.",
        		"Guidance step was completed correctly.",
        		"API response returned expected status.",
        		"Invalid input parameters were rejected.",
        		"Data mapping executed without errors.",
        		"Workflow state updated in the system.",
        		"Event action triggered successfully.",
        		"Backend service responded within SLA.");

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"activityId\": \"" + activityId + "\",\n" +
                "  \"creatorUserId\": \"" + creatorUserId + "\",\n" +
                "  \"role\": \"" + role + "\",\n" +
                "  \"guidance\": [\n" +
                "    {\n" +
                "      \"guidanceId\": \"" + UUID.randomUUID() + "\",\n" +
                "      \"currentStepId\": \"" + UUID.randomUUID() + "\",\n" +
                "      \"guidanceType\": \""+guidanceType+ "\",\n" +
                "      \"steps\": [\n" +
                "        {\n" +
                "          \"image\": \"" + faker.internet().image() + "\",\n" +
                "          \"showTime\": \"" + faker.number().numberBetween(2, 8) + "s\",\n" +
                "          \"stepId\": \"" + UUID.randomUUID() + "\",\n" +
                "          \"mappedNodeId\": \"node_" + faker.letterify("????") + "\",\n" +
                "          \"fieldIdsAssociated\": [\n" +
                "            \"field_" + faker.number().digits(4) + "\",\n" +
                "            \"field_" + faker.number().digits(4) + "\"\n" +
                "          ],\n" +
                "          \"content\": \"" + content + "\",\n" +
                "          \"events\": [\n" +
                "            {\n" +
                "              \"action\": \"" + faker.options().option("CLICK", "INPUT", "SUBMIT") + "\",\n" +
                "              \"value\": \"" + faker.lorem().word() + "\",\n" +
                "              \"target\": \"target_" + faker.letterify("??") + "\"\n" +
                "            }\n" +
                "          ],\n" +
                "          \"isCompleted\":\""+faker.bool().bool()+ "\"\n" +
                "        } \n"+
                "  ]\n" +
//                "  \"guidanceDefinition\": {\n" +
//                "    \"guidanceId\": \"" + UUID.randomUUID() + "\",\n" +
//                "    \"currentStepId\": \"" + UUID.randomUUID() + "\",\n" +
//                "    \"guidanceType\": \"" +guidanceType + "\",\n" +
//                "    \"steps\": [\n" +
//                "      {\n" +
//                "        \"image\": \"" + faker.internet().image() + "\",\n" +
//                "        \"showTime\": \"" + faker.number().numberBetween(2, 8) + "s\",\n" +
//                "        \"stepId\": \"" + UUID.randomUUID() + "\",\n" +
//                "        \"mappedNodeId\": \"node_" + faker.letterify("????") + "\",\n" +
//                "        \"fieldIdsAssociated\": [\n" +
//                "          \"field_" + faker.number().digits(4) + "\",\n" +
//                "          \"field_" + faker.number().digits(4) + "\"\n" +
//                "        ],\n" +
//                "        \"content\": \"" + faker.lorem().sentence() + "\",\n" +
//                "        \"events\": [\n" +
//                "          {\n" +
//                "            \"action\": \"" + faker.options().option("CLICK", "INPUT", "SUBMIT") + "\",\n" +
//                "            \"value\": \"" + faker.lorem().word() + "\",\n" +
//                "            \"target\": \"target_" + faker.letterify("??") + "\"\n" +
//                "          }\n" +
//                "        ],\n" +
//                "        \"isCompleted\": \""+faker.bool().bool()+ "\"\n" +
//                "      }\n" +
//                "    ],\n" +
//                "    \"content\": \"" + content + "\"\n" +
//                "  },\n" +
//                "  \"sourceGuidanceType\": \""+sourceGuidanceType +"\"\n" +
                "}\n"
                +"]\n"
                +"}";
    }
	
	
	public static String generateFormHistoricalValueJson() {

        String historyId = UUID.randomUUID().toString();
        String applicationId = UUID.randomUUID().toString();
        String applicationInstanceId = UUID.randomUUID().toString();

        
        String timestamp = Instant.now().minusSeconds(
                faker.number().numberBetween(1000, 100000)
        ).toString();

        String nodeId = "node_" + faker.letterify("????");
        String groupRepeaterId = "grp_" + faker.number().digits(4);
        String userId = "usr_" + faker.number().digits(5);
        String value = faker.options().option(
                "Field value updated successfully",
                "User input saved",
                "Repeater value modified",
                "Node value changed",
                "History record created"
        );

        return "{\n" +
                "  \"historyId\": \"" + historyId + "\",\n" +
                "  \"history\": {\n" +
                "    \"nodeId\": \"" + nodeId + "\",\n" +
                "    \"timestamp\": \"" + timestamp + "\",\n" +
                "    \"groupRepeaterId\": \"" + groupRepeaterId + "\",\n" +
                "    \"userId\": \"" + userId + "\",\n" +
                "    \"value\": \"" + value + "\"\n" +
                "  },\n" +
                "  \"applicationId\": \"" + applicationId + "\",\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\"\n" +
                "}";
    }

	
	public static String generateFormUserDetailsJson() {

        String userId = "usr_" + faker.number().digits(5);
        String anonymousId = "anon_" + UUID.randomUUID();
        String deviceFp1 = faker.regexify("[a-zA-Z0-9]{16}");
        String deviceFp2 = faker.regexify("[a-zA-Z0-9]{16}");
        String secret = faker.internet().password(16, 24, true, true);
        String email = faker.internet().emailAddress();
        String encryptedPassword = faker.crypto().sha256();

        return "{\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"anonymousId\": \"" + anonymousId + "\",\n" +
                "  \"devicesFingerPrint\": [\n" +
                "    \"" + deviceFp1 + "\",\n" +
                "    \"" + deviceFp2 + "\"\n" +
                "  ],\n" +
                "  \"secret\": \"" + secret + "\",\n" +
                "  \"email\": \"" + email + "\",\n" +
                "  \"encryptedPassword\": \"" + encryptedPassword + "\"\n" +
                "}";
    }
	
	
	public static String generateFormValueJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String applicationId = UUID.randomUUID().toString();
        String nodeId = "node_" + faker.letterify("????");
        String valueId = "val_" + faker.number().digits(6);
        String subformId = "subform_" + faker.number().digits(5);
        String userId = "usr_" + faker.number().digits(5);
        String value = faker.options().option(
                "Form value saved successfully",
                "User input validated",
                "Field value updated",
                "Subform data processed",
                "Value persisted in database"
        );

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"valueId\": \"" + valueId + "\",\n" +
                "  \"subformId\": \"" + subformId + "\",\n" +
                "  \"applicationId\": \"" + applicationId + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"value\": \"" + value + "\"\n" +
                "}";
    }
	
	
	public static String generateFormulaValueJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String nodeId = "node_" + faker.letterify("????");
        String valueId = "val_" + faker.number().digits(6);
        String groupRepeaterId = "grp_" + faker.number().digits(5);
        String subformId = "sub_" + faker.number().digits(5);
        String applicationId = UUID.randomUUID().toString();
        String userId = "usr_" + faker.number().digits(5);
        String value = faker.options().option(
                "Value saved successfully",
                "Field updated via API",
                "User input captured",
                "Data persisted to DB",
                "Validation passed"
        );

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"valueId\": \"" + valueId + "\",\n" +
                "  \"groupRepeaterId\": \"" + groupRepeaterId + "\",\n" +
                "  \"subformId\": \"" + subformId + "\",\n" +
                "  \"applicationId\": \"" + applicationId + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"value\": \"" + value + "\"\n" +
                "}";
    }
	
	
	public static String generateNodePropertyValueJson() {

        String propertyValueId = UUID.randomUUID().toString();
        String groupRepeaterId = UUID.randomUUID().toString();
        String propertyName = faker.options().option(
                "maxLimit",
                "minLimit",
                "threshold",
                "retryCount",
                "timeout"
        );
        String propertyValue = faker.options().option(
                "10",
                "20",
                "true",
                "false",
                "enabled"
        );
        String nodeId = "node_" + faker.letterify("????");
        String applicationInstanceId = UUID.randomUUID().toString();

        return "{\n" +
                "  \"propertyValueId\": \"" + propertyValueId + "\",\n" +
                "  \"groupRepeaterId\": \"" + groupRepeaterId + "\",\n" +
                "  \"propertyName\": \"" + propertyName + "\",\n" +
                "  \"propertyValue\": \"" + propertyValue + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\"\n" +
                "}";
    }
	
	
	public static String generateNotificationJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String body = faker.options().option(
                "API request completed successfully.",
                "Workflow state updated.",
                "User action requires attention.",
                "Notification triggered by system event.",
                "Background job executed without errors."
        );
        String notificationState = faker.options().option("UNREAD", "READ");
        String notificationType = faker.options().option(
                "SYSTEM",
                "WORKFLOW",
                "ALERT",
                "INFO"
        );
        String recipientUserId = "usr_" + faker.number().digits(5);
        String senderUserId = "usr_" + faker.number().digits(5);
        String notificationId = UUID.randomUUID().toString();

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"body\": \"" + body + "\",\n" +
                "  \"notificationState\": \"" + notificationState + "\",\n" +
                "  \"notificationType\": \"" + notificationType + "\",\n" +
                "  \"recipientUserId\": \"" + recipientUserId + "\",\n" +
                "  \"senderUserId\": \"" + senderUserId + "\"\n" +
                "}";
    }
	
	public static String generateSessionJson() {

        String sessionId = UUID.randomUUID().toString();
        String userId = "usr_" + faker.number().digits(5);
        String sessionData = faker.lorem().sentence();
        String deviceFingerprint = faker.bothify("????####????####");
        String ipAddress = faker.internet().ipV4Address();
        boolean sessionActive = faker.bool().bool();

        return "{\n" +
                "  \"sessionId\": \"" + sessionId + "\",\n" +
                "  \"userId\": \"" + userId + "\",\n" +
                "  \"sessionData\": \"" + sessionData + "\",\n" +
                "  \"deviceFingerprint\": \"" + deviceFingerprint + "\",\n" +
                "  \"ipAddress\": \"" + ipAddress + "\",\n" +
                "  \"sessionActive\": " + sessionActive + "\n" +
                "}";
    }
	
	
	public static String generateSocialShareInviteJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String shareInviteId = UUID.randomUUID().toString();
        String inviteeId = "usr_" + faker.number().digits(5);
        String inviterId = "usr_" + faker.number().digits(5);
        String nodeId = "node_" + faker.letterify("????");
        String anonymousId = "anon_" + UUID.randomUUID();
        String anonActivationToken = UUID.randomUUID().toString();
        String expirationDate = Instant.now().plusSeconds(86400).toString(); // +1 day

        String permission1 = faker.options().option("READ", "WRITE", "EDIT");
        String permission2 = faker.options().option("VIEW", "COMMENT");
        String shareInviteState =faker.options().option("INVITED","ACCEPTED","REJECTED","REVOKED");

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"expirationDate\": \"" + expirationDate + "\",\n" +
                "  \"inviteeId\": \"" + inviteeId + "\",\n" +
                "  \"inviterId\": \"" + inviterId + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"shareInviteState\": \""+shareInviteState+"\",\n" +
                "  \"shareInviteId\": \"" + shareInviteId + "\",\n" +
                "  \"anonymousId\": \"" + anonymousId + "\",\n" +
                "  \"anonActivationToken\": \"" + anonActivationToken + "\",\n" +
                "  \"permissions\": [\n" +
                "    {\n" +
                "      \"nodePermissions\": [\n" +
                "        \"" + permission1 + "\",\n" +
                "        \"" + permission2 + "\"\n" +
                "      ],\n" +
                "      \"nodeId\": \"" + nodeId + "\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }
	
	public static String generateSolutionDomainEntityIdReferenceJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String entityId = "ent_" + faker.number().digits(6);
        String entityName = faker.options().option(
                "FormValue",
                "UserSession",
                "Notification",
                "ShareInvite",
                "PropertyValue"
        );
        String nodeId = UUID.randomUUID().toString();
        String nodeAlias = "node_" + faker.letterify("????");
        String indexDocumentId = UUID.randomUUID().toString();

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"entityId\": \"" + entityId + "\",\n" +
                "  \"entityName\": \"" + entityName + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"nodeAlias\": \"" + nodeAlias + "\",\n" +
                "  \"indexDocumentId\": \"" + indexDocumentId + "\"\n" +
                "}";
    }
	
	public static String generateTapActionJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String cardId = "card_" + faker.number().digits(6);
        String cardTitle = faker.options().option(
                "Upload Attachment",
                "Review Document",
                "Approve Request",
                "Fix Validation Error"
        );
        String cardType = faker.options().option("TASK", "INFO", "ACTION");
        String nodeId = "node_" + faker.letterify("????");
        String nodeTitle = faker.options().option(
                "User Details",
                "Payment Section",
                "Approval Flow",
                "Attachments"
        );
        String status = faker.options().option("TODO", "DONE", "CANCELLED");
        String type = faker.options().option("ATTACH", "TAKE_PICTURE", "SIGN");
        String userId = "usr_" + faker.number().digits(5);

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"cardId\": \"" + cardId + "\",\n" +
                "  \"cardTitle\": \"" + cardTitle + "\",\n" +
                "  \"cardType\": \"" + cardType + "\",\n" +
                "  \"nodeId\": \"" + nodeId + "\",\n" +
                "  \"nodeTitle\": \"" + nodeTitle + "\",\n" +
                "  \"status\": \"" + status + "\",\n" +
                "  \"type\": \"" + type + "\",\n" +
                "  \"userId\": \"" + userId + "\"\n" +
                "}";
    }
	
	public static String generateWorkflowInviteJson() {

        String applicationInstanceId = UUID.randomUUID().toString();
        String inviteeId = "usr_" + faker.number().digits(5);
        String inviterId = "usr_" + faker.number().digits(5);
        String workflowInviteState = faker.options().option(
                "SENT", "ACCEPTED", "REVOKED"
        );
        String anonymousId = "anon_" + UUID.randomUUID();
        String anonActivationToken = UUID.randomUUID().toString().replace("-", "");

        return "{\n" +
                "  \"applicationInstanceId\": \"" + applicationInstanceId + "\",\n" +
                "  \"inviteeId\": \"" + inviteeId + "\",\n" +
                "  \"inviterId\": \"" + inviterId + "\",\n" +
                "  \"workflowInviteState\": \"" + workflowInviteState + "\",\n" +
                "  \"anonymousId\": \"" + anonymousId + "\",\n" +
                "  \"anonActivationToken\": \"" + anonActivationToken + "\"\n" +
                "}";
    }

public static void main(String[] args) {
//	System.out.println(generateApplicationJson());
//	System.out.println(generateApplicationPermissionJson());
//	System.out.println(generateApplicationRepeatersJson());
//	System.out.println(generateFormCollaboratorsJson());
//	System.out.println(generateFormGuidanceJson());
//	System.out.println(generateFormHistoricalValueJson());
//	System.out.println(generateFormUserDetailsJson());
	System.out.println(generateFormValueJson());
	System.out.println(generateFormulaValueJson());
	System.out.println(generateNodePropertyValueJson());
	System.out.println(generateNotificationJson());
	System.out.println(generateSolutionDomainEntityIdReferenceJson());

}
}

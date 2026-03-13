package form_persistence;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bson.Document;
import org.bson.types.Binary;
import org.bson.types.ObjectId;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

import DataCreate.DataCreate;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.schmizz.sshj.sftp.Response.StatusCode;
import reports.ExtentCucumberListener;
import validators.ApiDataValidator;

public class StepDefinitions {

    // shared fields
    public static String Id;
    public static String resolvedId;
    private Response response;
    private String requestBody;
    private static final int MAX_LOG_BODY_LENGTH = 8 * 1024; // 8KB

    // ThreadLocal saved id (no ScenarioContext)
    private static final ThreadLocal<String> SAVED_ID = new ThreadLocal<>();

    private static void setSavedId(String id) { SAVED_ID.set(id); }
    private static String getSavedId() { return SAVED_ID.get(); }
    private static void clearSavedId() { SAVED_ID.remove(); }

    // ---------------- logToExtent ----------------
    private void logToExtent(String action, String reqBody, Response resp) {
        ExtentTest current = ExtentCucumberListener.getCurrentScenario();
        if (current == null) {
            return;
        }

        // safe action
        if (action == null || action.trim().isEmpty()) action = "API Call";
        current.info("Action: " + action);

        // Request body logging
        if (reqBody != null && !reqBody.trim().isEmpty()) {
            String prettyReq = tryPretty(reqBody);
            prettyReq = truncateIfNeeded(prettyReq);
            current.info("Request Payload:");
            current.info(MarkupHelper.createCodeBlock(prettyReq, CodeLanguage.JSON));
        }

        // Response summary
        if (resp == null) {
            current.warning("Response: null");
            return;
        }

        try {
            long respTime = resp.getTime();
            current.info("Response Time (ms): " + respTime);
        } catch (Exception ignored) {}

        String body = "";
        try {
            body = resp.getBody() == null ? "" : resp.getBody().asString();
        } catch (Exception e) {
            body = "";
        }

        if (body == null || body.trim().isEmpty()) {
            current.info("Response Body: (empty)");
        } else {
            String prettyResp = tryPretty(body);
            prettyResp = truncateIfNeeded(prettyResp);
            current.info("Response Body:");
            current.info(MarkupHelper.createCodeBlock(prettyResp, CodeLanguage.JSON));
        }

        // Auto-save ID from response if present (store into ThreadLocal SAVED_ID)
        try {
            String id = null;
            try { id = resp.jsonPath().getString("id"); } catch (Exception ignored) {}
            if (isEmpty(id)) {
                try { id = resp.jsonPath().getString("_id"); } catch (Exception ignored) {}
            }
            if (isEmpty(id)) {
                try { id = resp.jsonPath().getString("data.id"); } catch (Exception ignored) {}
            }
            if (!isEmpty(id)) {
                setSavedId(id);
                current.pass("ID: " + id);
            }
        } catch (Exception e) {
            current.warning("Could not extract ID from response: " + e.getMessage());
        }
    }

    // ---------------- saveIdFromResponse ----------------
    private static String safeDbValue(Object v) {
        if (v == null) return "";

        if (v instanceof Binary) {
            return decodeMongoUUID((Binary) v);
        }

        if (v instanceof ObjectId) {
            return ((ObjectId) v).toHexString();
        }

        return normalizeValue(v);
    }
    private static String decodeMongoUUID(Binary bin) {
        if (bin == null || bin.getType() != 4 || bin.getData().length != 16) return null;
        byte[] b = bin.getData();
        long msb = 0, lsb = 0;
        for (int i = 0; i < 8; i++) msb = (msb << 8) | (b[i] & 0xff);
        for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (b[i] & 0xff);
        return new UUID(msb, lsb).toString();
    }

    private void saveIdFromResponse(Response resp) {
        if (resp == null) return;
        int status = resp.getStatusCode();
        if (status >= 200 && status < 300) {
            String id = null;
            try { id = resp.jsonPath().getString("id"); } catch (Exception ignored) {}
            if (isEmpty(id)) {
                try { id = resp.jsonPath().getString("_id"); } catch (Exception ignored) {}
            }
            if (isEmpty(id)) {
                try { id = resp.jsonPath().getString("data.id"); } catch (Exception ignored) {}
            }
            if (isEmpty(id)) {
                try { id = resp.jsonPath().getString("result.id"); } catch (Exception ignored) {}
            }
            if (!isEmpty(id)) {
                setSavedId(id);
//                System.out.println("Auto-saved ID from POST response: " + id);
            } else {
                System.out.println("No ID found to auto-save in POST response.");
            }
        } else {
            System.out.println("POST did not return 2xx, skipping auto-save of ID. Status: " + status);
        }
    }
    private static String dbSnapshotValue(Object v) {

        if (v == null) return "";

        // Mongo Binary UUID → UUID string
        if (v instanceof Binary) {
            Binary b = (Binary) v;
            if (b.getType() == 4 && b.getData().length == 16) {
                byte[] data = b.getData();
                long msb = 0, lsb = 0;
                for (int i = 0; i < 8; i++) msb = (msb << 8) | (data[i] & 0xff);
                for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (data[i] & 0xff);
                return new UUID(msb, lsb).toString();
            }
            return b.toString();
        }

        // Mongo ObjectId
        if (v instanceof ObjectId) {
            return ((ObjectId) v).toHexString();
        }

        // Mongo Date → AS-IS (no formatting)
        if (v instanceof Date) {
            return v.toString(); // Mongo's native representation
        }

        // UUID stored as java.util.UUID
        if (v instanceof UUID) {
            return v.toString();
        }

        // Arrays / Lists
        if (v instanceof List) {
            return v.toString();
        }

        // Embedded documents
        if (v instanceof Document) {
            return ((Document) v).toJson();
        }

        // Default
        return String.valueOf(v);
    }


    // ---------------- captureDbSnapshot ----------------
   
    
    public static void captureDbSnapshot(String inputId, String action, String collectionName) {
        ExtentTest current = ExtentCucumberListener.getCurrentScenario();
        if (current == null) return;

        if (action == null || action.trim().isEmpty()) action = "DB Snapshot";

        // resolve collection (strict)
        if (collectionName == null || collectionName.trim().isEmpty()) {
            throw new RuntimeException("❌ Collection name must be provided.");
        }
        String resolvedCollection = collectionName.trim();

        // resolve id: explicit > ThreadLocal saved > null
        String resolvedId = null;
        if (inputId != null && !inputId.trim().isEmpty() && !"AUTO".equalsIgnoreCase(inputId)) {
            resolvedId = inputId.trim();
        } else {
            try {
                java.lang.reflect.Method m = StepDefinitions.class.getDeclaredMethod("getSavedId");
                m.setAccessible(true);
                Object val = m.invoke(null);
                if (val != null) resolvedId = val.toString();
            } catch (Exception ignored) {}
        }

        final String connectionUri = "mongodb://10.10.2.81:27017";
        final String databaseName = "form-persistence_piqa";
        final int maxDocs = 200;

        current.info("📁 Collection: " + resolvedCollection);
        current.info("🔎 Highlight ID: " + (resolvedId == null ? "(none)" : resolvedId));
        current.info("📌 Action: " + action);

        try (MongoClient mongoClient = MongoClients.create(connectionUri)) {

            MongoDatabase db = mongoClient.getDatabase(databaseName);
            MongoCollection<Document> coll = db.getCollection(resolvedCollection);

            List<Document> matchedList = new ArrayList<>();
            List<Document> otherList = new ArrayList<>();

            if (resolvedId != null) {
                boolean looksLikeObjectId = resolvedId.matches("^[0-9a-fA-F]{24}$");

                // fetch matched doc
                FindIterable<Document> matched;
                if (looksLikeObjectId) {
                    try {
                        matched = coll.find(Filters.eq("_id", new ObjectId(resolvedId))).limit(1);
                    } catch (Exception e) {
                        matched = coll.find(Filters.eq("id", resolvedId)).limit(1);
                    }
                } else {
                    matched = coll.find(Filters.eq("id", resolvedId)).limit(1);
                }

                for (Document d : matched) matchedList.add(d);

                // fetch others excluding matched id
                FindIterable<Document> others;
                if (looksLikeObjectId) {
                    try {
                        others = coll.find(Filters.not(Filters.eq("_id", new ObjectId(resolvedId))))
                                      .limit(maxDocs - matchedList.size());
                    } catch (Exception e) {
                        others = coll.find(Filters.not(Filters.eq("id", resolvedId)))
                                      .limit(maxDocs - matchedList.size());
                    }
                } else {
                    others = coll.find(Filters.not(Filters.eq("id", resolvedId)))
                                 .limit(maxDocs - matchedList.size());
                }
                for (Document d : others) otherList.add(d);

            } else {
                FindIterable<Document> docs = coll.find().limit(maxDocs);
                for (Document d : docs) otherList.add(d);
            }

            // combine docs
            List<Document> list = new ArrayList<>(otherList);
            for (Document d : matchedList) list.add(d);

            if (list.isEmpty()) {
                current.warning("⚠️ No documents found.");
                return;
            }

            // union keys
            Set<String> allKeys = new LinkedHashSet<>();
            for (Document d : list) allKeys.addAll(d.keySet());

            // Prepare HTML
            StringBuilder html = new StringBuilder();
            html.append("<div style='font-family:Arial,Helvetica,sans-serif;font-size:12px;'>");

            html.append("<style>")
                .append("table.dbsnap{border-collapse:collapse;width:100%;}")
                .append("table.dbsnap th{background:#efefef;padding:8px;text-align:left;")
                .append("vertical-align:top;white-space:nowrap;word-wrap:normal;}")
                .append("table.dbsnap td{padding:8px;vertical-align:top;white-space:normal;")
                .append("word-wrap:break-word;max-width:350px;}")
                .append("table.dbsnap tr.highlight{background:#ccffcc;font-weight:bold;}")
                .append("</style>");

            html.append("<table class='dbsnap' border='1' cellpadding='0' cellspacing='0'>");

            // header
            html.append("<thead><tr>");
            for (String key : allKeys) {
                html.append("<th>").append(escapeHtml(key)).append("</th>");
            }
            html.append("</tr></thead>");

            // body
            html.append("<tbody>");
            for (Document doc : list) {

                // compute comparable id
                String apiIdValue = null;
                if (doc.containsKey("id")) {
                    apiIdValue = normalizeValue(doc.get("id"));
                } else if (doc.containsKey("_id")) {
                    apiIdValue = normalizeValue(doc.get("_id"));
                }

                boolean highlight = resolvedId != null && resolvedId.equals(apiIdValue);
                html.append(highlight ? "<tr class='highlight'>" : "<tr>");

                for (String key : allKeys) {
                    Object val = doc.getOrDefault(key, "");
                    html.append("<td>").append(escapeHtml(dbSnapshotValue(val))).append("</td>");



                }
                html.append("</tr>");
            }

            html.append("</tbody></table></div>");

            current.info("🗄️ DB Snapshot:");
            current.info(html.toString());

        } catch (Exception e) {
            current.warning("❌ DB snapshot error: " + e.getMessage());
            e.printStackTrace();
        }
        
    }
    
    
//    public static void captureDbSnapshot(String inputId, String action, String collectionName) {
//        ExtentTest current = ExtentCucumberListener.getCurrentScenario();
//        if (current == null) return;
//
//        if (action == null || action.trim().isEmpty()) action = "DB Snapshot";
//
//        if (collectionName == null || collectionName.trim().isEmpty()) {
//            throw new RuntimeException("❌ Collection name must be provided.");
//        }
//        String resolvedCollection = collectionName.trim();
//
//        String resolvedId = null;
//        if (inputId != null && !inputId.trim().isEmpty() && !"AUTO".equalsIgnoreCase(inputId)) {
//            resolvedId = inputId.trim();
//        } else {
//            try {
//                java.lang.reflect.Method m = StepDefinitions.class.getDeclaredMethod("getSavedId");
//                m.setAccessible(true);
//                Object val = m.invoke(null);
//                if (val != null) resolvedId = val.toString();
//            } catch (Exception ignored) {}
//        }
//
//        final String connectionUri = "mongodb://10.10.2.81:27017";
//        final String databaseName = "form-persistence_piqa";
//        final int maxDocs = 5; // last 5 records
//
//        current.info("📁 Collection: " + resolvedCollection);
//        current.info("🔎 Highlight ID: " + (resolvedId == null ? "(none)" : resolvedId));
//        current.info("📌 Action: " + action);
//
//        try (MongoClient mongoClient = MongoClients.create(connectionUri)) {
//
//            MongoDatabase db = mongoClient.getDatabase(databaseName);
//            MongoCollection<Document> coll = db.getCollection(resolvedCollection);
//
//            List<Document> matchedList = new ArrayList<>();
//            List<Document> otherList = new ArrayList<>();
//
//            if (resolvedId != null) {
//                boolean looksLikeObjectId = resolvedId.matches("^[0-9a-fA-F]{24}$");
//
//                FindIterable<Document> matched;
//                if (looksLikeObjectId) {
//                    try {
//                        matched = coll.find(Filters.eq("_id", new ObjectId(resolvedId))).limit(1);
//                    } catch (Exception e) {
//                        matched = coll.find(Filters.eq("id", resolvedId)).limit(1);
//                    }
//                } else {
//                    matched = coll.find(Filters.eq("id", resolvedId)).limit(1);
//                }
//
//                for (Document d : matched) matchedList.add(d);
//
//                FindIterable<Document> others;
//                if (looksLikeObjectId) {
//                    try {
//                        others = coll.find(Filters.not(Filters.eq("_id", new ObjectId(resolvedId))))
//                                .sort(new Document("_id", -1))
//                                .limit(maxDocs - matchedList.size());
//                    } catch (Exception e) {
//                        others = coll.find(Filters.not(Filters.eq("id", resolvedId)))
//                                .sort(new Document("_id", -1))
//                                .limit(maxDocs - matchedList.size());
//                    }
//                } else {
//                    others = coll.find(Filters.not(Filters.eq("id", resolvedId)))
//                            .sort(new Document("_id", -1))
//                            .limit(maxDocs - matchedList.size());
//                }
//
//                List<Document> temp = new ArrayList<>();
//                for (Document d : others) temp.add(d);
//                Collections.reverse(temp); // latest at bottom
//                otherList.addAll(temp);
//
//            } else {
//
//                FindIterable<Document> docs = coll.find()
//                        .sort(new Document("_id", -1))
//                        .limit(maxDocs);
//
//                List<Document> temp = new ArrayList<>();
//                for (Document d : docs) temp.add(d);
//
//                Collections.reverse(temp); // latest at bottom
//                otherList.addAll(temp);
//            }
//
//            List<Document> list = new ArrayList<>(otherList);
//            for (Document d : matchedList) list.add(d);
//
//            if (list.isEmpty()) {
//                current.warning("⚠️ No documents found.");
//                return;
//            }
//
//            Set<String> allKeys = new LinkedHashSet<>();
//            for (Document d : list) allKeys.addAll(d.keySet());
//
//            StringBuilder html = new StringBuilder();
//            html.append("<div style='font-family:Arial,Helvetica,sans-serif;font-size:12px;'>");
//
//            html.append("<style>")
//                .append("table.dbsnap{border-collapse:collapse;width:100%;}")
//                .append("table.dbsnap th{background:#efefef;padding:8px;text-align:left;")
//                .append("vertical-align:top;white-space:nowrap;word-wrap:normal;}")
//                .append("table.dbsnap td{padding:8px;vertical-align:top;white-space:normal;")
//                .append("word-wrap:break-word;max-width:350px;}")
//                .append("table.dbsnap tr.highlight{background:#ccffcc;font-weight:bold;}")
//                .append("</style>");
//
//            html.append("<table class='dbsnap' border='1' cellpadding='0' cellspacing='0'>");
//
//            html.append("<thead><tr>");
//            for (String key : allKeys) {
//                html.append("<th>").append(escapeHtml(key)).append("</th>");
//            }
//            html.append("</tr></thead>");
//
//            html.append("<tbody>");
//            for (Document doc : list) {
//
//                String apiIdValue = null;
//                if (doc.containsKey("id")) {
//                    apiIdValue = normalizeValue(doc.get("id"));
//                } else if (doc.containsKey("_id")) {
//                    apiIdValue = normalizeValue(doc.get("_id"));
//                }
//
//                boolean highlight = resolvedId != null && resolvedId.equals(apiIdValue);
//                html.append(highlight ? "<tr class='highlight'>" : "<tr>");
//
//                for (String key : allKeys) {
//                    Object val = doc.getOrDefault(key, "");
//                    html.append("<td>").append(escapeHtml(dbSnapshotValue(val))).append("</td>");
//                }
//                html.append("</tr>");
//            }
//
//            html.append("</tbody></table></div>");
//
//            current.info("🗄️ DB Snapshot:");
//            current.info(html.toString());
//
//        } catch (Exception e) {
//            current.warning("❌ DB snapshot error: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }

    

    // ---------------- step implementations ----------------

    @Given("I generate request body using {string}")
    public void i_generate_request_body_using_method(String methodName) {
        switch (methodName) {
            case "generateApplication":
                requestBody = DataCreate.generateApplicationJson();
                break;
            case "generateApplicationPermission":
                requestBody = DataCreate.generateApplicationPermissionJson();
                break;
            case "generateApplicationRepeaters":
                requestBody = DataCreate.generateApplicationRepeatersJson();
                break;
            case "generateDataSourcePropertyValues":
                requestBody = DataCreate.generateDataSourcePropertyValuesJson();
                break;
            case "generateFormCollaborators":
                requestBody = DataCreate.generateFormCollaboratorsJson();
                break;
            case "generateFormGuidance":
                requestBody = DataCreate.generateFormGuidanceJson();
                break;
            case "generateFormHistoricalValue":
                requestBody = DataCreate.generateFormHistoricalValueJson();
                break;
            case "generateFormUserDetails":
                requestBody = DataCreate.generateFormUserDetailsJson();
                break;
            case "generateFormValue":
                requestBody = DataCreate.generateFormValueJson();
                break;
            case "generateFormulaValue":
                requestBody = DataCreate.generateFormulaValueJson();
                break;
            case "generateNodePropertyValue":
                requestBody = DataCreate.generateNodePropertyValueJson();
                break;
            case "generateNotification":
                requestBody = DataCreate.generateNotificationJson();
                break;
            case "generateSession":
                requestBody = DataCreate.generateSessionJson();
                break;
            case "generateSocialShareInvite":
                requestBody = DataCreate.generateSocialShareInviteJson();
                break;
            case "generateSolutionDomainEntityIdReference":
                requestBody = DataCreate.generateSolutionDomainEntityIdReferenceJson();
                break;
            case "generateTapAction":
                requestBody = DataCreate.generateTapActionJson();
                break;
            case "generateWorkflowInvites":
                requestBody = DataCreate.generateWorkflowInviteJson();
                break;
             
                
            default:
                throw new RuntimeException("Unknown JSON generator: " + methodName);
        }
    }

    @When("^I send a \"([^\"]*)\" request to endpoint \"([^\"]*)\"(?: with id \"([^\"]*)\")?$")
    public void i_send_request_to_endpoint(String httpMethod, String endpoint, String ID) {

        // treat explicit "AUTO" same as omitted -> use savedId
        if ("AUTO".equalsIgnoreCase(ID)) {
            ID = null;
        }

        // Methods that require an ID if not provided
        boolean methodNeedsIdIfMissing = httpMethod.equalsIgnoreCase("PUT")
                || httpMethod.equalsIgnoreCase("PATCH")
                || httpMethod.equalsIgnoreCase("DELETE")
                || (httpMethod.equalsIgnoreCase("GETWITHID"));

        // If caller didn't provide ID but method needs it, use savedId
        if ((ID == null || ID.isEmpty()) && methodNeedsIdIfMissing) {
            String threadSaved = getSavedId();
            if (threadSaved == null || threadSaved.isEmpty()) {
                throw new RuntimeException("No ID provided and no saved ID available. Run a POST first or provide id in the step.");
            }
            ID = threadSaved;
        }

        // Build final endpoint (append ID only if we have one)
        String finalEndpoint = (ID == null || ID.isEmpty()) ? endpoint : endpoint + "/" + ID;

        switch (httpMethod.toUpperCase()) {
            case "POST":
                response = Helper.Post(endpoint, requestBody); // POST usually hits the collection endpoint
                // try to auto-save ID from response
                saveIdFromResponse(response);
                logToExtent("POST with EndPoint " + finalEndpoint, requestBody, response);
                break;

            case "PUT":
                response = Helper.Put(finalEndpoint, requestBody, ID);
                logToExtent("PUT with EndPoint " + finalEndpoint, requestBody, response);
                break;

            case "PATCH":
                response = Helper.Patch(finalEndpoint, requestBody, ID);
                logToExtent("PATCH with EndPoint " + finalEndpoint, requestBody, response);
                break;

            case "DELETE":
                response = Helper.Delete(finalEndpoint, ID);
                logToExtent("Delete with EndPoint " + finalEndpoint, requestBody, response);
                break;

            case "GETALL":
                response = Helper.GetAll(endpoint);
                logToExtent("GET All with EndPoint " + finalEndpoint, requestBody, response);
                break; // avoid fall-through

            case "GETWITHID":
                response = Helper.GetwithID(finalEndpoint, ID);
                logToExtent("GET with ID with EndPoint " + finalEndpoint, requestBody, response);
                break;

            default:
                throw new IllegalArgumentException("Invalid HTTP method : " + httpMethod);
        }

//        System.out.println("Final Endpoint Hit: " + finalEndpoint);
        System.out.println("Response: " + (response != null ? response.asString() : "null"));
        System.out.println("Stored Id: " + getSavedId());
    }

    @Then("I capture DB snapshot for collection {string}")
    public void formGuidance(String collectionName) {
        // pass explicit saved id from ThreadLocal (may be null)
    	
    	if (response.getStatusCode()==201 || response.getStatusCode() == 200) {
        captureDbSnapshot(getSavedId(), "After API Call", collectionName);
    	}
    }

    @Then("The response status code should be {int}")
    public void the_response_status_code_should_be(Integer statusCode) {
        assertEquals("Unexpected status code. Response: " + response.getBody().asString(), statusCode.intValue(),
                response.getStatusCode());
    }

    @Then("The response should contain {string}")
    public void the_response_should_contain(String key) {
        String resp = response.getBody().asString();
        assertTrue("Response does not contain key: " + key + ". Response: " + resp, resp.contains(key));
    }
    
    @Then("Validate API DB for db {string} collection {string} excludingEverywhere {string} excludeFromRequest {string}")
    public void validate_api_db_with_excludes_and_fail(String dbName,
                                                       String collectionName,
                                                       String excludingEverywhereCsv,
                                                       String excludeFromRequestCsv) throws Exception {
        ExtentTest current = ExtentCucumberListener.getCurrentScenario();

        if (this.requestBody == null) throw new IllegalStateException("requestBody is null - run generator before validation.");
        if (this.response == null) throw new IllegalStateException("response is null - run API call before validation.");

        // parse CSV -> arrays
        String[] globalExcludes = parseCsvToArray(excludingEverywhereCsv);
        String[] requestExcludes = parseCsvToArray(excludeFromRequestCsv);

        if (current != null) {
            current.info("Validate API vs DB for db='" + dbName + "' collection='" + collectionName + "'");
            current.info("Global excludes: " + Arrays.toString(globalExcludes));
            current.info("Request-only excludes: " + Arrays.toString(requestExcludes));
        }

        String reqJson = this.requestBody;
        String respJson = this.response.getBody().asString();

        boolean ok = ApiDataValidator.validate(reqJson, respJson, dbName, collectionName, requestExcludes, globalExcludes);

        if (!ok) {
            throw new AssertionError("API ↔ DB validation failed — see Extent report for details.");
        }
    }

    // helper used by the step
    private static String[] parseCsvToArray(String csv) {
        if (csv == null) return new String[0];
        csv = csv.trim();
        if (csv.isEmpty() || csv.equalsIgnoreCase("none") || csv.equalsIgnoreCase("null") || csv.equals("-")) return new String[0];
        return Arrays.stream(csv.split(","))
                     .map(String::trim)
                     .filter(s -> !s.isEmpty())
                     .toArray(String[]::new);
    }


    // ---------- small helpers ----------
    /** Remove top-level keys from JSON string (non-destructive if parse fails) */
    private static String removeTopLevelKeysFromJson(String json, Set<String> keysToRemove) {
        if (json == null || json.isBlank() || keysToRemove == null || keysToRemove.isEmpty()) return json;
        try {
            JsonNode node = OM.readTree(json);
            if (!node.isObject()) return json;
            ObjectNode obj = (ObjectNode) node;
            for (String k : keysToRemove) obj.remove(k);
            return OM.writeValueAsString(obj);
        } catch (Exception e) {
            return json;
        }
    }

    // ----------------- small helpers -----------------

    private static Set<String> csvToSet(String csv) {
        Set<String> out = new LinkedHashSet<>();
        if (csv == null) return out;
        csv = csv.trim();
        if (csv.isEmpty() || csv.equalsIgnoreCase("none") || csv.equalsIgnoreCase("null") || csv.equals("-")) return out;
        for (String p : csv.split(",")) {
            String t = p.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    private static final ObjectMapper OM = new ObjectMapper();

    /**
     * Remove top-level keys listed in 'keysToRemove' from a JSON string.
     * If input is not a JSON object, returns original string.
     * (This intentionally removes keys only at the top level to match the validator's flattening.)
     */
    private static String removeKeysFromJson(String json, Set<String> keysToRemove) {
        if (json == null || json.isBlank() || keysToRemove == null || keysToRemove.isEmpty()) return json;
        try {
            JsonNode root = OM.readTree(json);
            if (!root.isObject()) return json;
            ObjectNode obj = (ObjectNode) root;
            for (String k : keysToRemove) {
                obj.remove(k);
            }
            return OM.writeValueAsString(obj);
        } catch (Exception e) {
            // if parsing fails, return original JSON (and let validator handle it)
            return json;
        }
    }

    // ---------------- helpers ----------------
    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String truncateIfNeeded(String s) {
        if (s == null) return s;
        if (s.length() <= MAX_LOG_BODY_LENGTH) return s;
        return s.substring(0, MAX_LOG_BODY_LENGTH) + "\n\n...[truncated, length=" + s.length() + "]";
    }

    private String tryPretty(String json) {
        if (isEmpty(json)) return json == null ? "" : json;
        try {
            ObjectMapper mapper = new ObjectMapper();
            Object obj = mapper.readValue(json, Object.class);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (Exception e) {
            return json;
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
    
    private static String normalizeValue(Object val) {
        if (val == null) return "";

        // If Mongo stored UUID as Binary subtype 4
        if (val instanceof org.bson.types.Binary) {
            org.bson.types.Binary bin = (org.bson.types.Binary) val;

            // Convert to UUID if subtype is 4 (standard UUID)
            if (bin.getType() == 4 && bin.getData().length == 16) {
                byte[] bytes = bin.getData();
                long msb = 0;
                long lsb = 0;

                for (int i = 0; i < 8; i++) {
                    msb = (msb << 8) | (bytes[i] & 0xff);
                }
                for (int i = 8; i < 16; i++) {
                    lsb = (lsb << 8) | (bytes[i] & 0xff);
                }

                return new java.util.UUID(msb, lsb).toString();
            }

            // fallback: Base64
            return java.util.Base64.getEncoder().encodeToString(bin.getData());
        }

        // Handle ObjectId
        if (val instanceof ObjectId) {
            return ((ObjectId) val).toHexString();
        }

        // Handle nested documents
        if (val instanceof Document) {
            return ((Document) val).toJson();
        }

        return val.toString();
    }



}

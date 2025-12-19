
//package validators;
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collection;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Set;
//import java.util.TreeSet;
//import java.util.LinkedHashSet;
//
//import org.bson.Document;
//import org.bson.types.ObjectId;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mongodb.client.MongoClient;
//import com.mongodb.client.MongoClients;
//import com.mongodb.client.MongoCollection;
//import com.mongodb.client.MongoDatabase;
//import com.aventstack.extentreports.ExtentTest;
//
//import reports.ExtentCucumberListener;
//
//public class ApiDataValidator {
//
//    private static final ObjectMapper MAPPER = new ObjectMapper();
//
//    // <-- EDIT THIS to match your environment
//    private static final String MONGO_URI = "mongodb://10.10.2.81:27017";
//
//    /**
//     * Validate request vs response vs DB document.
//     *
//     * @param requestJson     request body JSON (may be null or empty)
//     * @param responseJson    response body JSON (must include "id" or "_id" to auto-fetch DB doc)
//     * @param dbName          Mongo DB name
//     * @param collection      Mongo collection name
//     * @param excludeKeys     keys to ignore from request comparisons (String[]) - request-only excludes
//     * @param globalExcludes  keys to remove from request/response/DB for comparison but still show in HTML (String[])
//     * @return true if validation passes (no failing rows), false otherwise
//     */
//    public static boolean validate(String requestJson,
//                                   String responseJson,
//                                   String dbName,
//                                   String collection,
//                                   String[] excludeKeys,
//                                   String[] globalExcludes) {
//
//        ExtentTest test = ExtentCucumberListener.getCurrentScenario();
//
//        try {
//            // parse response to map and try to extract id
//            Map<String, Object> respMap = parseToMap(responseJson);
//
//            if (respMap == null || respMap.isEmpty()) {
//                if (test != null) test.warning("Response JSON is empty or not an object.");
//            }
//
//            // try extract id from response
//            Object extractedId = null;
//            if (respMap != null) {
//                if (respMap.containsKey("_id")) extractedId = respMap.get("_id");
//                else if (respMap.containsKey("id")) extractedId = respMap.get("id");
//            }
//
//            if (extractedId == null) {
//                if (test != null) test.fail("No 'id' or '_id' found in response. Cannot auto-fetch DB record.");
//                return false;
//            }
//
//            // build filter: prefer _id ObjectId, fallback to id field
//            Document filter;
//            try {
//                filter = new Document("_id", new ObjectId(extractedId.toString()));
//            } catch (Exception e) {
//                filter = new Document("id", extractedId.toString());
//            }
//
//            if (test != null) test.info("Auto Mongo filter: " + filter.toJson());
//
//            // parse request
//            Map<String, Object> reqMap = parseToMap(requestJson);
//
//            // fetch DB document
//            Document dbDoc = fetchMongo(dbName, collection, filter);
//
//            if (dbDoc == null) {
//                if (test != null) test.fail("No DB document found for filter: " + filter.toJson());
//                return false;
//            }
//
//            Map<String, Object> dbMap = parseToMap(dbDoc.toJson());
//
//            // Normalize globalExcludes into:
//            // - globalTop: top-level keys (lowercase)
//            // - globalExactPaths: exact nested dot-paths (lowercase)
//            Set<String> globalTop = new HashSet<>();
//            Set<String> globalExactPaths = new HashSet<>();
//            if (globalExcludes != null) {
//                for (String g : globalExcludes) {
//                    if (g == null) continue;
//                    String t = g.trim();
//                    if (t.isEmpty()) continue;
//                    String lower = t.toLowerCase(Locale.ROOT);
//                    if (lower.contains(".")) {
//                        // nested path
//                        globalExactPaths.add(lower);
//                    } else {
//                        globalTop.add(lower);
//                    }
//                }
//            }
//
//            // ---------- Prepare two parallel maps ----------
//            // display maps keep everything so excluded keys still appear in HTML
//            Map<String, Object> reqMapDisplay  = deepCopyMap(reqMap);
//            Map<String, Object> respMapDisplay = deepCopyMap(respMap);
//            Map<String, Object> dbMapDisplay   = deepCopyMap(dbMap);
//
//            // compare maps: deep-remove global excludes (top-level and nested) from these before flattening
//            Map<String, Object> reqMapCompare  = deepCopyMap(reqMap);
//            Map<String, Object> respMapCompare = deepCopyMap(respMap);
//            Map<String, Object> dbMapCompare   = deepCopyMap(dbMap);
//
//            if (!globalTop.isEmpty() || !globalExactPaths.isEmpty()) {
//                // remove top-level entries
//                deepRemoveKeysFromMap(reqMapCompare, globalTop);
//                deepRemoveKeysFromMap(respMapCompare, globalTop);
//                deepRemoveKeysFromMap(dbMapCompare, globalTop);
//
//                // remove nested exact paths
//                for (String path : globalExactPaths) {
//                    removeNestedPathFromMap(reqMapCompare, path);
//                    removeNestedPathFromMap(respMapCompare, path);
//                    removeNestedPathFromMap(dbMapCompare, path);
//                }
//            }
//
//            // flatten all maps (display and compare)
//            Map<String, String> reqFlatDisplay  = flatten(reqMapDisplay);
//            Map<String, String> respFlatDisplay = flatten(respMapDisplay);
//            Map<String, String> dbFlatDisplay   = flatten(dbMapDisplay);
//
//            Map<String, String> reqFlatCompare  = flatten(reqMapCompare);
//            Map<String, String> respFlatCompare = flatten(respMapCompare);
//            Map<String, String> dbFlatCompare   = flatten(dbMapCompare);
//
//            // prepare request-only exclude set (normalize excludes to same normalized key names)
//            Set<String> requestExcludeSet = new HashSet<>();
//            if (excludeKeys != null) {
//                for (String k : excludeKeys) {
//                    if (k != null && !k.trim().isEmpty()) {
//                        String nk = normalizeDisplayKey(k.trim());
//                        if (nk != null && !nk.isEmpty()) requestExcludeSet.add(nk);
//                    }
//                }
//            }
//
//            // ----------------- KEY ORDERING: DB first, then response-only, then request-only -----------------
//            LinkedHashSet<String> allKeysNorm = new LinkedHashSet<>();
//            // add DB keys in DB order
//            if (dbFlatDisplay != null && !dbFlatDisplay.isEmpty()) {
//                for (String k : dbFlatDisplay.keySet()) allKeysNorm.add(normalizeDisplayKey(k));
//            }
//            // add response keys (only those not already present), preserving response order
//            if (respFlatDisplay != null && !respFlatDisplay.isEmpty()) {
//                for (String k : respFlatDisplay.keySet()) {
//                    String nk = normalizeDisplayKey(k);
//                    if (!allKeysNorm.contains(nk)) allKeysNorm.add(nk);
//                }
//            }
//            // add request keys last (only those not already present)
//            if (reqFlatDisplay != null && !reqFlatDisplay.isEmpty()) {
//                for (String k : reqFlatDisplay.keySet()) {
//                    String nk = normalizeDisplayKey(k);
//                    if (!allKeysNorm.contains(nk)) allKeysNorm.add(nk);
//                }
//            }
//            // -----------------------------------------------------------------------------------------------
//
//            // Counters for summary
//            int totalRows = 0;
//            int passedRows = 0;
//            int failedRows = 0;
//
//            // build HTML table
//            StringBuilder html = new StringBuilder();
//            html.append("<div style='font-family:Arial,Helvetica,sans-serif;'>");
//
//            // Add info about excludes used (global excludes highlighted differently)
//            StringBuilder meta = new StringBuilder();
//            meta.append("<div style='font-size:12px;margin-bottom:6px;'>")
//                .append("<b>Excludes (request-only):</b> <span style='color:#1a73e8;'>")
//                .append(requestExcludeSet.isEmpty() ? "none" : escapeHtml(requestExcludeSet.toString()))
//                .append("</span>")
//                .append("&nbsp;&nbsp;")
//                .append("<b>Global excludes (removed from R/R/DB for comparison):</b> <span style='color:#ff8c00;'>")
//                .append((globalTop.isEmpty() && globalExactPaths.isEmpty()) ? "none"
//                        : escapeHtml(buildGlobalDisplay(globalTop, globalExactPaths)))
//                .append("</span>")
//                .append("</div>");
//            html.append(meta.toString());
//
//            // table header
//            html.append("<table border='1' style='border-collapse:collapse;width:100%;font-size:13px;'>");
//            html.append("<tr style='background:#f3f3f3;font-weight:bold;'>")
//                .append("<td style='padding:6px;'>Key</td>")
//                .append("<td style='padding:6px;'>Request</td>")
//                .append("<td style='padding:6px;'>Response</td>")
//                .append("<td style='padding:6px;'>DB</td>")
//                .append("<td style='padding:6px;'>Status</td>")
//                .append("</tr>");
//
//            // build rows for each normalized key (DB order -> resp -> req)
//            for (String keyNorm : allKeysNorm) {
//                totalRows++;
//
//                // fetch display values (prefer normalized name). returns "—" if absent
//                String rDisplay = resolveDisplayValue(reqFlatDisplay, keyNorm);
//                String sDisplay = resolveDisplayValue(respFlatDisplay, keyNorm);
//                String dDisplay = resolveDisplayValue(dbFlatDisplay, keyNorm);
//
//                // fetch compare values (may be null if key removed due to global exclude)
//                String rComp = resolveCompareValue(reqFlatCompare, keyNorm);
//                String sComp = resolveCompareValue(respFlatCompare, keyNorm);
//                String dComp = resolveCompareValue(dbFlatCompare, keyNorm);
//
//                // key-level flags
//                boolean excludedRequestOnly = requestExcludeSet.contains(keyNorm);
//                boolean excludedGlobal = isGlobalExcludedKeyByTopOrExact(keyNorm, globalTop, globalExactPaths);
//
//                // Comparison logic:
//                boolean eqReqResp;
//                boolean eqRespDb;
//                boolean eqReqDb;
//
//                if (excludedGlobal) {
//                    // treat as passed for comparison (excluded)
//                    eqReqResp = true;
//                    eqRespDb = true;
//                    eqReqDb = true;
//                } else {
//                    String rv = (rComp == null) ? "—" : rComp;
//                    String sv = (sComp == null) ? "—" : sComp;
//                    String dv = (dComp == null) ? "—" : dComp;
//
//                    eqReqResp = Objects.equals(rv, sv) || looseDateMatch(rv, sv) || normalizeIdEquality(rv, sv);
//                    eqRespDb  = Objects.equals(sv, dv) || looseDateMatch(sv, dv) || normalizeIdEquality(sv, dv);
//                    eqReqDb   = Objects.equals(rv, dv) || looseDateMatch(rv, dv) || normalizeIdEquality(rv, dv);
//                }
//
//                // Determine status (single column):
//                // - EXCL(ALL) => globally excluded
//                // - EXCL(REQ)-Pass => request-only excluded AND resp==db
//                // - FAIL => mismatch (and not excluded / or excludedRequestOnly but resp != db)
//                // - PASS => matches
//                String status;
//                if (excludedGlobal) {
//                    status = tdStatus("EXCL(ALL)");
//                } else if (excludedRequestOnly) {
//                    if (eqRespDb) status = tdStatus("EXCL(REQ)-PASS"); // <- changed label here
//                    else status = tdStatus("FAIL");
//                } else {
//                    if (eqReqResp && eqRespDb) status = tdStatus("PASS");
//                    else status = tdStatus("FAIL");
//                }
//
//                String statusPlain = stripTags(status);
//                boolean rowPass = "PASS".equals(statusPlain) || "EXCL(REQ)-PASS".equals(statusPlain) || "EXCL(ALL)".equals(statusPlain);
//                if (rowPass) passedRows++; else failedRows++;
//
//                // ROW COLOR: keep subtle background for row depending on status
//                String rowStyle;
//                if ("EXCL(ALL)".equals(statusPlain)) {
//                    rowStyle = "background-color:#fff4e5;"; // pale orange
//                } else if ("EXCL(REQ)-PASS".equals(statusPlain)) {
//                    rowStyle = "background-color:#eef7ff;"; // light blue
//                } else if ("PASS".equals(statusPlain)) {
//                    rowStyle = "background-color:#e9f7ec;"; // light green
//                } else {
//                    rowStyle = "background-color:#ffeaea;"; // light red
//                }
//
//                // Cell coloring logic (request cell slightly different if excluded)
//                String reqCellBg = null;
//                String respCellBg = null;
//                String dbCellBg = null;
//
//                if (excludedGlobal) {
//                    reqCellBg = respCellBg = dbCellBg = "#fff4e5";
//                } else if (excludedRequestOnly) {
//                    reqCellBg = "#f0fff0";
//                    if (eqRespDb) respCellBg = dbCellBg = "#d9e8ff";
//                    else respCellBg = dbCellBg = "#ffeaea";
//                } else {
//                    respCellBg = (eqReqResp ? "#e9f7ec" : "#ffeaea");
//                    dbCellBg   = (eqRespDb  ? "#e9f7ec" : "#ffeaea");
//                }
//
//                // Display markers
//                String reqLabel = rDisplay;
//                if (excludedGlobal) reqLabel = rDisplay + " (EXCL ALL)";
//                else if (excludedRequestOnly) reqLabel = rDisplay + " (EXCL REQ)";
//
//                html.append("<tr style='" + rowStyle + "'>")
//                        .append(tdStyled(keyNorm, null))
//                        .append(tdStyled(reqLabel, reqCellBg))
//                        .append(tdStyled(sDisplay, respCellBg))
//                        .append(tdStyled(dDisplay, dbCellBg))
//                        .append(status) // already contains td with styles
//                        .append("</tr>");
//            }
//
//            html.append("</table>");
//            html.append("</div>");
//
//            // Build summary box to prepend
//            StringBuilder summary = new StringBuilder();
//            summary.append("<div style='font-family:Arial,Helvetica,sans-serif;margin-bottom:8px;'>");
//            summary.append("<b>Validation Summary:</b> &nbsp; ");
//            summary.append("Total keys: <b>").append(totalRows).append("</b> &nbsp; | &nbsp; ");
//            summary.append("<span style='color:green;font-weight:bold;'>Passed rows: ").append(passedRows).append("</span> &nbsp; | &nbsp; ");
//            summary.append("<span style='color:red;font-weight:bold;'>Failed rows: ").append(failedRows).append("</span>");
//            summary.append("</div>");
//
//            String finalHtml = summary.toString() + html.toString();
//
//            if (test != null) {
//                if (failedRows == 0) test.pass("MongoDB Validation PASSED ✔<br>" + finalHtml);
//                else test.fail("MongoDB Validation FAILED ✘<br>" + finalHtml);
//            }
//
//            return failedRows == 0;
//
//        } catch (Exception ex) {
//            ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//            if (t != null) t.fail("Validator error: " + ex.getMessage());
//            ex.printStackTrace();
//            return false;
//        }
//    }
//
//    // ---------------- Helper methods ----------------
//
//    private static Map<String, Object> parseToMap(String json) {
//        if (json == null || json.isBlank()) return new HashMap<>();
//        try {
//            return MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
//        } catch (Exception e) {
//            Map<String, Object> wrap = new HashMap<>();
//            wrap.put("value", json);
//            return wrap;
//        }
//    }
//
//    @SuppressWarnings("unchecked")
//    private static Map<String, String> flatten(Map<String, Object> map) {
//        Map<String, String> out = new LinkedHashMap<>();
//        if (map == null) return out;
//        flattenRec("", map, out);
//        return out;
//    }
//
//    @SuppressWarnings("unchecked")
//    private static void flattenRec(String prefix, Object current, Map<String, String> out) {
//        if (current == null) {
//            out.put(normalizeKey(prefix), "null");
//            return;
//        }
//
//        if (current instanceof Map) {
//            Map<String, Object> m = (Map<String, Object>) current;
//            for (Map.Entry<String, Object> e : m.entrySet()) {
//                String key = (prefix == null || prefix.isEmpty()) ? e.getKey() : prefix + "." + e.getKey();
//                flattenRec(key, e.getValue(), out);
//            }
//            return;
//        }
//
//        if (current instanceof Collection) {
//            try {
//                out.put(normalizeKey(prefix), MAPPER.writeValueAsString(current));
//            } catch (Exception ex) {
//                out.put(normalizeKey(prefix), current.toString());
//            }
//            return;
//        }
//
//        if (current instanceof Document) {
//            try {
//                Document doc = (Document) current;
//                Map<String, Object> sub = new LinkedHashMap<>();
//                for (String k : doc.keySet()) sub.put(k, doc.get(k));
//                flattenRec(prefix, sub, out);
//            } catch (Exception ex) {
//                out.put(normalizeKey(prefix), current.toString());
//            }
//            return;
//        }
//
//        // primitive or ObjectId etc.
//        String normalizedKey = normalizeKey(prefix);
//        String valueStr = safeToString(current);
//
//        // Map DB _id / _id.$oid -> id (for comparison/display)
//        if (prefix.equals("_id") || prefix.endsWith("._id")) {
//            out.put("id", valueStr);
//            out.put(normalizedKey, valueStr);
//            return;
//        }
//        if (prefix.endsWith(".$oid")) {
//            String base = prefix.substring(0, prefix.length() - ".$oid".length());
//            String baseNormalized = normalizeKey(base);
//            out.put("id", valueStr);
//            out.put(baseNormalized, valueStr);
//            out.put(normalizedKey, valueStr);
//            return;
//        }
//
//        // Map ....$date -> baseKey
//        if (prefix.endsWith(".$date")) {
//            String baseKey = prefix.substring(0, prefix.length() - ".$date".length());
//            out.put(baseKey, valueStr);
//            out.put(normalizedKey, valueStr);
//            return;
//        }
//        if (prefix.contains(".$date")) {
//            String baseKey = prefix.replaceAll("\\.\\$date.*$", "");
//            out.put(baseKey, valueStr);
//            out.put(normalizedKey, valueStr);
//            return;
//        }
//
//        out.put(normalizedKey, valueStr);
//    }
//
//    /**
//     * Loose date matching heuristic:
//     * - If both strings are equal -> true
//     * - If both contain "T" -> compare prefix before '.' (ignore millis)
//     */
//    private static boolean looseDateMatch(String a, String b) {
//        if (a == null || b == null) return false;
//        if (a.equals(b)) return true;
//        String an = a.replaceAll("[\"']", "").trim();
//        String bn = b.replaceAll("[\"']", "").trim();
//        if (an.contains("T") && bn.contains("T")) {
//            String ap = an.split("\\.")[0];
//            String bp = bn.split("\\.")[0];
//            return ap.equals(bp);
//        }
//        return false;
//    }
//
//    /**
//     * If one of the values is an id-like and the other is an ObjectId hex -> compare hexs
//     */
//    private static boolean normalizeIdEquality(String a, String b) {
//        if (a == null || b == null) return false;
//        String aa = a.replaceAll("[\"'\\{\\}\\s]", "").trim();
//        String bb = b.replaceAll("[\"'\\{\\}\\s]", "").trim();
//        // if either is 24-hex and other equals -> true
//        if (aa.matches("^[0-9a-fA-F]{24}$") && bb.equalsIgnoreCase(aa)) return true;
//        if (bb.matches("^[0-9a-fA-F]{24}$") && aa.equalsIgnoreCase(bb)) return true;
//        if (aa.contains("$oid") && aa.contains(bb)) return true;
//        if (bb.contains("$oid") && bb.contains(aa)) return true;
//        return false;
//    }
//
//    private static String normalizeKey(String prefix) {
//        if (prefix == null) return "";
//        if (prefix.startsWith(".")) prefix = prefix.substring(1);
//        return prefix;
//    }
//
//    private static String safeToString(Object v) {
//        if (v == null) return "null";
//        if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
//        try {
//            if (v instanceof ObjectId) return ((ObjectId) v).toHexString();
//            if (v instanceof Document) {
//                Document doc = (Document) v;
//                Map<String, Object> map = new LinkedHashMap<>();
//                for (String k : doc.keySet()) map.put(k, doc.get(k));
//                return MAPPER.writeValueAsString(map);
//            }
//            return MAPPER.writeValueAsString(v);
//        } catch (Exception e) {
//            return v.toString();
//        }
//    }
//
//    private static Document fetchMongo(String dbName, String collName, Document filter) {
//        try (MongoClient client = MongoClients.create(MONGO_URI)) {
//            MongoDatabase db = client.getDatabase(dbName);
//            MongoCollection<Document> coll = db.getCollection(collName);
//            return coll.find(filter).first();
//        } catch (Exception e) {
//            ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//            if (t != null) t.warning("Mongo fetch error: " + e.getMessage());
//            return null;
//        }
//    }
//
//    /**
//     * Deep-copy map (simple) — used to preserve original for display vs compare.
//     */
//    @SuppressWarnings("unchecked")
//    private static Map<String, Object> deepCopyMap(Map<String, Object> src) {
//        if (src == null) return new LinkedHashMap<>();
//        Map<String, Object> out = new LinkedHashMap<>();
//        for (Map.Entry<String, Object> e : src.entrySet()) {
//            Object v = e.getValue();
//            if (v instanceof Map) out.put(e.getKey(), deepCopyMap((Map<String, Object>) v));
//            else out.put(e.getKey(), v);
//        }
//        return out;
//    }
//
//    /**
//     * Determine whether a flattened key belongs to a global-excluded top-level field OR exact path.
//     */
//    private static boolean isGlobalExcludedKeyByTopOrExact(String flattenedKey, Set<String> globalTop, Set<String> globalExactPaths) {
//        if (flattenedKey == null || flattenedKey.isEmpty()) return false;
//        String keyNorm = flattenedKey.toLowerCase(Locale.ROOT);
//        // check exact path match
//        if (globalExactPaths != null && globalExactPaths.contains(keyNorm)) return true;
//        // check top-level
//        String top = keyNorm.split("\\.")[0];
//        if (globalTop != null && globalTop.contains(top)) return true;
//        return false;
//    }
//
//    /**
//     * Deep-remove keys (case-insensitive) from a Map structure.
//     * Works recursively: for nested Map values and lists of maps.
//     * This removes top-level keys listed in 'keysLower'.
//     */
//    @SuppressWarnings("unchecked")
//    private static void deepRemoveKeysFromMap(Map<String, Object> map, Set<String> keysLower) {
//        if (map == null || map.isEmpty() || keysLower == null || keysLower.isEmpty()) return;
//
//        // Collect keys to remove first to avoid concurrent modification
//        List<String> toRemove = new ArrayList<>();
//        for (String k : map.keySet()) {
//            if (k == null) continue;
//            if (keysLower.contains(k.toLowerCase(Locale.ROOT))) toRemove.add(k);
//        }
//        for (String rem : toRemove) map.remove(rem);
//
//        // Recurse into remaining keys
//        for (Map.Entry<String, Object> e : new ArrayList<>(map.entrySet())) {
//            Object val = e.getValue();
//            if (val instanceof Map) {
//                deepRemoveKeysFromMap((Map<String, Object>) val, keysLower);
//            } else if (val instanceof Collection) {
//                for (Object item : (Collection<?>) val) {
//                    if (item instanceof Map) deepRemoveKeysFromMap((Map<String, Object>) item, keysLower);
//                }
//            } else if (val instanceof Document) {
//                Document doc = (Document) val;
//                Map<String, Object> sub = new LinkedHashMap<>();
//                for (String subKey : doc.keySet()) sub.put(subKey, doc.get(subKey));
//                deepRemoveKeysFromMap(sub, keysLower);
//                map.put(e.getKey(), sub);
//            }
//        }
//    }
//
//    /**
//     * Remove a nested dot-path (case-insensitive) from a Map.
//     * Example: path="_links.chatChannel.href" will remove map._links -> map._links.chatChannel -> .href entry
//     */
//    @SuppressWarnings("unchecked")
//    private static void removeNestedPathFromMap(Map<String, Object> map, String pathLower) {
//        if (map == null || pathLower == null || pathLower.isEmpty()) return;
//        String[] parts = pathLower.split("\\.");
//        removeNestedPathRec(map, parts, 0);
//    }
//
//    @SuppressWarnings("unchecked")
//    private static boolean removeNestedPathRec(Map<String, Object> current, String[] parts, int idx) {
//        if (current == null) return false;
//        String targetKey = parts[idx];
//        // find a matching key in current ignoring case
//        String foundKey = null;
//        for (String k : new ArrayList<>(current.keySet())) {
//            if (k != null && k.toLowerCase(Locale.ROOT).equals(targetKey)) {
//                foundKey = k;
//                break;
//            }
//        }
//        if (foundKey == null) {
//            return false; // path not present
//        }
//        if (idx == parts.length - 1) {
//            // remove this key
//            current.remove(foundKey);
//            return true;
//        } else {
//            Object next = current.get(foundKey);
//            if (next instanceof Map) {
//                boolean removed = removeNestedPathRec((Map<String, Object>) next, parts, idx + 1);
//                return removed;
//            } else if (next instanceof Collection) {
//                boolean anyRemoved = false;
//                for (Object item : (Collection<?>) next) {
//                    if (item instanceof Map) {
//                        boolean rem = removeNestedPathRec((Map<String, Object>) item, parts, idx + 1);
//                        anyRemoved = anyRemoved || rem;
//                    }
//                }
//                return anyRemoved;
//            } else if (next instanceof Document) {
//                Document doc = (Document) next;
//                Map<String, Object> sub = new LinkedHashMap<>();
//                for (String sk : doc.keySet()) sub.put(sk, doc.get(sk));
//                boolean rem = removeNestedPathRec(sub, parts, idx + 1);
//                if (rem) current.put(foundKey, sub);
//                return rem;
//            } else {
//                return false;
//            }
//        }
//    }
//
//    // ----------------- Helpers for key normalization and value resolution -----------------
//
//    private static String buildGlobalDisplay(Set<String> top, Set<String> exact) {
//        StringBuilder sb = new StringBuilder();
//        if (!top.isEmpty()) sb.append(top.toString());
//        if (!exact.isEmpty()) {
//            if (sb.length() > 0) sb.append(", ");
//            sb.append(exact.toString());
//        }
//        return sb.toString();
//    }
//
//    /**
//     * Normalize display key so _id/_id.$oid/id all map to "id", and keys with .$date strip the .$date suffix.
//     */
//    private static String normalizeDisplayKey(String key) {
//        if (key == null) return null;
//        String k = key;
//        if (k.startsWith(".")) k = k.substring(1);
//        k = k.trim();
//
//        // direct id forms
//        if (k.equals("_id") || k.equals("id") || k.equals("_id.$oid")) return "id";
//        if (k.endsWith("._id")) return "id";
//        if (k.endsWith("._id.$oid")) return "id";
//        if (k.endsWith(".$oid")) {
//            int idx = k.indexOf(".$oid");
//            if (idx > 0) return k.substring(0, idx);
//            return "id";
//        }
//
//        // date forms
//        if (k.endsWith(".$date")) return k.substring(0, k.length() - ".$date".length());
//        if (k.contains(".$date")) return k.replaceAll("\\.\\$date.*$", "");
//
//        return k;
//    }
//
//    /**
//     * Resolve a display value for a normalized key from a flattened map that may contain multiple variants.
//     * - if map contains normalized key -> return it
//     * - if normalized key is "id" try variants: id, _id, _id.$oid
//     * - if normalized key base has .$date variant try those
//     * - fallback "—"
//     */
//    private static String resolveDisplayValue(Map<String, String> flatDisplay, String normalizedKey) {
//        if (flatDisplay == null) return "—";
//        if (normalizedKey == null) return "—";
//
//        // direct
//        if (flatDisplay.containsKey(normalizedKey)) return flatDisplay.get(normalizedKey);
//
//        if ("id".equals(normalizedKey)) {
//            if (flatDisplay.containsKey("id")) return flatDisplay.get("id");
//            if (flatDisplay.containsKey("_id")) return flatDisplay.get("_id");
//            if (flatDisplay.containsKey("_id.$oid")) return flatDisplay.get("_id.$oid");
//            for (String k : flatDisplay.keySet()) {
//                if (k.endsWith(".$oid")) return flatDisplay.get(k);
//            }
//            for (String k : flatDisplay.keySet()) {
//                if (k.endsWith("._id")) return flatDisplay.get(k);
//            }
//        }
//
//        if (flatDisplay.containsKey(normalizedKey + ".$date")) return flatDisplay.get(normalizedKey + ".$date");
//        if (flatDisplay.containsKey(normalizedKey + ".$date.$numberLong")) return flatDisplay.get(normalizedKey + ".$date.$numberLong");
//
//        for (String k : flatDisplay.keySet()) {
//            if (k.startsWith(normalizedKey + ".")) return flatDisplay.get(k);
//        }
//
//        return "—";
//    }
//
//    /**
//     * Resolve compare value (for comparison maps). Returns null when key was removed (global exclude).
//     */
//    private static String resolveCompareValue(Map<String, String> flatCompare, String normalizedKey) {
//        if (flatCompare == null) return null;
//        if (normalizedKey == null) return null;
//
//        if (flatCompare.containsKey(normalizedKey)) return flatCompare.get(normalizedKey);
//
//        if ("id".equals(normalizedKey)) {
//            if (flatCompare.containsKey("id")) return flatCompare.get("id");
//            if (flatCompare.containsKey("_id")) return flatCompare.get("_id");
//            if (flatCompare.containsKey("_id.$oid")) return flatCompare.get("_id.$oid");
//            for (String k : flatCompare.keySet()) {
//                if (k.endsWith(".$oid")) return flatCompare.get(k);
//            }
//        }
//
//        if (flatCompare.containsKey(normalizedKey + ".$date")) return flatCompare.get(normalizedKey + ".$date");
//        if (flatCompare.containsKey(normalizedKey + ".$date.$numberLong")) return flatCompare.get(normalizedKey + ".$date.$numberLong");
//
//        for (String k : flatCompare.keySet()) {
//            if (k.startsWith(normalizedKey + ".")) return flatCompare.get(k);
//        }
//
//        return null;
//    }
//
//    // HTML helpers for Extent table
//    private static String tdStyled(String text, String bgColor) {
//        if (text == null) text = "null";
//        String style = "padding:6px;vertical-align:top;white-space:pre-wrap;word-break:break-word;max-width:320px;";
//        if (bgColor != null && !bgColor.isEmpty()) style += "background:" + bgColor + ";";
//        return "<td style='" + style + "'>" + escapeHtml(text) + "</td>";
//    }
//
//    /**
//     * Return a TD element for status with background + bold (Option B3)
//     */
//    private static String tdStatus(String status) {
//        if (status == null) status = "";
//        String s = status.trim();
//        String style;
//        switch (s) {
//            case "PASS":
//                style = "background:#e9f7ec;color:green;font-weight:bold;padding:6px;vertical-align:middle;text-align:center;";
//                break;
//            case "FAIL":
//                style = "background:#ffeaea;color:red;font-weight:bold;padding:6px;vertical-align:middle;text-align:center;";
//                break;
//            case "EXCL(REQ)-Pass":
//                style = "background:#d9e8ff;color:#1a73e8;font-weight:bold;padding:6px;vertical-align:middle;text-align:center;";
//                break;
//            case "EXCL(ALL)":
//                style = "background:#fff4e5;color:#a66a00;font-weight:bold;padding:6px;vertical-align:middle;text-align:center;";
//                break;
//            default:
//                style = "padding:6px;vertical-align:middle;text-align:center;";
//                break;
//        }
//        return "<td style='" + style + "'>" + escapeHtml(s) + "</td>";
//    }
//
//    /**
//     * Strip HTML tags if passed a TD string (to read plain status).
//     * Used to determine pass/fail counts.
//     */
//    private static String stripTags(String tdHtml) {
//        if (tdHtml == null) return "";
//        // quick extraction: remove <td ...> and </td>
//        String t = tdHtml.replaceAll("(?s)<td.*?>", "").replaceAll("</td>", "");
//        return t == null ? "" : t.trim();
//    }
//
//    private static String escapeHtml(String s) {
//        if (s == null) return "null";
//        return s.replace("&", "&amp;")
//                .replace("<", "&lt;")
//                .replace(">", "&gt;")
//                .replace("\"", "&quot;")
//                .replace("'", "&#39;");
//    }
//}

//Binary 

//package validators;
//
//import java.util.*;
//import java.util.Map.Entry;
//import java.util.Base64;
//import java.util.UUID;
//
//import org.bson.Document;
//import org.bson.types.Binary;
//import org.bson.types.ObjectId;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mongodb.client.*;
//
//import com.aventstack.extentreports.ExtentTest;
//import reports.ExtentCucumberListener;
//
///**
// * FINAL ENHANCED VALIDATOR
// * - UUID normalization (id, _id, parentApplicationId, repeaterGroupNodeId)
// * - Mongo Binary(UUID) + JSON $binary decoding
// * - Order-independent JSON normalization
// * - Global & request-only excludes visible
// * - Correct row coloring
// * - Summary integrated
// */
//public class ApiDataValidator {
//
//    private static final ObjectMapper M = new ObjectMapper();
//    private static final String MONGO_URI = "mongodb://10.10.2.81:27017";
//
//    // ───────────────────────── UUID HELPERS ─────────────────────────
//
//    private static String decodeMongoUUID(Binary bin) {
//        if (bin == null || bin.getType() != 4 || bin.getData().length != 16) return null;
//
//        byte[] b = bin.getData();
//        long msb = 0, lsb = 0;
//        for (int i = 0; i < 8; i++) msb = (msb << 8) | (b[i] & 0xff);
//        for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (b[i] & 0xff);
//
//        return new UUID(msb, lsb).toString();
//    }
//
//    private static String decodeJsonBinaryUUID(Map<String, Object> bin) {
//        try {
//            Object base64 = bin.get("base64");
//            Object sub = bin.get("subType");
//            if (base64 == null || !"04".equals(String.valueOf(sub))) return null;
//
//            byte[] bytes = Base64.getDecoder().decode(base64.toString());
//            if (bytes.length != 16) return null;
//
//            long msb = 0, lsb = 0;
//            for (int i = 0; i < 8; i++) msb = (msb << 8) | (bytes[i] & 0xff);
//            for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (bytes[i] & 0xff);
//
//            return new UUID(msb, lsb).toString();
//        } catch (Exception e) {
//            return null;
//        }
//    }
//
//    // ───────────────────────── JSON NORMALIZATION ─────────────────────────
//
//    @SuppressWarnings("unchecked")
//    private static Object normalizeJson(Object v) {
//
//        if (v instanceof Map) {
//            Map<String, Object> sorted = new TreeMap<>();
//            for (Entry<String, Object> e : ((Map<String, Object>) v).entrySet()) {
//                sorted.put(e.getKey(), normalizeJson(e.getValue()));
//            }
//            return sorted;
//        }
//
//        if (v instanceof List) {
//            List<Object> normalizedList = new ArrayList<>();
//
//            for (Object o : (List<?>) v) {
//                normalizedList.add(normalizeJson(o));
//            }
//
//            // 🔥 KEY FIX: sort list by stable JSON representation
//            normalizedList.sort(Comparator.comparing(o -> {
//                try {
//                    return M.writeValueAsString(o);
//                } catch (Exception e) {
//                    return String.valueOf(o);
//                }
//            }));
//
//            return normalizedList;
//        }
//
//        return v;
//    }
//
//
//    private static String normalizeValue(Object v) {
//        try {
//            return M.writeValueAsString(normalizeJson(v));
//        } catch (Exception e) {
//            return String.valueOf(v);
//        }
//    }
//
//    // ───────────────────────── SAFE STRING ─────────────────────────
//
//    private static String safe(Object v) {
//        if (v == null) return "";
//
//        if (v instanceof Binary) {
//            String uuid = decodeMongoUUID((Binary) v);
//            return uuid != null ? uuid : "";
//        }
//
//        if (v instanceof ObjectId)
//            return ((ObjectId) v).toHexString();
//
//        return normalizeValue(v);
//    }
//
//    // ───────────────────────── MAIN VALIDATOR ─────────────────────────
//
//    public static boolean validate(
//            String reqJson,
//            String respJson,
//            String dbName,
//            String collName,
//            String[] reqExcl,
//            String[] globalExcl) {
//
//        ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//
//        Map<String, Object> respMap = toMap(respJson);
//        Object extractedId = extractId(respMap);
//
//        if (extractedId == null) {
//            if (t != null) t.fail("❌ No id/_id found in response.");
//            return false;
//        }
//
//        Document dbDoc = fetch(dbName, collName, buildFilter(extractedId));
//        if (dbDoc == null) {
//            if (t != null) t.fail("❌ No DB record found for id=" + extractedId);
//            return false;
//        }
//
//        Map<String, String> req  = flatten(toMap(reqJson));
//        Map<String, String> resp = flatten(respMap);
//        Map<String, String> db   = flatten(toMap(dbDoc.toJson()));
//
//        Set<String> reqOnly = toSet(reqExcl);
//        Set<String> global  = toSet(globalExcl);
//
//        LinkedHashSet<String> keys = new LinkedHashSet<>();
//
//     // 1️⃣ DB order first
//     for (String k : db.keySet()) {
//         keys.add(k);
//     }
//
//     // 2️⃣ Response-only keys
//     for (String k : resp.keySet()) {
//         if (!keys.contains(k)) {
//             keys.add(k);
//         }
//     }
//
//     // 3️⃣ Request-only keys
//     for (String k : req.keySet()) {
//         if (!keys.contains(k)) {
//             keys.add(k);
//         }
//     }
//
//        int pass = 0, fail = 0;
//
//        StringBuilder table = new StringBuilder();
//        table.append("<table border='1' style='border-collapse:collapse;width:100%'>")
//             .append("<tr style='background:#ddd;font-weight:bold'>")
//             .append(th("Key")).append(th("Req")).append(th("Resp"))
//             .append(th("DB")).append(th("Status"))
//             .append("</tr>");
//
//        for (String k : keys) {
//
//            String r = req.get(k);
//            String s = resp.get(k);
//            String d = db.get(k);
//
//            String status;
//            String color;
//
//            if (global.contains(k)) {
//                status = "EXCL(ALL)";
//                color = "#fff6dd";
//                pass++;
//            }
//            else if (reqOnly.contains(k)) {
//                status = "EXCL(REQ)-PASS";
//                color = "#e0f0ff";
//                pass++;
//            }
//            else if (equalsSmart(r, s) && equalsSmart(s, d)) {
//                status = "PASS";
//                color = "#e8ffe8";
//                pass++;
//            }
//            else {
//                status = "FAIL";
//                color = "#ffe5e5";
//                fail++;
//            }
//
//            table.append("<tr style='background:")
//                 .append(color).append("'>")
//                 .append(td(k))
//                 .append(td(r))
//                 .append(td(s))
//                 .append(td(d))
//                 .append(tdStatus(status))
//                 .append("</tr>");
//        }
//
//        table.append("</table>");
//
//        String summary =
//            "<div style='font-size:14px;margin-bottom:8px'>" +
//            "<b>MongoDB Validation " +
//            (fail == 0 ? "<span style='color:green'>PASSED ✔</span>"
//                       : "<span style='color:red'>FAILED ✘</span>") +
//            "</b><br>" +
//            "Total Keys: <b>" + keys.size() + "</b> | " +
//            "<span style='color:green'><b>Passed:</b> " + pass + "</span> | " +
//            "<span style='color:red'><b>Failed:</b> " + fail + "</span><br>" +
//            "<b>Request-only excludes:</b> " + reqOnly + "<br>" +
//            "<b>Global excludes:</b> " + global +
//            "</div>";
//
//        String finalHtml = summary + table;
//
//        if (t != null) {
//            if (fail == 0) t.pass(finalHtml);
//            else t.fail(finalHtml);
//        }
//
//        return fail == 0;
//    }
//
//    // ───────────────────────── FLATTEN + KEY NORMALIZATION ─────────────────────────
//
//    private static Map<String, String> flatten(Map<String, Object> map) {
//        Map<String, String> out = new LinkedHashMap<>();
//        flattenRec("", map, out);
//        return out;
//    }
//
//    @SuppressWarnings("unchecked")
//    private static void flattenRec(String path, Object v, Map<String, String> out) {
//
//        if (v == null) return;
//
//        if (v instanceof Map) {
//            Map<String, Object> m = (Map<String, Object>) v;
//
//            if (m.containsKey("$binary")) {
//                String uuid = decodeJsonBinaryUUID((Map<String, Object>) m.get("$binary"));
//                if (uuid != null) {
//                    out.put(normalizeKey(path), uuid);
//                    return;
//                }
//            }
//
//            for (Entry<String, Object> e : m.entrySet()) {
//                String np = path.isEmpty() ? e.getKey() : path + "." + e.getKey();
//                flattenRec(np, e.getValue(), out);
//            }
//            return;
//        }
//
//        out.put(normalizeKey(path), safe(v));
//    }
//
//    private static String normalizeKey(String k) {
//        if (k == null) return "";
//        k = k.toLowerCase();
//
//        if (k.equals("id") || k.equals("_id") ||
//            k.endsWith(".$binary.base64") ||
//            k.endsWith(".$binary.subtype"))
//            return "id";
//        
//        if (k.endsWith(".$date"))
//            return k.substring(0, k.indexOf(".$date"));
//
//        return k;
//    }
//
//    // ───────────────────────── SMART COMPARISON ─────────────────────────
//
//    private static boolean equalsSmart(String a, String b) {
//        if (a == null || b == null) return false;
//
//        a = a.trim().replace("\"", "");
//        b = b.trim().replace("\"", "");
//
//        if (isUUID(a) && isUUID(b))
//            return a.equalsIgnoreCase(b);
//
//        if (looksLikeJson(a) && looksLikeJson(b)) {
//            try {
//                Object oa = normalizeJson(M.readValue(a, Object.class));
//                Object ob = normalizeJson(M.readValue(b, Object.class));
//                return oa.equals(ob);
//            } catch (Exception e) {
//                // fallback
//            }
//        }
//
//        return a.equals(b);
//    }
//
//    private static boolean looksLikeJson(String v) {
//        return (v.startsWith("{") && v.endsWith("}")) ||
//               (v.startsWith("[") && v.endsWith("]"));
//    }
//
//    private static boolean isUUID(String v) {
//        return v.matches(
//            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
//        );
//    }
//
//    // ───────────────────────── DB UTILS ─────────────────────────
//
//    private static Map<String, Object> toMap(String json) {
//        try {
//            return M.readValue(json, new TypeReference<Map<String, Object>>() {});
//        } catch (Exception e) {
//            return new LinkedHashMap<>();
//        }
//    }
//
//    private static Object extractId(Map<String, Object> m) {
//        return m.containsKey("id") ? m.get("id") : m.get("_id");
//    }
//
//    private static Document buildFilter(Object id) {
//        try {
//            UUID u = UUID.fromString(id.toString());
//            return new Document("_id", new Binary((byte) 4, uuidToBytes(u)));
//        } catch (Exception e) {
//            return new Document("id", id.toString());
//        }
//    }
//
//    private static byte[] uuidToBytes(UUID u) {
//        byte[] b = new byte[16];
//        long msb = u.getMostSignificantBits();
//        long lsb = u.getLeastSignificantBits();
//        for (int i = 0; i < 8; i++) b[i] = (byte) (msb >>> (8 * (7 - i)));
//        for (int i = 8; i < 16; i++) b[i] = (byte) (lsb >>> (8 * (7 - i)));
//        return b;
//    }
//
//    private static Document fetch(String db, String coll, Document f) {
//        try (MongoClient c = MongoClients.create(MONGO_URI)) {
//            return c.getDatabase(db).getCollection(coll).find(f).first();
//        }
//    }
//
//    private static Set<String> toSet(String[] a) {
//        Set<String> s = new HashSet<>();
//        if (a != null) for (String x : a) s.add(x.toLowerCase());
//        return s;
//    }
//
//    private static String th(String s) {
//        return "<th style='padding:5px'>" + s + "</th>";
//    }
//
//    private static String td(String s) {
//        if (s == null || s.trim().isEmpty()) {
//            return "<td style='padding:5px'>—</td>";
//        }
//
//        String v = s.trim();
//
//        // Always quote UUIDs (Req / Resp / DB)
//        if (isUUID(v)) {
//            v = "\"" + v + "\"";
//        }
//        // Quote JSON objects / arrays
//        else if (looksLikeJson(v) && !v.startsWith("\"")) {
//            v = "\"" + v + "\"";
//        }
//        // Quote normal strings (but not numbers / booleans)
//        else if (!v.startsWith("\"") &&
//                 !v.equalsIgnoreCase("true") &&
//                 !v.equalsIgnoreCase("false") &&
//                 !v.matches("-?\\d+(\\.\\d+)?")) {
//            v = "\"" + v + "\"";
//        }
//
//        return "<td style='padding:5px'>" + v + "</td>";
//    }
//    private static String tdStatus(String s) {
//        if (s == null || s.trim().isEmpty()) {
//            return "<td style='padding:5px'>—</td>";
//        }
//        return "<td style='padding:5px;font-weight:bold'>" + s + "</td>";
//    }
//
//}
//



package validators;

import java.util.*;
import java.util.Map.Entry;
import java.util.Base64;
import java.util.UUID;

import org.bson.Document;
import org.bson.types.Binary;
import org.bson.types.ObjectId;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.*;

import com.aventstack.extentreports.ExtentTest;
import reports.ExtentCucumberListener;

public class ApiDataValidator {

    private static final ObjectMapper M = new ObjectMapper();
    private static final String MONGO_URI = "mongodb://10.10.2.81:27017";

    // ───────────────────────── UUID DECODERS ─────────────────────────

    private static String decodeMongoUUID(Binary bin) {
        if (bin == null || bin.getType() != 4 || bin.getData().length != 16) return null;
        byte[] b = bin.getData();
        long msb = 0, lsb = 0;
        for (int i = 0; i < 8; i++) msb = (msb << 8) | (b[i] & 0xff);
        for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (b[i] & 0xff);
        return new UUID(msb, lsb).toString();
    }

    private static String decodeJsonBinaryUUID(Map<String, Object> bin) {
        try {
            if (!"04".equals(String.valueOf(bin.get("subType")))) return null;
            byte[] bytes = Base64.getDecoder().decode(bin.get("base64").toString());
            long msb = 0, lsb = 0;
            for (int i = 0; i < 8; i++) msb = (msb << 8) | (bytes[i] & 0xff);
            for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (bytes[i] & 0xff);
            return new UUID(msb, lsb).toString();
        } catch (Exception e) {
            return null;
        }
    }

    // ───────────────────────── JSON NORMALIZATION ─────────────────────────

    @SuppressWarnings("unchecked")
    private static Object normalizeJson(Object v) {
        if (v instanceof Map) {
            Map<String, Object> sorted = new TreeMap<>();
            for (Entry<String, Object> e : ((Map<String, Object>) v).entrySet()) {
                sorted.put(e.getKey(), normalizeJson(e.getValue()));
            }
            return sorted;
        }

        if (v instanceof List) {
            List<Object> list = new ArrayList<>();
            for (Object o : (List<?>) v) list.add(normalizeJson(o));
            list.sort(Comparator.comparing(o -> {
                try { return M.writeValueAsString(o); }
                catch (Exception e) { return String.valueOf(o); }
            }));
            return list;
        }
        return v;
    }

    private static String normalizeValue(Object v) {
        try { return M.writeValueAsString(normalizeJson(v)); }
        catch (Exception e) { return String.valueOf(v); }
    }

    // ───────────────────────── SAFE STRING ─────────────────────────

    private static String safe(Object v) {
        if (v == null) return "";
        if (v instanceof Binary) return decodeMongoUUID((Binary) v);
        if (v instanceof ObjectId) return ((ObjectId) v).toHexString();
        return normalizeValue(v);
    }

    // ───────────────────────── MAIN VALIDATOR ─────────────────────────

    public static boolean validate(
            String reqJson,
            String respJson,
            String dbName,
            String collName,
            String[] reqExcl,
            String[] globalExcl) {

        ExtentTest t = ExtentCucumberListener.getCurrentScenario();

        Map<String, String> req  = flatten(toMap(reqJson));
        Map<String, String> resp = flatten(toMap(respJson));
//        Map<String, String> db   = flatten(fetch(dbName, collName, buildFilter(extractId(toMap(respJson)))).toJson());

        Document dbDoc = fetch(
                dbName,
                collName,
                buildFilter(extractId(toMap(respJson)))
        );

        Map<String, String> db =
                (dbDoc == null)
                ? new LinkedHashMap<>()
                : flatten(dbDoc.toJson());


//        if (dbDoc == null && t != null) {
//            t.warning("No document found in MongoDB for filter: " + extractId(toMap(respJson)));
//        }
        Set<String> reqOnly = toSet(reqExcl);
        Set<String> global  = toSet(globalExcl);

        LinkedHashSet<String> keys = new LinkedHashSet<>();
        keys.addAll(db.keySet());
        keys.addAll(resp.keySet());
        keys.addAll(req.keySet());

        int pass = 0, fail = 0;

        StringBuilder table = new StringBuilder();
        table.append("<table border='1' style='border-collapse:collapse;width:100%'>")
             .append("<tr style='background:#ddd;font-weight:bold'>")
             .append(th("Key")).append(th("Req")).append(th("Resp"))
             .append(th("DB")).append(th("Status"))
             .append("</tr>");

        for (String k : keys) {
            String r = req.get(k);
            String s = resp.get(k);
            String d = db.get(k);
            if (reqOnly.contains(k)) r = "NA";
            String status;
            String color;

            if (global.contains(k)) {
                status = "EXCL(ALL)";
                color = "#fff6dd";
                pass++;
            }
            else if (reqOnly.contains(k)) {
                status = "EXCL(REQ)-PASS";
                color = "#e0f0ff";
                pass++;
            }
            else if (equalsSmart(r, s) && equalsSmart(s, d)) {
                status = "PASS";
                color = "#e8ffe8";
                pass++;
            }
            else {
                status = "FAIL";
                color = "#ffe5e5";
                fail++;
            }

            table.append("<tr style='background:")
                 .append(color).append("'>")
                 .append(td(k))
                 .append(tdVal(r))
                 .append(tdVal(s))
                 .append(tdVal(d))
                 .append(tdStatus(status))
                 .append("</tr>");
        }

        table.append("</table>");

        String summary =
            "<div style='font-size:14px;margin-bottom:8px'>" +
            "<b>MongoDB Validation " +
            (fail == 0 ? "<span style='color:green'>PASSED ✔</span>"
                       : "<span style='color:red'>FAILED ✘</span>") +
            "</b><br>" +
            "Total Keys: <b>" + keys.size() + "</b> | " +
            "<span style='color:green'><b>Passed:</b> " + pass + "</span> | " +
            "<span style='color:red'><b>Failed:</b> " + fail + "</span><br>" +
            "<b>Request-only excludes:</b> " + reqOnly + "<br>" +
            "<b>Global excludes:</b> " + global +
            "</div>";

        if (t != null) {
            if (fail == 0) t.pass(summary + table);
            else t.fail(summary + table);
        }

        return fail == 0;
    }

    // ───────────────────────── FLATTEN ─────────────────────────

    private static Map<String, String> flatten(String json) {
        return flatten(toMap(json));
    }

    private static Map<String, String> flatten(Map<String, Object> map) {
        Map<String, String> out = new LinkedHashMap<>();
        flattenRec("", map, out);
        return out;
    }

    @SuppressWarnings("unchecked")
    private static void flattenRec(String path, Object v, Map<String, String> out) {
        if (v == null) return;

        if (v instanceof Map) {
            Map<String, Object> m = (Map<String, Object>) v;

            if (m.containsKey("$binary")) {
                String uuid = decodeJsonBinaryUUID((Map<String, Object>) m.get("$binary"));
                if (uuid != null) {
                    out.put(normalizeKey(path), uuid);
                    return;
                }
            }

            for (Entry<String, Object> e : m.entrySet()) {
                String np = path.isEmpty() ? e.getKey() : path + "." + e.getKey();
                flattenRec(np, e.getValue(), out);
            }
            return;
        }
        out.put(normalizeKey(path), safe(v));
    }

    private static String normalizeKey(String k) {
        k = k.toLowerCase();
        if (k.equals("id") || k.equals("_id")) return "id";
        if (k.endsWith(".$date")) return k.substring(0, k.indexOf(".$date"));
        return k;
    }

    // ───────────────────────── COMPARISON ─────────────────────────

    private static boolean equalsSmart(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;

        a = normalizeLooseJson(a);
        b = normalizeLooseJson(b);

        // Boolean normalization
        if (isBooleanLike(a) && isBooleanLike(b)) {
            return Boolean.parseBoolean(a) == Boolean.parseBoolean(b);
        }

        // UUID comparison
        if (isUUID(a) && isUUID(b)) {
            return a.equalsIgnoreCase(b);
        }

        // JSON / Object / Array comparison
        if (looksLikeJson(a) && looksLikeJson(b)) {
            try {
                Object oa = normalizeJson(M.readValue(a, Object.class));
                Object ob = normalizeJson(M.readValue(b, Object.class));
                return oa.equals(ob);
            } catch (Exception ignored) {}
        }

        return a.equals(b);
    }



    
    private static String normalizeLooseJson(String s) {
        if (s == null) return "";

        s = s.trim();

        // remove wrapping quotes
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1);
        }

        // Convert JS-object → JSON
        s = s.replaceAll("([a-zA-Z0-9_]+)\\s*:", "\"$1\":");

        // Quote UUIDs
        s = s.replaceAll(":([0-9a-fA-F\\-]{36})", ":\"$1\"");

        // Quote unquoted strings
        s = s.replaceAll(":([a-zA-Z_][a-zA-Z0-9_ ]*)", ":\"$1\"");

        // Normalize single-element array/object
        s = s.replaceAll("^\\[\\{", "{").replaceAll("}\\]$", "}");

        return s;
    }

    private static boolean isBooleanLike(String v) {
        return "true".equalsIgnoreCase(v) || "false".equalsIgnoreCase(v);
    }




    // ───────────────────────── HELPERS ─────────────────────────

    private static boolean looksLikeJson(String v) {
        return v.startsWith("{") || v.startsWith("[");
    }

    private static boolean isUUID(String v) {
        return v.matches("^[0-9a-fA-F\\-]{36}$");
    }

    private static Map<String, Object> toMap(String json) {
        try { return M.readValue(json, new TypeReference<Map<String, Object>>() {}); }
        catch (Exception e) { return new LinkedHashMap<>(); }
    }

    private static Object extractId(Map<String, Object> m) {
        return m.getOrDefault("id", m.get("_id"));
    }

    private static Document buildFilter(Object id) {
        try {
            UUID u = UUID.fromString(id.toString());
            return new Document("_id", new Binary((byte) 4, uuidToBytes(u)));
        } catch (Exception e) {
        	return new Document("$or", Arrays.asList(
            new Document("id", id),
             new Document("_id", id)));
        }
    }

    private static byte[] uuidToBytes(UUID u) {
        byte[] b = new byte[16];
        long msb = u.getMostSignificantBits();
        long lsb = u.getLeastSignificantBits();
        for (int i = 0; i < 8; i++) b[i] = (byte) (msb >>> (8 * (7 - i)));
        for (int i = 8; i < 16; i++) b[i] = (byte) (lsb >>> (8 * (7 - i)));
        return b;
    }

    private static Document fetch(String db, String coll, Document f) {
        try (MongoClient c = MongoClients.create(MONGO_URI)) {
            return c.getDatabase(db).getCollection(coll).find(f).first();
        }
    }

    private static Set<String> toSet(String[] a) {
        Set<String> s = new HashSet<>();
        if (a != null) for (String x : a) s.add(x.toLowerCase());
        return s;
    }

    private static String th(String s) { return "<th style='padding:5px'>" + s + "</th>"; }
    private static String td(String s) { return "<td style='padding:5px'>" + s + "</td>"; }

    private static String tdVal(String v) {
        if (v == null) return "<td>\"\"</td>";
        if ("NA".equalsIgnoreCase(v)) return "<td><b>NA</b></td>";
        if (v.isEmpty()) return "<td>\"\"</td>";
        return "<td>\"" + v.replace("\"", "") + "\"</td>";
    }

    private static String tdStatus(String s) {
        return "<td style='font-weight:bold'>" + s + "</td>";
    }
}

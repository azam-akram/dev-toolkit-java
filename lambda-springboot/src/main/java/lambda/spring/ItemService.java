package lambda.spring;

import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Event format:
 * {"action":"create|get|update|delete|list", "id":"..", "name":"..", "description":".."}
 */
public class ItemService {

    private final ItemRepository repository;

    public ItemService(ItemRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> handle(Map<String, Object> event) {
        String action = str(event, "action");
        if (action == null) {
            return error("'action' is required (create|get|update|delete|list)");
        }
        try {
            return switch (action.toLowerCase()) {
                case "create" -> create(event);
                case "get" -> get(event);
                case "update" -> update(event);
                case "delete" -> delete(event);
                case "list" -> list();
                default -> error("unknown action: " + action);
            };
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        }
    }

    private Map<String, Object> create(Map<String, Object> e) {
        String id = str(e, "id") != null ? str(e, "id") : UUID.randomUUID().toString();
        Item item = new Item(id, str(e, "name"), str(e, "description"));
        try {
            repository.create(item);
        } catch (ConditionalCheckFailedException ex) {
            throw new IllegalArgumentException("item already exists: " + id);
        }
        return ok("item", toMap(item));
    }

    private Map<String, Object> get(Map<String, Object> e) {
        String id = required(e, "id");
        return repository.findById(id)
                .map(i -> ok("item", toMap(i)))
                .orElseGet(() -> error("not found: " + id));
    }

    private Map<String, Object> update(Map<String, Object> e) {
        String id = required(e, "id");
        Item item = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("not found: " + id));
        if (e.containsKey("name")) item.setName(str(e, "name"));
        if (e.containsKey("description")) item.setDescription(str(e, "description"));
        repository.save(item);
        return ok("item", toMap(item));
    }

    private Map<String, Object> delete(Map<String, Object> e) {
        String id = required(e, "id");
        repository.deleteById(id);
        return ok("deleted", id);
    }

    private Map<String, Object> list() {
        List<Map<String, Object>> items = repository.findAll().stream().map(ItemService::toMap).toList();
        return ok("items", items);
    }

    private static String required(Map<String, Object> e, String key) {
        String v = str(e, key);
        if (v == null) throw new IllegalArgumentException("'" + key + "' is required");
        return v;
    }

    private static String str(Map<String, Object> e, String key) {
        Object v = e == null ? null : e.get(key);
        return v == null ? null : v.toString();
    }

    private static Map<String, Object> toMap(Item i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("name", i.getName());
        m.put("description", i.getDescription());
        return m;
    }

    private static Map<String, Object> ok(String key, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", "OK");
        m.put(key, value);
        return m;
    }

    private static Map<String, Object> error(String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("status", "ERROR");
        m.put("message", message);
        return m;
    }
}

package lambda.spring;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemServiceTest {

    /** In-memory fake so no DynamoDB is needed. */
    static class InMemoryRepo implements ItemRepository {
        final Map<String, Item> store = new LinkedHashMap<>();
        public void create(Item i) { store.put(i.getId(), i); }
        public void save(Item i) { store.put(i.getId(), i); }
        public Optional<Item> findById(String id) { return Optional.ofNullable(store.get(id)); }
        public List<Item> findAll() { return new ArrayList<>(store.values()); }
        public void deleteById(String id) { store.remove(id); }
    }

    private final ItemService service = new ItemService(new InMemoryRepo());

    @Test
    void crudFlow() {
        var created = service.handle(Map.of("action", "create", "id", "1", "name", "a", "description", "d"));
        assertEquals("OK", created.get("status"));

        assertEquals("a", ((Map<?, ?>) service.handle(Map.of("action", "get", "id", "1")).get("item")).get("name"));

        service.handle(Map.of("action", "update", "id", "1", "name", "b"));
        assertEquals("b", ((Map<?, ?>) service.handle(Map.of("action", "get", "id", "1")).get("item")).get("name"));

        assertEquals(1, ((List<?>) service.handle(Map.of("action", "list")).get("items")).size());

        service.handle(Map.of("action", "delete", "id", "1"));
        assertEquals("ERROR", service.handle(Map.of("action", "get", "id", "1")).get("status"));
    }

    @Test
    void invalidAction() {
        assertEquals("ERROR", service.handle(Map.of("action", "nope")).get("status"));
    }
}

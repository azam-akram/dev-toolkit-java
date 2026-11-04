package lambda.spring;

import java.util.List;
import java.util.Optional;

/** Persistence layer contract. */
public interface ItemRepository {
    /** Inserts a new item; fails if the id already exists. */
    void create(Item item);

    /** Insert-or-replace. */
    void save(Item item);

    Optional<Item> findById(String id);

    List<Item> findAll();

    void deleteById(String id);
}

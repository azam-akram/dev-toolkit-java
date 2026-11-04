package lambda.spring;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;

import java.util.List;
import java.util.Optional;

public class DynamoDbItemRepository implements ItemRepository {

    private final DynamoDbTable<Item> table;

    public DynamoDbItemRepository(DynamoDbEnhancedClient client, String tableName) {
        this.table = client.table(tableName, TableSchema.fromBean(Item.class));
    }

    @Override
    public void create(Item item) {
        table.putItem(PutItemEnhancedRequest.builder(Item.class)
                .item(item)
                .conditionExpression(Expression.builder().expression("attribute_not_exists(id)").build())
                .build());
    }

    @Override
    public void save(Item item) {
        table.putItem(item);
    }

    @Override
    public Optional<Item> findById(String id) {
        return Optional.ofNullable(table.getItem(Key.builder().partitionValue(id).build()));
    }

    @Override
    public List<Item> findAll() {
        // Scan is fine for small tables; use Query + pagination for larger data.
        return table.scan().items().stream().toList();
    }

    @Override
    public void deleteById(String id) {
        table.deleteItem(Key.builder().partitionValue(id).build());
    }
}

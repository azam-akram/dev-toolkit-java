package lambda.plain;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.Map;

/**
 * Handler: lambda.plain.ItemHandler::handleRequest
 * Env var: TABLE_NAME (DynamoDB table with String partition key "id")
 */
public class ItemHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    private final ItemService service;

    // Used by Lambda. Clients are created once per execution environment.
    public ItemHandler() {
        DynamoDbClient ddb = DynamoDbClient.builder()
                .httpClient(UrlConnectionHttpClient.create())
                .build();
        String table = System.getenv().getOrDefault("TABLE_NAME", "items");
        this.service = new ItemService(
                new DynamoDbItemRepository(DynamoDbEnhancedClient.builder().dynamoDbClient(ddb).build(), table));
    }

    // Used by tests.
    ItemHandler(ItemService service) {
        this.service = service;
    }

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
        return service.handle(event);
    }
}

package lambda.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.util.Map;
import java.util.function.Function;

/**
 * Handler: org.springframework.cloud.function.adapter.aws.FunctionInvoker::handleRequest
 * Env vars: TABLE_NAME (DynamoDB table, String partition key "id"),
 *           SPRING_CLOUD_FUNCTION_DEFINITION=items
 */
@SpringBootApplication
public class LambdaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LambdaApplication.class, args);
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient() {
        DynamoDbClient client = DynamoDbClient.builder()
                .httpClient(UrlConnectionHttpClient.create())
                .build();
        return DynamoDbEnhancedClient.builder().dynamoDbClient(client).build();
    }

    @Bean
    public ItemRepository itemRepository(DynamoDbEnhancedClient client,
                                         @Value("${TABLE_NAME:items}") String tableName) {
        return new DynamoDbItemRepository(client, tableName);
    }

    @Bean
    public ItemService itemService(ItemRepository repository) {
        return new ItemService(repository);
    }

    @Bean
    public Function<Map<String, Object>, Map<String, Object>> items(ItemService service) {
        return service::handle;
    }
}

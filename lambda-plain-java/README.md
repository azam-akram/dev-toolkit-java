# lambda-plain-java

A plain Java 21 AWS Lambda function (no Spring) that does CRUD on a DynamoDB table. It takes a JSON event and returns a JSON result.

## Layout

| Class | Purpose |
|---|---|
| `ItemHandler` | Lambda entry point (`RequestHandler<Map, Map>`) |
| `ItemService` | Reads the event's `action` and calls the repository |
| `ItemRepository` | Persistence interface |
| `DynamoDbItemRepository` | DynamoDB implementation (AWS SDK v2 Enhanced Client) |
| `Item` | Bean: `id` (partition key), `name`, `description` |

## Events

```json
{"action":"create","id":"1","name":"book","description":"a book"}
{"action":"get","id":"1"}
{"action":"update","id":"1","name":"new name"}
{"action":"delete","id":"1"}
{"action":"list"}
```

- `create` generates a UUID if `id` is omitted, and fails if the id already exists.
- Success: `{"status":"OK","item":{...}}`, `{"status":"OK","items":[...]}` or `{"status":"OK","deleted":"1"}`
- Failure: `{"status":"ERROR","message":"..."}`

## Build and test

```bash
./gradlew build
```

Tests use an in-memory repository, so no DynamoDB is needed. The deployable zip is `build/distributions/lambda-plain-java-0.0.1.zip`: classes at the root and dependency jars in `lib/`.

## Lambda configuration

- Runtime: `java21`
- Handler: `lambda.plain.ItemHandler::handleRequest`
- Environment variable: `TABLE_NAME` (defaults to `items`)
- DynamoDB table: String partition key `id`
- IAM permissions on the table: `dynamodb:PutItem`, `GetItem`, `DeleteItem`, `Scan`
- Recommended: 512 MB memory and SnapStart

## Deploy with Terraform

The `terraform/` folder creates:

- DynamoDB table `items` (key `id`, on-demand billing)
- IAM role with CloudWatch logging and access to that table only
- CloudWatch log group (14-day retention)
- Lambda function with SnapStart and a `live` alias

```bash
./gradlew build
cd terraform
terraform init
terraform apply
```

Defaults: region `us-east-1`, function name `plain-java-items`, table `items`, memory 512 MB. Override with variables, for example:

```bash
terraform apply -var region=eu-west-1 -var function_name=my-items
```

SnapStart applies only to published versions, so invoke the alias (`plain-java-items:live`), not `$LATEST`.

After you rebuild the zip, run `terraform apply` again. The changed hash publishes a new version and moves the alias.

## Invoke

```bash
aws lambda invoke --function-name plain-java-items:live \
  --cli-binary-format raw-in-base64-out \
  --payload '{"action":"create","id":"1","name":"book"}' out.json && cat out.json
```

## Clean up

```bash
cd terraform
terraform destroy
```

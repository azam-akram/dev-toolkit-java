output "function_name" {
  value = aws_lambda_function.items.function_name
}

output "alias_arn" {
  value = aws_lambda_alias.live.arn
}

output "table_name" {
  value = aws_dynamodb_table.items.name
}

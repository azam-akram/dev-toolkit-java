variable "region" {
  type    = string
  default = "us-east-1"
}

variable "function_name" {
  type    = string
  default = "plain-java-items"
}

variable "table_name" {
  type    = string
  default = "items"
}

variable "memory_size" {
  type    = number
  default = 512
}

variable "zip_path" {
  type        = string
  description = "Path to the built Lambda zip (run ./gradlew build first)"
  default     = "../build/distributions/lambda-plain-java-0.0.1.zip"
}

output "api_url" {
  description = "URL pública de la API"
  value       = "http://${aws_eip.api.public_ip}"
}

output "ecr_repository_url" {
  description = "Repositorio donde se publica la imagen"
  value       = aws_ecr_repository.api.repository_url
}

output "instance_id" {
  description = "Servidor de la API, para administrarlo con Session Manager"
  value       = aws_instance.api.id
}

output "database_endpoint" {
  description = "Host de PostgreSQL, accesible solo desde la VPC"
  value       = aws_db_instance.main.address
}

# La contraseña se genera al crear el parámetro y nunca se guarda en el estado de Terraform
ephemeral "random_password" "database" {
  length  = 32
  special = false
}

resource "aws_ssm_parameter" "database_password" {
  name             = "/${var.project}/database/password"
  type             = "SecureString"
  value_wo         = ephemeral.random_password.database.result
  value_wo_version = 1
}

# Se lee del parámetro para que RDS y la API usen siempre el mismo valor
ephemeral "aws_ssm_parameter" "database_password" {
  arn = aws_ssm_parameter.database_password.arn
}

resource "aws_db_subnet_group" "main" {
  name       = var.project
  subnet_ids = aws_subnet.private[*].id
}

resource "aws_db_instance" "main" {
  identifier     = var.project
  engine         = "postgres"
  engine_version = "17"
  instance_class = "db.t4g.micro"

  allocated_storage = 20
  storage_type      = "gp3"
  storage_encrypted = true

  db_name             = "franquicias"
  username            = "franquicias"
  password_wo         = ephemeral.aws_ssm_parameter.database_password.value
  password_wo_version = 1

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [aws_security_group.database.id]
  publicly_accessible    = false
  multi_az               = false

  # Valores para una prueba: permiten eliminar todo con terraform destroy
  backup_retention_period = 1
  skip_final_snapshot     = true
  deletion_protection     = false
}

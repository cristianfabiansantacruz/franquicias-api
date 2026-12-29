variable "project" {
  description = "Prefijo de los nombres de los recursos"
  type        = string
  default     = "franquicias"
}

variable "region" {
  description = "Región de AWS"
  type        = string
  default     = "us-east-2"
}

variable "aws_profile" {
  description = "Perfil de AWS CLI con el que se despliega"
  type        = string
  default     = "franquicias"
}

variable "image_tag" {
  description = "Etiqueta de la imagen de la API en ECR"
  type        = string
  default     = "latest"
}

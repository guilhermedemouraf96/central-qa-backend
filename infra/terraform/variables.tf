variable "aws_region" {
  description = "AWS region used for the stack."
  type        = string
  default     = "sa-east-1"
}

variable "project_name" {
  description = "Short project prefix for resource names."
  type        = string
  default     = "central-qa"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{1,24}$", var.project_name))
    error_message = "Use 2-25 lowercase letters, digits, or hyphens; the name must start with a letter."
  }
}

variable "environment" {
  description = "Environment name used in resource names and tags."
  type        = string
  default     = "dev"
}

variable "vpc_cidr" {
  description = "IPv4 CIDR block for the VPC."
  type        = string
  default     = "10.40.0.0/16"
}

variable "cluster_public_access_cidrs" {
  description = "Public client CIDRs permitted to reach the EKS API endpoint. Set to your trusted IP /32."
  type        = list(string)
}

variable "eks_node_instance_types" {
  description = "EC2 instance types for the EKS managed node group."
  type        = list(string)
  default     = ["t3.medium"]
}

variable "eks_node_desired_size" {
  description = "Desired number of EKS worker nodes."
  type        = number
  default     = 2
}

variable "eks_node_min_size" {
  description = "Minimum number of EKS worker nodes."
  type        = number
  default     = 1
}

variable "eks_node_max_size" {
  description = "Maximum number of EKS worker nodes."
  type        = number
  default     = 3
}

variable "ecr_repository_name" {
  description = "Name of the immutable ECR image repository."
  type        = string
  default     = "central-qa-backend"
}

variable "postgres_engine_version" {
  description = "A PostgreSQL engine version supported in the selected region."
  type        = string
}

variable "postgres_instance_class" {
  description = "RDS instance class; the default is intended for a small development environment."
  type        = string
  default     = "db.t4g.micro"
}

variable "postgres_allocated_storage" {
  description = "Initial encrypted RDS storage in GiB."
  type        = number
  default     = 20
}

variable "postgres_max_allocated_storage" {
  description = "Maximum autoscaled RDS storage in GiB."
  type        = number
  default     = 100
}

variable "postgres_database_name" {
  description = "Initial PostgreSQL database name."
  type        = string
  default     = "centralqa"
}

variable "postgres_master_username" {
  description = "RDS master username. The password is generated and managed by AWS Secrets Manager."
  type        = string
  default     = "centralqa_admin"
}

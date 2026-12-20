output "aws_region" {
  description = "AWS region containing the stack."
  value       = var.aws_region
}

output "vpc_id" {
  description = "VPC identifier."
  value       = aws_vpc.main.id
}

output "eks_cluster_name" {
  description = "EKS cluster name."
  value       = aws_eks_cluster.main.name
}

output "eks_cluster_endpoint" {
  description = "EKS Kubernetes API endpoint."
  value       = aws_eks_cluster.main.endpoint
}

output "ecr_repository_url" {
  description = "ECR repository URL."
  value       = aws_ecr_repository.backend.repository_url
}

output "postgres_endpoint" {
  description = "Private RDS endpoint hostname."
  value       = aws_db_instance.postgres.address
}

output "postgres_port" {
  description = "RDS PostgreSQL port."
  value       = aws_db_instance.postgres.port
}

output "postgres_database_name" {
  description = "Application database name."
  value       = aws_db_instance.postgres.db_name
}

output "postgres_master_secret_arn" {
  description = "Secrets Manager ARN for the RDS-managed master credentials; no password is output."
  value       = aws_db_instance.postgres.master_user_secret[0].secret_arn
}

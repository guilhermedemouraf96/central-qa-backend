# AWS infrastructure

The Terraform stack in `terraform/` describes an EKS cluster, an immutable ECR
repository, a VPC, and a private managed PostgreSQL database in `sa-east-1`.
It does not create resources until an operator explicitly runs `terraform apply`.

## Before applying

1. Install Terraform, AWS CLI, and `kubectl`; configure an AWS identity with
   permissions scoped to the planned resources.
2. Verify the target identity and account with `aws sts get-caller-identity`.
3. Copy `terraform/terraform.tfvars.example` to `terraform/terraform.tfvars`.
   Replace the documentation-only `203.0.113.10/32` CIDR with your trusted
   public IP in `/32` notation, and select a PostgreSQL engine version supported
   in the chosen region.
4. Review the selected AWS account, region, CIDRs, resource sizes, and the full
   Terraform plan before applying. No AWS credentials or database passwords
   belong in this repository.

Terraform uses local state by default. Keep state and plan files private and
never commit them; use an encrypted remote S3 backend with state locking for
shared or production environments.

The example uses a single NAT gateway, two `t3.medium` EKS nodes, and a
single-AZ `db.t4g.micro` RDS instance. NAT gateways, EKS control planes, EC2
nodes, RDS storage, backups, and data transfer can incur ongoing charges.
The single NAT gateway is a cost-saving development choice, not a
high-availability egress design.

```sh
cd infra/terraform
cp terraform.tfvars.example terraform.tfvars
terraform init
terraform fmt -check
terraform validate
terraform plan -out=tfplan
# Review tfplan and the AWS account/region before any apply.
```

RDS is private and only permits PostgreSQL traffic from the EKS cluster
security group. Its master password is generated and managed by AWS Secrets
Manager; Terraform exposes only the secret ARN. The database has encryption,
seven-day backups, deletion protection, and final snapshots enabled.

After an approved apply, configure kubectl with the cluster name and region:

```sh
aws eks update-kubeconfig --region sa-east-1 --name central-qa-dev
```

Use the Terraform outputs for the RDS hostname, port, database name, and secret
ARN. The JDBC URL format consumed by the application is
`jdbc:postgresql://<private-rds-host>:5432/centralqa`. Access the private
database only from the VPC or a network connected to it.

## PostgreSQL migration

Install `pg_dump` and `pg_restore` from a PostgreSQL client package compatible
with the source and target server versions. Set `SOURCE_DATABASE_URL` and
`TARGET_DATABASE_URL` in the shell or a secure runtime environment; do not put
passwords in command history or commit them.

```sh
pg_dump --format=custom --no-owner --no-acl \
  --dbname="$SOURCE_DATABASE_URL" \
  --file=centralqa.dump

pg_restore --verbose --clean --if-exists --no-owner --no-acl \
  --dbname="$TARGET_DATABASE_URL" \
  centralqa.dump
```

`pg_restore --clean` drops matching objects in the target database. Back up
the target first and use this only when replacement is intended. Validate the
restored schema and application data before directing production traffic.

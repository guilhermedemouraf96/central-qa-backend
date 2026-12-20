# ArgoCD and cluster access

The Terraform stack creates EKS but does not install ArgoCD or the AWS Load
Balancer Controller. Install those cluster components with the IAM roles and
versions approved for the target account before applying the application.
The ALB Ingress uses the `alb` ingress class and will remain pending until the
AWS Load Balancer Controller is installed and configured.

Before the first sync:

1. Replace the placeholder values in `k8s/secret.yaml` through a secure
   deployment process. Do not commit populated credentials. Prefer syncing
   credentials from AWS Secrets Manager with an approved external-secrets
   integration.
2. The Ingress is deliberately internal and HTTP-only because no domain or ACM
   certificate was supplied. Keep it internal for private access. To publish
   it externally, configure an ACM certificate and DNS name first, then set the
   ALB scheme to `internet-facing` and configure HTTPS listener and certificate
   annotations; do not expose credentials over public HTTP.
3. If this GitHub repository is private, configure repository credentials in
   ArgoCD using a Kubernetes Secret or GitHub App. Never put a PAT in these
   manifests.
4. Install ArgoCD in the cluster and apply the Application:

```sh
kubectl create namespace argocd
kubectl apply -n argocd \
  -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
kubectl apply -f argocd/application.yaml
```

Port-forward the UI for local access:

```sh
kubectl port-forward svc/argocd-server -n argocd 8080:443
```

Open `https://localhost:8080`, sign in as `admin`, and retrieve the initial
password directly in a trusted terminal:

```sh
kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath="{.data.password}" | base64 --decode
```

Change the initial password after the first login. In the ArgoCD UI, open the
`central-qa-backend` Application and inspect its resource tree:
`Application -> Deployment -> ReplicaSet -> Pods`. The Application should
report `Synced` and `Healthy` after credentials, controller, image, and
database connectivity are correct.

Check rollout and the internal Load Balancer address:

```sh
kubectl -n central-qa rollout status deployment/central-qa-backend
kubectl -n central-qa get ingress central-qa-backend
```

From a network connected to the VPC, open the ALB DNS name followed by
`/swagger-ui/index.html`. The OpenAPI document is available at `/v3/api-docs`.

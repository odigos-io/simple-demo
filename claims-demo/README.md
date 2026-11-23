# claims-demo

A small Java service for demoing Odigos interrogations: Harbor Insurance's claims intake.

`POST /api/claims` spends most of its time inside the process, a few calls deep, where the automatic
instrumentation has no spans. In Jaeger it is one long server span with only the policy-service call under it.
An interrogation finds where the time goes by adding probes round by round.

## What's inside

| Workload | What it is |
| --- | --- |
| `claims-intake` | The claims API (Spring Boot, Java 17). |
| `policy-service` | The same image; `claims-intake` reads policies from it over HTTP (fast, a red herring). |
| `load-generator` | About one claim a second, with reads and an occasional document upload. |

`POST /api/claims` runs `ClaimController.submit` → `ClaimService.process` → `PolicyClient.fetchPolicy`,
`ClaimValidator.validate` (`CoverageRules.check`, `FraudScorer.score` → `RiskModel.loadFeatures` →
`FeatureTable.build`), `DuplicateDetector.findDuplicates`, `PayoutEstimator.estimate`. Every step does real CPU
work, so it shows in the CPU profiles that the call graphs come from (time spent sleeping wouldn't).

Other transactions: `GET /api/claims`, `GET /api/claims/{id}` (fast) and `POST /api/claims/{id}/documents` (~50 ms).

## Scenarios

Set `SCENARIO` on `claims-intake`, or switch while it runs:

```sh
kubectl -n claims-demo exec deploy/load-generator -- curl -s -X POST http://claims-intake:8080/admin/scenario/tail-latency
```

| Scenario | `POST /api/claims` |
| --- | --- |
| `hidden-cpu` (default) | ~500 ms: the risk features are rebuilt for every line item (a cache key that never matches). |
| `tail-latency` | Mostly ~50 ms; about 1 lookup in 20 misses the cache and takes ~700 ms more. |
| `healthy` | ~50 ms. |

## Build and deploy

```sh
docker buildx build --platform linux/amd64 -t <registry>/claims-demo:<tag> --push .
sed "s#IMAGE#<registry>/claims-demo:<tag>#" kubernetes/claims-demo.yaml | kubectl apply -f -
```

The manifest creates the `claims-demo` namespace, the three workloads, and Odigos `Source`s for the two services.

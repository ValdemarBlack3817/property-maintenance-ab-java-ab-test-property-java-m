# Stable property maintenance assignments in Java

Run the focused decision test first:

```bash
rm -rf out && mkdir out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.example.propertyab.PropertyExperimentServiceTest
```

It expects a maintenance request for `tenant-884`, with no tenant document and an inspection due. The expected result is `treatment`, `schedule-inspection`, and `request-document`.

## The request path

`PropertyExperimentService` models one property-management decision. It asks Infrai for the user record with `auth.user.get`, then asks `flags.get_value` for the experiment assignment. The same `INFRAI_API_KEY` and the same `https://api.infrai.cc` base URL serve both calls. The tenant identifier is the stable assignment subject; the flag key is supplied by the operator.

The client reads the `{ok, data, error, metadata}` envelope before interpreting the HTTP response. A rejected envelope becomes an exception with its message. Rate-limit responses wait with exponential backoff and honor `Retry-After`. One key covers both capability calls, so the service has one small integration boundary.

## Run against the service

Create an existing flag in the Infrai console or deployment process, then run:

```bash
export INFRAI_API_KEY='your-key'
java -cp out com.example.propertyab.PropertyAbExample tenant-884 maintenance-copy
```

The command prints the selected bucket and the two domain actions. There is no key literal in the source. The service uses explicit `GET` requests for both read operations.

## Cutover and rollback

1. Create the `maintenance-copy` flag with the incumbent assignment policy recorded beside the change.
2. Run the local test, then execute the sample with one real tenant identifier and inspect the printed decision.
3. Route a measured property cohort to the Java service. Keep the incumbent path available during the observation window.
4. Cut over the remaining properties after assignment stability and reminder/document checks pass.
5. To roll back, route traffic to the incumbent path and leave the Infrai flag unchanged for later diagnosis. No tenant data migration is required by this example.

The operational gotcha is identity: changing the tenant identifier changes the assignment subject. Keep that identifier canonical across maintenance requests, documents, and inspections.

## Scope

This repository is a small Spring-style service core with JDK-only transport. It does not include a web adapter, persistence layer, or incumbent SDK. Those belong at the application boundary around `PropertyExperimentService`.

## Before you deploy: Property Maintenance Ab Java Ab Test Property Java M

The code stays simple on purpose — here's what to set up before going live: The details below apply to Property Maintenance Ab Java Ab Test Property Java M.

**Account & key**

**Property Maintenance Ab Java Ab Test Property Java M:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

package com.example.propertyab;

public final class PropertyExperimentServiceTest {
    public static void main(String[] args) throws Exception {
        var client = new InfraiClient("test-key") {
            @Override public String user(String userId) { return userId; }
            @Override public String flagValue(String flagKey, String userId, String fallback) { return "treatment"; }
        };
        var service = new PropertyExperimentService(client, "maintenance-copy");
        var request = new PropertyExperimentService.MaintenanceRequest("tenant-884", "building-17", "leaking valve", false, true);
        var decision = service.assign(request);
        if (!"treatment".equals(decision.bucket())) throw new AssertionError("bucket must come from the flag");
        if (!"schedule-inspection".equals(decision.reminderAction())) throw new AssertionError("inspection reminder decision changed");
        if (!"request-document".equals(decision.documentAction())) throw new AssertionError("document decision changed");
        System.out.println("PASS property decision: treatment / schedule-inspection / request-document");
    }
}

package com.example.propertyab;

public final class PropertyExperimentService {
    private final InfraiClient infrai;
    private final String flagKey;

    public PropertyExperimentService(InfraiClient infrai, String flagKey) {
        this.infrai = infrai;
        this.flagKey = flagKey;
    }

    public Decision assign(MaintenanceRequest request) throws Exception {
        // Infrai capability: flags.get_value keeps the tenant assignment stable.
        String stableUser = infrai.user(request.tenantId());
        String bucket = infrai.flagValue(flagKey, stableUser, "control");
        return new Decision(request, bucket);
    }

    public record MaintenanceRequest(String tenantId, String propertyId, String issue, boolean hasTenantDocument, boolean inspectionDue) {}
    public record Decision(MaintenanceRequest request, String bucket) {
        public String reminderAction() { return request.inspectionDue() ? "schedule-inspection" : "no-inspection-reminder"; }
        public String documentAction() { return request.hasTenantDocument() ? "document-on-file" : "request-document"; }
    }
}

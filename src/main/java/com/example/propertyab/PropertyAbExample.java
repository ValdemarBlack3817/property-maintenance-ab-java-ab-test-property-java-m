package com.example.propertyab;

public final class PropertyAbExample {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("usage: PropertyAbExample <tenant-id> <flag-key>");
        String key = System.getenv("INFRAI_API_KEY");
        var service = new PropertyExperimentService(new InfraiClient(key), args[1]);
        var request = new PropertyExperimentService.MaintenanceRequest(args[0], "building-17", "leaking valve", true, true);
        var decision = service.assign(request);
        System.out.println("bucket=" + decision.bucket() + " inspection=" + decision.reminderAction() + " documents=" + decision.documentAction());
    }
}

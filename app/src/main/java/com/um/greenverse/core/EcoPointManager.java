package com.um.greenverse.core;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EcoPointManager {
    public interface PointCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public static void awardPoints(String uid, int points, String moduleName, String actionTitle) {
        awardPoints(uid, points, moduleName, actionTitle, null);
    }

    public static void awardPoints(String uid, int points, String moduleName, String actionTitle, PointCallback callback) {
        if (uid == null || uid.isEmpty()) {
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").document(uid)
                .update("ecoPoints", FieldValue.increment(points))
                .addOnSuccessListener(aVoid -> {
                    Map<String, Object> logEntry = new HashMap<>();
                    logEntry.put("module", moduleName);
                    logEntry.put("actionTitle", actionTitle);
                    logEntry.put("points", points);
                    logEntry.put("timestamp", FieldValue.serverTimestamp());

                    db.collection("users").document(uid)
                            .collection("point_logs")
                            .add(logEntry)
                            .addOnSuccessListener(documentReference -> {
                                if(callback != null) callback.onSuccess();
                            })
                            .addOnFailureListener(e -> {
                                if(callback != null) callback.onFailure(e);
                            });
                })
                .addOnFailureListener(e -> {
                    if(callback != null) callback.onFailure(e);
                });
    }


}

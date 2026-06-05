package com.clubmanagement.repository;

import com.clubmanagement.model.Notification;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class SupabaseNotificationRepositoryImpl extends BaseSupabaseRepository<Notification, Long> implements NotificationRepository {

    public SupabaseNotificationRepositoryImpl() {
        super(Notification.class, Notification[].class, "notifications");
    }

    @Override
    public List<Notification> findByRecipientIdOrderBySentAtDesc(Long recipientId) {
        String url = getBaseUrl() + "?recipient_id=eq." + recipientId + "&order=sent_at.desc";
        try {
            Notification[] results = supabaseRestTemplate.getForObject(url, Notification[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Notification> findByRecipientIdAndIsReadFalse(Long recipientId) {
        String url = getBaseUrl() + "?recipient_id=eq." + recipientId + "&is_read=eq.false";
        try {
            Notification[] results = supabaseRestTemplate.getForObject(url, Notification[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }

    @Override
    public List<Notification> findByEventId(Long eventId) {
        String url = getBaseUrl() + "?event_id=eq." + eventId;
        try {
            Notification[] results = supabaseRestTemplate.getForObject(url, Notification[].class);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // handle
        }
        return List.of();
    }
}

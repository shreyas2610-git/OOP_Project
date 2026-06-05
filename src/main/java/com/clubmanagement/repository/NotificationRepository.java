package com.clubmanagement.repository;

import com.clubmanagement.model.Notification;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Notification entity using Supabase.
 */
@Repository
public interface NotificationRepository extends SupabaseRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderBySentAtDesc(Long recipientId);

    List<Notification> findByRecipientIdAndIsReadFalse(Long recipientId);

    List<Notification> findByEventId(Long eventId);
}

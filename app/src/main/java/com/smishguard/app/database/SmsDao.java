package com.smishguard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface SmsDao {
    @Insert long insert(SmsMessage m);
    @Update void update(SmsMessage m);
    @Delete void delete(SmsMessage m);

    @Query("SELECT * FROM sms_messages WHERE is_fraud=0 AND direction='inbox' AND status!='pending' ORDER BY timestamp DESC")
    LiveData<List<SmsMessage>> getLegitimateMessages();

    @Query("SELECT * FROM sms_messages WHERE is_fraud=1 ORDER BY timestamp DESC")
    LiveData<List<SmsMessage>> getFraudMessages();

    @Query("SELECT * FROM sms_messages WHERE status='pending' ORDER BY timestamp ASC")
    List<SmsMessage> getPendingMessages();

    @Query("SELECT * FROM sms_messages WHERE id=:id")
    SmsMessage getMessageById(int id);

    @Query("UPDATE sms_messages SET is_read=1 WHERE id=:id")
    void markAsRead(int id);

    @Query("UPDATE sms_messages SET is_fraud=1,is_blocked=1 WHERE id=:id")
    void markAsFraud(int id);

    @Query("UPDATE sms_messages SET is_fraud=0,is_blocked=0 WHERE id=:id")
    void markAsLegitimate(int id);

    @Query("UPDATE sms_messages SET status='analyzed' WHERE id=:id")
    void markAnalyzed(int id);

    @Query("UPDATE sms_messages SET api_record_id=:apiId WHERE id=:id")
    void updateApiRecordId(int id, int apiId);

    @Query("DELETE FROM sms_messages WHERE id=:id")
    void deleteById(int id);

    @Query("DELETE FROM sms_messages WHERE id IN (:ids)")
    void deleteByIds(List<Integer> ids);

    // Block all messages from a sender
    @Query("UPDATE sms_messages SET is_blocked=1 WHERE sender=:sender")
    void blockSender(String sender);

    // Unblock all messages from a sender
    @Query("UPDATE sms_messages SET is_blocked=0 WHERE sender=:sender")
    void unblockSender(String sender);

    // Check if a sender is blocked
    @Query("SELECT COUNT(*) FROM sms_messages WHERE sender=:sender AND is_blocked=1 LIMIT 1")
    int isSenderBlocked(String sender);

    @Query("SELECT COUNT(*) FROM sms_messages WHERE is_fraud=1 AND is_read=0")
    LiveData<Integer> getUnreadFraudCount();
}

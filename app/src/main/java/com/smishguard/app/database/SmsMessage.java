package com.smishguard.app.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sms_messages")
public class SmsMessage {
    @PrimaryKey(autoGenerate = true) public int id;
    @ColumnInfo(name = "sender")            public String sender;
    @ColumnInfo(name = "message")           public String message;
    @ColumnInfo(name = "timestamp")         public long timestamp;
    @ColumnInfo(name = "is_fraud")          public boolean isFraud;
    @ColumnInfo(name = "fraud_probability") public double fraudProbability;
    @ColumnInfo(name = "confidence_level")  public String confidenceLevel;
    @ColumnInfo(name = "risk_factors")      public String riskFactors;
    @ColumnInfo(name = "analysis_result")   public String analysisResult;
    @ColumnInfo(name = "api_record_id")     public int apiRecordId;
    @ColumnInfo(name = "is_blocked")        public boolean isBlocked;
    @ColumnInfo(name = "is_read")           public boolean isRead;
    @ColumnInfo(name = "latitude")          public double latitude;
    @ColumnInfo(name = "longitude")         public double longitude;
    @ColumnInfo(name = "direction")         public String direction; // "inbox" | "sent"
    // "pending" = waiting for network, "analyzed" = processed by API
    @ColumnInfo(name = "status")            public String status;

    public SmsMessage() {}

    public SmsMessage(String sender, String message, long timestamp) {
        this.sender    = sender;
        this.message   = message;
        this.timestamp = timestamp;
        this.direction = "inbox";
        this.status    = "analyzed"; // default: already processed
    }
}

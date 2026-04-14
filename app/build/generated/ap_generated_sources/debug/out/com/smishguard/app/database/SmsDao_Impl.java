package com.smishguard.app.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class SmsDao_Impl implements SmsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SmsMessage> __insertionAdapterOfSmsMessage;

  private final EntityDeletionOrUpdateAdapter<SmsMessage> __deletionAdapterOfSmsMessage;

  private final EntityDeletionOrUpdateAdapter<SmsMessage> __updateAdapterOfSmsMessage;

  private final SharedSQLiteStatement __preparedStmtOfMarkAsRead;

  private final SharedSQLiteStatement __preparedStmtOfMarkAsFraud;

  private final SharedSQLiteStatement __preparedStmtOfMarkAsLegitimate;

  private final SharedSQLiteStatement __preparedStmtOfMarkAnalyzed;

  private final SharedSQLiteStatement __preparedStmtOfUpdateApiRecordId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfBlockSender;

  private final SharedSQLiteStatement __preparedStmtOfUnblockSender;

  public SmsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSmsMessage = new EntityInsertionAdapter<SmsMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sms_messages` (`id`,`sender`,`message`,`timestamp`,`is_fraud`,`fraud_probability`,`confidence_level`,`risk_factors`,`analysis_result`,`api_record_id`,`is_blocked`,`is_read`,`latitude`,`longitude`,`direction`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SmsMessage entity) {
        statement.bindLong(1, entity.id);
        if (entity.sender == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.sender);
        }
        if (entity.message == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.message);
        }
        statement.bindLong(4, entity.timestamp);
        final int _tmp = entity.isFraud ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindDouble(6, entity.fraudProbability);
        if (entity.confidenceLevel == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.confidenceLevel);
        }
        if (entity.riskFactors == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.riskFactors);
        }
        if (entity.analysisResult == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.analysisResult);
        }
        statement.bindLong(10, entity.apiRecordId);
        final int _tmp_1 = entity.isBlocked ? 1 : 0;
        statement.bindLong(11, _tmp_1);
        final int _tmp_2 = entity.isRead ? 1 : 0;
        statement.bindLong(12, _tmp_2);
        statement.bindDouble(13, entity.latitude);
        statement.bindDouble(14, entity.longitude);
        if (entity.direction == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.direction);
        }
        if (entity.status == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.status);
        }
      }
    };
    this.__deletionAdapterOfSmsMessage = new EntityDeletionOrUpdateAdapter<SmsMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `sms_messages` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SmsMessage entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfSmsMessage = new EntityDeletionOrUpdateAdapter<SmsMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `sms_messages` SET `id` = ?,`sender` = ?,`message` = ?,`timestamp` = ?,`is_fraud` = ?,`fraud_probability` = ?,`confidence_level` = ?,`risk_factors` = ?,`analysis_result` = ?,`api_record_id` = ?,`is_blocked` = ?,`is_read` = ?,`latitude` = ?,`longitude` = ?,`direction` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final SmsMessage entity) {
        statement.bindLong(1, entity.id);
        if (entity.sender == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.sender);
        }
        if (entity.message == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.message);
        }
        statement.bindLong(4, entity.timestamp);
        final int _tmp = entity.isFraud ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindDouble(6, entity.fraudProbability);
        if (entity.confidenceLevel == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.confidenceLevel);
        }
        if (entity.riskFactors == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.riskFactors);
        }
        if (entity.analysisResult == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.analysisResult);
        }
        statement.bindLong(10, entity.apiRecordId);
        final int _tmp_1 = entity.isBlocked ? 1 : 0;
        statement.bindLong(11, _tmp_1);
        final int _tmp_2 = entity.isRead ? 1 : 0;
        statement.bindLong(12, _tmp_2);
        statement.bindDouble(13, entity.latitude);
        statement.bindDouble(14, entity.longitude);
        if (entity.direction == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.direction);
        }
        if (entity.status == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.status);
        }
        statement.bindLong(17, entity.id);
      }
    };
    this.__preparedStmtOfMarkAsRead = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET is_read=1 WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkAsFraud = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET is_fraud=1,is_blocked=1 WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkAsLegitimate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET is_fraud=0,is_blocked=0 WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkAnalyzed = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET status='analyzed' WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateApiRecordId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET api_record_id=? WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM sms_messages WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfBlockSender = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET is_blocked=1 WHERE sender=?";
        return _query;
      }
    };
    this.__preparedStmtOfUnblockSender = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sms_messages SET is_blocked=0 WHERE sender=?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final SmsMessage m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfSmsMessage.insertAndReturnId(m);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final SmsMessage m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfSmsMessage.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final SmsMessage m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfSmsMessage.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markAsRead(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAsRead.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkAsRead.release(_stmt);
    }
  }

  @Override
  public void markAsFraud(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAsFraud.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkAsFraud.release(_stmt);
    }
  }

  @Override
  public void markAsLegitimate(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAsLegitimate.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkAsLegitimate.release(_stmt);
    }
  }

  @Override
  public void markAnalyzed(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAnalyzed.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkAnalyzed.release(_stmt);
    }
  }

  @Override
  public void updateApiRecordId(final int id, final int apiId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateApiRecordId.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, apiId);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateApiRecordId.release(_stmt);
    }
  }

  @Override
  public void deleteById(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public void blockSender(final String sender) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfBlockSender.acquire();
    int _argIndex = 1;
    if (sender == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, sender);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfBlockSender.release(_stmt);
    }
  }

  @Override
  public void unblockSender(final String sender) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUnblockSender.acquire();
    int _argIndex = 1;
    if (sender == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, sender);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUnblockSender.release(_stmt);
    }
  }

  @Override
  public LiveData<List<SmsMessage>> getLegitimateMessages() {
    final String _sql = "SELECT * FROM sms_messages WHERE is_fraud=0 AND direction='inbox' AND status!='pending' ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"sms_messages"}, false, new Callable<List<SmsMessage>>() {
      @Override
      @Nullable
      public List<SmsMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsFraud = CursorUtil.getColumnIndexOrThrow(_cursor, "is_fraud");
          final int _cursorIndexOfFraudProbability = CursorUtil.getColumnIndexOrThrow(_cursor, "fraud_probability");
          final int _cursorIndexOfConfidenceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence_level");
          final int _cursorIndexOfRiskFactors = CursorUtil.getColumnIndexOrThrow(_cursor, "risk_factors");
          final int _cursorIndexOfAnalysisResult = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis_result");
          final int _cursorIndexOfApiRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "api_record_id");
          final int _cursorIndexOfIsBlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "is_blocked");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "is_read");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<SmsMessage> _result = new ArrayList<SmsMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SmsMessage _item;
            _item = new SmsMessage();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _item.sender = null;
            } else {
              _item.sender = _cursor.getString(_cursorIndexOfSender);
            }
            if (_cursor.isNull(_cursorIndexOfMessage)) {
              _item.message = null;
            } else {
              _item.message = _cursor.getString(_cursorIndexOfMessage);
            }
            _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFraud);
            _item.isFraud = _tmp != 0;
            _item.fraudProbability = _cursor.getDouble(_cursorIndexOfFraudProbability);
            if (_cursor.isNull(_cursorIndexOfConfidenceLevel)) {
              _item.confidenceLevel = null;
            } else {
              _item.confidenceLevel = _cursor.getString(_cursorIndexOfConfidenceLevel);
            }
            if (_cursor.isNull(_cursorIndexOfRiskFactors)) {
              _item.riskFactors = null;
            } else {
              _item.riskFactors = _cursor.getString(_cursorIndexOfRiskFactors);
            }
            if (_cursor.isNull(_cursorIndexOfAnalysisResult)) {
              _item.analysisResult = null;
            } else {
              _item.analysisResult = _cursor.getString(_cursorIndexOfAnalysisResult);
            }
            _item.apiRecordId = _cursor.getInt(_cursorIndexOfApiRecordId);
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsBlocked);
            _item.isBlocked = _tmp_1 != 0;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsRead);
            _item.isRead = _tmp_2 != 0;
            _item.latitude = _cursor.getDouble(_cursorIndexOfLatitude);
            _item.longitude = _cursor.getDouble(_cursorIndexOfLongitude);
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _item.direction = null;
            } else {
              _item.direction = _cursor.getString(_cursorIndexOfDirection);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<SmsMessage>> getFraudMessages() {
    final String _sql = "SELECT * FROM sms_messages WHERE is_fraud=1 ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"sms_messages"}, false, new Callable<List<SmsMessage>>() {
      @Override
      @Nullable
      public List<SmsMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsFraud = CursorUtil.getColumnIndexOrThrow(_cursor, "is_fraud");
          final int _cursorIndexOfFraudProbability = CursorUtil.getColumnIndexOrThrow(_cursor, "fraud_probability");
          final int _cursorIndexOfConfidenceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence_level");
          final int _cursorIndexOfRiskFactors = CursorUtil.getColumnIndexOrThrow(_cursor, "risk_factors");
          final int _cursorIndexOfAnalysisResult = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis_result");
          final int _cursorIndexOfApiRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "api_record_id");
          final int _cursorIndexOfIsBlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "is_blocked");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "is_read");
          final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
          final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<SmsMessage> _result = new ArrayList<SmsMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SmsMessage _item;
            _item = new SmsMessage();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _item.sender = null;
            } else {
              _item.sender = _cursor.getString(_cursorIndexOfSender);
            }
            if (_cursor.isNull(_cursorIndexOfMessage)) {
              _item.message = null;
            } else {
              _item.message = _cursor.getString(_cursorIndexOfMessage);
            }
            _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFraud);
            _item.isFraud = _tmp != 0;
            _item.fraudProbability = _cursor.getDouble(_cursorIndexOfFraudProbability);
            if (_cursor.isNull(_cursorIndexOfConfidenceLevel)) {
              _item.confidenceLevel = null;
            } else {
              _item.confidenceLevel = _cursor.getString(_cursorIndexOfConfidenceLevel);
            }
            if (_cursor.isNull(_cursorIndexOfRiskFactors)) {
              _item.riskFactors = null;
            } else {
              _item.riskFactors = _cursor.getString(_cursorIndexOfRiskFactors);
            }
            if (_cursor.isNull(_cursorIndexOfAnalysisResult)) {
              _item.analysisResult = null;
            } else {
              _item.analysisResult = _cursor.getString(_cursorIndexOfAnalysisResult);
            }
            _item.apiRecordId = _cursor.getInt(_cursorIndexOfApiRecordId);
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsBlocked);
            _item.isBlocked = _tmp_1 != 0;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsRead);
            _item.isRead = _tmp_2 != 0;
            _item.latitude = _cursor.getDouble(_cursorIndexOfLatitude);
            _item.longitude = _cursor.getDouble(_cursorIndexOfLongitude);
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _item.direction = null;
            } else {
              _item.direction = _cursor.getString(_cursorIndexOfDirection);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<SmsMessage> getPendingMessages() {
    final String _sql = "SELECT * FROM sms_messages WHERE status='pending' ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfIsFraud = CursorUtil.getColumnIndexOrThrow(_cursor, "is_fraud");
      final int _cursorIndexOfFraudProbability = CursorUtil.getColumnIndexOrThrow(_cursor, "fraud_probability");
      final int _cursorIndexOfConfidenceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence_level");
      final int _cursorIndexOfRiskFactors = CursorUtil.getColumnIndexOrThrow(_cursor, "risk_factors");
      final int _cursorIndexOfAnalysisResult = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis_result");
      final int _cursorIndexOfApiRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "api_record_id");
      final int _cursorIndexOfIsBlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "is_blocked");
      final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "is_read");
      final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
      final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
      final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final List<SmsMessage> _result = new ArrayList<SmsMessage>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final SmsMessage _item;
        _item = new SmsMessage();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfSender)) {
          _item.sender = null;
        } else {
          _item.sender = _cursor.getString(_cursorIndexOfSender);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _item.message = null;
        } else {
          _item.message = _cursor.getString(_cursorIndexOfMessage);
        }
        _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsFraud);
        _item.isFraud = _tmp != 0;
        _item.fraudProbability = _cursor.getDouble(_cursorIndexOfFraudProbability);
        if (_cursor.isNull(_cursorIndexOfConfidenceLevel)) {
          _item.confidenceLevel = null;
        } else {
          _item.confidenceLevel = _cursor.getString(_cursorIndexOfConfidenceLevel);
        }
        if (_cursor.isNull(_cursorIndexOfRiskFactors)) {
          _item.riskFactors = null;
        } else {
          _item.riskFactors = _cursor.getString(_cursorIndexOfRiskFactors);
        }
        if (_cursor.isNull(_cursorIndexOfAnalysisResult)) {
          _item.analysisResult = null;
        } else {
          _item.analysisResult = _cursor.getString(_cursorIndexOfAnalysisResult);
        }
        _item.apiRecordId = _cursor.getInt(_cursorIndexOfApiRecordId);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsBlocked);
        _item.isBlocked = _tmp_1 != 0;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfIsRead);
        _item.isRead = _tmp_2 != 0;
        _item.latitude = _cursor.getDouble(_cursorIndexOfLatitude);
        _item.longitude = _cursor.getDouble(_cursorIndexOfLongitude);
        if (_cursor.isNull(_cursorIndexOfDirection)) {
          _item.direction = null;
        } else {
          _item.direction = _cursor.getString(_cursorIndexOfDirection);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public SmsMessage getMessageById(final int id) {
    final String _sql = "SELECT * FROM sms_messages WHERE id=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfIsFraud = CursorUtil.getColumnIndexOrThrow(_cursor, "is_fraud");
      final int _cursorIndexOfFraudProbability = CursorUtil.getColumnIndexOrThrow(_cursor, "fraud_probability");
      final int _cursorIndexOfConfidenceLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence_level");
      final int _cursorIndexOfRiskFactors = CursorUtil.getColumnIndexOrThrow(_cursor, "risk_factors");
      final int _cursorIndexOfAnalysisResult = CursorUtil.getColumnIndexOrThrow(_cursor, "analysis_result");
      final int _cursorIndexOfApiRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "api_record_id");
      final int _cursorIndexOfIsBlocked = CursorUtil.getColumnIndexOrThrow(_cursor, "is_blocked");
      final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "is_read");
      final int _cursorIndexOfLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "latitude");
      final int _cursorIndexOfLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "longitude");
      final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final SmsMessage _result;
      if (_cursor.moveToFirst()) {
        _result = new SmsMessage();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfSender)) {
          _result.sender = null;
        } else {
          _result.sender = _cursor.getString(_cursorIndexOfSender);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _result.message = null;
        } else {
          _result.message = _cursor.getString(_cursorIndexOfMessage);
        }
        _result.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsFraud);
        _result.isFraud = _tmp != 0;
        _result.fraudProbability = _cursor.getDouble(_cursorIndexOfFraudProbability);
        if (_cursor.isNull(_cursorIndexOfConfidenceLevel)) {
          _result.confidenceLevel = null;
        } else {
          _result.confidenceLevel = _cursor.getString(_cursorIndexOfConfidenceLevel);
        }
        if (_cursor.isNull(_cursorIndexOfRiskFactors)) {
          _result.riskFactors = null;
        } else {
          _result.riskFactors = _cursor.getString(_cursorIndexOfRiskFactors);
        }
        if (_cursor.isNull(_cursorIndexOfAnalysisResult)) {
          _result.analysisResult = null;
        } else {
          _result.analysisResult = _cursor.getString(_cursorIndexOfAnalysisResult);
        }
        _result.apiRecordId = _cursor.getInt(_cursorIndexOfApiRecordId);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsBlocked);
        _result.isBlocked = _tmp_1 != 0;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfIsRead);
        _result.isRead = _tmp_2 != 0;
        _result.latitude = _cursor.getDouble(_cursorIndexOfLatitude);
        _result.longitude = _cursor.getDouble(_cursorIndexOfLongitude);
        if (_cursor.isNull(_cursorIndexOfDirection)) {
          _result.direction = null;
        } else {
          _result.direction = _cursor.getString(_cursorIndexOfDirection);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int isSenderBlocked(final String sender) {
    final String _sql = "SELECT COUNT(*) FROM sms_messages WHERE sender=? AND is_blocked=1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sender == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sender);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<Integer> getUnreadFraudCount() {
    final String _sql = "SELECT COUNT(*) FROM sms_messages WHERE is_fraud=1 AND is_read=0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"sms_messages"}, false, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public void deleteByIds(final List<Integer> ids) {
    __db.assertNotSuspendingTransaction();
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("DELETE FROM sms_messages WHERE id IN (");
    final int _inputSize = ids == null ? 1 : ids.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
    int _argIndex = 1;
    if (ids == null) {
      _stmt.bindNull(_argIndex);
    } else {
      for (Integer _item : ids) {
        if (_item == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, _item);
        }
        _argIndex++;
      }
    }
    __db.beginTransaction();
    try {
      _stmt.executeUpdateDelete();
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

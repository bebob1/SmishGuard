package com.smishguard.app.models;

import com.google.gson.annotations.SerializedName;

public class FeedbackResponse {
    @SerializedName("resultado")             private String resultado;
    @SerializedName("tipo_fallo")            private String tipoFallo;
    @SerializedName("message_id")            private int messageId;
    @SerializedName("message_id_eliminado")  private int messageIdEliminado;
    @SerializedName("user_id")               private int userId;
    @SerializedName("audit_id")              private int auditId;
    @SerializedName("failure_id")            private int failureId;

    public String getResultado()          { return resultado; }
    public String getTipoFallo()          { return tipoFallo; }
    public int getMessageId()             { return messageId; }
    public int getMessageIdEliminado()    { return messageIdEliminado; }
    public int getUserId()                { return userId; }
    public int getAuditId()               { return auditId; }
    public int getFailureId()             { return failureId; }
}

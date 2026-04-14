package com.smishguard.app.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse {
    @SerializedName("es_fraudulento")    private boolean esFraudulento;
    @SerializedName("probabilidad_fraude") private double probabilidadFraude;
    @SerializedName("nivel_confianza")   private String nivelConfianza;
    @SerializedName("factores_riesgo")   private List<String> factoresRiesgo;
    @SerializedName("mensaje_resultado") private String mensajeResultado;
    @SerializedName("id_registro")       private int idRegistro;

    public boolean isEsFraudulento()        { return esFraudulento; }
    public double getProbabilidadFraude()    { return probabilidadFraude; }
    public String getNivelConfianza()        { return nivelConfianza; }
    public List<String> getFactoresRiesgo() { return factoresRiesgo; }
    public String getMensajeResultado()      { return mensajeResultado; }
    public int getIdRegistro()               { return idRegistro; }
}

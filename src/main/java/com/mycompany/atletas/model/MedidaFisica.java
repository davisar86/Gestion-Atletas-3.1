package com.mycompany.atletas.model;

/**
 * Representa un registro de medidas físicas de un atleta en una fecha específica.
 * Mapea la tabla 'medidas_atleta'.
 */
public class MedidaFisica {

    private int idMedicion;
    private int idAtleta;
    private String fechaMedicion; // Formato texto (YYYY-MM-DD o DD/MM/AAAA)
    private double estaturaCm;
    private double pesoKg;
    private double envergaduraCm;
    private double saltoPasivoCm;
    private double saltoActivoCm;
    private double distanciaBloqueoCm;

    public MedidaFisica() {
    }

    public MedidaFisica(int idMedicion, int idAtleta, String fechaMedicion, 
                        double estaturaCm, double pesoKg, double envergaduraCm, 
                        double saltoPasivoCm, double saltoActivoCm, double distanciaBloqueoCm) {
        this.idMedicion = idMedicion;
        this.idAtleta = idAtleta;
        this.fechaMedicion = fechaMedicion;
        this.estaturaCm = estaturaCm;
        this.pesoKg = pesoKg;
        this.envergaduraCm = envergaduraCm;
        this.saltoPasivoCm = saltoPasivoCm;
        this.saltoActivoCm = saltoActivoCm;
        this.distanciaBloqueoCm = distanciaBloqueoCm;
    }

    // --- Getters ---
    public int getIdMedicion() { return idMedicion; }
    public int getIdAtleta() { return idAtleta; }
    public String getFechaMedicion() { return fechaMedicion; }
    public double getEstaturaCm() { return estaturaCm; }
    public double getPesoKg() { return pesoKg; }
    public double getEnvergaduraCm() { return envergaduraCm; }
    public double getSaltoPasivoCm() { return saltoPasivoCm; }
    public double getSaltoActivoCm() { return saltoActivoCm; }
    public double getDistanciaBloqueoCm() { return distanciaBloqueoCm; }

    // --- Setters ---
    public void setIdMedicion(int idMedicion) { this.idMedicion = idMedicion; }
    public void setIdAtleta(int idAtleta) { this.idAtleta = idAtleta; }
    public void setFechaMedicion(String fechaMedicion) { this.fechaMedicion = fechaMedicion; }
    public void setEstaturaCm(double estaturaCm) { this.estaturaCm = estaturaCm; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }
    public void setEnvergaduraCm(double envergaduraCm) { this.envergaduraCm = envergaduraCm; }
    public void setSaltoPasivoCm(double saltoPasivoCm) { this.saltoPasivoCm = saltoPasivoCm; }
    public void setSaltoActivoCm(double saltoActivoCm) { this.saltoActivoCm = saltoActivoCm; }
    public void setDistanciaBloqueoCm(double distanciaBloqueoCm) { this.distanciaBloqueoCm = distanciaBloqueoCm; }

    @Override
    public String toString() {
        return "MedidaFisica{" + "Fecha=" + fechaMedicion + ", Estatura=" + estaturaCm + ", Peso=" + pesoKg + '}';
    }
}
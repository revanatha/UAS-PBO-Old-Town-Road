/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oldtownroad.model;

import java.io.Serializable;

/**
 *
 * @author Kelompok 7
 */
public class Pembeli implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String idPembeli;
    private final String namaPembeli;
    private final String noKontak;
    
    public Pembeli(String idPembeli, String namaPembeli, String noKontak)  {
        this.idPembeli = idPembeli;
        this.namaPembeli = namaPembeli;
        this.noKontak = noKontak;
    }
    
    public String getIdPembeli() { return idPembeli; }
    public String getNamaPembeli() { return namaPembeli; }
    public String getNoKontak() { return noKontak; }
}

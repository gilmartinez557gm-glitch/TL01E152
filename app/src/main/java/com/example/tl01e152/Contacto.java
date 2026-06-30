package com.example.tl01e152;

public class Contacto {

    private int id;
    private String pais;
    private String nombre;
    private String telefono;
    private String nota;
    private String imagen;


    public Contacto(String pais, String nombre, String telefono, String nota, String imagen) {

        this.pais = pais;
        this.nombre = nombre;
        this.telefono = telefono;
        this.nota = nota;
        this.imagen = imagen;

    }


    public int getId() {
        return id;
    }


    public String getPais() {
        return pais;
    }


    public String getNombre() {
        return nombre;
    }


    public String getTelefono() {
        return telefono;
    }


    public String getNota() {
        return nota;
    }


    public String getImagen() {
        return imagen;
    }
}
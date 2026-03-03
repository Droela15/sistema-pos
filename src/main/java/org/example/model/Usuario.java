package org.example.model;

public class Usuario { // Modelo de datos para la tabla Usuario
    // Atributos que representan las columnas de la tabla Usuario
    private int id;
    private String nombre;
    private String username;
    private String password;
    private String rol;

    // Constructor vacio (para frameworks que lo requieran)
    public Usuario(){
    }

    // constructor con parametros(para facilitar la creacion de objetos Usuario)
    public Usuario(int id, String nombre, String username, String password, String rol){ // Inicializa los atributos del objeto Usuario
        // Asignacion de parametros a los atributos
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }
    // Getters y Setters para cada atributo (metodos para acceder y modificar los atributos privados)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    // Sobrescribir el metodo toString() para representar el objeto Usuario como una cadena
    @Override
    public String toString() {
        return nombre; // <--- Esto es lo único que queremos que se vea
    }

}

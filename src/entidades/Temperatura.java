package entidades;

import java.time.LocalDate;

public class Temperatura{
private String ciudad;
private LocalDate fecha;
private double Temperatura;

public Temperatura(String ciudad, LocalDate fecha, double temperatura) {
    this.ciudad = ciudad;
    this.fecha = fecha;
    this.Temperatura = temperatura;
}

public String getCiudad() {
    return ciudad;
}

public void setCiudad(String ciudad) {
    this.ciudad = ciudad;
}

public LocalDate getFecha() {
    return fecha;
}

public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
}

public double getTemperatura() {
    return Temperatura;
}

public void setTemperatura(double temperatura) {
    Temperatura = temperatura;
}
}
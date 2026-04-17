package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import entidades.Temperatura;

public class CambioTemperaturaServicio {

    // ✔ LEE EL CSV SIN FUGA DE RECURSOS
    public static List<Temperatura> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("d/M/yyyy");

        try (Stream<String> lineas = Files.lines(Paths.get(nombreArchivo))) {

            return lineas.skip(1)
                    .map(linea -> linea.split(","))
                    .map(textos -> new Temperatura(
                            textos[0],
                            LocalDate.parse(textos[1], formatoFecha),
                            Double.parseDouble(textos[2])
                    ))
                    .collect(Collectors.toList());

        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    // ✔ LISTA DE CIUDADES
    public static List<String> getCiudades(List<Temperatura> temperaturas) {
        return temperaturas.stream()
                .map(Temperatura::getCiudad)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ✔ FILTRAR POR CIUDAD Y RANGO DE FECHAS
    public static List<Temperatura> getTemperatura(List<Temperatura> temperaturas,
            String ciudad, LocalDate desde, LocalDate hasta) {

        return temperaturas.stream()
                .filter(item -> item.getCiudad().equals(ciudad)
                        && !(item.getFecha().isBefore(desde) || item.getFecha().isAfter(hasta)))
                .collect(Collectors.toList());
    }

    // ✔ MAPA PARA LA GRÁFICA (SIN ERROR DE CLAVES DUPLICADAS)
    public static Map<LocalDate, Double> getGrficaTempertura(List<Temperatura> temperaturas) {
        return temperaturas.stream()
                .collect(Collectors.toMap(
                        Temperatura::getFecha,
                        Temperatura::getTemperatura,
                        (v1, v2) -> v2 // si se repite la fecha, se queda el último
                ));
    }

    // ✔ ESTADÍSTICAS
    public static double getMaximo(List<Double> datos) {
        return datos.isEmpty() ? 0 :
                datos.stream()
                        .mapToDouble(Double::doubleValue)
                        .max()
                        .orElse(0);
    }

    public static double getMinimo(List<Double> datos) {
        return datos.isEmpty() ? 0 :
                datos.stream()
                        .mapToDouble(Double::doubleValue)
                        .min()
                        .orElse(0);
    }

    // ✔ MODA
    public static double getTemperaturaModa(List<Temperatura> temperaturas) {
        return temperaturas.stream()
                .collect(Collectors.groupingBy(
                        Temperatura::getTemperatura,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Double.NaN);
    }

    // ✔ MEDIANA
    public static double getMediana(List<Double> datos) {
        if (datos.isEmpty()) {
            return 0;
        }

        var datosOrdenados = datos.stream().sorted().collect(Collectors.toList());
        var n = datosOrdenados.size();

        return n % 2 == 0
                ? (datosOrdenados.get(n / 2) + datosOrdenados.get(n / 2 - 1)) / 2
                : datosOrdenados.get(n / 2);
    }

    // ✔ TEMPERATURA MÁS ALTA
    public static Temperatura getTemperaturaMasAlta(List<Temperatura> temperaturas) {
        return temperaturas.stream()
                .max(Comparator.comparingDouble(Temperatura::getTemperatura))
                .orElse(null);
    }

    // ✔ TEMPERATURA MÁS BAJA
    public static Temperatura gTemperaturaMasBaja(List<Temperatura> temperaturas) {
        return temperaturas.stream()
                .min(Comparator.comparingDouble(Temperatura::getTemperatura))
                .orElse(null);
    }
}

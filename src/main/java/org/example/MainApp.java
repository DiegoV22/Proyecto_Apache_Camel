package org.example;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

public class MainApp {
    public static void main(String[] args) throws Exception {
        Main main = new Main();

        main.configure().addRoutesBuilder(new RouteBuilder() {
            @Override
            public void configure() {

                from("file:data/input?delete=true")
                    .routeId("ruta-csv-clinica")
                    .log("Archivo recibido: ${file:name}")

                    .process(new CsvValidationProcessor())

                    .choice()
                        .when(exchangeProperty("valido").isEqualTo(true))

    .process(exchange -> {
        String originalName = exchange.getIn().getHeader("CamelFileNameOnly", String.class);

        String nameWithoutExt = originalName.replace(".csv", "");

        String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd_HHmmss")
                .format(new java.util.Date());

        String newFileName = nameWithoutExt + "_" + timestamp + ".csv";

        exchange.setProperty("archivoArchivado", newFileName);
    })

                            .log("Archivo válido: ${file:name}")

                            .to("file:data/output")

                            .toD("file:data/archive?fileName=${exchangeProperty.archivoArchivado}")

                            .log("Archivo archivado correctamente: ${exchangeProperty.archivoArchivado}")
                        .otherwise()
                            .log("Archivo inválido: ${file:name} - Motivo: ${exchangeProperty.motivoError}")
                            .to("file:data/error")
                    .end();
            }
        });

        main.run(args);
    }
}
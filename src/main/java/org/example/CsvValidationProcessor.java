package org.example;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;

public class CsvValidationProcessor implements Processor {

    @Override
    public void process(Exchange exchange) throws Exception {
        String body = exchange.getIn().getBody(String.class);

        if (body == null || body.trim().isEmpty()) {
            exchange.setProperty("valido", false);
            exchange.setProperty("motivoError", "Archivo vacío");
            return;
        }

        String[] lines = body.split("\\r?\\n");

        if (lines.length < 2) {
            exchange.setProperty("valido", false);
            exchange.setProperty("motivoError", "El archivo no tiene datos");
            return;
        }

        String expectedHeader = "patient_id,full_name,appointment_date,insurance_code";
        String actualHeader = lines[0].trim();

        if (!actualHeader.equals(expectedHeader)) {
            exchange.setProperty("valido", false);
            exchange.setProperty("motivoError", "Header incorrecto");
            return;
        }

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();

            if (line.isEmpty()) {
                exchange.setProperty("valido", false);
                exchange.setProperty("motivoError", "Fila vacía en línea " + (i + 1));
                return;
            }

            String[] cols = line.split(",", -1);

            if (cols.length != 4) {
                exchange.setProperty("valido", false);
                exchange.setProperty("motivoError", "Número incorrecto de columnas en línea " + (i + 1));
                return;
            }

            String patientId = cols[0].trim();
            String fullName = cols[1].trim();
            String appointmentDate = cols[2].trim();
            String insuranceCode = cols[3].trim();

            if (patientId.isEmpty() || fullName.isEmpty() || appointmentDate.isEmpty() || insuranceCode.isEmpty()) {
                exchange.setProperty("valido", false);
                exchange.setProperty("motivoError", "Campos vacíos en línea " + (i + 1));
                return;
            }

            if (!appointmentDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                exchange.setProperty("valido", false);
                exchange.setProperty("motivoError", "Fecha inválida en línea " + (i + 1));
                return;
            }

            if (!(insuranceCode.equals("IESS") ||
                  insuranceCode.equals("PRIVADO") ||
                  insuranceCode.equals("NINGUNO"))) {
                exchange.setProperty("valido", false);
                exchange.setProperty("motivoError", "Insurance_code inválido en línea " + (i + 1));
                return;
            }
        }

        exchange.setProperty("valido", true);
    }
}
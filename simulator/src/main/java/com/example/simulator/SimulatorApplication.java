package com.example.simulator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.eclipse.californium.core.CoapClient;
import org.eclipse.californium.core.CoapResponse;
import org.eclipse.californium.core.coap.MediaTypeRegistry;
import org.eclipse.californium.elements.exception.ConnectorException;

import java.io.IOException;
import java.time.Instant;
import java.util.Locale;

@SpringBootApplication
public class SimulatorApplication {

    @Value("{gateway.url}")
    private static String gateway_url;
    public static void main(String[] args) throws IOException, InterruptedException, ConnectorException {   

        CoapClient client = new CoapClient(gateway_url);

        while(true){
            double valor = Math.random()*100;
            String payload = String.format("""
                {
                    "sensorId": "sensor-01",
                    "tipo": "temperatura",
                    "valor": %s,
                    "timestamp": "%s"
                }
                """, String.format(Locale.US, "%.2f", valor), Instant.now().toString());

            CoapResponse response = client.post(payload, MediaTypeRegistry.APPLICATION_JSON);

            System.out.println("Enviado: " + payload);
            if (response != null) {
                System.out.println("Resposta do gateway: " + response.getResponseText());
            } else {
                System.out.println("Nenhuma resposta do gateway.");
            }

            Thread.sleep(5000); // espera 2 segundos
        }
    }
}

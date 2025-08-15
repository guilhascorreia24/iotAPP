package com.example.gateway;

import org.eclipse.californium.core.CoapResource;
import org.eclipse.californium.core.CoapServer;
import org.eclipse.californium.core.server.resources.CoapExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

@SpringBootApplication
public class GatewayApplication {

    @Value("{backend.url}")
    private static String backend_url;
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);

        CoapServer server = new CoapServer(5683); // Porta padrão do CoAP

        server.add(new CoapResource("sensor") {
            @Override
            public void handlePOST(CoapExchange exchange) {
                String payload = exchange.getRequestText();
                System.out.println("Dado recebido do sensor (via CoAP): " + payload);
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> jsonMap = null;
                try {
                    jsonMap = mapper.readValue(payload, Map.class);
                } catch (JsonMappingException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } catch (JsonProcessingException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

                // Exemplo simples: assumindo que payload é apenas o valor do sensor
                // (por exemplo: "25.3")
                try {
                    // Montando um JSON para enviar
                    String json = String.format("""
                        {
                            "deviceID": "%s",
                            "deviceType": "temperatura",
                            "value": %s,
                            "timestamp": "%s"
                        }
                    """, jsonMap.get("sensorId"), jsonMap.get("valor"), jsonMap.get("timestamp"));

                    // Enviar via HTTP POST para o servidor REST
                    URL url = new URL(backend_url);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);
                    System.out.println(json);
                    
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(json.getBytes());
                        os.flush();
                    }

                    int responseCode = conn.getResponseCode();
                    System.out.println("Resposta da API: " + responseCode);
                } catch (Exception e) {
                    System.err.println("Erro ao enviar dados para o servidor: " + e.getMessage());
                }

                exchange.respond("Dados recebidos e encaminhados.");
            }
        });

        server.start();
        System.out.println("Servidor CoAP iniciado na porta 5683");
    }
}

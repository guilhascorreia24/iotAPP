package com.example.server.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.server.model.SensorDTO;
import com.example.server.service.SensorService;

@RestController
@RequestMapping("/api/sensors")
@CrossOrigin(origins="http://localhost:3000")
public class SensorDataController {

    private static final Logger logger = LoggerFactory.getLogger(SensorDataController.class);

    @Autowired
    private SensorService sensorService;

    @PostMapping("/dados")
    public ResponseEntity<String> receberDados(@RequestBody @Validated SensorDTO sensorData) throws InterruptedException, ExecutionException {
        logger.info("Recebido dado do sensor: ID={} | Tipo={} | Valor={} | Timestamp={}",
                sensorData.deviceID(),
                sensorData.deviceType(),
                sensorData.value(),
                sensorData.timestamp());
        String res=sensorService.saveData(sensorData);
        // Aqui você pode adicionar lógica de processamento ou enviar para Pub/Sub, Firestore, etc.

        return ResponseEntity.ok("Dados recebidos com sucesso."+ res);
    }

    @GetMapping({"/latest","/latest/{deviceid}"})
    public ResponseEntity<List<Map<String, Object>>> ultimosDados(@PathVariable(value="deviceid",required = false) String deviceID) throws InterruptedException, ExecutionException{
        List<Map<String,Object>> list=sensorService.last50Results(deviceID,50);
        return ResponseEntity.ok(list);
    }

    @GetMapping({"/criticalevents","/criticalevents{deviceid}"})
    public ResponseEntity<List<Map<String,Object>>> criticalEvents(@PathVariable(value="deviceid",required = false) String device_id) throws InterruptedException, ExecutionException{
        List<Map<String,Object>> list=sensorService.criticalEvents(device_id,50);
        return ResponseEntity.ok(list);
    }
}

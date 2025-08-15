package com.example.server.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.server.model.SensorDTO;
import com.example.server.model.SensorData;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Query.Direction;

@Service
public class SensorService {
    
    private static final Logger logger = LoggerFactory.getLogger(SensorService.class);
    @Autowired
    private Firestore firestore; 

    public String saveData(SensorDTO data) throws InterruptedException, ExecutionException{
        SensorData newdata=new SensorData();
        newdata.setDeviceID(data.deviceID());
        newdata.setDeviceType(data.deviceType());
        newdata.setValue(data.value());
        newdata.setTimestamp(data.timestamp());
        if(data.value()>50){
            ApiFuture<DocumentReference> critApiFuture=firestore.collection("sensor_data_critical").add(newdata);
            logger.info("value is greater than 50");
            return critApiFuture.get().getId();
        }else{
            ApiFuture<DocumentReference> future=firestore.collection("sensor_data").add(newdata);
            return future.get().getId();
        }
    }

    public List<Map<String, Object>> last50Results(String deviceid,int limit) throws InterruptedException, ExecutionException{
        System.out.println("device_id:"+deviceid);
        CollectionReference collectionReference=firestore.collection("sensor_data");
        ApiFuture<QuerySnapshot> list=collectionReference.limitToLast(limit).orderBy("timestamp", Direction.DESCENDING).get();
        if(deviceid!=null){
            list=collectionReference.whereEqualTo("deviceId", deviceid).limitToLast(limit).orderBy("timestamp",Direction.DESCENDING).get();
        }
        List<QueryDocumentSnapshot> docs = list.get().getDocuments();
        docs.stream().map(QueryDocumentSnapshot::getData).forEach(System.out::println);

        return docs.stream().map(QueryDocumentSnapshot::getData).toList();
    }

    public List<Map<String, Object>> criticalEvents(String deviceid,int limit) throws InterruptedException, ExecutionException {
                System.out.println("device_id:"+deviceid);
        CollectionReference collectionReference=firestore.collection("sensor_data_critical");
        ApiFuture<QuerySnapshot> list=collectionReference.limitToLast(limit).orderBy("timestamp", Direction.DESCENDING).get();
        if(deviceid!=null){
            list=collectionReference.whereEqualTo("deviceId", deviceid).limitToLast(limit).orderBy("timestamp",Direction.DESCENDING).get();
        }
        List<QueryDocumentSnapshot> docs = list.get().getDocuments();
        docs.stream().map(QueryDocumentSnapshot::getData).forEach(System.out::println);

        return docs.stream().map(QueryDocumentSnapshot::getData).toList();
    }


}

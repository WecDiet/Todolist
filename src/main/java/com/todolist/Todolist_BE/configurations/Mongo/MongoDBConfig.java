package com.todolist.Todolist_BE.configurations.Mongo;

import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;

import lombok.extern.slf4j.Slf4j;

@Configuration 
@Slf4j 
public class MongoDBConfig extends AbstractMongoClientConfiguration{
    
    @Value("${spring.data.mongodb.uri}")
    private String connectionURI;
    

    private ConnectionString connectionString(){
        return new ConnectionString(connectionURI);
    }


    @Override
    protected String getDatabaseName() {
        String db = connectionString().getDatabase();
        if (db == null) {
            throw new IllegalArgumentException("The database name is not specified in the MongoDB URI.");
        }
        return db;
    }

    @Bean 
    public MongoClientSettings mongoClientSettings(){
        log.info("Createing the MongoClientSettings for MongoClient & MongoTemplate.");
        return MongoClientSettings.builder()
                .applyConnectionString(connectionString())
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();
    }
    
}

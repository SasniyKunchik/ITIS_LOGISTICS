package ru.itis.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConfigReader {
    private static final String CONFIG_PATH = "C:\\Users\\VladL\\Documents\\IdeaProjects\\semestr_work_logistics\\src\\main\\resources\\application.properties";

    private static DatabaseConfigReader instance;

    private Properties properties;

    private DatabaseConfigReader(){
        properties = new Properties();
        try(FileInputStream fis = new FileInputStream(CONFIG_PATH)){
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getProperty(String key){
        return properties.getProperty(key);
    }

    public static synchronized DatabaseConfigReader getInstance(){
        if (instance == null){
            instance = new DatabaseConfigReader();
        }
        return instance;
    }

}

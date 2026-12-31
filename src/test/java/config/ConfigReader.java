package config;

import java.io.FileInputStream;
import java.util.Properties;

public class ConfigReader {

    private static Properties properties;
    static {
        try{
            FileInputStream fileInputStream = new FileInputStream("src/test/resources/config.properties");
            properties = new Properties();
            properties.load(fileInputStream);
            fileInputStream.close();
        }
        catch (Exception e)
        {
            throw new RuntimeException("Unable to load the file from configuration properties");
        }
    }

    public static String getProperty(String key)
    {
        return properties.getProperty(key);
    }
}

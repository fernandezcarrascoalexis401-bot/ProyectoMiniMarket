package pe.edu.pe.venta_ms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "arduino")
public class ArduinoConfig {

    private String port = "COM3";
    private int baudRate = 9600;
    private boolean enabled = false;

    public String getPort() { return port; }
    public void setPort(String port) { this.port = port; }
    public int getBaudRate() { return baudRate; }
    public void setBaudRate(int baudRate) { this.baudRate = baudRate; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
// component/ArduinoSerialListener.java
package pe.edu.pe.venta_ms.component;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pe.edu.pe.venta_ms.config.ArduinoConfig;
import pe.edu.pe.venta_ms.service.ArduinoScanService;

@Component
public class ArduinoSerialListener {

    private static final Logger log = LoggerFactory.getLogger(ArduinoSerialListener.class);

    private final ArduinoConfig config;
    private final ArduinoScanService arduinoScanService;
    private SerialPort serialPort;
    private final StringBuilder buffer = new StringBuilder();

    public ArduinoSerialListener(ArduinoConfig config, ArduinoScanService arduinoScanService) {
        this.config = config;
        this.arduinoScanService = arduinoScanService;
    }

    @PostConstruct
    public void iniciar() {
        if (!config.isEnabled()) {
            log.info("Arduino deshabilitado. Cambia arduino.enabled=true en application.yml para activarlo.");
            return;
        }

        serialPort = SerialPort.getCommPort(config.getPort());
        serialPort.setBaudRate(config.getBaudRate());

        if (!serialPort.openPort()) {
            log.error("No se pudo abrir el puerto {}. ¿Está el Arduino conectado?", config.getPort());
            return;
        }

        log.info("Arduino conectado en {} a {} baudios", config.getPort(), config.getBaudRate());

        serialPort.addDataListener(new SerialPortDataListener() {
            @Override
            public int getListeningEvents() {
                return SerialPort.LISTENING_EVENT_DATA_RECEIVED;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {
                byte[] data = event.getReceivedData();
                buffer.append(new String(data));

                int idx;
                while ((idx = buffer.indexOf("\n")) >= 0) {
                    String linea = buffer.substring(0, idx).trim();
                    buffer.delete(0, idx + 1);

                    if (linea.startsWith("CODIGO:")) {
                        String codigo = linea.substring(7).trim();
                        log.info("Arduino escaneó: {}", codigo);
                        procesarCodigo(codigo);
                    }
                }
            }
        });
    }

    private void procesarCodigo(String codigoBarras) {
        try {
            var resultado = arduinoScanService.procesarScan(codigoBarras);
            if (resultado.getProducto() != null) {
                log.info("Producto: {} | Precio: {} | Stock: {}",
                        resultado.getProducto().getNombre(),
                        resultado.getProducto().getPrecioVenta(),
                        resultado.getStockDisponible());
            } else {
                log.warn("Código {} no encontrado en el sistema", codigoBarras);
            }
        } catch (Exception e) {
            log.error("Error al procesar código {}: {}", codigoBarras, e.getMessage());
        }
    }

    @PreDestroy
    public void cerrar() {
        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
            log.info("Conexión con Arduino cerrada.");
        }
    }
}
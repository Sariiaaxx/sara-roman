package com.uem.insw.Model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * "Base de datos" del sistema: lee y sobrescribe el fichero orders.json.
 *
 * Se trabaja sobre el fichero físico src/main/resources/orders.json para que
 * los cambios (altas y bajas) persistan entre ejecuciones. Si el fichero no
 * existe todavía, la primera carga se hace desde el classpath.
 */
public class OrderRepository {

    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);

    public static final String DEFAULT_PATH = "src/main/resources/orders.json";
    private static final String CLASSPATH_RESOURCE = "orders.json";

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final File file;

    public OrderRepository() {
        this(DEFAULT_PATH);
    }

    public OrderRepository(String path) {
        this.file = new File(path);
    }

    /** Carga la lista de pedidos (del fichero en disco o, si no existe, del classpath). */
    public List<Order> load() throws IOException {
        if (file.exists()) {
            log.info("Cargando pedidos de {}", file.getAbsolutePath());
            return mapper.readValue(file, new TypeReference<List<Order>>() {
            });
        }
        try (InputStream is = OrderRepository.class.getClassLoader().getResourceAsStream(CLASSPATH_RESOURCE)) {
            if (is == null) {
                log.warn("No se encontró orders.json; se empieza con una lista vacía");
                return new ArrayList<>();
            }
            log.info("Cargando pedidos del classpath ({})", CLASSPATH_RESOURCE);
            return mapper.readValue(is, new TypeReference<List<Order>>() {
            });
        }
    }

    /** Sobrescribe el fichero JSON con la lista de pedidos recibida. */
    public void save(List<Order> orders) throws IOException {
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("No se pudo crear el directorio " + parent);
        }
        mapper.writeValue(file, orders);
        log.info("Guardados {} pedidos en {}", orders.size(), file.getAbsolutePath());
    }
}
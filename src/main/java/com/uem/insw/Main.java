package com.uem.insw;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.insw.Controller.OrderController;
import com.uem.insw.Model.Order;
import com.uem.insw.Model.OrderRepository;
import com.uem.insw.View.OrderView;

public class Main {
    // Declaración del logger de Logback
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            OrderRepository repository = new OrderRepository();

            // Guardar el resultado en una lista de pedidos
            List<Order> orders = repository.load();

            // Para cada pedido, hacer un log.debug
            for (Order order : orders) {
                log.debug("Loaded order: {}", order.getId());
            }

            // Initialize MVC
            OrderView view = new OrderView();
            new OrderController(view, orders, repository);

        } catch (Exception e) {
            System.err.println("Error al procesar el archivo JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
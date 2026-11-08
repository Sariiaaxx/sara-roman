package com.uem.insw.Controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.insw.Model.Order;
import com.uem.insw.Model.Searcher;
import com.uem.insw.View.OrderView;

public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    // Atributo de clase OrderView
    private OrderView view;
    // Lista de orders
    private List<Order> orders;
    // Atributo de clase Searcher
    private Searcher searcher;

    public OrderController(OrderView view, List<Order> orders) {
        // Initialize attributes
        this.view = view;
        this.orders = orders;
        this.searcher = new Searcher();

        // Adding action listener to the search button, call searchOrder on click
        this.view.getSearchButton().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchOrder();
            }
        });
    }

    private void searchOrder() {
        String id = view.getSearchId();

        if (id == null || id.isEmpty()) {
            view.displayMessage("Por favor, introduce un ID.");
            return;
        }

        // Buscar el pedido en la lista iterando
        Order foundOrder = null;
        for (Order order : orders) {
            if (order.getId().equals(id)) {
                foundOrder = order;
                break;
            }
        }

        // Mostrar información si se encuentra, o mensaje de error si no
        if (foundOrder != null) {
            // Pasamos el pedido y el tipo de cambio (rate)
            view.displayOrder(foundOrder, 1.162976); 
            log.info("Pedido encontrado: {}", id);
        } else {
            view.displayMessage("Order not found.");
            log.info("Pedido no encontrado: {}", id);
        }
    }
}
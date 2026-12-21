package com.uem.insw.Controller;

import java.io.IOException;
import java.util.List;

import javax.swing.SwingWorker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.insw.Model.ExchangeRateService;
import com.uem.insw.Model.Order;
import com.uem.insw.Model.OrderRepository;
import com.uem.insw.Model.Searcher;
import com.uem.insw.View.OrderView;

public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    // Atributo de clase OrderView
    private OrderView view;
    // Lista de orders (en memoria)
    private List<Order> orders;
    // Atributo de clase Searcher
    private Searcher searcher;
    // Acceso al fichero JSON
    private OrderRepository repository;
    // Servicio externo para el tipo de cambio EUR/USD
    private ExchangeRateService exchangeService = new ExchangeRateService();

    public OrderController(OrderView view, List<Order> orders, OrderRepository repository) {
        this.view = view;
        this.orders = orders;
        this.repository = repository;
        this.searcher = new Searcher();

        // Primera pantalla: mostrar la lista de ids
        this.view.displayOrderIds(orders);

        this.view.getSearchButton().addActionListener(e -> searchOrder());
        this.view.getCreateButton().addActionListener(e -> createOrder());
        this.view.getDeleteButton().addActionListener(e -> deleteOrder());

        // Al seleccionar un id de la lista se rellena el buscador y se muestra el detalle
        this.view.getIdList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && view.getSelectedListId() != null) {
                view.setSearchId(view.getSelectedListId());
                searchOrder();
            }
        });
    }

    private Order findById(String id) {
        for (Order order : orders) {
            if (order.getId().equals(id)) {
                return order;
            }
        }
        return null;
    }

    /**
     * Muestra el pedido consultando el tipo de cambio actual en segundo plano
     * para no bloquear la interfaz. Si el servicio falla, se muestra solo en euros.
     */
    private void showOrder(Order order) {
        new SwingWorker<Double, Void>() {
            @Override
            protected Double doInBackground() throws Exception {
                return exchangeService.getEurUsdRate();
            }

            @Override
            protected void done() {
                Double rate = null;
                try {
                    rate = get();
                } catch (Exception ex) {
                    log.warn("No se pudo obtener el tipo de cambio", ex);
                }
                view.displayOrder(order, rate);
            }
        }.execute();
    }

    private void searchOrder() {
        String id = view.getSearchId();

        if (id == null || id.isEmpty()) {
            view.displayMessage("Por favor, introduce un ID.");
            return;
        }

        Order foundOrder = findById(id);

        if (foundOrder != null) {
            showOrder(foundOrder);
            log.info("Pedido encontrado: {}", id);
        } else {
            view.displayMessage("Order not found.");
            log.info("Pedido no encontrado: {}", id);
        }
    }

    /** Devuelve un mensaje de error si el pedido no es válido, o null si lo es. */
    private String validateNewOrder(Order order) {
        if (order.getId() == null || order.getId().isEmpty()) {
            return "El Id del pedido es obligatorio.";
        }
        if (findById(order.getId()) != null) {
            return "Ya existe un pedido con el Id \"" + order.getId() + "\". El Id debe ser único.";
        }
        if (order.getArticles() == null || order.getArticles().isEmpty()) {
            return "El pedido debe contener al menos un artículo.";
        }
        return null;
    }

    private void createOrder() {
        Order newOrder = view.showCreateOrderDialog(this::validateNewOrder);
        if (newOrder == null) {
            return; // cancelado
        }

        orders.add(newOrder);
        try {
            repository.save(orders); // sobrescribe orders.json
        } catch (IOException ex) {
            orders.remove(newOrder); // deshacer el cambio en memoria
            log.error("Error al guardar el pedido {}", newOrder.getId(), ex);
            view.showError("No se pudo guardar el pedido: " + ex.getMessage());
            return;
        }

        view.displayOrderIds(orders);
        view.setSearchId(newOrder.getId());
        showOrder(newOrder);
        log.info("Pedido creado: {}", newOrder.getId());
    }

    private void deleteOrder() {
        // Se borra el seleccionado en la lista o, si no hay, el indicado en el buscador
        String id = view.getSelectedListId();
        if (id == null) {
            id = view.getSearchId();
        }
        if (id == null || id.isEmpty()) {
            view.displayMessage("Selecciona un pedido de la lista o introduce un ID para borrarlo.");
            return;
        }

        Order order = findById(id);
        if (order == null) {
            view.displayMessage("Order not found.");
            return;
        }

        if (!view.confirm("¿Seguro que quieres borrar el pedido " + id + "?")) {
            return;
        }

        int index = orders.indexOf(order);
        orders.remove(order);
        try {
            repository.save(orders); // sobrescribe orders.json
        } catch (IOException ex) {
            orders.add(index, order); // deshacer el cambio en memoria
            log.error("Error al borrar el pedido {}", id, ex);
            view.showError("No se pudo borrar el pedido: " + ex.getMessage());
            return;
        }

        view.displayOrderIds(orders);
        view.setSearchId("");
        view.displayMessage("Pedido " + id + " borrado.");
        log.info("Pedido borrado: {}", id);
    }
}

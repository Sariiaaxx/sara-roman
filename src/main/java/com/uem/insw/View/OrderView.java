package com.uem.insw.View;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import com.uem.insw.Model.Article;
import com.uem.insw.Model.Order;

public class OrderView extends JFrame {
    private JTextField searchField = new JTextField(10);
    private JButton searchButton = new JButton("Search");
    private JTextArea resultArea = new JTextArea(12, 40);

    // Lista de ids de pedidos (primera pantalla)
    private DefaultListModel<String> idListModel = new DefaultListModel<>();
    private JList<String> idList = new JList<>(idListModel);

    private JButton createButton = new JButton("Crear pedido");
    private JButton deleteButton = new JButton("Borrar pedido");

    public OrderView() {
        setTitle("Order Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Icono de la aplicación (src/main/resources/app.png)
        java.net.URL iconUrl = OrderView.class.getResource("/app.png");
        if (iconUrl != null) {
            setIconImage(new javax.swing.ImageIcon(iconUrl).getImage());
        }

        // Zona superior: búsqueda
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Order ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        add(searchPanel, BorderLayout.NORTH);

        // Zona izquierda: lista de ids de pedidos
        idList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(idList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Pedidos disponibles"));
        listScroll.setPreferredSize(new java.awt.Dimension(160, 250));
        add(listScroll, BorderLayout.WEST);

        // Zona central: detalle del pedido
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Zona inferior: crear / borrar
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(createButton);
        buttons.add(deleteButton);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
        setVisible(true);
    }

    public String getSearchId() {
        return searchField.getText().trim();
    }

    public void setSearchId(String id) {
        searchField.setText(id);
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JButton getCreateButton() {
        return createButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JList<String> getIdList() {
        return idList;
    }

    /** Id seleccionado en la lista, o null si no hay ninguno. */
    public String getSelectedListId() {
        return idList.getSelectedValue();
    }

    /** Refresca la lista de ids con los pedidos actuales. */
    public void displayOrderIds(List<Order> orders) {
        idListModel.clear();
        for (Order o : orders) {
            idListModel.addElement(o.getId());
        }
    }

    /** rate = USD por 1 EUR; si es null, el tipo de cambio no está disponible. */
    public void displayOrder(Order order, Double rate) {
        String texto = "Order " + order.getId() + ":\n";

        if (order.getArticles() != null) {
            for (Article a : order.getArticles()) {
                texto += a.getName() + " x" + a.getCantidad() + " @ " + a.getPrecio() + "€ "
                        + "(discount " + a.getDescuento() + "%) = " + a.GetDiscountedamount() + "€\n";
            }
        }

        double grossTotal = order.GetGrossTotal();
        double discountedTotal = order.GetDiscountedTotal();

        texto += "Gross total: " + grossTotal + "€\n";
        texto += "Discounted total: " + discountedTotal + "€\n";

        // Aplicar el tipo de cambio EUR/USD obtenido del servicio externo
        if (rate != null) {
            texto += "Exchange rate EUR/USD: " + rate + "\n";
            texto += "Gross total (USD): " + (grossTotal * rate) + "$\n";
            texto += "Discounted total (USD): " + (discountedTotal * rate) + "$";
        } else {
            texto += "Importes en USD no disponibles (no se pudo obtener el tipo de cambio).";
        }

        resultArea.setText(texto);
    }

    // Método extra para mostrar "Order not found"
    public void displayMessage(String message) {
        resultArea.setText(message);
    }

    /** Pide confirmación (Sí/No) al usuario. */
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Muestra un aviso emergente. */
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Abre el formulario de alta; devuelve el pedido creado o null si se canceló. */
    public Order showCreateOrderDialog(Function<Order, String> validator) {
        return new OrderFormDialog(this, validator).showDialog();
    }
}
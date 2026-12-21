package com.uem.insw.View;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import com.uem.insw.Model.Article;
import com.uem.insw.Model.Order;

/**
 * Formulario modal para crear un pedido. La validación del pedido (p. ej. que
 * el Id sea único) la hace el controlador mediante el validador recibido: si
 * devuelve un mensaje, se muestra y el formulario sigue abierto.
 */
public class OrderFormDialog extends JDialog {

    private final JTextField idField = new JTextField(12);
    private final JTextField nameField = new JTextField(10);
    private final JTextField quantityField = new JTextField(4);
    private final JTextField priceField = new JTextField(6);
    private final JTextField discountField = new JTextField("0", 4);

    private final DefaultListModel<String> articlesModel = new DefaultListModel<>();
    private final List<Article> articles = new ArrayList<>();

    private Order result;

    public OrderFormDialog(JFrame owner, Function<Order, String> validator) {
        super(owner, "Nuevo pedido", true);
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Id del pedido:"));
        top.add(idField);

        JPanel articleRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        articleRow.add(new JLabel("Artículo:"));
        articleRow.add(nameField);
        articleRow.add(new JLabel("Cantidad:"));
        articleRow.add(quantityField);
        articleRow.add(new JLabel("Precio:"));
        articleRow.add(priceField);
        articleRow.add(new JLabel("Dto. %:"));
        articleRow.add(discountField);
        JButton addButton = new JButton("Añadir artículo");
        articleRow.add(addButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(articleRow, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        JList<String> articlesList = new JList<>(articlesModel);
        JScrollPane scroll = new JScrollPane(articlesList);
        scroll.setPreferredSize(new java.awt.Dimension(560, 150));
        add(scroll, BorderLayout.CENTER);

        JButton removeButton = new JButton("Quitar seleccionado");
        JButton saveButton = new JButton("Guardar pedido");
        JButton cancelButton = new JButton("Cancelar");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(removeButton);
        bottom.add(saveButton);
        bottom.add(cancelButton);
        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addArticle());

        removeButton.addActionListener(e -> {
            int i = articlesList.getSelectedIndex();
            if (i >= 0) {
                articles.remove(i);
                articlesModel.remove(i);
            }
        });

        saveButton.addActionListener(e -> {
            Order order = new Order(idField.getText().trim(), new ArrayList<>(articles));
            String error = validator.apply(order);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Pedido no válido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            result = order;
            dispose();
        });

        cancelButton.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    private void addArticle() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            warn("El nombre del artículo es obligatorio.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            double discount = Double.parseDouble(discountField.getText().trim().replace(',', '.'));
            if (quantity <= 0 || price < 0) {
                warn("La cantidad debe ser mayor que 0 y el precio no puede ser negativo.");
                return;
            }
            if (discount < 0 || discount > 100) {
                warn("El descuento debe estar entre 0 y 100.");
                return;
            }
            articles.add(new Article(name, quantity, price, discount));
            articlesModel.addElement(name + " x" + quantity + " @ " + price + "$ (discount " + discount + "%)");
            nameField.setText("");
            quantityField.setText("");
            priceField.setText("");
            discountField.setText("0");
            nameField.requestFocusInWindow();
        } catch (NumberFormatException ex) {
            warn("Cantidad, precio y descuento deben ser números válidos.");
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Dato no válido", JOptionPane.WARNING_MESSAGE);
    }

    /** Muestra el formulario (bloquea hasta cerrarse) y devuelve el pedido creado, o null si se canceló. */
    public Order showDialog() {
        setVisible(true);
        return result;
    }
}
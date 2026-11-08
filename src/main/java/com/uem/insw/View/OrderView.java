package com.uem.insw.View;

import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.uem.insw.Model.Article;
import com.uem.insw.Model.Order;

public class OrderView extends JFrame {
    private JTextField searchField = new JTextField(10);
    private JButton searchButton = new JButton("Search");
    private JTextArea resultArea = new JTextArea(10, 40);

    public OrderView() {
        setTitle("Order Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        // Añadir los componentes a la vista
        add(new JLabel("Order ID:"));
        add(searchField);
        add(searchButton);
        
        // Añadir el area de resultados dentro de un JScrollPane
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea));

        pack();
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
        setVisible(true);
    }

    public String getSearchId() {
        return searchField.getText().trim();
    }

    public JButton getSearchButton() {
        return searchButton;
    }

   public void displayOrder(Order order, double rate) {
        String texto = "Order " + order.getId() + ":\n";
        
        if (order.getArticles() != null) {
            for (Article a : order.getArticles()) {
                texto += a.getName() + " x" + a.getCantidad() + " @ " + a.getPrecio() + "$ "
                       + "(discount " + a.getDescuento() + "%) = " + a.GetDiscountedamount() + "$\n";
            }
        }
        
        double grossTotal = order.GetGrossTotal();
        double discountedTotal = order.GetDiscountedTotal();
        
        texto += "Gross total: " + grossTotal + "$\n";
        texto += "Discounted total: " + discountedTotal + "$\n";
        
        // Aplicar el factor de conversión 
        texto += "Gross total (USD): " + (grossTotal * rate) + "$\n";
        texto += "Discounted total (USD): " + (discountedTotal * rate) + "$";
        
        resultArea.setText(texto);
    }
    
    // Método extra para mostrar "Order not found"
    public void displayMessage(String message) {
        resultArea.setText(message);
    }
}
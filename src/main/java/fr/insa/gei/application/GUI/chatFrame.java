package fr.insa.gei.application.GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class chatFrame extends JFrame{
    
    public chatFrame(String name){

        setTitle("Message with " + name);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setPreferredSize(new Dimension(400,500));
        setLayout(new BorderLayout());

        JButton sendButton = new JButton("Send");
        JTextField mField = new JTextField("message");

        JPanel p = new JPanel(new FlowLayout());

        p.add(mField);
        p.add(sendButton);

        JTextArea message = new JTextArea();
        message.setEditable(false);

        getContentPane().add(p, BorderLayout.PAGE_END);
        getContentPane().add(message, BorderLayout.CENTER);

        pack();
    }
}

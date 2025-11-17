/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.chatroom.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mycompany.chatroom.control.ClientHandle;
import com.mycompany.chatroom.models.Group;
import com.mycompany.chatroom.models.Message;
import java.awt.Color;
import java.awt.Component;
import java.awt.Rectangle;
import java.io.BufferedReader;
import java.io.PrintWriter;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

/**
 *
 * @author abdou
 */
public class homeScreen extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(homeScreen.class.getName());
    private String id_user;
    private String id_groupe;
    private BufferedReader bf;
    private PrintWriter pw;
    private JList<Group> groupList;
    private JPanel messagePanel;
    private JPanel groupePanel;
    
    /**
     * Creates new form homeScreen
     */
    public homeScreen(BufferedReader bf,PrintWriter pw,String id) {
        initComponents();
        FlatDarkLaf.setup();
        this.bf = bf;
        this.pw = pw;
        this.id_user = id;
        this.id_groupe = "1";
        groupePanel = new JPanel();
        groupePanel.setLayout(new BoxLayout(groupePanel, BoxLayout.Y_AXIS));
        groupePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        String groupes = new ClientHandle(this.bf,this.pw).get_groupes(this.id_user);
        DefaultListModel<Group> model = new DefaultListModel<>();
        
        if (groupes != null && !groupes.isBlank()) {
            String[] parts = groupes.split(",");
            for (String p : parts) {
                p = p.trim();
                if (p.isEmpty()) continue;
                    String[] kv = p.split(":", 2);
                    String gid = kv[0].trim();
                    String name = kv.length > 1 ? kv[1].trim() : ("Group " + gid);
                    model.addElement(new Group(gid, name));
            }
        }
        groupList = new JList<>(model);
        groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        groupList.setFixedCellHeight(36);

        groupList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Group) {
                    Group g = (Group) value;
                    setText(g.getTitle());
                    setBorder(BorderFactory.createLineBorder(Color.RED, 3, true));
                }
                return this;
            }
        });

        groupList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    
                    int idx = groupList.locationToIndex(evt.getPoint());
                    if (idx != -1) {
                        Rectangle cellBounds = groupList.getCellBounds(idx, idx);
                        if (cellBounds != null && cellBounds.contains(evt.getPoint())) {
                            Group clicked = ((DefaultListModel<Group>) groupList.getModel()).getElementAt(idx);
                            id_groupe = clicked.getId();
                            message.setText("");
                            new ClientHandle(bf,pw).get_messages(id_groupe);
                        }
                    }
                }
            }
        });
        jScrollPane1.setViewportView(groupList);
        new ClientHandle(bf,pw).get_messages(id_groupe);
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    String[] answer = new ClientHandle(homeScreen.this.bf, homeScreen.this.pw).listen().split(":", 2);
                    new Thread(() -> {
                        if (answer[0].equals("listen_groupe")){
                            String[] idg = answer[1].split(":", 2);
                            SwingUtilities.invokeLater(() -> {
                                DefaultListModel<Group> list = (DefaultListModel<Group>) groupList.getModel();
                                list.addElement(new Group(idg[0],idg[1]));
                                jScrollPane1.setViewportView(groupList);
                            });
                        }
                        if (answer[0].equals("listen_users")) {
                            SwingUtilities.invokeLater(() -> {
                                new add(homeScreen.this.bf, homeScreen.this.pw, homeScreen.this.id_user, answer[1]).setVisible(true); 
                            });
                        }
                        if (answer[0].equals("listen_messages")){
                            SwingUtilities.invokeLater(() -> {
                                initMessages(answer[1]);
                            });
                        }
                        if (answer[0].equals("listen_message")){
                            SwingUtilities.invokeLater(() -> {
                                String[] parts = answer[1].split(",");
                                if(parts[0].equals(id_groupe)){
                                    if (parts[1].equals(id_user)){
                                        JLabel label = new JLabel(parts[2]+":"+parts[3]);
                                        label.setAlignmentX(Component.RIGHT_ALIGNMENT);
                                        label.setBackground(Color.BLUE);
                                        label.setOpaque(true);
                                        messagePanel.add(label);
                                        messagePanel.add(Box.createVerticalStrut(5));
                                    }else{
                                        JLabel label = new JLabel(parts[1]+":"+parts[2]);
                                        label.setAlignmentX(Component.LEFT_ALIGNMENT);
                                        label.setBackground(Color.RED);
                                        label.setOpaque(true);
                                        messagePanel.add(label);
                                        messagePanel.add(Box.createVerticalStrut(5));
                                    }
                                    jScrollPane2.setViewportView(messagePanel);
                                }

                            });
                        }
                    }).start();
                }
            }
        }).start();
    }
    public void initMessages(String answer){
        String[] messages = answer.split(":");
        messagePanel.removeAll();
        if (!answer.isBlank()){
            for(String message:messages){
            String[] parts = message.split(",");
            if (parts[0].equals(id_user)){
                JLabel label = new JLabel(parts[1]+":"+parts[2]);
                label.setAlignmentX(Component.RIGHT_ALIGNMENT);
                label.setBackground(Color.BLUE);
                label.setOpaque(true);
                messagePanel.add(label);
                messagePanel.add(Box.createVerticalStrut(5));
            }else{
                JLabel label = new JLabel(parts[1]+":"+parts[2]);
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                label.setBackground(Color.RED);
                label.setOpaque(true);
                messagePanel.add(label);
                messagePanel.add(Box.createVerticalStrut(5));
            }
        }
        }
        jScrollPane2.setViewportView(messagePanel);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        message = new javax.swing.JTextField();
        send = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        add = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(900, 602));

        send.setText("send");
        send.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sendActionPerformed(evt);
            }
        });

        jScrollPane1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 255, 255), 1, true));

        add.setText("add +");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });

        jScrollPane2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(255, 0, 0), 1, true));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(add, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(message)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(send))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 713, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 2, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(add)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 566, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 554, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(message, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(send))))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void sendActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sendActionPerformed
            new ClientHandle(this.bf,this.pw).send_message(this.id_user,message.getText(),this.id_groupe);
            message.setText("");
    }//GEN-LAST:event_sendActionPerformed

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
               new ClientHandle(this.bf,this.pw).get_users();
    }//GEN-LAST:event_addActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextField message;
    private javax.swing.JButton send;
    // End of variables declaration//GEN-END:variables
}

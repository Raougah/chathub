/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.chatroom.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mycompany.chatroom.control.ClientHandle;
import com.mycompany.chatroom.models.Group;
import com.mycompany.chatroom.models.Message;
import com.mycompany.chatroom.models.User;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.awt.Toolkit;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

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
        Dimension screenSize,frameSize;
    int x,y;
    screenSize=Toolkit.getDefaultToolkit().getScreenSize();
    frameSize=getSize();
    x=(screenSize.width-frameSize.width)/2;
    y=(screenSize.height-frameSize.height)/2;
    setLocation(x, y);

   
        FlatDarkLaf.setup();
        this.bf = bf;
        this.pw = pw;
        this.id_user = id;
        this.id_groupe = "0";
        groupePanel = new JPanel();
        groupePanel.setLayout(new BoxLayout(groupePanel, BoxLayout.Y_AXIS));
        groupePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        String groupes = new ClientHandle(this.bf,this.pw).get_groupes(this.id_user);
        DefaultListModel<Group> model = new DefaultListModel<>();
        
       imoji_list.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                
                if (evt.getClickCount() == 1) {
                     String selected = imoji_list.getSelectedValue();
        if (selected != null) {
            message.setText(message.getText() + selected);
        }
                }}
        });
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
            this.id_groupe = model.firstElement().getId();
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
                    setBorder(BorderFactory.createLineBorder(Color.BLACK, 3, true));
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
        if(!this.id_groupe.equals("0")){
            new ClientHandle(bf,pw).get_messages(id_groupe);
        }
        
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
                                System.out.println(answer[1]);
                                new add(homeScreen.this.bf, homeScreen.this.pw, homeScreen.this.id_user, answer[1]).setVisible(true); 
                            });
                        }
                        if (answer[0].equals("listen_messages")){
                            SwingUtilities.invokeLater(() -> {
                                initMessages(answer[1]);
                            });
                        }
                     if(answer[0].equals("listen_message")) {
    SwingUtilities.invokeLater(() -> {
        String[] parts = answer[1].split(",");
        if(parts[0].equals(id_groupe)) {
            if(parts[1].equals(id_user)) {
                JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                rightPanel.setBackground(Color.DARK_GRAY);
                rightPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                
                JLabel label = new JLabel(parts[3] + ":" + parts[2]);
                label.setAlignmentX(Component.RIGHT_ALIGNMENT);
                label.setBackground(Color.GRAY);
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
                
                rightPanel.add(label);
                messagePanel.add(rightPanel);
                messagePanel.add(Box.createVerticalStrut(5));
            } else { 
                JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                leftPanel.setBackground(Color.DARK_GRAY);
                leftPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    
                JLabel label = new JLabel(parts[3] + ":" + parts[2]);
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                label.setBackground(Color.BLACK);
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
        
                leftPanel.add(label);
                messagePanel.add(leftPanel);
                messagePanel.add(Box.createVerticalStrut(5));
            }
        }
        jScrollPane2.setViewportView(messagePanel);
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
                JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                rightPanel.setBackground(Color.DARK_GRAY);
                rightPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
  
                JLabel label = new JLabel(parts[2] + ":" + parts[1] );
                label.setAlignmentX(Component.RIGHT_ALIGNMENT);
                label.setBackground(Color.GRAY);
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
       
                rightPanel.add(label);
                messagePanel.add(rightPanel);
                messagePanel.add(Box.createVerticalStrut(5));
            }else{
                JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                leftPanel.setBackground(Color.DARK_GRAY);
                leftPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                
                JLabel label = new JLabel(parts[1] + ":" + parts[2]);
                label.setAlignmentX(Component.LEFT_ALIGNMENT);
                label.setBackground(Color.BLACK);
                label.setForeground(Color.WHITE);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
            
                leftPanel.add(label);
                messagePanel.add(leftPanel);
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

        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        add = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        send = new javax.swing.JButton();
        message = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        imoji_list = new javax.swing.JList<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(900, 602));

        jPanel1.setBackground(new java.awt.Color(102, 102, 102));

        jScrollPane2.setBorder(new javax.swing.border.MatteBorder(null));

        jScrollPane1.setBackground(new java.awt.Color(102, 102, 102));
        jScrollPane1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        add.setBackground(new java.awt.Color(0, 0, 0));
        add.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        add.setForeground(new java.awt.Color(204, 153, 0));
        add.setText("add +");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        send.setBackground(new java.awt.Color(51, 51, 51));
        send.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        send.setForeground(new java.awt.Color(255, 255, 255));
        send.setText("send");
        send.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sendActionPerformed(evt);
            }
        });

        message.setBackground(new java.awt.Color(0, 0, 0));
        message.setForeground(new java.awt.Color(255, 255, 255));
        message.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                messageActionPerformed(evt);
            }
        });

        imoji_list.setBackground(new java.awt.Color(51, 51, 51));
        imoji_list.setForeground(new java.awt.Color(255, 255, 255));
        imoji_list.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "😍", "​😒", "​😉", "​😂", "​🤣", "​😅", "​💪", "​🙏​", "🎉​", "🔥", "​✔️", "​❌", "​🙄", "​👋", "​👏​" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane3.setViewportView(imoji_list);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(message, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(57, 57, 57)
                .addComponent(send, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(245, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(send, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addComponent(message, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1)
                    .addComponent(add, javax.swing.GroupLayout.DEFAULT_SIZE, 156, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 922, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(add)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 573, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 505, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1092, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void sendActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sendActionPerformed
          if(!message.getText().isBlank()){  
        new ClientHandle(this.bf,this.pw).send_message(this.id_user,message.getText(),this.id_groupe);
            message.setText("");}
    }//GEN-LAST:event_sendActionPerformed

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
               new ClientHandle(this.bf,this.pw).get_users();
             
    }//GEN-LAST:event_addActionPerformed

    private void messageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_messageActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_messageActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JList<String> imoji_list;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField message;
    private javax.swing.JButton send;
    // End of variables declaration//GEN-END:variables
}

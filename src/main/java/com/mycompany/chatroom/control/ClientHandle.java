/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.chatroom.control;

import java.io.IOException;

import java.io.BufferedReader;
import java.io.PrintWriter;

public class ClientHandle {
    private BufferedReader bf;
    private PrintWriter pw;

    public ClientHandle(BufferedReader bf, PrintWriter pw) {
        this.bf = bf;
        this.pw = pw;
    }
    
    
    
    public String login(String username,String password){
        try {
            pw.println("login");
            pw.println(username);
            pw.println(password);
            return bf.readLine();
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
    public String register(String username,String password){
        try {
            pw.println("register");
            pw.println(username);
            pw.println(password);
            return bf.readLine();
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
    public void send_message(String id_user,String message,String id_groupe){
        pw.println("send_message");
        pw.println(id_user);
        pw.println(id_groupe);
        pw.println(message);

    }
    public String get_groupes(String id_user){
        try {
            pw.println("get_groupes");
            pw.println(id_user);
            return bf.readLine();
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
   public String change_groupe(String id_user){
        try {
            pw.println("get_groupes");
            pw.println(id_user);
            return bf.readLine();
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
    public void get_users(){
        pw.println("get_users");
    }
    public void get_messages(String id_group){
        pw.println("get_messages");
        pw.println(id_group);
    }
    public String add_group(String Title, String ids){
         try {
            pw.println("add_groupes");
            pw.println(Title);
            pw.println(ids);
            return bf.readLine();
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
    public String listen(){
        try {
            String request = bf.readLine();
            String answer = bf.readLine();
            return request +":"+answer;
        } catch (IOException ex) {
            System.getLogger(ClientHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;


import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;


public class Server extends Thread {
	private static final CopyOnWriteArrayList<Client> clients = new CopyOnWriteArrayList<>();

	private final Socket Soc;
	
	public Server(Socket Soc) {
	this.Soc = Soc;
	}
        public void update_groupes(String groupe,String[] users){
            for(String user :users){
                for(Client client:clients){
                    if (user.equals(client.id_user)){
                        client.pw.println("listen_groupe");                 
                        client.pw.println(groupe);
                    }
                }
            }
            
        }
        public void update_messages(String message,String[] users){
            for(String user :users){
                for(Client client:clients){
                    if (user.equals(client.id_user)){
                        client.pw.println("listen_message");                 
                        client.pw.println(message);
                    }
                }
            }
            
        }
	@Override
	public void run() {	
	try { 
        
	BufferedReader bf = new BufferedReader(new InputStreamReader(Soc.getInputStream()));

	PrintWriter pw = new PrintWriter(Soc.getOutputStream(), true);
        ServerHandle handle = new ServerHandle();
        while(true){
        String request=bf.readLine();
        if (request== null) continue;
            switch (request) {
                case "login" ->                     {
                        String username = bf.readLine();
                        String password = bf.readLine();
                        String id = handle.login_verif(username, password);
                        if(!id.equals("-1")){
                            clients.add(new Client(id,username,pw));
                        }           
                        pw.println(id);
                    }
                case "register" ->                     {
                        String username = bf.readLine();
                        String password = bf.readLine();
                        String id = handle.register_verif(username, password);
                        pw.println(id);
                    }
                case "send_message" ->                     {
                        String id_user = bf.readLine();
                        String id_groupe = bf.readLine();
                        String message = bf.readLine();
                        String username = handle.send_message(id_user, message,id_groupe);
                        String members = handle.get_groupe_members(id_groupe);
                        update_messages(id_groupe+","+id_user+","+username+","+message,members.split(","));
                    }
                case "get_groupes" ->                     {
                        String id = bf.readLine();
                        String text = handle.get_groupes(id);
                        pw.println(text);
                    }
                case "get_users" ->                     {
                    
                        String text = handle.get_users();
                        pw.println("listen_users");  
                        pw.println(text);
                    }
                case "get_messages" ->                     {
                        String id_groupe = bf.readLine();
                        String text = handle.get_messages(id_groupe);
                        pw.println("listen_messages");  
                        pw.println(text);
                    }
                 case "add_group" ->                     {
                        String Title = bf.readLine();
                        String ids = bf.readLine();
                        String id_groupe = handle.add_group(Title ,ids);
                        String[] members = ids.split(",");
                        for(String member:members){
                            handle.add_member(id_groupe ,member);
                        }
                        update_groupes(id_groupe+":"+Title,members);
                    }
                default -> pw.println("-1");
            }
        }

        }  
		catch (IOException bilal) {
	}
}
                
	public static void main(String[] args) throws IOException {

		ServerSocket ss = new ServerSocket(5640);
		while(true) {
		Socket Soc = ss.accept();
		Server T = new Server(Soc);
		T.start();
            }
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author abdou
 */
public class ServerHandle {
    public String get_groupes(String id_user){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT g.* FROM groupes g JOIN membre m ON g.id_groupe = m.id_groupe WHERE m.id_user = '"+ id_user+"'" )) {
                    String res = "";
                    while (rs.next()) {
                        res+=rs.getString("id_groupe")+":"+rs.getString("title")+",";
                }
                    return res;
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
    public String login_verif(String username, String password){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                //execute query
                try (ResultSet rs = stmt.executeQuery("SELECT id_user, password FROM users WHERE username = '"+username+"'" )) {
                    if (!rs.first()) {
                        return "-1";
                    }
                    rs.first();
                    if (password.equals(rs.getString("password"))){
                        return rs.getString("id_user");
                    }else{
                        return "-1";
                    }
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return "-1";
    }
    public String register_verif(String username, String password){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try {
                    stmt.executeUpdate("INSERT INTO users (username, password) VALUES ('"+username+"','"+password+"')");
                    return "0";
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
    public String send_message(String id_user,String message,String id_groupe){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try {
                    stmt.executeUpdate("INSERT INTO message(id_groupe, id_user,content) VALUES ('"+id_groupe+"','"+id_user+"','"+message+"')");
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("Select username FROM users WHERE id_user ='"+id_user+"'")) {
                    rs.first();
                    return rs.getNString("username");
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
    public String get_users(){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT id_user ,username FROM users" )) {
                    String res = "";
                    while (rs.next()) {
                       
                        res+=rs.getString("id_user")+":"+rs.getString("username")+",";
                }
                    return res;
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
    public String get_groupe_members(String id_groupe){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT id_user FROM membre WHERE id_groupe = '"+id_groupe+"'" )) {
                    String res = "";
                    while (rs.next()) {
                        res+=rs.getString("id_user")+",";
                }
                    return res;
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
    public String get_messages(String id_groupe){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try (ResultSet rs = stmt.executeQuery("SELECT m.content,m.id_user, u.username FROM message AS m JOIN users AS u ON m.id_user = u.id_user WHERE m.id_groupe = '"+id_groupe+"' ORDER BY m.send_time ASC" )) {
                    String res = "";
                    while (rs.next()) {
                        res+=rs.getString("id_user")+","+rs.getString("username")+","+rs.getString("content")+":";
                }
                    return res;
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

    }
     public String add_group(String Title ,String ids){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try  {
                    stmt.executeUpdate("INSERT INTO groupes(title) VALUES ('"+Title+"')",Statement.RETURN_GENERATED_KEYS );
                    ResultSet rs = stmt.getGeneratedKeys();
                    rs.next();
                    return rs.getString(1);
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

     }
     public String add_member(String id_groupe ,String id_user){
        try (Connection conn = DriverManager.getConnection(System.getenv("chathubBaseUrl"), "root", null)) {
            // create a Statement
            try (Statement stmt = conn.createStatement()) {
                try  {
                    stmt.executeUpdate("INSERT INTO membre(id_groupe,id_user) VALUES ('"+id_groupe+"','"+id_user+"')");
                    return "0";
                } catch (SQLException ex) {
                    System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    return "-1";
                }
            } catch (SQLException ex) {
                System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                return "-1";
            }
        } catch (SQLException ex) {
            System.getLogger(ServerHandle.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return "-1";
        }

     }
}  


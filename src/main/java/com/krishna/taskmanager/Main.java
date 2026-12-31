package com.krishna.taskmanager;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    static class Task { int id; String title; String status; Task(int id,String t,String s){this.id=id;title=t;status=s;} }
    static final Map<Integer,Task> tasks = new ConcurrentHashMap<>();
    static final AtomicInteger seq = new AtomicInteger(3);
    static { tasks.put(1,new Task(1,"Learn Spring Boot basics","IN_PROGRESS")); tasks.put(2,new Task(2,"Deploy project on GitHub","DONE")); tasks.put(3,new Task(3,"Practice DSA daily","TODO")); }
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT","8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port),0);
        server.createContext("/api/tasks", ex -> {
            ex.getResponseHeaders().add("Access-Control-Allow-Origin","*");
            ex.getResponseHeaders().add("Access-Control-Allow-Methods","GET,POST,PUT,DELETE,OPTIONS");
            ex.getResponseHeaders().add("Access-Control-Allow-Headers","Content-Type");
            if ("OPTIONS".equals(ex.getRequestMethod())) { ex.sendResponseHeaders(204,-1); return; }
            String path = ex.getRequestURI().getPath();
            try {
                if ("GET".equals(ex.getRequestMethod()) && path.equals("/api/tasks")) {
                    StringBuilder sb=new StringBuilder("["); boolean first=true;
                    for(Task t: new TreeMap<>(tasks).values()){ if(!first)sb.append(","); first=false; sb.append(json(t)); }
                    send(ex,200,sb.append("]").toString());
                } else if ("POST".equals(ex.getRequestMethod())) {
                    String body=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
                    String title=extract(body,"title"); if(title.isBlank()) title="Untitled task";
                    Task t=new Task(seq.incrementAndGet(),title,"TODO"); tasks.put(t.id,t); send(ex,201,json(t));
                } else if ("DELETE".equals(ex.getRequestMethod())) {
                    int id=Integer.parseInt(path.substring(path.lastIndexOf('/')+1)); tasks.remove(id); send(ex,200,"{\"deleted\":"+id+"}");
                } else if ("PUT".equals(ex.getRequestMethod())) {
                    int id=Integer.parseInt(path.substring(path.lastIndexOf('/')+1));
                    String body=new String(ex.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
                    Task t=tasks.get(id); if(t==null){send(ex,404,"{\"error\":\"not found\"}");return;}
                    String s=extract(body,"status"); if(!s.isBlank()) t.status=s; send(ex,200,json(t));
                } else send(ex,405,"{\"error\":\"method not allowed\"}");
            } catch(Exception e){ send(ex,500,"{\"error\":\""+e.getMessage()+"\"}"); }
        });
        server.createContext("/api/health", ex -> send(ex,200,"{\"status\":\"UP\",\"service\":\"task-manager-api\"}"));
        server.createContext("/", ex -> sendHtml(ex));
        server.setExecutor(Executors.newCachedThreadPool()); server.start();
        System.out.println("Task Manager running at http://localhost:"+port);
    }
    static String json(Task t){ return "{\"id\":"+t.id+",\"title\":\""+t.title.replace("\"","\\\"")+"\",\"status\":\""+t.status+"\"}"; }
    static String extract(String body,String key){ String p="\""+key+"\""; int i=body.indexOf(p); if(i<0)return ""; int c=body.indexOf(':',i); int q1=body.indexOf('"',c); int q2=body.indexOf('"',q1+1); return (q1<0||q2<0)?"":body.substring(q1+1,q2); }
    static void send(HttpExchange ex,int code,String body) throws IOException { byte[] b=body.getBytes(StandardCharsets.UTF_8); ex.getResponseHeaders().add("Content-Type","application/json"); ex.sendResponseHeaders(code,b.length); ex.getResponseBody().write(b); ex.close(); }
    static void sendHtml(HttpExchange ex) throws IOException { String html=INDEX; byte[] b=html.getBytes(StandardCharsets.UTF_8); ex.getResponseHeaders().add("Content-Type","text/html"); ex.sendResponseHeaders(200,b.length); ex.getResponseBody().write(b); ex.close(); }
    static final String INDEX = """
<!DOCTYPE html><html><head><meta charset='utf-8'><title>Task Manager</title>
<style>body{font-family:Arial;max-width:700px;margin:40px auto;padding:20px}li{margin:10px 0}button{margin-left:8px}</style></head>
<body><h1>✅ Task Manager</h1><p>Java Backend REST API + Frontend</p>
<input id='t' placeholder='New task'><button onclick='add()'>Add</button><ul id='list'></ul>
<script>
async function load(){let r=await fetch('/api/tasks');let d=await r.json();document.getElementById('list').innerHTML=d.map(x=>`<li><b>${x.title}</b> — ${x.status}<button onclick='del(${x.id})'>Delete</button></li>`).join('')}
async function add(){let v=document.getElementById('t').value;await fetch('/api/tasks',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({title:v})});load()}
async function del(id){await fetch('/api/tasks/'+id,{method:'DELETE'});load()}
load();
</script></body></html>""";
}

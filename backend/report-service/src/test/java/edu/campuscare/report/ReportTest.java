package edu.campuscare.report;
import org.junit.jupiter.api.Test;import com.sun.net.httpserver.HttpServer;import java.net.InetSocketAddress;import java.nio.charset.StandardCharsets;import static org.junit.jupiter.api.Assertions.*;
class ReportTest {
 @Test void aggregatesRealHttpTicketResponse() throws Exception {
  var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  server.createContext("/api/tickets",exchange->{byte[] bytes="""
  [{"id":1,"title":"Power fault","category":"Electrical","priority":"P0","status":"RESOLVED","technicianId":1,"affectedUsers":100,"createdAt":"2026-11-01T00:00:00Z","resolvedAt":"2026-11-01T02:00:00Z"},
   {"id":2,"title":"Water leak","category":"Plumbing","priority":"P1","status":"OPEN","technicianId":null,"affectedUsers":30,"createdAt":"2026-11-01T00:00:00Z","resolvedAt":null}]
  """.getBytes(StandardCharsets.UTF_8);exchange.getResponseHeaders().set("Content-Type","application/json");exchange.sendResponseHeaders(200,bytes.length);exchange.getResponseBody().write(bytes);exchange.close();});
  server.start();try{var report=new ReportController("http://127.0.0.1:"+server.getAddress().getPort(),"test-service-key").aggregate();assertEquals(2,report.get("total"));assertEquals(1,report.get("active"));assertEquals(1,report.get("resolved"));assertEquals(50.0,report.get("resolutionRate"));assertEquals(2.0,report.get("averageResolutionHours"));assertEquals(130,report.get("affectedUsersEstimate"));}finally{server.stop(0);}
 }
}

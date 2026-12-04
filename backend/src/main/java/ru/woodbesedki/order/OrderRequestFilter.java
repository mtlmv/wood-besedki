package ru.woodbesedki.order;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ReadListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class OrderRequestFilter extends OncePerRequestFilter {
 private static final int MAX_BODY=32_768;
 private static final int MAX_PER_CLIENT=5;
 private static final int MAX_GLOBAL_PER_MINUTE=120;
 private static final int MAX_CLIENTS=10_000;
 private static final long CLIENT_WINDOW_MS=600_000;
 private final Map<String,ClientWindow> clients=new HashMap<>();
 private final boolean trustProxyClientIp;
 private long globalWindowStarted=System.currentTimeMillis();
 private int globalRequests;

 private static class ClientWindow {
  long started;
  int requests;
  ClientWindow(long started) { this.started=started;this.requests=1; }
 }

 public OrderRequestFilter(@Value("${ORDERS_TRUST_PROXY_CLIENT_IP:false}") boolean trustProxyClientIp) {
  this.trustProxyClientIp=trustProxyClientIp;
 }

 private synchronized boolean allow(String client) {
  long now=System.currentTimeMillis();
  if (now-globalWindowStarted>=60_000) { globalWindowStarted=now;globalRequests=0; }
  if (globalRequests>=MAX_GLOBAL_PER_MINUTE) return false;
  ClientWindow window=clients.get(client);
  if (window==null || now-window.started>=CLIENT_WINDOW_MS) {
   if (clients.size()>=MAX_CLIENTS) clients.values().removeIf(value->now-value.started>=CLIENT_WINDOW_MS);
   if (window==null && clients.size()>=MAX_CLIENTS) return false;
   clients.put(client,new ClientWindow(now));
  } else {
   if (window.requests>=MAX_PER_CLIENT) return false;
   window.requests++;
  }
  globalRequests++;
  return true;
 }

 private String client(HttpServletRequest request) {
  String forwarded=trustProxyClientIp?request.getHeader("X-Wood-Client-IP"):null;
  if (forwarded!=null && forwarded.length()<=45 && forwarded.matches("[0-9a-fA-F:.]+")) return forwarded;
  return request.getRemoteAddr();
 }

 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
  throws ServletException,IOException {
  if (!request.getRequestURI().equals("/api/orders") || !request.getMethod().equals("POST")) {
   chain.doFilter(request,response);return;
  }
  if (request.getContentLengthLong()>MAX_BODY) { response.sendError(413,"Слишком большой заказ.");return; }
  if (!allow(client(request))) { response.setHeader("Retry-After","600");response.sendError(429,"Слишком много запросов. Повторите позже.");return; }
  byte[] body=request.getInputStream().readNBytes(MAX_BODY+1);
  if (body.length>MAX_BODY) { response.sendError(413,"Слишком большой заказ.");return; }
  chain.doFilter(new HttpServletRequestWrapper(request) {
   @Override public ServletInputStream getInputStream() {
    ByteArrayInputStream input=new ByteArrayInputStream(body);
    return new ServletInputStream() {
     @Override public int read() { return input.read(); }
     @Override public boolean isFinished() { return input.available()==0; }
     @Override public boolean isReady() { return true; }
     @Override public void setReadListener(ReadListener listener) { throw new UnsupportedOperationException(); }
    };
   }
   @Override public BufferedReader getReader() { return new BufferedReader(new InputStreamReader(getInputStream(),StandardCharsets.UTF_8)); }
  },response);
 }
}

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
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class OrderRequestFilter extends OncePerRequestFilter {
 private static final int MAX_BODY=32_768;
 private static final int MAX_PER_MINUTE=60;
 private long windowStarted=System.currentTimeMillis();
 private int requests;

 private synchronized boolean allow() {
  long now=System.currentTimeMillis();
  if (now-windowStarted>=60_000) { windowStarted=now;requests=0; }
  return ++requests<=MAX_PER_MINUTE;
 }

 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
  throws ServletException,IOException {
  if (!request.getRequestURI().equals("/api/orders") || !request.getMethod().equals("POST")) {
   chain.doFilter(request,response);return;
  }
  if (!allow()) { response.sendError(429,"Слишком много запросов. Повторите позже.");return; }
  if (request.getContentLengthLong()>MAX_BODY) { response.sendError(413,"Слишком большой заказ.");return; }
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

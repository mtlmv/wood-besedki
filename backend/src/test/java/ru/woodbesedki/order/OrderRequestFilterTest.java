package ru.woodbesedki.order;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.assertj.core.api.Assertions.assertThat;

class OrderRequestFilterTest {
 @Test void limitsBodyAndKeepsClientQuotasSeparate() throws Exception {
  var filter=new OrderRequestFilter(false);
  var oversized=new MockHttpServletRequest("POST","/api/orders");
  oversized.setContent(new byte[32_769]);
  var rejected=new MockHttpServletResponse();
  filter.doFilterInternal(oversized,rejected,(request,response)->{});
  assertThat(rejected.getStatus()).isEqualTo(413);
  for(int i=0;i<5;i++) {
   var request=new MockHttpServletRequest("POST","/api/orders");
   request.setRemoteAddr("192.0.2.1");
   var response=new MockHttpServletResponse();
   filter.doFilterInternal(request,response,(req,res)->{});
   assertThat(response.getStatus()).isEqualTo(200);
  }
  var request=new MockHttpServletRequest("POST","/api/orders");
  request.setRemoteAddr("192.0.2.1");
  var response=new MockHttpServletResponse();
  filter.doFilterInternal(request,response,(req,res)->{});
  assertThat(response.getStatus()).isEqualTo(429);
  var anotherBuyer=new MockHttpServletRequest("POST","/api/orders");
  anotherBuyer.setRemoteAddr("192.0.2.2");
  var allowed=new MockHttpServletResponse();
  filter.doFilterInternal(anotherBuyer,allowed,(req,res)->{});
  assertThat(allowed.getStatus()).isEqualTo(200);
 }

 @Test void trustsForwardedAddressOnlyWhenConfigured() throws Exception {
  var filter=new OrderRequestFilter(true);
  for(int i=0;i<5;i++) {
   var request=new MockHttpServletRequest("POST","/api/orders");
   request.setRemoteAddr("172.18.0.2");
   request.addHeader("X-Wood-Client-IP","192.0.2.1");
   filter.doFilterInternal(request,new MockHttpServletResponse(),(req,res)->{});
  }
  var anotherBuyer=new MockHttpServletRequest("POST","/api/orders");
  anotherBuyer.setRemoteAddr("172.18.0.2");
  anotherBuyer.addHeader("X-Wood-Client-IP","192.0.2.2");
  var response=new MockHttpServletResponse();
  filter.doFilterInternal(anotherBuyer,response,(req,res)->{});
  assertThat(response.getStatus()).isEqualTo(200);

  var untrusted=new OrderRequestFilter(false);
  for(int i=0;i<6;i++) {
   var request=new MockHttpServletRequest("POST","/api/orders");
   request.setRemoteAddr("172.18.0.2");
   request.addHeader("X-Wood-Client-IP",i%2==0?"192.0.2.1":"192.0.2.2");
   var result=new MockHttpServletResponse();
   untrusted.doFilterInternal(request,result,(req,res)->{});
   assertThat(result.getStatus()).isEqualTo(i==5?429:200);
  }
 }
}

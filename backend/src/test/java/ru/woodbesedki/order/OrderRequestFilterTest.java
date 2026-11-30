package ru.woodbesedki.order;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.assertj.core.api.Assertions.assertThat;

class OrderRequestFilterTest {
 @Test void limitsBodyAndRequestRate() throws Exception {
  var filter=new OrderRequestFilter();
  var oversized=new MockHttpServletRequest("POST","/api/orders");
  oversized.setContent(new byte[32_769]);
  var rejected=new MockHttpServletResponse();
  filter.doFilterInternal(oversized,rejected,(request,response)->{});
  assertThat(rejected.getStatus()).isEqualTo(413);
  for(int i=0;i<59;i++) {
   var request=new MockHttpServletRequest("POST","/api/orders");
   var response=new MockHttpServletResponse();
   filter.doFilterInternal(request,response,(req,res)->{});
   assertThat(response.getStatus()).isEqualTo(200);
  }
  var request=new MockHttpServletRequest("POST","/api/orders");
  var response=new MockHttpServletResponse();
  filter.doFilterInternal(request,response,(req,res)->{});
  assertThat(response.getStatus()).isEqualTo(429);
 }
}

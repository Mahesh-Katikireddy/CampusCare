package edu.campuscare.ticket;
import java.util.*;import org.springframework.stereotype.Component;import org.springframework.beans.factory.annotation.Value;import org.springframework.web.client.*;import org.springframework.http.*;import org.springframework.http.client.SimpleClientHttpRequestFactory;import org.springframework.web.server.ResponseStatusException;
@Component class DirectoryClient {
 record Asset(Long id,String name,String category,int importance){} record Person(Long id,String name){} record Tech(Long id,String name,String specialty,boolean available){}
 private final RestClient client;
 DirectoryClient(@Value("${directory.url}") String url,@Value("${auth.service-key:}") String key){var f=new SimpleClientHttpRequestFactory();f.setConnectTimeout(3000);f.setReadTimeout(5000);client=RestClient.builder().baseUrl(url).defaultHeader("X-Service-Key",key).requestFactory(f).build();}
 Asset asset(Long id){try{return client.get().uri("/api/assets/{id}",id).retrieve().body(Asset.class);}catch(HttpClientErrorException.NotFound e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown asset");}}
 void user(Long id){try{client.get().uri("/api/users/{id}",id).retrieve().toBodilessEntity();}catch(HttpClientErrorException.NotFound e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown reporter");}}
 List<Tech> technicians(){var list=client.get().uri("/api/technicians").retrieve().body(Tech[].class);return list==null?List.of():Arrays.asList(list);}
}

package com.codeb.ims.controller;
import com.codeb.ims.model.Client;
import com.codeb.ims.repository.ClientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/clients")
public class ClientController {
 private final ClientRepository repo;
 public ClientController(ClientRepository r){
	 repo=r;
	 }
 @GetMapping 
 public List<Client> all(){
	 return repo.findAll();
	 }
 @GetMapping("/{id}") 
 public Client one(@PathVariable Long id){
	 return repo.findById(id)
			 .orElseThrow(()->
			 new IllegalArgumentException("Client not found"));
	 }
 @PostMapping 
 @ResponseStatus(HttpStatus.CREATED) 
 public Client create(
		 @RequestBody Client c){
	 return repo.save(c);
	 }
 @PutMapping("/{id}") 
 public Client update(@PathVariable 
		 Long id,@RequestBody 
		 Client c){
	 c.setClientName(c.getClientName());
	 Client old=one(id);
	 old.setClientName(c.getClientName());
	 old.setContactPerson(c.getContactPerson());
	 old.setEmail(c.getEmail());
	 old.setPhone(c.getPhone());
	 old.setAddress(c.getAddress());
	 old.setGstNumber(c.getGstNumber());
	 old.setGroupId(c.getGroupId());
	 old.setChainId(c.getChainId());
	 old.setBrandId(c.getBrandId());
	 old.setSubzoneId(c.getSubzoneId());
	 return repo.save(old);}
 @DeleteMapping("/{id}") 
 @ResponseStatus(HttpStatus.NO_CONTENT) 
 public void delete(
		 @PathVariable Long id){
	 repo.deleteById(id);
	 }
}

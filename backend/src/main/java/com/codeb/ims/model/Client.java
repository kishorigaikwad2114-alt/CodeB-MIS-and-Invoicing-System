package com.codeb.ims.model;
import jakarta.persistence.*;
@Entity @Table(name="clients")
public class Client {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long clientId;
 @Column(nullable=false,length=150) private String clientName;
 private String contactPerson; private String email; private String phone; private String address; private String gstNumber;
 private Long groupId; private Long chainId; private Long brandId; private Long subzoneId;
 public Long getClientId(){return clientId;} public String getClientName(){return clientName;} public void setClientName(String v){clientName=v;}
 public String getContactPerson(){return contactPerson;} public void setContactPerson(String v){contactPerson=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;} public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getGstNumber(){return gstNumber;} public void setGstNumber(String v){gstNumber=v;} public Long getGroupId(){return groupId;} public void setGroupId(Long v){groupId=v;}
 public Long getChainId(){return chainId;} public void setChainId(Long v){chainId=v;} public Long getBrandId(){return brandId;} public void setBrandId(Long v){brandId=v;}
 public Long getSubzoneId(){return subzoneId;} public void setSubzoneId(Long v){subzoneId=v;}
}

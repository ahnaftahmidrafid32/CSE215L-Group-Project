package kaku.mayerdua.models; import kaku.mayerdua.enums.Role; public class Customer extends User { public Customer(String id,String n,String e,String p){super(id,n,e,p,Role.CUSTOMER);} }

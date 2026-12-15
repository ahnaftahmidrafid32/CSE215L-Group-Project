package kaku.mayerdua.models; import kaku.mayerdua.enums.Role; public class Admin extends User { public Admin(String id,String n,String e,String p){super(id,n,e,p,Role.ADMIN);} }

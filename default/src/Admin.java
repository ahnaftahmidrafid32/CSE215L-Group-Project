public class Admin extends User {
    private String AdminPass;
    public Admin(String name, String id, String email, String password, String orgid, Role role, String AdminPass) {
        super(name, id, email, password, orgid, role);
        this.AdminPass = AdminPass;
    }

    public void setAdminPass() {
        if(AdminPass.equals("Admin@123")) {
            this.AdminPass = AdminPass;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminEmail(String email) {
        if(AdminPass.equals("Admin@123")) {
            super.setEmail(email);
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminName(String name) {
        if(AdminPass.equals("Admin@123")) {
            super.setName(name);
        } else {
            System.out.println("Access Denied");
        }
    }
    
    public void todisplay() {
        System.out.println("Admin in Duty :- ");
        System.out.println("Name : "+getName());
        System.out.println("Organization ID : "+getOrgid());
        System.out.println("E-Mail : "+getEmail());
    }
}

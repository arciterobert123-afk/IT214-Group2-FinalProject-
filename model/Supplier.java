package model;

public class Supplier extends BaseEntity {
    private String name;
    private String contactPerson;
    private String phone;
    private String address;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String getDisplayLabel() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
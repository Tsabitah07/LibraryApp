package com.library.model;

// Class Member extends BaseEntity (Inheritance - OOP)
public class Member extends BaseEntity {

    // Attributes
    private String name;
    private String email;
    private String phone;
    private MemberType memberType;

    // Enum sebagai inner type
    public enum MemberType {
        STUDENT("Mahasiswa"),
        TEACHER("Dosen"),
        PUBLIC("Umum");

        private final String label;
        MemberType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public Member() {
        super();
        this.memberType = MemberType.STUDENT;
    }

    public Member(String name, String email, String phone, MemberType memberType) {
        super();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.memberType = memberType;
    }

    public Member(int id, String name, String email, String phone, MemberType memberType) {
        super(id);
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.memberType = memberType;
    }

    // Polymorphism - Override abstract method
    @Override
    public String getDisplayName() {
        return name + " (" + memberType.getLabel() + ")";
    }

    // Getters & Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public MemberType getMemberType() { return memberType; }
    public void setMemberType(MemberType memberType) { this.memberType = memberType; }
}

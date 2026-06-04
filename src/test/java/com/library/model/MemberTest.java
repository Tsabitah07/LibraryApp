package com.library.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Member Model Tests")
class MemberTest {

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member("Budi Santoso", "budi@example.com", "081234567890", Member.MemberType.STUDENT);
    }

    @Test
    @DisplayName("Default constructor sets memberType to STUDENT")
    void defaultConstructor_setsMemberTypeStudent() {
        Member empty = new Member();
        assertEquals(Member.MemberType.STUDENT, empty.getMemberType());
    }

    @Test
    @DisplayName("Parameterized constructor sets all fields")
    void parameterizedConstructor_setsAllFields() {
        assertEquals("Budi Santoso", member.getName());
        assertEquals("budi@example.com", member.getEmail());
        assertEquals("081234567890", member.getPhone());
        assertEquals(Member.MemberType.STUDENT, member.getMemberType());
    }

    @Test
    @DisplayName("Full constructor (from DB) sets ID")
    void fullConstructor_setsId() {
        Member m = new Member(5, "Ani Wijaya", "ani@example.com", "082345678901", Member.MemberType.TEACHER);
        assertEquals(5, m.getId());
        assertEquals(Member.MemberType.TEACHER, m.getMemberType());
    }

    @Test
    @DisplayName("getDisplayName returns name and type label")
    void getDisplayName_returnsNameAndTypeLabel() {
        String display = member.getDisplayName();
        assertTrue(display.contains("Budi Santoso"));
        assertTrue(display.contains("Mahasiswa"));
    }

    @Test
    @DisplayName("MemberType enum labels are correct")
    void memberTypeEnum_hasCorrectLabels() {
        assertEquals("Mahasiswa", Member.MemberType.STUDENT.getLabel());
        assertEquals("Dosen", Member.MemberType.TEACHER.getLabel());
        assertEquals("Umum", Member.MemberType.PUBLIC.getLabel());
    }

    @Test
    @DisplayName("setters update field values")
    void setters_updateFieldValues() {
        member.setName("Citra Dewi");
        member.setEmail("citra@example.com");
        member.setPhone("083456789012");
        member.setMemberType(Member.MemberType.PUBLIC);

        assertEquals("Citra Dewi", member.getName());
        assertEquals("citra@example.com", member.getEmail());
        assertEquals("083456789012", member.getPhone());
        assertEquals(Member.MemberType.PUBLIC, member.getMemberType());
    }

    @Test
    @DisplayName("createdAt is set on construction")
    void createdAt_isSetOnConstruction() {
        assertNotNull(member.getCreatedAt());
    }
}

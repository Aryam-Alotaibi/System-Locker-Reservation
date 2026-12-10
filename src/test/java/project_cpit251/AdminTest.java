/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package project_cpit251;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author habo8
 */
public class AdminTest {
    Admin admin;
    
    public AdminTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
        admin = new Admin("24077", "Aryam", "Aryam@mail.com");

        Admin.lockers.clear();
        Admin.bookings.clear();
        Admin.lockers.put(1, 61);
        Admin.lockers.put(2, 61);
        Admin.lockers.put(6, 3);

        // Locker 1 reserved for Term 2 only

       Admin.bookings.add(new Admin.Booking(1, "24077", "Aryam", "Aryam@mail.com",
                Admin. T2, "2026-12-08 10:00"));
    }
    
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of getAdminID method, of class Admin.
     */
    @Test
    public void testGetAdminID() {
        Admin instance = new Admin("24077", "Aryam", "Aryam@mail.com");
        String result = instance.getAdminID();
        assertEquals("24077", result);
    }

    /**
     * Test of getName method, of class Admin.
     */
    @Test
    public void testGetName() {
        Admin instance = new Admin("24077", "Aryam", "Aryam@mail.com");
        String result = instance.getName();
        assertEquals("Aryam", result);
    }

    /**
     * Test of getEmail method, of class Admin.
     */
    @Test
    public void testGetEmail() {
        Admin instance = new Admin("24077", "Aryam", "Aryam@mail.com");
        String result = instance.getEmail();
        assertEquals("Aryam@mail.com", result);
    }

    /**
     * Test of overlaps method, of class Admin.
     */
    @Test
    public void testOverlaps() {
       assertTrue(Admin.overlaps(Admin.T1,Admin.T1));
       assertFalse(Admin.overlaps(Admin.T1,Admin.T2));
       assertTrue(Admin.overlaps(Admin.BOTH,Admin.T2));
    }

    /**
     * Test of isFree method, of class Admin.
     */
    @Test
    public void testIsFree() {
       Admin.lockers.clear();
       Admin.bookings.clear();
       Admin.lockers.put(1, 61);
       Admin.bookings.add(new Admin.Booking(1, "24055", "Layan",
               "layan@gmail.com", Admin.T2, "2026-12-8 10:00"));
       assertTrue(Admin.isFree(1, Admin.T1));
       assertFalse(Admin.isFree(1, Admin.T2));
       assertFalse(Admin.isFree(1, Admin.BOTH));
        
    }

    /**
     * Test of viewAvailable method, of class Admin.
     */
    @Test
    public void testViewAvailable() {
        System.out.println("viewAvailable");
        Admin.viewAvailable();
    }


   
    /**
     * Test of printReport method, of class Admin.
     */
    @Test
    public void testPrintReport() {
        Admin.currentAdmin = new Admin("24077", "Aryam", "Aryam@mail.com");
        Admin.printReport();
    }

    
}

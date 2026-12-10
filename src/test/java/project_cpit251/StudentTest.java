/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package project_cpit251;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.Scanner;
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
public class StudentTest {
    static final String TEST_LOCKER_FILE = "test_locker_list.txt";
    static final String TEST_DATA_FILE = "test_lockers.txt";

   PrintStream originalOut;
   ByteArrayOutputStream out;
   Student Aryam;
   
    public StudentTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
        System.err.println("setUp ran");
        originalOut = System.out;
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        
        Student.LOCKER_FILE = TEST_LOCKER_FILE;
        Student.DATA_FILE = TEST_DATA_FILE;
        
        Aryam = new Student("24077", "Aryam", "Aryam@mail.com");
        Student.lockers.clear();
        Student.bookings.clear();
        Student.lockers.put(1, 61);
        Student.lockers.put(2, 61);
        Student.lockers.put(6, 3);
        
        
        
    }
    
    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
        new File(TEST_LOCKER_FILE).delete();
        new File(TEST_DATA_FILE).delete();
        Student.lockers.clear();
        Student.bookings.clear();
        
    }
    
    void input(String text) {
        Student.s= new Scanner(text);

}

    String output() {
        return out.toString();
}

void book(int locker, Student st, String term) {
    Student.bookings.add(new Student.Booking(locker, st, term, "2026-12-09 10:00"));

}

    /**
     * Test of getStudentID method, of class Student.
     */
    @Test
    public void testGetStudentID() {
        Student instance = new Student("24077", "Aryam", "Aryam@mail.com");
        String result = instance.getStudentID();
        assertEquals("24077", result);
       
    }

    /**
     * Test of getName method, of class Student.
     */
    @Test
    public void testGetName() {
        Student instance = new Student("24077","Aryam", "Aryam@mail.com");
        assertEquals("Aryam",  instance.getName());
    }

    /**
     * Test of getEmail method, of class Student.
     */
    @Test
    public void testGetEmail() {
        Student instance = new Student("24077", "Aryam", "Aryam@mail.com");
        String result = instance.getEmail();
        assertEquals("Aryam@mail.com", result);
    }

    /**
     * Test of buildingOf method, of class Student.
     */
    @Test
    public void testBuildingOf() {
        Student.lockers.clear();
        Student.lockers.put(1, 61);
       assertEquals("61", Student.buildingOf(1));
        assertEquals("-", Student.buildingOf(99));
    }

    /**
     * Test of overlaps method, of class Student.
     */
    @Test
    public void testOverlaps() {
       assertTrue(Student.overlaps(Student.T1,Student.T1));
       assertFalse(Student.overlaps(Student.T1,Student.T2));
       assertTrue(Student.overlaps(Student.BOTH,Student.T2));
    }

    /**
     * Test of isFree method, of class Student.
     */
    @Test
    public void testIsFree() {
       Student Aryam = new Student("24077", "Aryam", "Aryam@mail.com");
       Student.lockers.clear();
       Student.bookings.clear();
       Student.lockers.put(1, 61);
        Student.bookings.add(new Student.Booking(1, Aryam, Student.T1, "2026-12-8 10:00"));
       assertFalse(Student.isFree(1, Student.T1));
       assertTrue(Student.isFree(1, Student.T2));
       assertFalse(Student.isFree(1, Student.BOTH));
    }

    /**
     * Test of sortBookings method, of class Student.
     */
    @Test
    public void testSortBookings() {
       Aryam = new Student("24077", "Aryam", "Aryam@mail.com");
       Student.bookings.clear();
       Student.bookings.add(new Student.Booking(6, Aryam, Student.T1, "d"));
       Student.bookings.add(new Student.Booking(1, Aryam, Student.T2, "d"));
       Student.sortBookings();
       assertEquals(1,Student.bookings.get(0).locker);
       assertEquals(6,Student.bookings.get(1).locker);
    }

    

    /**
     * Test of viewAvailable method, of class Student.
     */
    @Test
    public void testViewAvailable() {
      Student.viewAvailable();
      assertTrue(output().contains("Locker 1 - Building 61"));
      assertTrue(output().contains("Locker 6 - Building 3"));
    }
    @Test
    public void testViewAvailableHidesLockerBookedForBothTerms() {
       book(1, Aryam, Student.BOTH);
       Student.viewAvailable();
       assertFalse(output().contains("Locker 1 - Building 61"));
       assertTrue(output().contains("Locker 2 - Building 61"));

}
    @Test
    public void testViewAvailableShowsLockerBookedForOneTerm() {
       book(1, Aryam, Student.T1); 
       Student.viewAvailable();
       assertTrue(output().contains("Locker 1 - Building 61"));
}
    /**
     * Test of viewAvailableFor method, of class Student.
     */
    @Test
    public void testViewAvailableFor() {
        Student.lockers.clear();
       Student.bookings.clear();
       Student.lockers.put(1, 61);
       Student.viewAvailableFor(Student.T1);
    }

   
    /**
     * Test of findByStudent method, of class Student.
     */
    @Test
    public void testFindByStudent() {
        Aryam = new Student("24077", "Aryam", "Aryam@mail.com");
       Student.bookings.clear();
       Student.bookings.add(new Student.Booking(1, Aryam, Student.T1, "d"));
       assertNotNull(Student.findByStudent("24077"));
       assertEquals(1, Student.findByStudent("24077").locker);
       assertNull(Student.findByStudent("24888"));
      
    }
    
    @Test
    public void testReserveLocker() {

        input("24077\nAryam\nAryam@mail.com\n1\n1\n");

        Student.reserveLocker();
        assertEquals(1, Student.bookings.size());
        assertEquals(1, Student.bookings.get(0).locker);
        assertEquals(Student. T1, Student.bookings.get(0).term);
        assertTrue(new File(TEST_DATA_FILE).exists());

}

    @Test

    public void testReserveLockerAlreadyBookedForSameTerm() {

        book(1, Aryam, Student.T1);
        input("24055\nLayan\nLayan@gmail.com\n1\n1\n");
        Student.reserveLocker();
        assertEquals(1, Student.bookings.size());

    }

    @Test

    public void testReserveLockerInvalidEmail() {

        input("24066\nSara\nbadmail\n");
        Student.reserveLocker();
        assertEquals(0, Student.bookings.size());
}
    
    @Test

    public void testCancelReservation() {
        book(1, Aryam, Student.T1);
        input("24077\ny\n");
        Student.cancelReservation();
        assertEquals(0, Student.bookings.size());

}

    @Test

    public void testCancelReservationAborted() {
        book(1, Aryam, Student.T1);
        input("24077\nn\n");
        Student.cancelReservation();
        assertEquals(1, Student.bookings.size());
    }
    
    
    @Test

    public void testPrintReport() {
        book(1, Aryam, Student.T1);
        input("24077\n");
        Student.printReport();
        assertTrue(output().contains("Aryam"));
        assertTrue(output().contains("Aryam@mail.com"));
        assertTrue(output().contains("61"));
        assertTrue(output().contains("Term 1"));
}

    @Test

    public void testPrintReportNoBooking() {
        input("24066\n");
        Student.printReport();
        assertTrue(output().contains("No booking found"));

    }
}

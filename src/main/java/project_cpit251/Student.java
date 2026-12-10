/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Project/Maven2/JavaApp/src/main/java/${packagePath}/${mainClassName}.java to edit this template
 */

package project_cpit251;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class Student {

    private String studentID;
    private String name;
    private String email;
    
    public Student(String studentID, String name, String email){
        this.studentID = studentID;
        this.name = name;
        this.email = email;
    }
    
    public String getStudentID(){
        return studentID;
    }
    public String getName(){
        return name;
    }
    public String getEmail(){
        return email;
    }
    
    //locker system
    static final int[] DEFAULT_BUILDINGS = {61,3,7,67};
    static final int LOCKERS_PER_BUILDING = 5;
    static  String LOCKER_FILE = "locker_list.txt";
    static  String DATA_FILE = "lockers.txt";
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    
    static final String T1 = "Term 1";
    static final String T2 = "Term 2";
    static final String BOTH = "Both";
    
    
    static TreeMap<Integer, Integer> lockers = new TreeMap<>();
    static ArrayList<Booking> bookings = new ArrayList<>();
    static Scanner s = new Scanner(System.in);
    
    
    static class Booking{
        int locker;
        Student student;
        String term;
        String date;
        
        Booking(int locker, Student student,String term, String date){
            this.locker = locker;
            this.student = student;
            this.term = term;
            this.date = date;
        }
    }
    static String buildingOf(int locker){
        Integer b = lockers.get(locker);
        return b == null ? "-" : String.valueOf(b);
    }
    
    static boolean overlaps(String a, String b){
        return a.equals(BOTH) || b.equals(BOTH) || a.equals(b);
    }
    // Checks if a locker is free for the chosen term (no overlapping booking exists)
    static boolean isFree(int locker, String term){
        for(Booking b : bookings){
            if(b.locker == locker && overlaps(b.term, term)) return false;
        }
        return true;
    }
    
    static void sortBookings(){
        bookings.sort(Comparator.comparingInt((Booking b) -> b.locker).thenComparing(b -> b.term));
        
    }
    
    static void loadLockers(){
        lockers.clear();
        File f = new File(LOCKER_FILE);
        if(!f.exists()){
            int total = DEFAULT_BUILDINGS.length * LOCKERS_PER_BUILDING;
            for(int i=1; i<= total; i++){
                lockers.put(i,DEFAULT_BUILDINGS[(i - 1) / LOCKERS_PER_BUILDING]);
            }
            saveLockers();
            return;
        }
        try(BufferedReader br = new BufferedReader(new FileReader(f))){
            String line;
            while ((line = br.readLine()) != null){
                String[] p = line.trim().split("\\|");
                if(p.length== 2) {
                    lockers.put(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
                }
            }
        }
        catch (IOException | NumberFormatException e){
            System.out.println("Warning: cannot read locker list");
        }
    }
    
    static void saveLockers(){
        try(PrintWriter pw = new PrintWriter(new FileWriter(LOCKER_FILE))){
            for(Map.Entry<Integer, Integer> e : lockers.entrySet()){
               pw.println(e.getKey()+ "|"+e.getValue());
            }
        }
        catch(IOException e){
            System.out.println("Error save locker list: " +e.getMessage());
        }
    }
    
    static void loadData(){
        bookings.clear();
        File f = new File(DATA_FILE);
        if(!f.exists()) return;
        try(BufferedReader br = new BufferedReader(new FileReader(f))){
            String line;
            while ((line = br.readLine()) != null){
                String[] p = line.split("\\|", 6);
                if (p.length ==6 && (p[4].equals(T1) || p[4].equals(T2) || p[4].equals(BOTH))){
                    Student st = new Student(p[1],p[2],p[3]);
                    bookings.add(new Booking(Integer.parseInt(p[0]), st, p[4], p[5]));
                }
            }
        }
         catch (IOException | NumberFormatException e){
            System.out.println("Warning: cannot read data file");
        }
        sortBookings();
    }
    
    static void saveData(){
      try(PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))){
          for(Booking b : bookings){
              Student st =b.student;
              pw.println(b.locker+ "|" +st.getStudentID()+ "|"+st.getName()
                      +"|"+ st.getEmail()+"|"+ b.term +"|"+ b.date);
          }
      }  
      catch(IOException e){
            System.out.println("Error save data: " +e.getMessage());
        }
    }
    
    static void viewAvailable(){
        List<String> rows = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e: lockers.entrySet()){
            boolean f1 = isFree(e.getKey(), T1);
            boolean f2 = isFree(e.getKey(), T2);
            if(f1 || f2) {
                String options = (f1 && f2) ? "Term 1 , Term 2 , Both" : (f1 ? "Term 1" : "Term 2");
                rows.add("Locker "+e.getKey()+" - Building "+e.getValue()+" | Available for: "+ options);
            }
        }
        System.out.println("\nAvailable lockers ("+rows.size()+ "/" + lockers.size()+ "):");
        if(rows.isEmpty()){
            System.out.println("No lockers available");
        }
       for(String r : rows)  System.out.println(r);
    }
    
    static void viewAvailableFor(String term){
        List<String> rows = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e: lockers.entrySet()){
            if(isFree(e.getKey(), term)){
                rows.add("Locker "+e.getKey()+" - Building "+e.getValue());
            }
        }
        System.out.println("\nLockers available for "+term+" ("+rows.size()+"):");
        if(rows.isEmpty()){
            System.out.println("No lockers available for this period");
        }
        for(String r : rows) System.out.println(r);
    }
    
    static String chooseTerm(){
        System.out.println("\n Select period: ");
        System.out.println("1. Term 1");
        System.out.println("2. Term 2");
        System.out.println("3. Both terms");
        System.out.print("Choice: ");
        switch(s.nextLine().trim()){
            case "1": return T1;
            case "2": return T2;
            case "3": return BOTH;
            default:  return null;
        }
    }
    
    static Booking findByStudent(String studentID){
        for(Booking b: bookings){
            if(b.student.getStudentID().equalsIgnoreCase(studentID)) return b;
        }
        return null;
    }
    
    static void reserveLocker(){
        System.out.print("Student ID: ");
        String id = s.nextLine().trim();
        System.out.print("Student name: ");
        String name = s.nextLine().trim();
        System.out.print("Student email: ");
        String email = s.nextLine().trim();
        
        if(id.isEmpty() || name.isEmpty() || id.contains("|") || name.contains("|")){
            System.out.println("Valid student ID and name are required (no '|' character)");
            return;
        }
        if(!email.contains("@") || email.contains("|")){
            System.out.println("Please Enter a valid email address");
            return;
        }
        
        Booking existing = findByStudent(id);
        if(existing != null){
            System.out.println("this student already has locker" + existing.locker+" (Building "
                    +buildingOf(existing.locker)+") for "+ existing.term+" Cancel it first to change");
            return;
        }
        String term = chooseTerm();
        if(term == null){
            System.out.println("Invalid choice. Please choose 1, 2, or 3");
            return;
        }
        viewAvailableFor(term);
        System.out.print("Choose locker number: ");
        int locker;
        try{
            locker = Integer.parseInt(s.nextLine().trim());
        }
        catch(NumberFormatException e){
            System.out.println("Invalid input. Please enter a number");
            return;
        }
        
        if(!lockers.containsKey(locker)){
            System.out.println("Locker "+locker+" does not exist");
            return;
        }
        if(!isFree(locker, term)){
            System.out.println("Locker "+locker+" is already reserved for "+ term);
            return;
        }
        
        Student student = new Student(id, name, email);
        bookings.add(new Booking(locker,student,term, LocalDateTime.now().format(FMT)));
        saveData();
        System.out.println("Locker "+locker+" {Building "+
                buildingOf(locker)+") reserved for "+name+" - "+term);
    }
    
    static void cancelReservation(){
        System.out.print("Student ID: ");
        String id = s.nextLine().trim();
        Booking b = findByStudent(id);
        if (b == null){
            System.out.println("No reservation found for this student ID");
            return;
        }
        System.out.print("Cancel locker "+b.locker+" (Building "+buildingOf(b.locker)+
                ", "+b.term+") for "+b.student.getName()+"? (y/n): ");
        if(s.nextLine().trim().equalsIgnoreCase("y")){
            bookings.remove(b);
            saveData();
            System.out.println("Reservation cancelled");
        }else{
            System.out.println("Cancellation aborted");
        }
    }
    
    static void printReport(){
        System.out.println("Student ID: ");
        String id = s.nextLine().trim();
        Booking b = findByStudent(id);
        
        String line = "-".repeat(60);
        System.out.println("\n"+line);
        System.out.println("             LOCKER BOOKING REPORT");
        System.out.println("          Generated: "+LocalDateTime.now().format(FMT));
        System.out.println(line);
        if(b == null){
            System.out.println("No booking found for Student ID: "+id);
        }else{
            Student st = b.student;
            System.out.println("Student ID  : "+ st.getStudentID());
            System.out.println("Name        : "+st.getName());
            System.out.println("Email       : "+ st.getEmail());
            System.out.println("Locker No.  : "+b.locker);
            System.out.println("Building    : "+buildingOf(b.locker));
            System.out.println("Period      : "+b.term);
            System.out.println("Reserved On : "+b.date);
        }
        System.out.println(line);
        
    }
    public static void main(String[] args) {
        while(true){
            loadLockers();
            loadData();
            
            System.out.println("\n--- Student Locker System ---");
            System.out.println("1. View available lockers");
            System.out.println("2. Reserve a locker");
            System.out.println("3. Cancel reservation");
            System.out.println("4. Print booking report");
            System.out.println("5. Exit");
            System.out.print("Select an option: ");
            
            if(!s.hasNextLine()) break;
            switch (s.nextLine().trim()){
                case "1": viewAvailable(); break;
                case "2": reserveLocker(); break;
                case "3": cancelReservation(); break;
                case "4": printReport(); break;
                case "5": System.out.println("End");; return;
                default: System.out.println("Invalid option, Please choose 1-5");
                
                
            }
        }
    }
}

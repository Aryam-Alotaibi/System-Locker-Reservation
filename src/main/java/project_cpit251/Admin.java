/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project_cpit251;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Admin {
    
    private String adminID;
    private String name;
    private String email; 
    
    public Admin(String adminID, String name, String email){
        this.adminID = adminID;
        this.name = name;
        this.email = email;
    }
     public String getAdminID(){
        return adminID;
    }
    public String getName(){
        return name;
    }
    public String getEmail(){
        return email;
    }
    
    static Admin currentAdmin;
    
    //locker system
    static final int[] DEFAULT_BUILDINGS = {61,3,7,67};
    static final int LOCKERS_PER_BUILDING = 5;
    static final String LOCKER_FILE = "locker_list.txt";
    static final String BOOKING_FILE = "lockers.txt";
    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    static final String T1 = "Term 1";
    static final String T2 = "Term 2";
    static final String BOTH = "Both";
    
    
    static TreeMap<Integer, Integer> lockers = new TreeMap<>();
    static ArrayList<Booking> bookings = new ArrayList<>();
    static Scanner s = new Scanner(System.in);
    
    
    static class Booking{
        int locker;
        String studentID, name, email, term , date;
        
        
        Booking(int locker,String studentID,String name, String email, String term, String date){
            this.locker = locker;
            this.studentID = studentID;
            this.name = name;
            this.email = email;
            this.term = term;
            this.date = date;
        }
    }
    
    static boolean overlaps(String a, String b){
        return a.equals(BOTH) || b.equals(BOTH) || a.equals(b);
    }
    
    static boolean isFree(int locker, String term){
        for(Booking b : bookings){
            if(b.locker == locker && overlaps(b.term, term)) return false;
        }
        return true;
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
      static void loadBookings(){
        bookings.clear();
        File f = new File(BOOKING_FILE);
        if(!f.exists()) return;
        try(BufferedReader br = new BufferedReader(new FileReader(f))){
            String line;
            while ((line = br.readLine()) != null){
                String[] p = line.split("\\|", 6);
                if (p.length ==6 && (p[4].equals(T1) || p[4].equals(T2) || p[4].equals(BOTH))){
                   bookings.add(new Booking(Integer.parseInt(p[0]),p[1],p[2],p[3],p[4],p[5]));
                }
            }
        }
         catch (IOException | NumberFormatException e){
            System.out.println("Warning: cannot read bookings file");
        }
         bookings.sort(Comparator.comparingInt((Booking b) -> b.locker).thenComparing(b -> b.term));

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
      static void addLocker(){
          int number , building;
          try{
              System.out.print("New locker number: ");
              number = Integer.parseInt(s.nextLine().trim());
              System.out.print("Building number: ");
              building = Integer.parseInt(s.nextLine().trim());
          }
          catch(NumberFormatException e){
              System.out.println("Invalid input, Please enter a number");
              return;
          }
          if(number < 1 || building <1){
              System.out.println("the number must be 1 or higher");
              return;
          }
          if(lockers.containsKey(number)){
              System.out.println("Locker "+number+" already exists (Building "+lockers.get(number)+")");
              return;
          }
          lockers.put(number,building);
          saveLockers();
          System.out.println("Locker "+number+ " added to Building "+ building);
      }
      static void deleteLocker(){
          int number; 
          try{
              System.out.print("Locker number to delete: ");
              number = Integer.parseInt(s.nextLine().trim());
          }
          catch(NumberFormatException e){
              System.out.println("Invalid input, Please enter a number");
              return;
          }
          if(!lockers.containsKey(number)){
              System.out.println("Locker "+number+" does not exists");
              return;
          }
          for(Booking b : bookings){
          if(b.locker == number){
              System.out.println("Locker "+number+" is currently reserved by "+b.name+
                      " ("+b.term+") the reservation must be cacelled before deleting");
              return;
          }
          }
          System.out.print("Delete locker "+number+" (Building "+lockers.get(number)+ ")? (y/n): ");
          if(s.nextLine().trim().equalsIgnoreCase("y")){
              lockers.remove(number);
              saveLockers();
              System.out.println("Locker"+ number+" deleted");
          }else{
              System.out.println("Deletion aborted");
          }
      }
      static void printReport(){
        String line = "=".repeat(86);
        System.out.println("\n"+line);
        System.out.println("                         LOCKER BOOKING REPORT");
        System.out.println("                     Generated: "+LocalDateTime.now().format(FMT));
        System.out.println("                     By: "+currentAdmin.getName()+" ("+currentAdmin.getAdminID()+")");
        System.out.println(line);
        System.out.printf("%-8s%-10s%-12s%-18s%-26s%-9s%-17s%n","Locker","Building",
                "Student ID","Name","Email","Period","Reserved On");
        System.out.println("-".repeat(86));
        if(bookings.isEmpty()) System.out.println("No bookings yet");
        for(Booking b : bookings){
            Integer building = lockers.get(b.locker);
            System.out.printf("%-8d%-10s%-12s%-18s%-26s%-9s%-17s%n", b.locker,
                    building == null ? "-" : building.toString(),b.studentID,b.name,b.email,b.term,b.date);
        }
        System.out.println("-".repeat(86));
        
        int booked1 = 0,booked2 =0;
        for(int n : lockers.keySet()){
        if(!isFree(n,T1)) booked1++;
        if(!isFree(n,T2)) booked2++;
        }
        int total = lockers.size();
        System.out.println("Total lockers: "+ total+" | Bookings: "+bookings.size()+" | Term 1 - booked: "
                +booked1+ " | Available: "+ (total -booked1)+" | Term 2 - booked: "+booked2+", available: "+(total-booked2));
        System.out.println(line);
    }
      static Admin enterAdminDetails(){
              System.out.print("--- Admin Sign-in ---");
              while(true){
                  System.out.print("Admin ID: ");
                  if(!s.hasNextLine()) System.exit(0);
                  String id = s.nextLine().trim();
                  System.out.print("Admin name: ");
                  String name = s.nextLine().trim();
                  System.out.print("Admin email: ");
                  String email = s.nextLine().trim();
                  
                  if(id.isEmpty() || name.isEmpty()){
                      System.out.println("Admin ID and Name are required, Try again \n");
                  }else if(!email.contains("@")){
                      System.out.println("Please enter a valid email address, Try again \n");
                  }else{
                      return new Admin(id, name, email);
                  }
              }
          }
          public static void main(String[] args){
              loadLockers();
              currentAdmin = enterAdminDetails();
              System.out.println("Welcome, "+currentAdmin.getName());
              
              while(true) {
                  loadBookings();
                  
                  System.out.println("\n--- Admin Locker System ---");
                  System.out.println("1. View available lockers");
                  System.out.println("2. Add a locker");
                  System.out.println("3. Delete a locker");
                  System.out.println("4. Print boooking report");
                  System.out.println("5. Exit");
                  System.out.print("Select an option: ");
                  
                  if(!s.hasNextLine()) break;
                  switch (s.nextLine().trim()){
                     case "1": viewAvailable(); break;
                     case "2": addLocker(); break;
                     case "3": deleteLocker(); break;
                     case "4": printReport(); break;
                     case "5": System.out.println("End"); return;
                     default: System.out.println("Invalid option, Please choose 1-5");
                
              }
          }
      }
}



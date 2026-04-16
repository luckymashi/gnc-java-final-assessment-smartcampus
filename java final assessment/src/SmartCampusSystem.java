package src;

import java.util.*;
import java.io.*;

// --- CUSTOM EXCEPTION ---
class CampusValidationException extends Exception {
    public CampusValidationException(String message) {
        super(message);
    }
}

// --- MODEL CLASSES ---
class Student {
    private int studentId;
    private String name;
    private String email;

    public Student(int id, String name, String email) {
        this.studentId = id;
        this.name = name;
        this.email = email;
    }

    public int getStudentId() { return studentId; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "ID: " + studentId + " | Name: " + name + " | Email: " + email;
    }
}

class Course {
    int courseId;
    String courseName;
    double fee;

    public Course(int id, String name, double fee) {
        this.courseId = id;
        this.courseName = name;
        this.fee = fee;
    }

    @Override
    public String toString() {
        return "Course ID: " + courseId + " | " + courseName + " | Fee: " + fee;
    }
}

// --- MULTITHREADING ---
class EnrollmentTask extends Thread {
    private String sName;
    private String cName;

    public EnrollmentTask(String sName, String cName) {
        this.sName = sName;
        this.cName = cName;
    }

    @Override
    public void run() {
        try {
            System.out.println("\n[ASYNC] Verifying documents for " + sName + "...");
            Thread.sleep(2500); // Simulating background work
            System.out.println("[ASYNC] Enrollment Successful for " + cName + "!");
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted.");
        }
    }
}

// --- MAIN SYSTEM ---
public class SmartCampusSystem {
    private static List<Student> studentList = new ArrayList<>();
    private static List<Course> courseList = new ArrayList<>();
    private static Map<Integer, List<String>> enrollmentMap = new HashMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== GNC SMART CAMPUS SYSTEM ===");

        while (true) {
            try {
                System.out.println("\n1. Add Student\n2. Add Course\n3. Enroll Student\n4. View Data\n5. Search (Unique Feature)\n6. Exit");
                System.out.print("Select: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter ID: "); int id = scanner.nextInt();
                        System.out.print("Enter Name: "); String name = scanner.next();
                        System.out.print("Enter Email: "); String email = scanner.next();
                        studentList.add(new Student(id, name, email));
                        break;

                    case 2:
                        System.out.print("Course ID: "); int cid = scanner.nextInt();
                        System.out.print("Course Name: "); String cname = scanner.next();
                        System.out.print("Fee: "); double fee = scanner.nextDouble();
                        if (fee < 0) throw new CampusValidationException("Fee cannot be negative!");
                        courseList.add(new Course(cid, cname, fee));
                        break;

                    case 3:
                        System.out.print("Enter Student ID: "); int sid = scanner.nextInt();
                        System.out.print("Enter Course Name: "); String courseN = scanner.next();
                        
                        // Check if student exists
                        Student foundStudent = null;
                        for(Student s : studentList) if(s.getStudentId() == sid) foundStudent = s;
                        
                        if(foundStudent == null) throw new CampusValidationException("Student ID not found!");

                        // Start Async Processing
                        new EnrollmentTask(foundStudent.getName(), courseN).start();

                        enrollmentMap.putIfAbsent(sid, new ArrayList<>());
                        enrollmentMap.get(sid).add(courseN);
                        break;

                    case 4:
                        System.out.println("\n--- Students ---");
                        studentList.forEach(System.out::println);
                        System.out.println("\n--- Courses ---");
                        courseList.forEach(System.out::println);
                        break;

                    case 5: // Unique Feature implementation
                        System.out.print("Enter Student ID to Search: ");
                        int searchId = scanner.nextInt();
                        studentList.stream()
                                   .filter(s -> s.getStudentId() == searchId)
                                   .findFirst()
                                   .ifPresentOrElse(System.out::println, () -> System.out.println("Not Found"));
                        break;

                    case 6:
                        System.out.println("System Shutdown.");
                        return;

                    default:
                        System.out.println("Invalid Option.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Numeric input required.");
                scanner.nextLine(); 
            } catch (CampusValidationException e) {
                System.out.println("Business Error: " + e.getMessage());
            }
        }
    }
}
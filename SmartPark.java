import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SmartPark {
    static Scanner in = new Scanner(System.in);
    static List<Customer> customers = new ArrayList<>();
    static List<Vehicle> vehicles = new ArrayList<>();
    static List<ParkingSlot> slots = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();
    static List<PaymentRecord> payments = new ArrayList<>();
    static List<Feedback> feedback = new ArrayList<>();
    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public static void main(String[] args) {
        customers.add(new Customer("customer", "park123", "Demo Customer"));
        for (int i=1; i<=20; i++) {
            String zone = String.valueOf((char)('A' + (i-1)/5));
            slots.add(new ParkingSlot(zone + String.format("%02d", (i-1)%5+1), zone, 40));
        }
        while (true) {
            System.out.println("\\n=== SMARTPARK ===\\n1.Customer Login\\n2.Admin Login\\n3.Register\\n4.Exit");
            int c = number("Choice: ");
            if (c==1) customerLogin();
            else if (c==2) adminLogin();
            else if (c==3) register();
            else if (c==4) break;
            else System.out.println("Invalid choice.");
        }
    }
    static int number(String msg) {
        while(true) try { System.out.print(msg); return Integer.parseInt(in.nextLine()); }
        catch(Exception e) { System.out.println("Enter a valid number."); }
    }
    static void register() {
        System.out.print("Username: "); String u=in.nextLine().trim();
        for(Customer c:customers) if(c.getUsername().equalsIgnoreCase(u)){System.out.println("Username exists.");return;}
        System.out.print("Password: "); String p=in.nextLine();
        System.out.print("Name: "); String n=in.nextLine();
        if(u.isBlank()||p.isBlank()||n.isBlank()){System.out.println("All fields required.");return;}
        customers.add(new Customer(u,p,n)); System.out.println("Registration successful.");
    }
    static void customerLogin() {
        System.out.print("Username: "); String u=in.nextLine();
        System.out.print("Password: "); String p=in.nextLine();
        for(Customer c:customers) if(c.login(u,p)){customerMenu(c);return;}
        System.out.println("Invalid login.");
    }
    static void adminLogin() {
        System.out.print("Username: "); String u=in.nextLine();
        System.out.print("Password: "); String p=in.nextLine();
        if(u.equals("admin")&&p.equals("admin123")) adminMenu();
        else System.out.println("Invalid login.");
    }
    static void customerMenu(Customer c) {
        while(true) {
            System.out.println("\\n--- CUSTOMER: "+c.getName()+" ---");
            System.out.println("1.Add vehicle  2.My vehicles  3.View slots  4.Book slot");
            System.out.println("5.My bookings  6.Pay booking  7.Feedback  8.Logout");
            int x=number("Choice: ");
            switch(x) {
                case 1 -> addVehicle(c);
                case 2 -> vehicles.stream().filter(v->v.owner.equals(c.getUsername())).forEach(System.out::println);
                case 3 -> slots.forEach(System.out::println);
                case 4 -> book(c);
                case 5 -> bookings.stream().filter(b->b.username.equals(c.getUsername())).forEach(System.out::println);
                case 6 -> pay(c);
                case 7 -> addFeedback(c);
                case 8 -> {return;}
                default -> System.out.println("Invalid choice.");
            }
        }
    }
    static void adminMenu() {
        while(true) {
            System.out.println("\\n--- ADMIN ---\\n1.Customers 2.Vehicles 3.Slots 4.Bookings 5.Payments 6.Feedback 7.Report 8.Logout");
            switch(number("Choice: ")) {
                case 1 -> customers.forEach(c->System.out.println(c.getName()+" ("+c.getUsername()+")"));
                case 2 -> vehicles.forEach(System.out::println);
                case 3 -> slots.forEach(System.out::println);
                case 4 -> bookings.forEach(System.out::println);
                case 5 -> payments.forEach(System.out::println);
                case 6 -> feedback.forEach(System.out::println);
                case 7 -> System.out.println("Customers: "+customers.size()+", Vehicles: "+vehicles.size()+
                        ", Slots: "+slots.size()+", Bookings: "+bookings.size()+
                        ", Payments: "+payments.size());
                case 8 -> {return;}
                default -> System.out.println("Invalid choice.");
            }
        }
    }
    static void addVehicle(Customer c) {
        System.out.print("Registration number: "); String r=in.nextLine().trim().toUpperCase();
        for(Vehicle v:vehicles) if(v.reg.equals(r)){System.out.println("Already registered.");return;}
        System.out.print("Type (Car/Bike): "); String t=in.nextLine();
        if(r.isBlank()){System.out.println("Registration required.");return;}
        vehicles.add(new Vehicle(r,t,c.getUsername())); System.out.println("Vehicle added.");
    }
    static void book(Customer c) {
        List<Vehicle> own=new ArrayList<>();
        for(Vehicle v:vehicles) if(v.owner.equals(c.getUsername())) own.add(v);
        if(own.isEmpty()){System.out.println("Add a vehicle first.");return;}
        own.forEach(System.out::println); System.out.print("Vehicle registration: ");
        String reg=in.nextLine().trim().toUpperCase();
        Vehicle chosen=null; for(Vehicle v:own) if(v.reg.equals(reg)) chosen=v;
        if(chosen==null){System.out.println("Vehicle not found.");return;}
        slots.forEach(System.out::println);
        System.out.print("Slot ID: "); String id=in.nextLine().trim().toUpperCase();
        ParkingSlot slot=null; for(ParkingSlot s:slots) if(s.id.equals(id)) slot=s;
        if(slot==null){System.out.println("Invalid slot.");return;}
        try {
            System.out.println("Start date/time (dd-MM-yyyy HH:mm): ");
            LocalDateTime start=LocalDateTime.parse(in.nextLine(),fmt);
            int hours=number("Duration in hours: ");
            if(hours<1||start.isBefore(LocalDateTime.now())){System.out.println("Use a future time and positive duration.");return;}
            LocalDateTime end=start.plusHours(hours);
            for(Booking b:bookings)
                if(b.slotId.equals(id)&&start.isBefore(b.end)&&b.start.isBefore(end)) {
                    System.out.println("Slot has an overlapping booking."); return;
                }
            double amount=slot.rate*hours;
            Booking b=new Booking(c.getUsername(),reg,id,start,end,amount);
            bookings.add(b); System.out.println("Booking created: "+b);
            System.out.printf("Amount due: Rs. %.2f%n",amount);
        } catch(Exception e){System.out.println("Invalid date/time or duration.");}
    }
    static void pay(Customer c) {
        for(Booking b:bookings) if(b.username.equals(c.getUsername())&&!b.paid) System.out.println(b);
        System.out.print("Booking ID: "); String id=in.nextLine().trim();
        for(Booking b:bookings) if(b.id.equals(id)&&b.username.equals(c.getUsername())&&!b.paid) {
            Payment payment=new DemoPayment();
            PaymentRecord pr=payment.process(b);
            payments.add(pr); b.paid=true;
            System.out.println("Payment successful. Reference: "+pr.reference); return;
        }
        System.out.println("Unpaid booking not found.");
    }
    static void addFeedback(Customer c) {
        int rating=number("Rating (1-5): ");
        if(rating<1||rating>5){System.out.println("Rating must be 1 to 5.");return;}
        System.out.print("Comment: "); feedback.add(new Feedback(c.getUsername(),rating,in.nextLine()));
        System.out.println("Feedback saved.");
    }
}

abstract class User {
    private String username, password, name;
    User(String u,String p,String n){username=u;password=p;name=n;}
    public String getUsername(){return username;}
    public String getName(){return name;}
    public boolean login(String u,String p){return username.equals(u)&&password.equals(p);}
    abstract void displayRole();
}
class Customer extends User {
    Customer(String u,String p,String n){super(u,p,n);}
    @Override void displayRole(){System.out.println("Customer");}
}
class Admin extends User {
    Admin(String u,String p,String n){super(u,p,n);}
    @Override void displayRole(){System.out.println("Admin");}
}
class Vehicle {
    String reg,type,owner;
    Vehicle(String r,String t,String o){reg=r;type=t;owner=o;}
    public String toString(){return reg+" | "+type+" | Owner: "+owner;}
}
class ParkingSlot {
    String id,zone; double rate;
    ParkingSlot(String i,String z,double r){id=i;zone=z;rate=r;}
    public String toString(){return id+" | Zone "+zone+" | Rs."+rate+"/hour";}
}
class Booking {
    String id,username,vehicle,slotId; LocalDateTime start,end; double amount; boolean paid=false;
    Booking(String u,String v,String s,LocalDateTime st,LocalDateTime en,double a){
        id="BK-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
        username=u;vehicle=v;slotId=s;start=st;end=en;amount=a;
    }
    public String toString(){return id+" | "+username+" | "+vehicle+" | "+slotId+" | "+start+" to "+end+" | Rs."+amount+" | "+(paid?"PAID":"UNPAID");}
}
abstract class Payment { abstract PaymentRecord process(Booking b); }
class DemoPayment extends Payment {
    @Override PaymentRecord process(Booking b){
        return new PaymentRecord(b.id,"PAY-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(),b.amount,"SUCCESS");
    }
}
class PaymentRecord {
    String bookingId,reference,status; double amount;
    PaymentRecord(String b,String r,double a,String s){bookingId=b;reference=r;amount=a;status=s;}
    public String toString(){return bookingId+" | "+reference+" | Rs."+amount+" | "+status;}
}
class Feedback {
    String username,comment; int rating;
    Feedback(String u,int r,String c){username=u;rating=r;comment=c;}
    public String toString(){return username+" | "+rating+"/5 | "+comment;}
}

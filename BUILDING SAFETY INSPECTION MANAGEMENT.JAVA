import java.util.ArrayList;
import java.util.Scanner;

class Building {
    int id;
    String name;
    String location;
    String owner;
    boolean fireSafety;
    boolean electricalSafety;
    boolean structuralSafety;
    String inspectionStatus;

    public Building(int id, String name, String location, String owner) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.owner = owner;
        this.inspectionStatus = "Not Inspected";
    }

    public void inspect(boolean fire, boolean electrical, boolean structural) {
        fireSafety = fire;
        electricalSafety = electrical;
        structuralSafety = structural;

        if (fire && electrical && structural) {
            inspectionStatus = "PASSED";
        } else {
            inspectionStatus = "FAILED";
        }
    }

    public void display() {
        System.out.println("-------------------------------------------");
        System.out.println("Building ID : " + id);
        System.out.println("Building Name : " + name);
        System.out.println("Location : " + location);
        System.out.println("Owner : " + owner);
        System.out.println("Fire Safety : " + (fireSafety ? "Passed" : "Failed"));
        System.out.println("Electrical Safety : " + (electricalSafety ? "Passed" : "Failed"));
        System.out.println("Structural Safety : " + (structuralSafety ? "Passed" : "Failed"));
        System.out.println("Inspection Status : " + inspectionStatus);
    }
}

public class BuildingSafetyInspectionManagement {

    static ArrayList<Building> buildings = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void addBuilding() {
        System.out.print("Enter Building ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Building Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Location: ");
        String location = sc.nextLine();

        System.out.print("Enter Owner Name: ");
        String owner = sc.nextLine();

        buildings.add(new Building(id, name, location, owner));
        System.out.println("Building Added Successfully.");
    }

    public static Building searchBuilding(int id) {
        for (Building b : buildings) {
            if (b.id == id) {
                return b;
            }
        }
        return null;
    }

    public static void inspectBuilding() {
        System.out.print("Enter Building ID: ");
        int id = sc.nextInt();

        Building b = searchBuilding(id);

        if (b == null) {
            System.out.println("Building Not Found.");
            return;
        }

        System.out.print("Fire Safety Passed? (true/false): ");
        boolean fire = sc.nextBoolean();

        System.out.print("Electrical Safety Passed? (true/false): ");
        boolean electrical = sc.nextBoolean();

        System.out.print("Structural Safety Passed? (true/false): ");
        boolean structural = sc.nextBoolean();

        b.inspect(fire, electrical, structural);

        System.out.println("Inspection Completed.");
    }

    public static void viewBuildings() {

        if (buildings.isEmpty()) {
            System.out.println("No Buildings Available.");
            return;
        }

        for (Building b : buildings) {
            b.display();
        }
    }

    public static void searchBuildingMenu() {
        System.out.print("Enter Building ID: ");
        int id = sc.nextInt();

        Building b = searchBuilding(id);

        if (b == null)
            System.out.println("Building Not Found.");
        else
            b.display();
    }

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n========== Building Safety Inspection Management ==========");
            System.out.println("1. Add Building");
            System.out.println("2. View All Buildings");
            System.out.println("3. Perform Safety Inspection");
            System.out.println("4. Search Building");
            System.out.println("5. Exit");
            System.out.print("Enter Choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addBuilding();
                    break;

                case 2:
                    viewBuildings();
                    break;

                case 3:
                    inspectBuilding();
                    break;

                case 4:
                    searchBuildingMenu();
                    break;

                case 5:
                    System.out.println("Thank You!");
                    break;

                default:
                    System.out.println("Invalid Choice.");
            }

        } while (choice != 5);

        sc.close();
    }
}

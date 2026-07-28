import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

/**
 * Building Safety Inspection Management System
 * ---------------------------------------------
 * A console-based Java application for managing buildings, inspectors,
 * safety inspections, and checklist-driven compliance reporting.
 *
 * Features:
 *  - Register buildings and inspectors
 *  - Conduct inspections against a safety checklist (Fire, Electrical,
 *    Structural, Plumbing, Emergency Exits, Elevators, HVAC, etc.)
 *  - Automatic status determination (PASSED / NEEDS_REVIEW / FAILED)
 *    based on failed items and their severity
 *  - Compliance score calculation per inspection
 *  - Search inspections by building
 *  - Generate a safety report highlighting critical/failed inspections
 *  - Export all data to a text file report
 *
 * Compile:  javac BuildingSafetyInspectionManagement.java
 * Run:      java BuildingSafetyInspectionManagement
 */
public class BuildingSafetyInspectionManagement {

    // =========================================================
    // ENUMS
    // =========================================================

    enum InspectionStatus { PASSED, NEEDS_REVIEW, FAILED }

    enum Severity { LOW, MEDIUM, HIGH, CRITICAL }

    // =========================================================
    // DOMAIN MODEL: Building
    // =========================================================

    static class Building {
        private static int counter = 1000;
        private final int id;
        private String name;
        private String address;
        private int floors;
        private int yearBuilt;
        private String type;

        public Building(String name, String address, int floors, int yearBuilt, String type) {
            this.id = counter++;
            this.name = name;
            this.address = address;
            this.floors = floors;
            this.yearBuilt = yearBuilt;
            this.type = type;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
        public int getFloors() { return floors; }
        public int getYearBuilt() { return yearBuilt; }
        public String getType() { return type; }

        @Override
        public String toString() {
            return String.format("[ID:%d] %-25s | %-30s | %2d floors | Built %d | Type: %s",
                    id, name, address, floors, yearBuilt, type);
        }
    }

    // =========================================================
    // DOMAIN MODEL: Inspector
    // =========================================================

    static class Inspector {
        private static int counter = 500;
        private final int id;
        private String name;
        private String licenseNumber;
        private String certification;

        public Inspector(String name, String licenseNumber, String certification) {
            this.id = counter++;
            this.name = name;
            this.licenseNumber = licenseNumber;
            this.certification = certification;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getLicenseNumber() { return licenseNumber; }
        public String getCertification() { return certification; }

        @Override
        public String toString() {
            return String.format("[ID:%d] %-20s | License: %-10s | Cert: %s",
                    id, name, licenseNumber, certification);
        }
    }

    // =========================================================
    // DOMAIN MODEL: ChecklistItem
    // =========================================================

    static class ChecklistItem {
        private String category;
        private String description;
        private boolean passed;
        private Severity severity;
        private String notes;

        public ChecklistItem(String category, String description, boolean passed,
                              Severity severity, String notes) {
            this.category = category;
            this.description = description;
            this.passed = passed;
            this.severity = severity;
            this.notes = (notes == null) ? "" : notes;
        }

        public boolean isPassed() { return passed; }
        public Severity getSeverity() { return severity; }
        public String getCategory() { return category; }
        public String getDescription() { return description; }
        public String getNotes() { return notes; }

        @Override
        public String toString() {
            String result = passed ? "PASS" : "FAIL";
            String base = String.format("  [%-4s] %-18s - %-38s (Severity: %s)",
                    result, category, description, severity);
            if (!passed && !notes.isEmpty()) {
                base += "\n         Note: " + notes;
            }
            return base;
        }
    }

    // =========================================================
    // DOMAIN MODEL: Inspection
    // =========================================================

    static class Inspection {
        private static int counter = 1;
        private final int id;
        private Building building;
        private Inspector inspector;
        private Date date;
        private List<ChecklistItem> items;
        private InspectionStatus status;

        public Inspection(Building building, Inspector inspector, List<ChecklistItem> items) {
            this.id = counter++;
            this.building = building;
            this.inspector = inspector;
            this.date = new Date();
            this.items = items;
            this.status = calculateStatus();
        }

        private InspectionStatus calculateStatus() {
            boolean severeFail = false;
            boolean anyFail = false;
            for (ChecklistItem item : items) {
                if (!item.isPassed()) {
                    anyFail = true;
                    if (item.getSeverity() == Severity.CRITICAL || item.getSeverity() == Severity.HIGH) {
                        severeFail = true;
                    }
                }
            }
            if (severeFail) return InspectionStatus.FAILED;
            if (anyFail) return InspectionStatus.NEEDS_REVIEW;
            return InspectionStatus.PASSED;
        }

        public double getComplianceScore() {
            if (items.isEmpty()) return 100.0;
            long passedCount = 0;
            for (ChecklistItem item : items) {
                if (item.isPassed()) passedCount++;
            }
            return (passedCount * 100.0) / items.size();
        }

        public int getId() { return id; }
        public Building getBuilding() { return building; }
        public Inspector getInspector() { return inspector; }
        public Date getDate() { return date; }
        public List<ChecklistItem> getItems() { return items; }
        public InspectionStatus getStatus() { return status; }

        public String summary() {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            return String.format("Inspection #%-4d | Building: %-20s | Inspector: %-15s | %s | Status: %-13s | Score: %5.1f%%",
                    id, building.getName(), inspector.getName(), sdf.format(date), status, getComplianceScore());
        }

        public String fullReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("=========================================================================\n");
            sb.append(summary()).append("\n");
            sb.append("-------------------------------------------------------------------------\n");
            for (ChecklistItem item : items) {
                sb.append(item.toString()).append("\n");
            }
            sb.append("=========================================================================\n");
            return sb.toString();
        }
    }

    // =========================================================
    // MANAGER: central data store & operations
    // =========================================================

    static class InspectionManager {
        private List<Building> buildings = new ArrayList<>();
        private List<Inspector> inspectors = new ArrayList<>();
        private List<Inspection> inspections = new ArrayList<>();

        public void addBuilding(Building b) { buildings.add(b); }
        public void addInspector(Inspector i) { inspectors.add(i); }
        public void addInspection(Inspection insp) { inspections.add(insp); }

        public List<Building> getBuildings() { return buildings; }
        public List<Inspector> getInspectors() { return inspectors; }
        public List<Inspection> getInspections() { return inspections; }

        public Building findBuildingById(int id) {
            for (Building b : buildings) {
                if (b.getId() == id) return b;
            }
            return null;
        }

        public Inspector findInspectorById(int id) {
            for (Inspector i : inspectors) {
                if (i.getId() == id) return i;
            }
            return null;
        }

        public List<Inspection> findInspectionsByBuilding(int buildingId) {
            List<Inspection> result = new ArrayList<>();
            for (Inspection insp : inspections) {
                if (insp.getBuilding().getId() == buildingId) result.add(insp);
            }
            return result;
        }

        public List<Inspection> getFailedInspections() {
            List<Inspection> result = new ArrayList<>();
            for (Inspection insp : inspections) {
                if (insp.getStatus() == InspectionStatus.FAILED) result.add(insp);
            }
            return result;
        }

        public List<Inspection> getNeedsReviewInspections() {
            List<Inspection> result = new ArrayList<>();
            for (Inspection insp : inspections) {
                if (insp.getStatus() == InspectionStatus.NEEDS_REVIEW) result.add(insp);
            }
            return result;
        }

        public double getOverallComplianceRate() {
            if (inspections.isEmpty()) return 0.0;
            double total = 0.0;
            for (Inspection insp : inspections) total += insp.getComplianceScore();
            return total / inspections.size();
        }

        public void saveReportToFile(String filename) throws IOException {
            try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
                pw.println("BUILDING SAFETY INSPECTION MANAGEMENT - FULL DATA EXPORT");
                pw.println("Generated: " + new Date());
                pw.println();
                pw.println("=== BUILDINGS (" + buildings.size() + ") ===");
                for (Building b : buildings) pw.println(b.toString());
                pw.println();
                pw.println("=== INSPECTORS (" + inspectors.size() + ") ===");
                for (Inspector i : inspectors) pw.println(i.toString());
                pw.println();
                pw.println("=== INSPECTIONS (" + inspections.size() + ") ===");
                for (Inspection insp : inspections) pw.println(insp.fullReport());
                pw.printf("Overall compliance rate across all inspections: %.1f%%%n", getOverallComplianceRate());
            }
        }
    }

    // =========================================================
    // MAIN PROGRAM / CONSOLE UI
    // =========================================================

    private static final Scanner scanner = new Scanner(System.in);
    private static final InspectionManager manager = new InspectionManager();

    public static void main(String[] args) {
        seedSampleData();
        boolean running = true;

        System.out.println("=========================================================");
        System.out.println(" BUILDING SAFETY INSPECTION MANAGEMENT SYSTEM");
        System.out.println("=========================================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: addBuildingFlow(); break;
                case 2: addInspectorFlow(); break;
                case 3: conductInspectionFlow(); break;
                case 4: viewAllInspections(); break;
                case 5: viewInspectionDetails(); break;
                case 6: viewBuildings(); break;
                case 7: viewInspectors(); break;
                case 8: generateSafetyReport(); break;
                case 9: searchInspectionsByBuilding(); break;
                case 10: saveDataFlow(); break;
                case 0:
                    running = false;
                    System.out.println("Exiting. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("---------------------------------------------------------");
        System.out.println("1.  Add Building");
        System.out.println("2.  Add Inspector");
        System.out.println("3.  Conduct New Inspection");
        System.out.println("4.  View All Inspections (summary)");
        System.out.println("5.  View Inspection Details (full checklist)");
        System.out.println("6.  View All Buildings");
        System.out.println("7.  View All Inspectors");
        System.out.println("8.  Generate Safety Report (critical issues)");
        System.out.println("9.  Search Inspections by Building");
        System.out.println("10. Save Full Data Report to File");
        System.out.println("0.  Exit");
        System.out.println("---------------------------------------------------------");
    }

    // ---------------------------------------------------------
    // Flow: Add Building
    // ---------------------------------------------------------
    private static void addBuildingFlow() {
        System.out.println("\n-- Add New Building --");
        String name = readLine("Building name: ");
        String address = readLine("Address: ");
        int floors = readInt("Number of floors: ");
        int year = readInt("Year built: ");
        String type = readLine("Type (Residential/Commercial/Industrial/Institutional): ");

        Building b = new Building(name, address, floors, year, type);
        manager.addBuilding(b);
        System.out.println("Building registered successfully -> " + b);
    }

    // ---------------------------------------------------------
    // Flow: Add Inspector
    // ---------------------------------------------------------
    private static void addInspectorFlow() {
        System.out.println("\n-- Add New Inspector --");
        String name = readLine("Inspector name: ");
        String license = readLine("License number: ");
        String cert = readLine("Certification (e.g. Fire Safety, Structural, General): ");

        Inspector i = new Inspector(name, license, cert);
        manager.addInspector(i);
        System.out.println("Inspector registered successfully -> " + i);
    }

    // ---------------------------------------------------------
    // Flow: Conduct Inspection
    // ---------------------------------------------------------
    private static void conductInspectionFlow() {
        if (manager.getBuildings().isEmpty()) {
            System.out.println("No buildings registered yet. Please add a building first.");
            return;
        }
        if (manager.getInspectors().isEmpty()) {
            System.out.println("No inspectors registered yet. Please add an inspector first.");
            return;
        }

        System.out.println("\n-- Conduct New Inspection --");
        viewBuildings();
        int buildingId = readInt("Enter Building ID to inspect: ");
        Building building = manager.findBuildingById(buildingId);
        if (building == null) {
            System.out.println("No building found with that ID.");
            return;
        }

        viewInspectors();
        int inspectorId = readInt("Enter Inspector ID conducting inspection: ");
        Inspector inspector = manager.findInspectorById(inspectorId);
        if (inspector == null) {
            System.out.println("No inspector found with that ID.");
            return;
        }

        List<ChecklistItem> checklist = runChecklistInterview();
        Inspection inspection = new Inspection(building, inspector, checklist);
        manager.addInspection(inspection);

        System.out.println("\nInspection complete!");
        System.out.println(inspection.summary());
        if (inspection.getStatus() != InspectionStatus.PASSED) {
            System.out.println(">> ATTENTION: This building requires follow-up action.");
        }
    }

    /**
     * Walks the inspector through the standard safety checklist categories,
     * asking pass/fail for each item and severity/notes if it fails.
     */
    private static List<ChecklistItem> runChecklistInterview() {
        String[][] template = {
            {"Fire Safety", "Fire extinguishers present and charged"},
            {"Fire Safety", "Smoke detectors functional"},
            {"Fire Safety", "Fire alarm system operational"},
            {"Electrical", "Wiring free of exposed/frayed conductors"},
            {"Electrical", "Circuit breaker panels properly labeled"},
            {"Structural", "No visible structural cracks or damage"},
            {"Structural", "Foundation integrity acceptable"},
            {"Emergency Exits", "Exit signs illuminated and visible"},
            {"Emergency Exits", "Exit paths unobstructed"},
            {"Plumbing", "No major leaks or water damage"},
            {"Elevators", "Elevator inspection certificate current"},
            {"HVAC", "Ventilation systems functioning properly"}
        };

        List<ChecklistItem> items = new ArrayList<>();
        System.out.println("\nAnswer Y (pass) or N (fail) for each item:");
        for (String[] entry : template) {
            String category = entry[0];
            String description = entry[1];
            String answer = readLine(String.format("  [%s] %s? (Y/N): ", category, description)).trim();
            boolean passed = answer.equalsIgnoreCase("Y");

            Severity severity = Severity.LOW;
            String notes = "";
            if (!passed) {
                severity = readSeverity();
                notes = readLine("    Notes (optional): ");
            }
            items.add(new ChecklistItem(category, description, passed, severity, notes));
        }
        return items;
    }

    private static Severity readSeverity() {
        while (true) {
            String input = readLine("    Severity (1=LOW, 2=MEDIUM, 3=HIGH, 4=CRITICAL): ").trim();
            switch (input) {
                case "1": return Severity.LOW;
                case "2": return Severity.MEDIUM;
                case "3": return Severity.HIGH;
                case "4": return Severity.CRITICAL;
                default: System.out.println("    Invalid input, please enter 1-4.");
            }
        }
    }

    // ---------------------------------------------------------
    // Flow: View data
    // ---------------------------------------------------------
    private static void viewAllInspections() {
        System.out.println("\n-- All Inspections --");
        if (manager.getInspections().isEmpty()) {
            System.out.println("No inspections recorded yet.");
            return;
        }
        for (Inspection insp : manager.getInspections()) {
            System.out.println(insp.summary());
        }
    }

    private static void viewInspectionDetails() {
        viewAllInspections();
        if (manager.getInspections().isEmpty()) return;
        int id = readInt("\nEnter Inspection ID to view full checklist: ");
        for (Inspection insp : manager.getInspections()) {
            if (insp.getId() == id) {
                System.out.println(insp.fullReport());
                return;
            }
        }
        System.out.println("No inspection found with that ID.");
    }

    private static void viewBuildings() {
        System.out.println("\n-- Registered Buildings --");
        if (manager.getBuildings().isEmpty()) {
            System.out.println("No buildings registered yet.");
            return;
        }
        for (Building b : manager.getBuildings()) {
            System.out.println(b);
        }
    }

    private static void viewInspectors() {
        System.out.println("\n-- Registered Inspectors --");
        if (manager.getInspectors().isEmpty()) {
            System.out.println("No inspectors registered yet.");
            return;
        }
        for (Inspector i : manager.getInspectors()) {
            System.out.println(i);
        }
    }

    // ---------------------------------------------------------
    // Flow: Safety report
    // ---------------------------------------------------------
    private static void generateSafetyReport() {
        System.out.println("\n=========================================================");
        System.out.println(" SAFETY REPORT");
        System.out.println("=========================================================");
        System.out.printf("Total inspections conducted: %d%n", manager.getInspections().size());
        System.out.printf("Overall compliance rate: %.1f%%%n", manager.getOverallComplianceRate());

        List<Inspection> failed = manager.getFailedInspections();
        List<Inspection> review = manager.getNeedsReviewInspections();

        System.out.println("\n-- FAILED Inspections (Critical/High severity issues) --");
        if (failed.isEmpty()) {
            System.out.println("None. No critical safety failures on record.");
        } else {
            for (Inspection insp : failed) {
                System.out.println(insp.summary());
                for (ChecklistItem item : insp.getItems()) {
                    if (!item.isPassed() &&
                        (item.getSeverity() == Severity.HIGH || item.getSeverity() == Severity.CRITICAL)) {
                        System.out.println(item.toString());
                    }
                }
            }
        }

        System.out.println("\n-- NEEDS REVIEW Inspections (minor issues) --");
        if (review.isEmpty()) {
            System.out.println("None.");
        } else {
            for (Inspection insp : review) {
                System.out.println(insp.summary());
            }
        }
        System.out.println("=========================================================");
    }

    private static void searchInspectionsByBuilding() {
        viewBuildings();
        if (manager.getBuildings().isEmpty()) return;
        int buildingId = readInt("Enter Building ID to search inspections for: ");
        Building building = manager.findBuildingById(buildingId);
        if (building == null) {
            System.out.println("No building found with that ID.");
            return;
        }
        List<Inspection> results = manager.findInspectionsByBuilding(buildingId);
        System.out.println("\n-- Inspections for " + building.getName() + " --");
        if (results.isEmpty()) {
            System.out.println("No inspections recorded for this building yet.");
        } else {
            for (Inspection insp : results) System.out.println(insp.summary());
        }
    }

    private static void saveDataFlow() {
        String filename = readLine("Enter filename to save report (e.g. report.txt): ").trim();
        if (filename.isEmpty()) filename = "inspection_report.txt";
        try {
            manager.saveReportToFile(filename);
            System.out.println("Report saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // Sample data so the program is immediately useful/testable
    // ---------------------------------------------------------
    private static void seedSampleData() {
        Building b1 = new Building("Riverside Tower", "12 River St, Chennai", 15, 2005, "Residential");
        Building b2 = new Building("Harbor Business Park", "45 Harbor Rd, Chennai", 8, 1998, "Commercial");
        manager.addBuilding(b1);
        manager.addBuilding(b2);

        Inspector insp1 = new Inspector("Anita Rao", "LIC-2201", "Fire Safety");
        Inspector insp2 = new Inspector("Vikram Nair", "LIC-3387", "Structural");
        manager.addInspector(insp1);
        manager.addInspector(insp2);

        List<ChecklistItem> sample = new ArrayList<>();
        sample.add(new ChecklistItem("Fire Safety", "Fire extinguishers present and charged", true, Severity.LOW, ""));
        sample.add(new ChecklistItem("Electrical", "Wiring free of exposed/frayed conductors", false, Severity.HIGH, "Exposed wiring in basement panel"));
        sample.add(new ChecklistItem("Emergency Exits", "Exit paths unobstructed", true, Severity.LOW, ""));
        manager.addInspection(new Inspection(b1, insp1, sample));
    }

    // ---------------------------------------------------------
    // Input helpers
    // ---------------------------------------------------------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}

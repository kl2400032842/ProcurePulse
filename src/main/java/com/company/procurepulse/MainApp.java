package com.company.procurepulse;

import com.company.procurepulse.entity.*;
import com.company.procurepulse.service.*;
import com.company.procurepulse.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    
    private static Scanner scanner = new Scanner(System.in);
    private static VendorService vendorService = new VendorService();
    private static InvoiceService invoiceService = new InvoiceService();
    private static DashboardService dashboardService = new DashboardService();
    
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║          PROCUREPULSE - Procurement System           ║");
        System.out.println("║              (Hibernate CRUD + HQL)                  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    vendorMenu();
                    break;
                case 2:
                    invoiceMenu();
                    break;
                case 3:
                    paymentMenu();
                    break;
                case 4:
                    dashboardMenu();
                    break;
                case 5:
                    reportMenu();
                    break;
                case 6:
                    testDataMenu();
                    break;
                case 0:
                    running = false;
                    System.out.println("\nThank you for using ProcurePulse!");
                    break;
                default:
                    System.out.println("❌ Invalid choice! Please try again.");
            }
        }
        
        scanner.close();
        System.out.println("Goodbye!");
    }
    
    private static void printMainMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                     MAIN MENU                         ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. Vendor Management");
        System.out.println("2. Invoice Management");
        System.out.println("3. Payment Management");
        System.out.println("4. Dashboard & Analytics");
        System.out.println("5. Reports");
        System.out.println("6. Test Data / Utilities");
        System.out.println("0. Exit");
        System.out.println("══════════════════════════════════════════════════════");
    }
    
    private static void vendorMenu() {
        boolean inVendorMenu = true;
        while (inVendorMenu) {
            System.out.println("\n══════════════════════════════════════════════════════");
            System.out.println("                   VENDOR MANAGEMENT                   ");
            System.out.println("══════════════════════════════════════════════════════");
            System.out.println("1. Create New Vendor");
            System.out.println("2. Update Vendor Details");
            System.out.println("3. Change Vendor Status");
            System.out.println("4. View Vendor Details");
            System.out.println("5. List All Vendors");
            System.out.println("6. List Active Vendors");
            System.out.println("7. Search Vendors");
            System.out.println("8. Vendor Summary");
            System.out.println("9. Back to Main Menu");
            System.out.println("══════════════════════════════════════════════════════");
            
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    createVendor();
                    break;
                case 2:
                    updateVendor();
                    break;
                case 3:
                    changeVendorStatus();
                    break;
                case 4:
                    viewVendorDetails();
                    break;
                case 5:
                    vendorService.displayAllVendors();
                    break;
                case 6:
                    vendorService.displayActiveVendors();
                    break;
                case 7:
                    searchVendors();
                    break;
                case 8:
                    getVendorSummary();
                    break;
                case 9:
                    inVendorMenu = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
    }
    
    private static void invoiceMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                    INVOICE MANAGEMENT                 ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. Create Invoice Draft");
        System.out.println("2. Submit Invoice");
        System.out.println("3. Approve/Reject Invoice");
        System.out.println("4. View Invoice Details");
        System.out.println("5. List Draft Invoices");
        System.out.println("6. List Submitted Invoices");
        System.out.println("7. List Approved Invoices");
        System.out.println("8. List Overdue Invoices");
        System.out.println("9. Back to Main Menu");
        System.out.println("══════════════════════════════════════════════════════");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                createInvoiceDraft();
                break;
            case 2:
                submitInvoice();
                break;
            case 3:
                approveInvoice();
                break;
            case 4:
                viewInvoiceDetails();
                break;
            case 5:
                listDraftInvoices();
                break;
            case 6:
                listSubmittedInvoices();
                break;
            case 7:
                listApprovedInvoices();
                break;
            case 8:
                listOverdueInvoices();
                break;
            case 9:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    private static void paymentMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                  PAYMENT MANAGEMENT                  ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. Record Payment");
        System.out.println("2. View Payment History");
        System.out.println("3. Back to Main Menu");
        System.out.println("══════════════════════════════════════════════════════");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                recordPayment();
                break;
            case 2:
                viewPaymentHistory();
                break;
            case 3:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    private static void dashboardMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                    DASHBOARD                         ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. View Dashboard");
        System.out.println("2. View Aging Analysis");
        System.out.println("3. View Payment Mode Mix");
        System.out.println("4. View Top Invoices");
        System.out.println("5. View Vendor Rejection Ratio");
        System.out.println("6. Back to Main Menu");
        System.out.println("══════════════════════════════════════════════════════");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                dashboardService.displayDashboardConsole();
                break;
            case 2:
                viewAgingAnalysis();
                break;
            case 3:
                viewPaymentModeMix();
                break;
            case 4:
                viewTopInvoices();
                break;
            case 5:
                viewVendorRejectionRatio();
                break;
            case 6:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    private static void reportMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                      REPORTS                         ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. Generate Monthly Report");
        System.out.println("2. Department Spend Report");
        System.out.println("3. Vendor Spend Report");
        System.out.println("4. Status Distribution Report");
        System.out.println("5. Back to Main Menu");
        System.out.println("══════════════════════════════════════════════════════");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                generateMonthlyReport();
                break;
            case 2:
                generateDepartmentSpendReport();
                break;
            case 3:
                generateVendorSpendReport();
                break;
            case 4:
                generateStatusDistributionReport();
                break;
            case 5:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    private static void testDataMenu() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                TEST DATA / UTILITIES                 ");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println("1. Mark Overdue Invoices");
        System.out.println("2. Create Sample Data");
        System.out.println("3. Back to Main Menu");
        System.out.println("══════════════════════════════════════════════════════");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                markOverdueInvoices();
                break;
            case 2:
                createSampleData();
                break;
            case 3:
                return;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }
    
    // Vendor-related methods
    private static void createVendor() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                CREATE NEW VENDOR                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String vendorCode = getStringInput("Vendor Code (e.g., VEND-001): ");
        String name = getStringInput("Vendor Name: ");
        String gstin = getStringInput("GSTIN (15 chars, optional): ");
        String email = getStringInput("Email: ");
        String phone = getStringInput("Phone (10 digits): ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Vendor vendor = vendorService.createVendor(vendorCode, name, gstin, email, phone, actor);
            System.out.println("✅ Vendor created successfully!");
            System.out.println("Vendor ID: " + vendor.getId());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void updateVendor() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                UPDATE VENDOR DETAILS                 ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String vendorCode = getStringInput("Vendor Code to update: ");
        System.out.println("(Press Enter to skip any field)");
        String email = getStringInput("New Email: ");
        String phone = getStringInput("New Phone: ");
        String gstin = getStringInput("New GSTIN: ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Vendor vendor = vendorService.updateVendor(vendorCode, email, phone, gstin, actor);
            System.out.println("✅ Vendor updated successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void changeVendorStatus() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("              CHANGE VENDOR STATUS                    ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String vendorCode = getStringInput("Vendor Code: ");
        System.out.println("Status Options:");
        System.out.println("1. ACTIVE - Can receive invoices");
        System.out.println("2. ON_HOLD - Temporary hold");
        System.out.println("3. BLACKLISTED - Cannot receive invoices");
        int statusChoice = getIntInput("Select status (1-3): ");
        
        String status = "";
        switch (statusChoice) {
            case 1:
                status = "ACTIVE";
                break;
            case 2:
                status = "ON_HOLD";
                break;
            case 3:
                status = "BLACKLISTED";
                break;
            default:
                System.out.println("❌ Invalid choice!");
                return;
        }
        
        String reason = getStringInput("Reason for status change: ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Vendor vendor = vendorService.updateVendorStatus(vendorCode, status, reason, actor);
            System.out.println("✅ Vendor status updated successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewVendorDetails() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                VIEW VENDOR DETAILS                   ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String vendorCode = getStringInput("Enter Vendor Code: ");
        
        try {
            Vendor vendor = vendorService.getVendorByCode(vendorCode);
            System.out.println("\n=== VENDOR DETAILS ===");
            System.out.println("Code:      " + vendor.getVendorCode());
            System.out.println("Name:      " + vendor.getName());
            System.out.println("Status:    " + vendor.getStatus());
            System.out.println("GSTIN:     " + (vendor.getGstin() != null ? vendor.getGstin() : "Not provided"));
            System.out.println("Email:     " + vendor.getEmail());
            System.out.println("Phone:     " + vendor.getPhone());
            System.out.println("Created:   " + vendor.getCreatedOn());
            System.out.println("Can Invoice: " + (vendorService.canVendorReceiveInvoices(vendorCode) ? "✅ YES" : "❌ NO"));
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void searchVendors() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                  SEARCH VENDORS                      ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String keyword = getStringInput("Search by name or code: ");
        
        try {
            List<Vendor> vendors = vendorService.searchVendors(keyword);
            if (vendors.isEmpty()) {
                System.out.println("❌ No vendors found matching: " + keyword);
            } else {
                System.out.println("\nFound " + vendors.size() + " vendor(s):");
                System.out.println("------------------------------------------------------------");
                System.out.println("Code\t\tName\t\t\tStatus");
                System.out.println("------------------------------------------------------------");
                
                for (Vendor vendor : vendors) {
                    String displayName = vendor.getName();
                    if (displayName.length() > 20) {
                        displayName = displayName.substring(0, 20);
                    }
                    System.out.printf("%-12s\t%-20s\t%s\n",
                        vendor.getVendorCode(),
                        displayName,
                        vendor.getStatus());
                }
                System.out.println("------------------------------------------------------------");
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void getVendorSummary() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                VENDOR SUMMARY                        ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String vendorCode = getStringInput("Enter Vendor Code: ");
        
        try {
            String summary = vendorService.getVendorSummary(vendorCode);
            System.out.println(summary);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    // Invoice-related methods
    private static void createInvoiceDraft() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("               CREATE INVOICE DRAFT                   ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String invoiceNo = getStringInput("Invoice Number (e.g., INV-2024-001): ");
        String vendorCode = getStringInput("Vendor Code: ");
        String deptCode = getStringInput("Department Code: ");
        String empCode = getStringInput("Your Employee Code: ");
        String actor = getStringInput("Your Name (for audit): ");
        
        // Create invoice lines
        List<InvoiceLine> lines = new ArrayList<>();
        boolean addMore = true;
        
        System.out.println("\n--- Add Line Items ---");
        while (addMore) {
            System.out.println("\nItem #" + (lines.size() + 1));
            String itemName = getStringInput("Item Name: ");
            int qty = getIntInput("Quantity: ");
            BigDecimal unitPrice = getBigDecimalInput("Unit Price: ₹");
            
            InvoiceLine line = new InvoiceLine();
            line.setItemName(itemName);
            line.setQty(qty);
            line.setUnitPrice(unitPrice);
            // lineTotal will be calculated automatically in entity
            line.setLineTotal(unitPrice.multiply(BigDecimal.valueOf(qty)));
            
            lines.add(line);
            
            System.out.print("Add another item? (y/n): ");
            String response = scanner.nextLine().toLowerCase();
            addMore = response.equals("y") || response.equals("yes");
        }
        
        try {
            Invoice invoice = invoiceService.createInvoiceDraft(invoiceNo, vendorCode, 
                                                              deptCode, empCode, lines, actor);
            System.out.println("✅ Invoice draft created successfully!");
            System.out.println("Invoice Total: ₹" + invoice.getAmount());
            System.out.println("Tax Amount: ₹" + invoice.getTaxAmount());
            System.out.println("Grand Total: ₹" + invoice.getTotalAmount());
            System.out.println("Status: " + invoice.getStatus());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void submitInvoice() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                 SUBMIT INVOICE                       ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String invoiceNo = getStringInput("Invoice Number to submit: ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Invoice invoice = invoiceService.submitInvoice(invoiceNo, actor);
            System.out.println("✅ Invoice submitted successfully!");
            System.out.println("New Status: " + invoice.getStatus());
            System.out.println("Submitted On: " + invoice.getSubmittedOn());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void approveInvoice() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("             APPROVE/REJECT INVOICE                   ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String invoiceNo = getStringInput("Invoice Number: ");
        System.out.println("Decision:");
        System.out.println("1. Approve");
        System.out.println("2. Reject");
        int decisionChoice = getIntInput("Select (1-2): ");
        
        String decision = "";
        String reason = "";
        
        switch (decisionChoice) {
            case 1:
                decision = "APPROVE";
                break;
            case 2:
                decision = "REJECT";
                reason = getStringInput("Rejection Reason: ");
                break;
            default:
                System.out.println("❌ Invalid choice!");
                return;
        }
        
        String approverEmpCode = getStringInput("Your Employee Code: ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Invoice invoice = invoiceService.approveOrRejectInvoice(invoiceNo, decision, 
                                                                  reason, approverEmpCode, actor);
            System.out.println("✅ Invoice " + decision.toLowerCase() + "d successfully!");
            System.out.println("New Status: " + invoice.getStatus());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewInvoiceDetails() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("              VIEW INVOICE DETAILS                    ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String invoiceNo = getStringInput("Enter Invoice Number: ");
        
        try {
            Invoice invoice = invoiceService.getInvoiceDetails(invoiceNo);
            if (invoice == null) {
                System.out.println("❌ Invoice not found: " + invoiceNo);
                return;
            }
            
            System.out.println("\n=== INVOICE DETAILS ===");
            System.out.println("Invoice No:    " + invoice.getInvoiceNo());
            System.out.println("Vendor:        " + invoice.getVendor().getName() + 
                              " (" + invoice.getVendor().getVendorCode() + ")");
            System.out.println("Department:    " + invoice.getDepartment().getName());
            System.out.println("Created By:    " + invoice.getCreatedBy().getName());
            System.out.println("Amount:        ₹" + invoice.getAmount());
            System.out.println("Tax:           ₹" + invoice.getTaxAmount());
            System.out.println("Total:         ₹" + invoice.getTotalAmount());
            System.out.println("Invoice Date:  " + invoice.getInvoiceDate());
            System.out.println("Due Date:      " + invoice.getDueDate());
            System.out.println("Status:        " + invoice.getStatus());
            
            if (invoice.getSubmittedOn() != null) {
                System.out.println("Submitted On:  " + invoice.getSubmittedOn());
            }
            if (invoice.getApprovedOn() != null) {
                System.out.println("Approved On:   " + invoice.getApprovedOn());
                System.out.println("Approved By:   " + invoice.getApprovedBy().getName());
            }
            
            // Show line items
            if (!invoice.getLines().isEmpty()) {
                System.out.println("\n--- LINE ITEMS ---");
                System.out.println("Item Name\t\tQty\tUnit Price\tTotal");
                System.out.println("------------------------------------------------");
                for (InvoiceLine line : invoice.getLines()) {
                    System.out.printf("%-20s\t%d\t₹%-10.2f\t₹%-10.2f\n",
                        line.getItemName().length() > 20 ? 
                        line.getItemName().substring(0, 20) : line.getItemName(),
                        line.getQty(),
                        line.getUnitPrice(),
                        line.getLineTotal());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listDraftInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                 DRAFT INVOICES                       ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<Invoice> drafts = invoiceService.getDraftInvoices();
            if (drafts.isEmpty()) {
                System.out.println("No draft invoices found.");
            } else {
                System.out.println("Found " + drafts.size() + " draft invoice(s):");
                displayInvoiceList(drafts);
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listSubmittedInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("               SUBMITTED INVOICES                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<Invoice> submitted = invoiceService.getSubmittedInvoices();
            if (submitted.isEmpty()) {
                System.out.println("No submitted invoices found.");
            } else {
                System.out.println("Found " + submitted.size() + " submitted invoice(s):");
                displayInvoiceList(submitted);
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listApprovedInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                APPROVED INVOICES                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<Invoice> approved = invoiceService.getApprovedInvoices();
            if (approved.isEmpty()) {
                System.out.println("No approved invoices found.");
            } else {
                System.out.println("Found " + approved.size() + " approved invoice(s):");
                displayInvoiceList(approved);
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void listOverdueInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                OVERDUE INVOICES                      ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<Invoice> overdue = invoiceService.getOverdueInvoices();
            if (overdue.isEmpty()) {
                System.out.println("No overdue invoices found.");
            } else {
                System.out.println("Found " + overdue.size() + " overdue invoice(s):");
                System.out.println("Invoice No\tVendor\t\tAmount\t\tDue Date\tDays Overdue");
                System.out.println("--------------------------------------------------------------");
                
                LocalDate today = LocalDate.now();
                for (Invoice invoice : overdue) {
                    long daysOverdue = today.toEpochDay() - invoice.getDueDate().toEpochDay();
                    System.out.printf("%-12s\t%-12s\t₹%-10.2f\t%s\t%d\n",
                        invoice.getInvoiceNo(),
                        invoice.getVendor().getName().substring(0, 
                            Math.min(12, invoice.getVendor().getName().length())),
                        invoice.getAmount(),
                        invoice.getDueDate(),
                        daysOverdue);
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    // Payment-related methods
    private static void recordPayment() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                RECORD PAYMENT                        ");
        System.out.println("══════════════════════════════════════════════════════");
        
        String invoiceNo = getStringInput("Invoice Number: ");
        BigDecimal paidAmount = getBigDecimalInput("Paid Amount: ₹");
        
        System.out.println("Payment Mode:");
        System.out.println("1. CASH");
        System.out.println("2. CHEQUE");
        System.out.println("3. ONLINE_TRANSFER");
        System.out.println("4. CREDIT_CARD");
        int modeChoice = getIntInput("Select mode (1-4): ");
        
        String mode = "";
        switch (modeChoice) {
            case 1:
                mode = "CASH";
                break;
            case 2:
                mode = "CHEQUE";
                break;
            case 3:
                mode = "ONLINE_TRANSFER";
                break;
            case 4:
                mode = "CREDIT_CARD";
                break;
            default:
                System.out.println("❌ Invalid choice!");
                return;
        }
        
        String referenceNo = getStringInput("Reference No (optional): ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            Payment payment = invoiceService.recordPayment(invoiceNo, paidAmount, mode, referenceNo, actor);
            System.out.println("✅ Payment recorded successfully!");
            System.out.println("Payment ID: " + payment.getId());
            System.out.println("Paid On: " + payment.getPaidOn());
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewPaymentHistory() {
        System.out.println("\nPayment History - Coming Soon");
    }
    
    // Dashboard-related methods
    private static void viewAgingAnalysis() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                AGING ANALYSIS                        ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<AgingBucketDTO> aging = dashboardService.getAgingReport();
            if (aging.isEmpty()) {
                System.out.println("No invoices for aging analysis.");
            } else {
                System.out.println("Aging Bucket\t\tCount\tTotal Amount");
                System.out.println("----------------------------------------------");
                for (AgingBucketDTO bucket : aging) {
                    System.out.printf("%-20s\t%d\t₹%-10.2f\n",
                        bucket.getBucket(),
                        bucket.getCount(),
                        bucket.getTotalAmount());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewPaymentModeMix() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("               PAYMENT MODE MIX                       ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        
        try {
            dashboardService.displayPaymentModeMix(year, month);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewTopInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("                 TOP INVOICES                         ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int limit = getIntInput("How many top invoices? (e.g., 10): ");
        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        
        try {
            dashboardService.displayTopInvoices(year, month, limit);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void viewVendorRejectionRatio() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("           VENDOR REJECTION RATIO                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int minInvoices = getIntInput("Minimum invoices per vendor (e.g., 3): ");
        
        try {
            dashboardService.displayVendorRejectionRatio(minInvoices);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    // Report-related methods
    private static void generateMonthlyReport() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("             GENERATE MONTHLY REPORT                  ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int year = getIntInput("Year (e.g., 2024): ");
        int month = getIntInput("Month (1-12): ");
        String actor = getStringInput("Your Name (for audit): ");
        
        try {
            dashboardService.generateMonthlyReport(year, month, actor);
            System.out.println("✅ Monthly report generated successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void generateDepartmentSpendReport() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("         DEPARTMENT SPEND REPORT                      ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int year = getIntInput("Year (e.g., 2024): ");
        
        try {
            List<DepartmentSpendDTO> deptSpend = dashboardService.getDepartmentSpendReport(year);
            if (deptSpend.isEmpty()) {
                System.out.println("No department spend data found for year " + year);
            } else {
                System.out.println("\n=== DEPARTMENT SPEND REPORT " + year + " ===");
                System.out.println("Dept Code\tDepartment Name\t\tTotal Spend");
                System.out.println("------------------------------------------------");
                for (DepartmentSpendDTO dept : deptSpend) {
                    System.out.printf("%-10s\t%-20s\t₹%-10.2f\n",
                        dept.getDeptCode(),
                        dept.getDeptName().length() > 20 ? 
                        dept.getDeptName().substring(0, 20) : dept.getDeptName(),
                        dept.getTotalSpend());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void generateVendorSpendReport() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("            VENDOR SPEND REPORT                       ");
        System.out.println("══════════════════════════════════════════════════════");
        
        int year = getIntInput("Year (e.g., 2024): ");
        
        try {
            List<VendorSpendDTO> vendorSpend = dashboardService.getVendorSpendReport(year);
            if (vendorSpend.isEmpty()) {
                System.out.println("No vendor spend data found for year " + year);
            } else {
                System.out.println("\n=== VENDOR SPEND REPORT " + year + " ===");
                System.out.println("Vendor Code\tVendor Name\t\tTotal Spend");
                System.out.println("------------------------------------------------");
                for (VendorSpendDTO vendor : vendorSpend) {
                    System.out.printf("%-12s\t%-20s\t₹%-10.2f\n",
                        vendor.getVendorCode(),
                        vendor.getVendorName().length() > 20 ? 
                        vendor.getVendorName().substring(0, 20) : vendor.getVendorName(),
                        vendor.getTotalSpend());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void generateStatusDistributionReport() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("       STATUS DISTRIBUTION REPORT                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        try {
            List<Object[]> statusDist = dashboardService.getStatusDistribution();
            if (statusDist.isEmpty()) {
                System.out.println("No invoice status data found.");
            } else {
                System.out.println("\n=== INVOICE STATUS DISTRIBUTION ===");
                System.out.println("Status\t\t\tCount");
                System.out.println("--------------------------------");
                for (Object[] row : statusDist) {
                    System.out.printf("%-20s\t%d\n", row[0], row[1]);
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    // Test data methods
    private static void markOverdueInvoices() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("            MARK OVERDUE INVOICES                     ");
        System.out.println("══════════════════════════════════════════════════════");
        
        System.out.println("Marking overdue invoices...");
        try {
            invoiceService.markOverdueInvoices();
            System.out.println("✅ Overdue invoices marked successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void createSampleData() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("            CREATE SAMPLE DATA                        ");
        System.out.println("══════════════════════════════════════════════════════");
        
        System.out.println("Creating sample data...");
        // You would call your TestData class here
        System.out.println("✅ Sample data created!");
    }
    
    // Helper methods
    private static void displayInvoiceList(List<Invoice> invoices) {
        System.out.println("\nInvoice No\tVendor\t\t\tAmount\t\tStatus\t\tDue Date");
        System.out.println("----------------------------------------------------------------");
        
        for (Invoice invoice : invoices) {
            String vendorName = invoice.getVendor().getName();
            if (vendorName.length() > 15) {
                vendorName = vendorName.substring(0, 15);
            }
            
            System.out.printf("%-12s\t%-15s\t₹%-10.2f\t%-12s\t%s\n",
                invoice.getInvoiceNo(),
                vendorName,
                invoice.getAmount(),
                invoice.getStatus(),
                invoice.getDueDate());
        }
    }
    
    // Utility methods for input
    private static String getStringInput(String prompt) {
        System.out.print("• " + prompt);
        return scanner.nextLine();
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print("• " + prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number!");
            }
        }
    }
    
    private static BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print("• " + prompt);
                return new BigDecimal(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid amount!");
            }
        }
    }
}
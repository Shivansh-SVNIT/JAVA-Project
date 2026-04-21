package RowDataBase;

import AndroidDebuggingBridge.ADB;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Mobile Forensic Investigation Tool
 * SVNIT Technical Project - Spring 2026
 */
public class DataFromMobile {

    public static void MakeTextFile(String data, String filePath) {
        try (java.io.FileWriter writer = new java.io.FileWriter(filePath)) {
            writer.write(data);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private static String formatDate(String rawDate) {
        if (rawDate == null || rawDate.equals("Unknown") || rawDate.equals("NULL")) return "Unknown Date";
        try {
            long millis = Long.parseLong(rawDate);
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(millis), 
                ZoneId.systemDefault()
            );
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");
            return dateTime.format(formatter);
        } 
        catch (Exception e) 
        {
            return "Date Not Available";
        }
    }

    private static String extractValue(String row, String key) 
    {
        if (!row.contains(key)) return "Unknown";
        try {
            int start = row.indexOf(key) + key.length();
            int end;

            // Handle SMS body which may contain commas
            if (key.equals("body=")) 
            {
                end = row.indexOf(", service_center=", start);
                if (end == -1) end = row.indexOf(", read=", start);
                if (end == -1) end = row.indexOf(", type=", start);
            } else {
                end = row.indexOf(",", start);
            }

            if (end == -1) end = row.length();
            
            String val = row.substring(start, end).trim();
            return (val.equalsIgnoreCase("NULL") || val.isEmpty()) ? "Unknown" : val;
        } catch (Exception e) {
            return "Unknown";
        }
    }

    public static void ReadableFormat(String rawData, String filePath) {
        if (rawData == null || rawData.isEmpty()) return;

        StringBuilder readable = new StringBuilder();

        // --- 1. APPS PARSER ---
        if (rawData.contains("package:")) {
            readable.append("====================================================\n");
            readable.append("[ INSTALLED APPLICATIONS ]\n");
            readable.append("====================================================\n\n");
            String[] apps = rawData.split("\n");
            for (String app : apps) {
                if (app.contains("=")) {
                    String packageName = app.substring(app.indexOf("=") + 1).trim();
                    String apkPath = app.substring(app.indexOf(":") + 1, app.indexOf("=")).trim();
                    readable.append("Package: ").append(packageName).append("\n");
                    readable.append("Path:    ").append(apkPath).append("\n");
                    readable.append("----------------------------------------------------\n");
                }
            }
        } 
        // --- 2. ROW-BASED PARSER (SMS, CALLS, CONTACTS) ---
        else {
            String[] rows = rawData.split("Row:"); 
            
            for (String row : rows) {
                if (row.trim().isEmpty()) continue;

                String name    = extractValue(row, "name=");
                String display = extractValue(row, "display_name=");
                String number  = extractValue(row, "number=");
                String address = extractValue(row, "address="); 
                String body    = extractValue(row, "body=");    
                String type    = extractValue(row, "type=");
                String date    = extractValue(row, "date=");

                String readableDate = formatDate(date);

                // SMS Detection
                if (!address.equals("Unknown") && !body.equals("Unknown")) {
                    readable.append("[ SMS MESSAGE ]\n");
                    if (type.equals("1")) {
                        readable.append("Direction: INCOMING\nFrom:      ").append(address).append("\n");
                    } else {
                        readable.append("Direction: OUTGOING\nTo:        ").append(address).append("\n");
                    }
                    readable.append("Date:      ").append(readableDate).append("\n");
                    readable.append("Content:   ").append(body).append("\n");
                } 
                // Contact Detection
                else if (!display.equals("Unknown") || row.contains("starred=")) {
                    readable.append("[ CONTACT ENTRY ]\n");
                    readable.append("Name:    ").append(display.equals("Unknown") ? name : display).append("\n");
                    readable.append("Phone:   ").append(number).append("\n");
                } 
                // Call Log Detection
                else {
                    readable.append("[ CALL LOG ]\n");
                    String contactName = name.equals("Unknown") ? "Unsaved Number" : name;
                    readable.append("Contact: ").append(contactName).append("\n");
                    readable.append("Number:  ").append(number).append("\n");
                    
                    String callType = "Unknown";
                    if(type.equals("1")) callType = "Incoming";
                    else if(type.equals("2")) callType = "Outgoing";
                    else if(type.equals("3")) callType = "Missed";
                    
                    readable.append("Type:    ").append(callType).append("\n");
                    readable.append("Date:    ").append(readableDate).append("\n");
                }
                readable.append("----------------------------------------------------\n");
            }
        }
        MakeTextFile(readable.toString(), filePath);
    }

    public static void main(String[] args) {
        ADB adb = new ADB();

        // Fetching raw data from ADB
        String smsLogs = adb.getSMSLogs();
        String callLogs = adb.getCallLogs();
        String contactList = adb.getContactList();
        String installedApps = adb.getInstalledApps();

        // Saving Raw Database Dumps
        String rawFolder = "src/RowDataBase/DataBase/";
        MakeTextFile(smsLogs, rawFolder + "smsLogs.txt");
        MakeTextFile(callLogs, rawFolder + "callLogs.txt");
        MakeTextFile(contactList, rawFolder + "contactList.txt");
        MakeTextFile(installedApps, rawFolder + "installedApps.txt");

        // Generating Human-Readable Reports
        String readableFolder = "src/DataReadable/";
        ReadableFormat(smsLogs, readableFolder + "SMS_Readable.txt");
        ReadableFormat(callLogs, readableFolder + "Calls_Readable.txt");
        ReadableFormat(contactList, readableFolder + "Contacts_Readable.txt");
        ReadableFormat(installedApps, readableFolder + "Apps_Readable.txt");

        System.out.println("Forensic Extraction Complete. Check 'src/DataReadable/' for reports.");
    }
}
package AndroidDebuggingBridge;

public interface CammandForADB 
{
    // Basic System Info
    String getVersion();
    String getDevicesInfo();
    String getOSVersion();

    // Forensic Data Extraction
    String getSMSLogs();
    String getCallLogs();
    String getContactList();
    String getInstalledApps();

    // File System
    String listAllFiles();
    String pullFile(String remotePath, String localPath);
    String getFileMetadata(String filePath);

    // Network & Logs
    String getNetworkStatus();
    String getSystemLogs();
}
package AndroidDebuggingBridge;

import java.io.IOException;

//NO One remove this comments or change spaces


//all cammands for ADB

/*
info to run cammasnds

    // Define the command: cmd.exe    /c        [your_command]
                             app   + keyword  +     task 


===============================Example==========================
PS C:\Users\ALG> cmd.exe /c "dir";                    ///cammad on power shell
            
Volume in drive C is ACER
Volume Serial Number is 9467-634A

Directory of C:\Users\ALG

04-04-2026  09:15    <DIR>          .
28-10-2025  18:14    <DIR>          ..
30-10-2025  15:55             6,579 -1.14-windows.xml
18-10-2025  20:18    <DIR>          .android
17-02-2026  20:28    <DIR>          .arduinoIDE
29-03-2026  12:36    <DIR>          .config
16-02-2026  19:41    <DIR>          .copilot
29-03-2026  12:57    <DIR>          .eclipse
01-04-2026  19:16               283 .gitconfig
30-03-2026  12:17    <DIR>          .gradle
25-01-2026  21:56    <DIR>          .Ld9VirtualBox
14-11-2025  16:06    <DIR>          .ms-ad




        //ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "dir");

        Process p = pb.start();      //start the process



*/



//Basic cammand structure for ADB

// String Cammand(String cammand)
// {
//     //use process builder to run the command and get the output
//     try 
//     {

//         ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", cammand);    //cammand to run,no exaption

//         Process process = builder.start();                                              //start the process,throws IOException

//         java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));  //get the output of the process 

//         String line;
//         StringBuilder output = new StringBuilder();//FASTER THAN STRING CONCATINATION

//         while ((line = br.readLine()) != null) 
//         {
//             output.append(line).append("\n");
//         }

//         return output.toString();
//     }
//     catch (IOException e)
//     {
//         e.printStackTrace();
//     }

//     return null;

// }

public class ADB implements CammandForADB
{
    //=====================================================================================

    //Basic cammand

    private String cammand(String cammand)
    {
        //use process builder to run the command and get the output
        try {

            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", cammand);    //cammand to run,No exaption

            Process process = builder.start();                                              //start the process,IOException

            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));  //get the output of the process ,IOException

            String line;
            StringBuilder output = new StringBuilder();//FASTER THAN STRING CONCATINATION

            while ((line = br.readLine()) != null) 
            {
                output.append(line).append("\n");
            }

            return output.toString();


            //use process builder to run the command and get the output

        

            //starched ptogram
            /*

            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", "adb version");    //cammand to run

            Process process = builder.start();                                              //start the process

            InputStream is = process.getInputStream();                                      //get the output of the process 

            InputStreamReader isr = new InputStreamReader(is);                              //read the output of the process

            BufferedReader br = new BufferedReader(isr);                                //buffer reader for read output 
            
        
            */



        } 
        catch (IOException e)
        {
            e.printStackTrace();
            return null;
        }



    }







    //=======================================================================================


    //=================all cammands for ADB========================




    //ADB version
    public String getVersion()
    {
        return cammand("adb version");


        
    }

    public String getDevicesInfo()
    {
        return cammand("adb shell getprop ro.product.model");
    }

    public String getOSVersion()
    {
        return cammand("adb shell getprop ro.build.version.release");
    }

    public String getSMSLogs()
    {
        return cammand("adb shell content query --uri content://sms");
    }

    public String getCallLogs()
    {
        return cammand("adb shell content query --uri content://call_log/calls");
    }

    public String getContactList()
    {
        return cammand("adb shell content query --uri content://contacts/phones");
    }

    public String getInstalledApps()
    {
        return cammand("adb shell pm list packages -f");
    }

    public String listAllFiles()
    {
        return cammand("adb shell ls -R /sdcard/");
    }

    public String pullFile(String remotePath, String localPath)
    {
        return cammand("adb pull " + remotePath + " " + localPath);
    }

    public String getFileMetadata(String filePath)
    {
        return cammand("adb shell stat " + filePath);
    }

    public String getNetworkStatus()
    {
        return cammand("adb shell dumpsys connectivity");
    }

    public String getSystemLogs()
    {
        return cammand("adb logcat -d");
    }









    //very fy each cammand and test it before use it in the project

    public static void main(String[] args) 
    {
        ADB adb = new ADB();

        // System.out.println("ADB Version:");
        // System.out.println(adb.getVersion());

        // System.out.println("Connected Devices:");
        // System.out.println(adb.getDevicesInfo());

        // System.out.println("OS Version:");
        // System.out.println(adb.getOSVersion());

        // System.out.println("SMS Logs:");
        // System.out.println(adb.getSMSLogs());

        // System.out.println("Call Logs:");
        // System.out.println(adb.getCallLogs());

        // System.out.println("Contact List:");
        // System.out.println(adb.getContactList());

        // System.out.println("Installed Apps:");
        // System.out.println(adb.getInstalledApps());

        // System.out.println("File List:");
        // System.out.println(adb.listAllFiles());

        // Example of pulling a file (make sure to replace with actual paths)
        // String remotePath = "/sdcard/example.txt";
        // String localPath = "C:\\Users\\YourUser\\Desktop\\example.txt";
        // System.out.println(adb.pullFile(remotePath, localPath));

        // Example of getting file metadata
        // String filePath = "/sdcard/example.txt";
        // System.out.println(adb.getFileMetadata(filePath));

        // System.out.println("Network Status:");
        // System.out.println(adb.getNetworkStatus());

        // System.out.println("System Logs:");
        // System.out.println(adb.getSystemLogs());


        
        
    }





}

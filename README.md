# Alidada App – How to Run

## 📄 Additional Resources
For a detailed overview of the app, architecture, and features, please see **Alidada Presentation.pdf** in the repository.

## ⚠️ Important
This project **does NOT support macOS** due to JavaFX compatibility and environment issues.

> Please run this project on **Windows only**.



## 1. Prerequisites
Make sure the following are installed:

- Java JDK 21  
- JavaFX SDK 21 (https://openjfx.io)  
- Eclipse IDE (2023 or newer recommended)

**Tested environment:**
- Windows  
- Java 21  
- JavaFX 21  
- Eclipse (modular project using Module Path)



## 2. Import Project into Eclipse
1. Open Eclipse  
2. Go to: `File → Import → Existing Projects into Workspace`  
3. Select the project folder  
4. Click **Finish**  



## 3. Understanding Build Path (Important)
Eclipse separates dependencies into:

- **Classpath** → standard Java libraries  
- **Modulepath** → required for modular apps (Java 9+)

This project is a **modular JavaFX application**, so:

> ⚠️ JavaFX MUST be on the **Modulepath** (NOT Classpath)



## 4. Create JavaFX User Library
1. Download and extract JavaFX SDK 21  

   Example path:  
   `C:\javafx\javafx-sdk-21`

2. In Eclipse:  
   `Window → Preferences → Java → Build Path → User Libraries`

3. Click **New…** → name it `JavaFX21`

4. Click **Add External JARs…**  
   Navigate to:
   `javafx-sdk-21/lib`  
   Select **all .jar files**

5. Click **Apply and Close**



## 5. Add JavaFX to Modulepath (Critical)
1. Right-click project → `Build Path → Configure Build Path`  
2. Go to **Libraries**  
3. Click **Add Library… → User Library**  
4. Select **JavaFX21 → Finish**

Your setup should look like:

    Modulepath:
        JRE System Library (JavaSE-21)
        JavaFX21

> ⚠️ If JavaFX appears under **Classpath**, remove it and re-add it to **Modulepath**



## 6. Configure Run Settings
1. Go to: `Run → Run Configurations`  
2. Under **Java Application**, select or create:

- Project: your project  
- Main class: `app.AlidadaApp`

3. Click **Apply → Run**



## 7. Run the Application
1. Confirm JavaFX is on **Modulepath**  
2. Right-click `AlidadaApp.java`  
3. Select `Run As → Java Application`

The login screen should appear.



## 8. Common Issues

**Error: Module not found**

    java.lang.module.FindException: Module javafx.controls not found

→ JavaFX is on Classpath instead of Modulepath  

---

**UI does not load / blank screen**  
→ JavaFX path is incorrect  

---

**No JavaFX application class found**  
→ Main class not set properly  

---

**Project compiles but won’t run**  
→ Re-check Modulepath configuration  



## Notes
- This is a **modular JavaFX project**  
- JavaFX 21 must always be added to **Modulepath**
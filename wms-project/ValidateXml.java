import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.DocumentBuilder;
import org.w3c.dom.Document;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ValidateXml {
    public static void main(String[] args) {
        List<String> xmlFiles = new ArrayList<>();
        findXmlFiles(new File("./src/main/resources/mapper"), xmlFiles);
        
        for (String xmlFile : xmlFiles) {
            System.out.println("Validating: " + xmlFile);
            try {
                File file = new File(xmlFile);
                DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
                DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
                Document doc = dBuilder.parse(file);
                doc.getDocumentElement().normalize();
                System.out.println("Valid: " + xmlFile);
            } catch (Exception e) {
                System.out.println("Invalid: " + xmlFile);
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private static void findXmlFiles(File directory, List<String> xmlFiles) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        findXmlFiles(file, xmlFiles);
                    } else if (file.getName().endsWith(".xml")) {
                        xmlFiles.add(file.getAbsolutePath());
                    }
                }
            }
        }
    }
}
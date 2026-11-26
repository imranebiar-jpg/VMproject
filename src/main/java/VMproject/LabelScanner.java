package VMproject;
import java.io.*;
import java.util.*;
public class LabelScanner {
    private BufferedReader Hcode;
    private List<String> labelNames = new ArrayList<>();
    private List<Integer> labelAddresses = new ArrayList<>();
    private List<String> instructions = new ArrayList<>();
    public LabelScanner() throws IOException {
        String line ;
        int adresse =0;
        Hcode = new BufferedReader(new FileReader("../../../../programs/examplecode.asm"));
        while((line=Hcode.readLine())!=null){
            line = line.trim();
            //skip empty lines
            if(line.isEmpty()){
                continue;
            }
            // remove all the comments from the lines
           int commentIndex =line.indexOf(';');
                if (commentIndex >= 0) {
                    line =line.substring(0, commentIndex).trim();
                }
        }
            int colonIndex = line.indexOf(':');
            if (colonIndex >= 0) {
            String label = line.substring(0, colonIndex).trim();
            if(label.isEmpty()){
                throw new IllegalArgumentException("Label name cannot be empty");
            }
            if(labelNames.contains(label)){
                throw new IllegalArgumentException("Duplicate label name: " + label);
            }
            labelNames.add(label);
            labelAddresses.add(adresse);
            //removing the label from the line
            line = line.substring(colonIndex + 1).trim();
}
        Hcode.close();
    }
}

package VMproject;

import java.util.List;

public class Assembler {
    public static int[] assemble(List<String> lines) {
        LabelScanner.Result scanResult = LabelScanner.scan(lines);
        int[] code = new int[scanResult.instructions.size()*2];

        for(int i=0;i<scanResult.instructions.size();i++){
            String line =scanResult.instructions.get(i);
            int lineNumber=scanResult.lineNumbers.get(i);
            String[] tokens = line.trim().split("\\s+");
            Opcode op = Opcode.fromName(tokens[0]);
            if (tokens.length == 2){
            if (op.operands==0){
                throw new IllegalArgumentException("Line " + lineNumber + ""+ op + " do not accept any operand");
            }
            code[i*2]=op.code;
            try{
                code[i*2 +1]=Integer.parseInt(tokens[1]);
            }
            catch(NumberFormatException e){
                if(scanResult.labels.containsKey(tokens[1])){
                    code[i*2 +1]=scanResult.labels.get(tokens[1]);
                }
                else{
                   throw new IllegalArgumentException("Line " + lineNumber + " this operand do not exist " + tokens[1]) ;
                }
            }
            }
             if (tokens.length == 1){
                if (op.operands==1){
                throw new IllegalArgumentException("Line " + lineNumber +" you did not assign any operand to this instruction " + op);
            }
                code[i*2]=op.code;
                code[i*2 +1]=0;
             }
             if(tokens.length<1||tokens.length>2){
                throw new IllegalArgumentException("Line " + lineNumber +"instructions have to be 1 or 2");
             }
        }
        return code;
    }
}
import java.io.*;
import java.util.*;

class MnemonicTable {
    String mnemonic;
    String classType;
    int opcode;

    MnemonicTable(String mnemonic, String classType, int opcode) {
        this.mnemonic = mnemonic;
        this.classType = classType;
        this.opcode = opcode;
    }
}

public class Pass_1 {
    Map<String, MnemonicTable> IS = new Hashtable<>();
    ArrayList<String> symtab = new ArrayList<>();
    ArrayList<Integer> symaddr = new ArrayList<>();
    ArrayList<String> littab = new ArrayList<>();
    ArrayList<Integer> litaddr = new ArrayList<>();
    ArrayList<Integer> pooltab = new ArrayList<>();
    int LC = 0;

    public void createIS() {
        IS.put("STOP", new MnemonicTable("STOP", "IS", 0));
        IS.put("ADD", new MnemonicTable("ADD", "IS", 1));
        IS.put("SUB", new MnemonicTable("SUB", "IS", 2));
        IS.put("MULT", new MnemonicTable("MULT", "IS", 3));
        IS.put("MOVER", new MnemonicTable("MOVER", "IS", 4));
        IS.put("MOVEM", new MnemonicTable("MOVEM", "IS", 5));
        IS.put("COMP", new MnemonicTable("COMP", "IS", 6));
        IS.put("BC", new MnemonicTable("BC", "IS", 7));
        IS.put("DIV", new MnemonicTable("DIV", "IS", 8));
        IS.put("READ", new MnemonicTable("READ", "IS", 9));
        IS.put("PRINT", new MnemonicTable("PRINT", "IS", 10));
    }

    public void generateIC() throws IOException {
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));
        BufferedWriter wr = new BufferedWriter(new FileWriter("ic.txt"));
        String line;

        pooltab.add(0); // first literal pool starts at index 0
        wr.write("---------------------\n  Intermediate Code\n---------------------\n");

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue; // skip blank lines

            line = line.replace(",", " "); // remove commas
            String[] split = line.split("\\s+");
            if (split.length < 1) continue;

            int tokenIndex = 0;
            String label = "";
            String mnemonic = "";

            // Detect label and remove colon
            if (!IS.containsKey(split[0]) && !split[0].equals("START") && !split[0].equals("END")
                    && !split[0].equals("LTORG") && !split[0].equals("ORIGIN")
                    && !split[0].equals("EQU") && !split[0].equals("DS") && !split[0].equals("DC")) {
                label = split[0].replace(":", "");
                tokenIndex = 1;
                if (!symtab.contains(label)) {
                    symtab.add(label);
                    symaddr.add(LC);
                } else {
                    int idx = symtab.indexOf(label);
                    symaddr.set(idx, LC);
                }
            }

            if (split.length <= tokenIndex) continue;
            mnemonic = split[tokenIndex];
            tokenIndex++;

            // Handle START
            if (mnemonic.equals("START")) {
                LC = Integer.parseInt(split[tokenIndex]);
                wr.write("(AD,01) (C," + LC + ")\n");
            } 
            // Handle END
            else if (mnemonic.equals("END")) {
                wr.write("(AD,02)\n");
                for (int i = pooltab.get(pooltab.size() - 1); i < littab.size(); i++) {
                    if (litaddr.get(i) == 0) {
                        litaddr.set(i, LC++);
                    }
                }
            } 
            // Handle LTORG
            else if (mnemonic.equals("LTORG")) {
                wr.write("(AD,03)\n");
                for (int i = pooltab.get(pooltab.size() - 1); i < littab.size(); i++) {
                    if (litaddr.get(i) == 0) {
                        litaddr.set(i, LC++);
                    }
                }
                pooltab.add(littab.size());
            } 
            // Handle DS
            else if (mnemonic.equals("DS")) {
                int size = 1;
                if (tokenIndex < split.length) {
                    try {
                        size = Integer.parseInt(split[tokenIndex]);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid DS size for " + label + ", using 1");
                    }
                }
                if (!label.isEmpty()) {
                    int idx = symtab.indexOf(label);
                    symaddr.set(idx, LC);
                }
                wr.write("(DL,01) (C," + size + ")\n");
                LC += size;
            } 
            // Handle DC
            else if (mnemonic.equals("DC")) {
                int value = 0;
                if (tokenIndex < split.length) {
                    try {
                        value = Integer.parseInt(split[tokenIndex]);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid DC value for " + label + ", using 0");
                    }
                }
                if (!label.isEmpty()) {
                    int idx = symtab.indexOf(label);
                    symaddr.set(idx, LC);
                }
                wr.write("(DL,02) (C," + value + ")\n");
                LC++;
            } 
            // Handle IS instructions
            else if (IS.containsKey(mnemonic)) {
                MnemonicTable mt = IS.get(mnemonic);
                wr.write("(IS," + (mt.opcode < 10 ? "0" + mt.opcode : mt.opcode) + ")");

                while (tokenIndex < split.length) {
                    String operand = split[tokenIndex++];
                    // Convert registers
                    if (operand.equalsIgnoreCase("ax")) wr.write(" (1)");
                    else if (operand.equalsIgnoreCase("bx")) wr.write(" (2)");
                    else if (operand.equalsIgnoreCase("cx")) wr.write(" (3)");
                    else if (operand.equalsIgnoreCase("dx")) wr.write(" (4)");
                    // Literal
                    else if (operand.startsWith("=")) {
                        String lit = operand.replace("=", "").replace("'", "");
                        if (!littab.contains(lit)) {
                            littab.add(lit);
                            litaddr.add(0);
                        }
                        wr.write(" (L," + (littab.indexOf(lit) + 1) + ")");
                    } 
                    // Symbol
                    else {
                        if (!symtab.contains(operand)) {
                            symtab.add(operand);
                            symaddr.add(0);
                        }
                        wr.write(" (S," + (symtab.indexOf(operand) + 1) + ")");
                    }
                }
                LC++;
                wr.write("\n");
            }
        }

        br.close();
        wr.close();

        // Symbol Table
        BufferedWriter symw = new BufferedWriter(new FileWriter("sym.txt"));
        symw.write("-----------------------------\n        Symbol Table\n-----------------------------\nSymbol        Address\n");
        for (int i = 0; i < symtab.size(); i++) {
            symw.write(symtab.get(i) + "            " + symaddr.get(i) + "\n");
        }
        symw.close();

        // Literal Table
        BufferedWriter litw = new BufferedWriter(new FileWriter("lit.txt"));
        litw.write("-----------------------------\n        Literal Table\n-----------------------------\nLiteral       Address\n");
        for (int i = 0; i < littab.size(); i++) {
            litw.write(littab.get(i) + "            " + litaddr.get(i) + "\n");
        }
        litw.close();

        // Pool Table
        BufferedWriter poolw = new BufferedWriter(new FileWriter("pool.txt"));
        poolw.write("-----------------------------\n         Pool Table\n-----------------------------\nPool Index    Literal Index\n");
        for (int i = 0; i < pooltab.size(); i++) {
            poolw.write("     " + i + "              " + pooltab.get(i) + "\n");
        }
        poolw.close();
    }

    public static void main(String[] args) throws IOException {
        Pass_1 p = new Pass_1();
        p.createIS();
        p.generateIC();

        // Print IC
        System.out.println("\n--- IC ---");
        BufferedReader icr = new BufferedReader(new FileReader("ic.txt"));
        while (icr.ready()) System.out.print((char) icr.read());
        icr.close();

        // Print Symbol Table
        System.out.println("\n--- Symbol Table ---");
        BufferedReader symr = new BufferedReader(new FileReader("sym.txt"));
        while (symr.ready()) System.out.print((char) symr.read());
        symr.close();

        // Print Literal Table
        System.out.println("\n--- Literal Table ---");
        BufferedReader litr = new BufferedReader(new FileReader("lit.txt"));
        while (litr.ready()) System.out.print((char) litr.read());
        litr.close();

        // Print Pool Table
        System.out.println("\n--- Pool Table ---");
        BufferedReader poolr = new BufferedReader(new FileReader("pool.txt"));
        while (poolr.ready()) System.out.print((char) poolr.read());
        poolr.close();
    }
}

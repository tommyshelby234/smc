import java.io.*;

class mnt {
    String name;
    int addr;
    int argCount;
    int argStart;

    public mnt(String name, int addr) {
        this.name = name;
        this.addr = addr;
        this.argCount = 0;
        this.argStart = 0;
    }
}

class mdt {
    String stmnt;
    public mdt() {
        this.stmnt = "";
    }
}

class arglist {
    String argname;
    String value;

    public arglist(String argname) {
        this.argname = argname;
        this.value = "";
    }
}

public class mp2 {
    public static void main(String[] args) throws IOException {
        mdt[] MDT = new mdt[50];
        mnt[] MNT = new mnt[20];
        arglist[] formal_parameter = new arglist[20];

        int mdt_cnt = 0, mnt_cnt = 0, formal_arglist_cnt = 0;
        BufferedReader br = new BufferedReader(new FileReader("MNT.txt"));
        String line;

        // Read MNT
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+");
            if(parts.length < 4) continue;
            MNT[mnt_cnt] = new mnt(parts[1], Integer.parseInt(parts[2]));
            MNT[mnt_cnt].argCount = Integer.parseInt(parts[3]);
            MNT[mnt_cnt].argStart = formal_arglist_cnt;
            formal_arglist_cnt += MNT[mnt_cnt].argCount;
            mnt_cnt++;
        }
        br.close();

        // Read ARG list
        br = new BufferedReader(new FileReader("arglist.txt"));
        int arg_cnt = 0;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+");
            formal_parameter[arg_cnt] = new arglist(parts[0]);
            if(parts.length > 1) formal_parameter[arg_cnt].value = parts[1];
            arg_cnt++;
        }
        br.close();

        // Read MDT
        br = new BufferedReader(new FileReader("MDT.txt"));
        mdt_cnt = 0;
        while ((line = br.readLine()) != null) {
            MDT[mdt_cnt] = new mdt();
            MDT[mdt_cnt].stmnt = line.trim();
            mdt_cnt++;
        }
        br.close();

        // Display MNT
        System.out.println("\n*--- MACRO NAME TABLE ---*");
        System.out.printf("%-6s %-12s %-10s %-10s\n", "INDEX", "NAME", "MDT_INDEX", "ARG_COUNT");
        for(int i=0;i<mnt_cnt;i++){
            System.out.printf("%-6d %-12s %-10d %-10d\n", i, MNT[i].name, MNT[i].addr, MNT[i].argCount);
        }

        // Display ARG list
        System.out.println("\n*--- ARGUMENT LIST ---*");
        System.out.printf("%-6s %-12s\n", "INDEX", "NAME");
        for(int i = 0; i < formal_arglist_cnt; i++){
            System.out.printf("%-6d %-12s\n", i, formal_parameter[i].argname);
        }

        // Display MDT
        System.out.println("\n*--- MACRO DEFINITION TABLE ---*");
        System.out.printf("%-6s %-30s\n", "INDEX", "STATEMENT");
        for(int i=0;i<mdt_cnt;i++){
            System.out.printf("%-6d %-30s\n", i, MDT[i].stmnt);
        }

        // Process Input & Macro Expansion
        br = new BufferedReader(new FileReader("input.txt"));
        BufferedWriter bw = new BufferedWriter(new FileWriter("Output.txt"));
        boolean insideMacroDef = false;

        System.out.println("\n*---- EXPANDED MACRO PROGRAM ----*");
        while ((line = br.readLine()) != null) {
            line = line.replace(",", " ").trim();
            if(line.isEmpty()) continue;

            String[] tokens = line.split("\\s+");
            if(tokens[0].equalsIgnoreCase("MACRO")) {
                insideMacroDef = true;
                continue; 
            }
            if(tokens[0].equalsIgnoreCase("MEND")) {
                insideMacroDef = false;
                continue;
            }
            if(insideMacroDef) continue;

            int macro_call = -1;
            for(int i = 0; i < mnt_cnt; i++) {
                if(tokens[0].equals(MNT[i].name)) {
                    macro_call = i;
                    break;
                }
            }

            if(macro_call == -1) {
                bw.write(line + "\n");
                System.out.println(line);
            } else {
                String[] actualArgs = new String[MNT[macro_call].argCount];
                for(int i=0; i<MNT[macro_call].argCount; i++) {
                    actualArgs[i] = tokens[i+1];
                    if(actualArgs[i].contains("=")) {
                        actualArgs[i] = actualArgs[i].substring(actualArgs[i].indexOf('=')+1);
                    }
                }

                int mdt_ptr = MNT[macro_call].addr + 1;
                while(!MDT[mdt_ptr].stmnt.trim().equalsIgnoreCase("MEND")) {
                    String stmt = MDT[mdt_ptr].stmnt;
                    for(int i=0; i<MNT[macro_call].argCount; i++) {
                        stmt = stmt.replace("#"+(MNT[macro_call].argStart + i), actualArgs[i]);
                    }
                    bw.write(stmt + "\n");
                    System.out.println(stmt);
                    mdt_ptr++;
                }
            }
        }
        br.close();
        bw.close();

        
    }
}

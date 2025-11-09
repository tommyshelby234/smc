
import java.io.*;
import java.util.Scanner;

public class Pass_2 {
    static Obj[] symb_table = new Obj[10];
    static Obj[] literal_table = new Obj[10];
    static int symb_found = 0;

    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter total number of symbols: ");
        int total_symb = sc.nextInt();

        int pos, num;
        for (int i = 0; i < total_symb; i++) {
            symb_table[i] = new Obj("", 0);
            System.out.println("Enter symbol name: ");
            symb_table[i].name = sc.next();
            System.out.println("Enter symbol address: ");
            symb_table[i].addr = sc.nextInt();
        }

        System.out.println("Enter total number of literals: ");
        int total_ltr = sc.nextInt();

        for (int i = 0; i < total_ltr; i++) {
            literal_table[i] = new Obj("", 0);
            System.out.println("Enter Literal name: ");
            literal_table[i].name = sc.next();
            System.out.println("Enter Literal address: ");
            literal_table[i].addr = sc.nextInt();
        }

        System.out.println("\n**********SYMBOL TABLE********");
        System.out.println("SYMBOL\tADDRESS");
        for (int i = 0; i < total_symb; i++)
            System.out.println(symb_table[i].name + "\t" + symb_table[i].addr);

        System.out.println("\n**********LITERAL TABLE********");
        System.out.println("Index\tLITERAL\tADDRESS");
        for (int i = 0; i < total_ltr; i++)
            System.out.println((i + 1) + "\t" + literal_table[i].name + "\t" + literal_table[i].addr);

        BufferedReader br2 = new BufferedReader(new FileReader("ic.txt"));
        String line;
        boolean symbol_error = false, undef_mnemonic = false;
        System.out.println("\n*********************OUTPUT FILE*********************\n");

        lab: while ((line = br2.readLine()) != null) {
            String[] token_list = line.split("\\s+", 5);
            symbol_error = false;
            undef_mnemonic = false;
            for (String token : token_list) {
                if (token.length() > 0) {
                    pos = -1;
                    if (token.equals("--")) {
                        System.out.print("\t---");
                        undef_mnemonic = true;
                    } else if (token.matches("^[0-9]+$")) {
                        System.out.print("\n\n" + token);
                    } else {
                        String letters = token.replaceAll("[^A-Za-z]+", "");
                        String numbers = token.replaceAll("[^0-9]+", "");
                        num = numbers.isEmpty() ? -1 : Integer.parseInt(numbers);
                        if (token.matches("^[0-9]+$")) {
                            System.out.print("\t" + num);
                        } else {
                            switch (letters.toUpperCase()) {
                                case "S":
                                    if (num > 0 && num <= total_symb && symb_table[num - 1].addr == 0) {
                                        System.out.print("\t---");
                                        symbol_error = true;
                                    } else if (num > 0 && num <= total_symb) {
                                        System.out.print("\t" + symb_table[num - 1].addr);
                                    } else {
                                        System.out.print("\t---");
                                        symbol_error = true;
                                    }
                                    break;
                                case "L":
                                    if (num > 0 && num <= total_ltr) {
                                        System.out.print("\t" + literal_table[num - 1].addr);
                                    } else {
                                        System.out.print("\t---");
                                        symbol_error = true;
                                    }
                                    break;
                                case "AD":
                                    System.out.print("\n");
                                    continue lab;
                                case "DL":
                                    switch (num) {
                                        case 1:
                                            System.out.print("\n");
                                            continue lab;
                                        case 2:
                                            System.out.print("\t00 \t00");
                                            continue lab;
                                        default:
                                            System.out.print("\tDL" + num);
                                    }
                                    break;
                                case "C":
                                    if (num != -1)
                                        System.out.print("\t" + num);
                                    else
                                        System.out.print("\tC");
                                    break;
                                default:
                                    System.out.print("\t00" + num);
                            }
                        }
                    }
                }
            }
            if (symbol_error)
                System.out.print("\n\n************************SYMBOL IS NOT DEFINED************************");
            if (undef_mnemonic)
                System.out.print("\n\n************************INVALID MNEMONIC************************");
        }

        int[] flag = new int[total_symb];
        for (int i = 0; i < total_symb; i++) {
            symb_found = 0;
            for (int j = 0; j < total_symb; j++)
                if (symb_table[i].name.equalsIgnoreCase(symb_table[j].name) && flag[j] == 0) {
                    symb_found++;
                    flag[j] = 1;
                }
            if (symb_found > 1)
                System.out.print("\n\n***************************** '" + symb_table[i].name +
                        "' IS DUPLICATE SYMBOL *****************************");
        }

        br2.close();
        sc.close();
    }
}

class Pooltable { 
    int first, total_literals;
    public Pooltable(int f, int l) {
        this.first = f;
        this.total_literals = l;
    }
}
class Obj {
    String name;
    int addr;
    Obj(String nm, int address) {
        this.name = nm;
        this.addr = address;
    }
}

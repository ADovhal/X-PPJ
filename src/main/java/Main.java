//import java.io.*;
//
//public class Main {
//
//    public static void main(String[] args) {
////        BankAccount a1 = new SavingsAccount("Anna", 1, 0.05);
////        BankAccount a2 = new CreditAccount("Piotr", 2, 500);
////
////        System.out.println(a1.getAccountType());
////        System.out.println(a2.getAccountType());
////
////        try {
////            a1. withdraw (99999.0) ;
////            System .out . println ("OK") ;
////        } catch ( InsufficientFundsException e) {
////            System .out . println (" Blad : " + e. getMessage ());
////            System .out . println (" Brakuje : " + e.missing + " PLN");
////        } finally {
////            System .out . println (" --- koniec operacji ---");
////        }
//
////        try{
//////            FileWriter fw = new FileWriter("historia.txt", true);
////            FileReader fr = new FileReader("historia.txt");
////            BufferedReader br = new BufferedReader(fr);
////
////            String line;
////            while((line = br.readLine()) != null){
////                System.out.println(line);
////            }
////
////            br.close();
////            BufferedWriter bw = new BufferedWriter(fw);
////
////            bw.write("Nowa transakcja: 300.00 PLN");
////            bw.newLine();
////            bw.close();
////
//////            bw.write("Wplata: 500.0 PLN");
//////            bw.newLine();
//////            bw.write("Wplata: 200.0 PLN");
//////            bw.newLine();
//////
//////            bw.close();
////
////            System.out.println("Zapisano do pliku");
//
////
////        } catch (IOException e){
////            System.out.println("Blad: " + e.getMessage());
////        }
//
//        BufferedWriter bw = null;
////        try{
////            bw = new BufferedWriter(new FileWriter("plik.txt"));
////            bw.write("dane...");
////        }catch(IOException e){
////            System.out.println(e.getMessage());
////        }finally{
////            if(bw != null){
////                try{
////                    bw.close();
////                }catch(IOException e){
////                    System.out.println("Blad przy zamknieciu pliku: " + e.getMessage());
////                }
////
////            }
////
////        }
//
//        try(BufferedReader br = new BufferedReader(new FileReader("historia.txt"))) {
//            String line;
//            while ((line = br.readLine()) != null) {
//                System.out.println(line);
//            }
//        }catch(IOException e){
//            System.out.println("Blad odczytu" + e.getMessage());
//        }
//    }
//}

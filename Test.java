package jp.latte.lowmemo;
public class Test {
 public static void main(String[] args){
 assert Price.rate("298","1.2","kg").compareTo(Price.rate("298","1200","g"))==0;
 assert Price.rate("220","2","L").compareTo(Price.rate("130","1000","mL"))<0;
 assert Price.label(Price.rate("198","600","枚")).equals("0.33 円");
 assert !Price.basis("個").equals(Price.basis("枚"));
 assert Price.key("ＡＢＣ　").equals("abc");
 try{ Price.rate("2","0","個");throw new AssertionError(); }catch(IllegalArgumentException ok){}
 System.out.println("6 tests passed");
 }
}

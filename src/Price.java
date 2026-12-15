package jp.latte.lowmemo;
import java.math.*;
import java.text.Normalizer;
import java.util.Locale;
class Price {
 static String key(String s){return Normalizer.normalize(s,Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);}
 static String basis(String u){
  switch(u){case "g":case "kg":return "100g";case "mL":case "L":return "100mL";default:return "1"+u;}
 }
 static BigDecimal rate(String p,String q,String u){
  BigDecimal n=new BigDecimal(q);
  if(n.signum()<=0||new BigDecimal(p).signum()<0)throw new IllegalArgumentException();
  if(u.equals("kg")||u.equals("L")) n=n.movePointRight(3);
  if(basis(u).startsWith("100"))n=n.movePointLeft(2);
  return new BigDecimal(p).divide(n,MathContext.DECIMAL128);
 }
 static String label(BigDecimal x){
  return x.round(new MathContext(Math.max(4,x.precision()-x.scale()+2),RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString()+" 円";
 }
}

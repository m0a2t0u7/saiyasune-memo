package jp.latte.lowmemo;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import static jp.latte.lowmemo.Price.*;

public class Main extends Activity {
 SQLiteDatabase db;
 SharedPreferences pref;
 boolean night;
 int bg,ink,muted,accent,soft,line,tab;
 LinearLayout root,list;
 String query="",group=null;
 ArrayList<Entry> all=new ArrayList<>();
 Map<String,Entry> best=new LinkedHashMap<>();
 String[] units={"個","枚","g","kg","mL","L","本","袋","箱","パック","組","ロール","回","m","粒","台","缶"};
 class Entry {
  String id,name,p,shop,day,q,u,k;
  BigDecimal value;
  Entry(Cursor c){
   id=c.getString(0);name=c.getString(1);p=c.getString(2);shop=c.getString(3);
   day=c.getString(4);q=c.getString(5);u=c.getString(6);
   k=key(name)+"\n"+basis(u);value=rate(p,q,u);
  }
 }
 protected void onCreate(Bundle b){
  super.onCreate(b);
  pref=getSharedPreferences("options",0);
  night=pref.getBoolean("dark",false);
  setTheme(night?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
  bg=night?0xff10191f:0xffffffff;ink=night?0xfff1f6fa:0xff142637;
  muted=night?0xffb1c3cd:0xff536679;accent=night?0xff74e5c5:0xff006b56;
  soft=night?0xff163830:0xffe6f7f1;line=night?0xff344650:0xffdbe5e8;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(night?0:8208);
  db=openOrCreateDatabase("memo.db",0,null);
  db.execSQL("CREATE TABLE IF NOT EXISTS purchases(id INTEGER PRIMARY KEY,name TEXT,price TEXT,shop TEXT,day TEXT,qty TEXT,unit TEXT)");
  if(b!=null)tab=b.getInt("tab");
  home();
 }
 protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("tab",tab);}
 protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
 int d(int x){return Math.round(getResources().getDisplayMetrics().density*x);}
 LinearLayout box(boolean row){
  LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);return l;
 }
 GradientDrawable shape(int color,int edge){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(16));g.setStroke(d(1),edge);return g;
 }
 TextView txt(LinearLayout l,String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
  v.setPadding(0,d(4),0,d(4));if(size>=19)v.setTypeface(null,1);l.addView(v);return v;
 }
 void add(LinearLayout l,View v,int gap){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=d(gap);l.addView(v,p);
 }
 TextView button(LinearLayout l,String s,boolean on,Runnable r){
  TextView v=txt(l,s,16,on?bg:accent);v.setGravity(17);v.setMinHeight(d(50));
  v.setBackground(shape(on?accent:soft,on?accent:soft));v.setOnClickListener(a->r.run());
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(l.getOrientation()==0?0:-1,-2,1);
  if(l.getOrientation()!=0)p.weight=0;else p.setMargins(d(2),0,d(2),0);
  v.setLayoutParams(p);return v;
 }
 EditText input(LinearLayout l,String hint,String s,int type){
  EditText e=new EditText(this);e.setSingleLine();e.setInputType(type);e.setTextColor(ink);e.setHintTextColor(muted);
  e.setHint(hint);e.setText(s);e.setTextSize(17);e.setPadding(d(14),d(12),d(14),d(12));
  e.setBackground(shape(bg,line));e.setMinHeight(d(50));add(l,e,4);return e;
 }
 void watch(EditText e,Runnable r){
  e.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){}
   public void afterTextChanged(Editable s){r.run();}
  });
 }
 void page(String title){
  root=box(false);root.setBackgroundColor(bg);root.setFocusableInTouchMode(true);
  root.setPadding(d(18),d(12),d(18),d(12));
  if(android.os.Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(d(18)+i.getSystemWindowInsetLeft(),d(8)+i.getSystemWindowInsetTop(),d(18)+i.getSystemWindowInsetRight(),d(10)+i.getSystemWindowInsetBottom());return i;});
  setContentView(root);root.requestFocus();txt(root,title,26,ink);
 }
 void scroll(){
  ScrollView sc=new ScrollView(this);list=box(false);sc.addView(list);list.setPadding(0,d(8),0,d(18));
  root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
 }
 void home(){
  editing=false;all.clear();best.clear();
  try(Cursor c=db.rawQuery("SELECT * FROM purchases ORDER BY day DESC,id DESC",null)){
   while(c.moveToNext()){
    Entry e=new Entry(c);all.add(e);
    if(!best.containsKey(e.k)||best.get(e.k).value.compareTo(e.value)>0)best.put(e.k,e);
   }
  }
  page("最安値メモ");
  LinearLayout tabs=box(true);add(root,tabs,10);
  String[] names={"品目","履歴","設定"};
  for(int i=0;i<3;i++){
   final int j=i;button(tabs,names[i],tab==i,()->{tab=j;group=null;query="";home();});
  }
  if(tab==2){
   scroll();txt(list,"表示モード",19,ink);
   LinearLayout row=box(true);add(list,row,8);
   for(boolean dark:new boolean[]{false,true})button(row,(night==dark?"✓  ":"")+(dark?"ダーク":"ライト"),night==dark,()->{
    if(night!=dark){pref.edit().putBoolean("dark",dark).apply();recreate();}
   });
   txt(list,"\n記録はこの端末内に保存されます。\nアプリを削除すると記録も消えます。",15,muted);
   try{txt(list,"\nバージョン "+getPackageManager().getPackageInfo(getPackageName(),0).versionName,16,ink);}
   catch(Exception ex){txt(list,"バージョン取得不可",16,muted);}return;
  }
  if(group==null){
   EditText search=input(root,"品目名で検索",query,1);
   watch(search,()->{query=search.getText().toString();render();});
  }else button(root,"‹  品目一覧へ",false,()->{group=null;home();});
  scroll();render();button(root,"＋  購入を記録",true,()->form(null));
 }
 void render(){
  list.removeAllViews();boolean summary=tab==0&&group==null;
  int count=0;
  for(Entry e:summary?best.values():all){
   if(group!=null?!group.equals(e.k):!key(e.name).contains(key(query)))continue;
   count++;Entry win=best.get(e.k);boolean low=e.value.compareTo(win.value)==0;
   LinearLayout card=box(false);card.setPadding(d(16),d(12),d(16),d(12));
   card.setBackground(shape(low?soft:bg,low?soft:line));add(list,card,10);
   txt(card,e.name,19,ink);
   txt(card,(low?"最安  ":"")+label(e.value)+" / "+basis(e.u),21,low?accent:ink);
   txt(card,e.shop+"   ·   "+e.day.replace('-','/'),15,ink);
   txt(card,e.p+"円  /  "+e.q+e.u,14,muted);
   if(!low)txt(card,"最安より ＋"+label(e.value.subtract(win.value))+" / "+basis(e.u),14,muted);
   if(summary){
    int n=0;for(Entry x:all)if(x.k.equals(e.k))n++;
    txt(card,n+"件の履歴を比較  ›",14,accent);
    card.setOnClickListener(v->{group=e.k;home();});
   }else{
    txt(card,"編集  ›",14,accent);card.setOnClickListener(v->form(e));
   }
  }
  if(count==0){
   txt(list,all.isEmpty()?"\n最初の買い物を記録しましょう":"\n該当する記録はありません",19,ink);
   txt(list,all.isEmpty()?"洗剤は100g、ティッシュは1枚あたりの価格で比較できます。":"品目名を短くして検索してみてください。",16,muted);
  }
 }
 boolean editing;
 public void onBackPressed(){
  if(editing)home();else if(group!=null){group=null;home();}else if(tab!=0){tab=0;query="";home();}else super.onBackPressed();
 }
 String val(EditText e){return e.getText().toString().trim();}
 void form(Entry e){
  editing=true;page(e==null?"購入を記録":"記録を編集");scroll();
  Entry seed=e!=null?e:best.get(group);
  txt(list,"品目名",15,muted);EditText name=input(list,"例　食器用洗剤",seed==null?"":seed.name,1);
  txt(list,"購入価格（円）",15,muted);EditText price=input(list,"例　298",e==null?"":e.p,2);
  txt(list,"内容量（合計）",15,muted);EditText qty=input(list,"例　800",seed==null?"":seed.q,8194);
  txt(list,"単位",15,muted);Spinner unit=new Spinner(this);
  ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,units);
  unit.setAdapter(ad);unit.setMinimumHeight(d(48));unit.setSelection(seed==null?0:ad.getPosition(seed.u));add(list,unit,2);
  TextView preview=txt(list,"",17,accent);
  Runnable calc=()->{
   String u=unit.getSelectedItem().toString();
   try{BigDecimal x=rate(val(price),val(qty),u);Entry b=best.get(key(val(name))+"\n"+basis(u));
    preview.setText(label(x)+" / "+basis(u)+(b==null?"":"　過去最安 "+label(b.value)));}
   catch(Exception ex){preview.setText(basis(u)+"あたりの価格を自動計算");}
  };
  watch(name,calc);watch(price,calc);watch(qty,calc);
  unit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onNothingSelected(AdapterView<?> a){}
   public void onItemSelected(AdapterView<?> a,View v,int p,long id){calc.run();}
  });calc.run();
  txt(list,"店名",15,muted);EditText shop=input(list,"例　駅前スーパー",e==null?"":e.shop,1);
  txt(list,"購入日",15,muted);LocalDate[] date={e==null?LocalDate.now():LocalDate.parse(e.day)};
  TextView day=txt(list,date[0].toString(),17,accent);day.setMinHeight(d(50));day.setGravity(17);day.setBackground(shape(soft,soft));
  day.setOnClickListener(v->{
   LocalDate a=date[0];DatePickerDialog dialog=new DatePickerDialog(this,(w,y,m,t)->{date[0]=LocalDate.of(y,m+1,t);day.setText(date[0].toString());},a.getYear(),a.getMonthValue()-1,a.getDayOfMonth());
   dialog.getDatePicker().setMaxDate(System.currentTimeMillis());dialog.show();
  });
  if(e!=null)button(list,"この記録を削除",false,()->new AlertDialog.Builder(this).setMessage("この購入記録を削除しますか？").setNegativeButton("戻る",null).setPositiveButton("削除",(a,b)->{
   db.delete("purchases","id=?",new String[]{e.id});group=null;home();}).show());
  LinearLayout bar=box(true);add(root,bar,4);button(bar,"戻る",false,this::home);
  button(bar,"保存",true,()->{
   if(key(val(name)).isEmpty()||key(val(shop)).isEmpty()||!val(price).matches("[0-9]{1,9}")||!val(qty).matches("[0-9]{1,9}([.][0-9]{1,6})?")||new BigDecimal(val(qty)).signum()==0){
    Toast.makeText(this,"品目・店名・整数の価格・0より大きい内容量を入力してください",Toast.LENGTH_LONG).show();return;
   }
   ContentValues c=new ContentValues();c.put("name",val(name));c.put("price",val(price));c.put("qty",val(qty));c.put("unit",unit.getSelectedItem().toString());c.put("day",date[0].toString());c.put("shop",val(shop));
   if(e==null)db.insertOrThrow("purchases",null,c);else db.update("purchases",c,"id=?",new String[]{e.id});
   group=null;query="";home();
  });
 }
}

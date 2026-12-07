package com.empenaya.app;
import android.app.*;import android.net.Uri;import android.os.*;import android.content.*;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.widget.*;import android.view.*;import org.json.*;import java.time.*;import java.time.temporal.ChronoUnit;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root; android.content.SharedPreferences prefs; JSONArray loans; int green=0xff48df91; long initial=2500000; 
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("ledger",0);try{loans=new JSONArray(prefs.getString("loans","[]"));}catch(Exception e){loans=new JSONArray();}initial=prefs.getLong("initial",2500000);home();}

 TextView pageTitle; LinearLayout pageContent; LinearLayout navArea;
 void screen(String title){
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(bg);
  root=column();root.setPadding(17,21,17,20);sc.addView(root);setContentView(sc);
  LinearLayout top=row();top.setPadding(2,0,2,12);
  TextView back=txt("‹",38,lime,true);back.setPadding(1,0,16,0);top.addView(back);back.setOnClickListener(v->home());
  LinearLayout brand=column();brand.addView(txt("◆  Empeña Ya",22,Color.WHITE,true));brand.addView(txt("EMPEÑOS  •  PRÉSTAMOS  •  CONTROL",10,0xff97ab9f,false));top.addView(brand);root.addView(top);
  LinearLayout titleLine=row();TextView glyph=txt(glyphFor(title),30,lime,true);glyph.setGravity(Gravity.CENTER);glyph.setBackground(shape(0xff073d1c,18,0xff245637));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(56,56);titleLine.addView(glyph,ip);
  LinearLayout titleBlock=column();titleBlock.setPadding(12,0,0,0);titleBlock.addView(txt(title,23,Color.WHITE,true));titleBlock.addView(txt(subtitleFor(title),12,0xffacb9af,false));titleLine.addView(titleBlock);
  LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.setMargins(0,17,0,17);root.addView(titleLine,hp);
  pageContent=column();root.addView(pageContent,new LinearLayout.LayoutParams(-1,-2));
 }
 String glyphFor(String title){if(title.contains("Calculadora"))return "▦";if(title.contains("Nuevo"))return "◇";if(title.contains("Capital"))return "◉";if(title.contains("Reporte"))return "▥";return "▤";}
 String subtitleFor(String title){if(title.contains("Calculadora"))return "Calcula intereses y el total a cobrar";if(title.contains("Nuevo"))return "Registra un préstamo con garantía";if(title.contains("Capital"))return "Gestiona el capital de tu negocio";if(title.contains("Reporte"))return "Resumen y rendimiento del negocio";return "Consulta y administra tus empeños";}
 void label(String value,int size){TextView t=txt(value,size,Color.WHITE,false);t.setPadding(3,10,3,10);root.addView(t);}
 void button(String value,Runnable action){TextView b=txt(value,16,0xff07170c,true);b.setGravity(Gravity.CENTER);b.setPadding(12,16,12,16);b.setBackground(shape(0xff36e976,16,0xff43f88a));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=13;root.addView(b,p);b.setOnClickListener(v->action.run());}
 EditText field(String hint,String value,boolean numeric){EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setHint(hint);e.setTextSize(16);e.setTextColor(Color.WHITE);e.setHintTextColor(0xff71887b);e.setPadding(15,12,15,12);e.setBackground(shape(0xff1b2922,12,0xff3a5445));if(numeric)e.setInputType(8194);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=6;root.addView(e,p);return e;}
 void section(String heading,String detail){TextView h=txt(heading,17,Color.WHITE,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,18,0,5);root.addView(h,p);if(detail!=null){TextView d=txt(detail,12,0xff9bb0a2,false);root.addView(d);}}
 LinearLayout panel(){LinearLayout c=column();c.setPadding(14,15,14,17);c.setBackground(shape(0xff111e17,19,0xff345342));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,9);root.addView(c,p);return c;}
 TextView small(String content,int color){return txt(content,13,color,false);}
 void fieldBox(LinearLayout box,String caption,EditText edit,String icon){LinearLayout header=row();TextView symbol=txt(icon,20,lime,true);header.addView(symbol);TextView lbl=txt("  "+caption,13,0xffd8e8db,true);header.addView(lbl);LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=12;box.addView(header,l);if(edit.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)edit.getParent()).removeView(edit);box.addView(edit);}
 void footer(int active){LinearLayout bar=row();bar.setPadding(4,8,4,8);bar.setBackground(shape(0xff142019,20,0xff34513f));LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=20;root.addView(bar,fp);nav(bar,"⌂","Inicio",active==0,()->home());nav(bar,"✚","Nuevo",active==1,()->form(false));nav(bar,"▦","Calculadora",active==2,()->form(true));nav(bar,"▤","Empeños",active==3,()->list());nav(bar,"▥","Reportes",active==4,()->reports());}
 void backButton(){TextView b=txt("←  Volver al inicio",15,0xffb4ddc0,true);b.setGravity(Gravity.CENTER);b.setPadding(8,16,8,16);root.addView(b);b.setOnClickListener(v->home());}

 String money(long c){return String.format(Locale.US,"RD$%,.2f",c/100.0);}
 long cents(EditText e){return new java.math.BigDecimal(e.getText().toString()).movePointRight(2).setScale(0,java.math.RoundingMode.HALF_UP).longValueExact();}
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void save(){prefs.edit().putString("loans",loans.toString()).putLong("initial",initial).commit();}
 long outstanding(){long n=0;for(int i=0;i<loans.length();i++)n+=loans.optJSONObject(i).optLong("balance");return n;}
 long earnings(boolean month){long n=0;for(int i=0;i<loans.length();i++){JSONArray p=loans.optJSONObject(i).optJSONArray("payments");for(int j=0;j<p.length();j++){JSONObject x=p.optJSONObject(j);if(!month||x.optString("date").startsWith(YearMonth.now().toString()))n+=x.optLong("interest");}}return n;}
 long available(){return initial+earnings(false)-outstanding();}

 int bg=0xff080d0b, panel=0xff14201a, lime=0xff70f000;
 GradientDrawable shape(int color,int radius,int border){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);if(border!=0)d.setStroke(2,border);return d;}
 TextView txt(String text,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void pad(View v,int x,int y){v.setPadding(x,y,x,y);}
 void home(){
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
  root=column();root.setPadding(18,24,18,24);scroll.addView(root);setContentView(scroll);
  LinearLayout header=row();TextView mark=txt("◇",37,lime,true);header.addView(mark);
  LinearLayout names=column();names.setPadding(10,0,0,0);names.addView(txt("Empeña Ya",30,Color.WHITE,true));names.addView(txt("Empeños  •  Préstamos  •  Control",12,0xffa9baad,false));header.addView(names);
  root.addView(header);
  LinearLayout stats=row();stats.setBackground(shape(0xff063a17,22,0xff158a34));stats.setPadding(8,18,8,18);
  stat(stats,"▣","Disponible",money(available()));
  stat(stats,"▤","Capital prestado",money(outstanding()));
  stat(stats,"↗","Intereses (mes)",money(earnings(true)));
  LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=22;root.addView(stats,sp);
  TextView progress=txt("META MENSUAL  "+money(earnings(true))+" / RD$5,000.00",12,0xffb5d2bd,true);LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=15;root.addView(progress,pp);
  ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(500000);bar.setProgress((int)Math.min(500000,earnings(true)));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(lime));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,10);bp.topMargin=9;root.addView(bar,bp);
  LinearLayout grid1=row(),grid2=row();LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=18;
  tile(grid1,"▣","Nuevo\nempeño",true,()->form(false));tile(grid1,"▦","Calculadora",false,()->form(true));tile(grid1,"◷","Empeños y\nvencimientos",false,()->list());root.addView(grid1,gp);
  tile(grid2,"◉","Capital\naportado",false,()->capitalScreen());tile(grid2,"⬡","Descargar\nplanilla PDF",false,()->exportContract(new JSONObject(),false));tile(grid2,"▥","Reportes",false,()->reports());LinearLayout.LayoutParams gp2=new LinearLayout.LayoutParams(-1,-2);gp2.topMargin=10;root.addView(grid2,gp2);
  LinearLayout upcoming=column();upcoming.setPadding(17,17,17,19);upcoming.setBackground(shape(0xff102019,22,0xff315c45));LinearLayout.LayoutParams up=new LinearLayout.LayoutParams(-1,-2);up.topMargin=23;root.addView(upcoming,up);
  TextView dueTitle=txt("▣  Próximos vencimientos      ›",19,Color.WHITE,true);upcoming.addView(dueTitle);dueTitle.setOnClickListener(v->list());
  int count=0;LocalDate today=LocalDate.now();
  for(int i=0;i<loans.length();i++){JSONObject x=loans.optJSONObject(i);if(x==null||x.optLong("balance")<=0)continue;try{long days=ChronoUnit.DAYS.between(today,LocalDate.parse(x.optString("due")));if(days<=7){final int k=i;TextView d=txt((days<0?"VENCIDO":days==0?"VENCE HOY":"En "+days+" días")+"  •  "+x.optString("name")+"  •  "+money(x.optLong("balance")),14,days<0?0xffffaa91:0xffd8e6db,false);d.setPadding(0,15,0,2);upcoming.addView(d);d.setOnClickListener(v->detail(k));count++;if(count==3)break;}}catch(Exception ignored){}}
  if(count==0){TextView none=txt("☑\nNo hay vencimientos próximos",15,0xff99aca1,false);none.setGravity(Gravity.CENTER);none.setPadding(0,25,0,15);upcoming.addView(none);}
  LinearLayout nav=row();nav.setPadding(3,9,3,9);nav.setBackground(shape(panel,20,0xff365143));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=24;root.addView(nav,np);
  nav(nav,"⌂","Inicio",true,()->home());nav(nav,"▣","Empeños",false,()->list());nav(nav,"▦","Calculadora",false,()->form(true));nav(nav,"▥","Reportes",false,()->reports());
 }
 void stat(LinearLayout parent,String icon,String title,String value){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setPadding(1,0,1,0);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);parent.addView(c,p);TextView i=txt(icon,25,lime,true);i.setGravity(Gravity.CENTER);c.addView(i);TextView t=txt(title,11,0xffd0e4d4,false);t.setGravity(Gravity.CENTER);c.addView(t);TextView n=txt(value,13,Color.WHITE,true);n.setGravity(Gravity.CENTER);n.setSingleLine();n.setTextScaleX(.88f);n.setPadding(0,8,0,0);c.addView(n);}
 void tile(LinearLayout parent,String icon,String title,boolean primary,Runnable action){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setMinimumHeight(126);c.setPadding(4,12,4,12);c.setBackground(shape(primary?0xff09401b:0xff171e1a,19,primary?lime:0xff43554a));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(4,0,4,0);parent.addView(c,p);TextView i=txt(icon,34,lime,true);i.setGravity(Gravity.CENTER);c.addView(i);TextView t=txt(title,13,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(0,8,0,0);c.addView(t);c.setOnClickListener(v->action.run());}
 void nav(LinearLayout parent,String icon,String title,boolean active,Runnable action){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setPadding(1,8,1,8);if(active)c.setBackground(shape(0xff075b1e,16,0));parent.addView(c,new LinearLayout.LayoutParams(0,-2,1));TextView i=txt(icon,23,active?lime:Color.WHITE,true);i.setGravity(Gravity.CENTER);c.addView(i);TextView t=txt(title,11,Color.WHITE,false);t.setGravity(Gravity.CENTER);c.addView(t);c.setOnClickListener(v->action.run());}
  long interest(long amount,double rate,long days){return Math.round(amount*rate/100*days/30);}
 long termInterest(long amount,double rate){return Math.round(amount*rate/100.0);}
 double presetRate(int days){return days==7?10:days==15?15:days==30?18:-1;}
 void form(boolean calc){
  screen(calc?"Calculadora":"Nuevo empeño");
  LinearLayout c=panel();c.addView(txt(calc?"SIMULADOR DE PRÉSTAMOS":"INFORMACIÓN DEL EMPEÑO",14,lime,true));
  EditText name=null,phone=null,item=null,identification=null,address=null,serial=null;
  EditText rapidValue=field("Valor de venta rápida del artículo","10000",true);
  fieldBox(c,"Valor estimado de venta rápida (RD$)",rapidValue,"◇");
  LinearLayout valBox=panel();valBox.addView(txt("EVALUACIÓN DE LA GARANTÍA",14,lime,true));
  TextView percentText=txt("Porcentaje a prestar: 50%",14,Color.WHITE,true);valBox.addView(percentText);
  SeekBar pct=new SeekBar(this);pct.setMax(50);pct.setProgress(30);valBox.addView(pct);
  TextView recommendation=txt("Máximo sugerido: —",20,lime,true);recommendation.setPadding(0,9,0,6);valBox.addView(recommendation);
  TextView riskNote=small("Estimación orientativa; se basa en el precio de venta rápida que tú indiques, no en el precio nuevo del artículo.",0xffa5baac);valBox.addView(riskNote);
  Runnable recalc=()->{try{long v=cents(rapidValue);int percent=20+pct.getProgress();recommendation.setText("Máximo sugerido ("+percent+"%): "+money(v*percent/100));}catch(Exception ex){recommendation.setText("Introduce un valor válido");}};
  pct.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean user){percentText.setText("Porcentaje a prestar: "+(20+v)+"%");recalc.run();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
  rapidValue.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){recalc.run();}public void afterTextChanged(android.text.Editable e){}});
  recalc.run();
  if(!calc){
   name=field("Nombre completo","",false);fieldBox(c,"Cliente",name,"♙");
   phone=field("(809) 000-0000","",false);fieldBox(c,"Teléfono / identificación",phone,"☎");
   identification=field("Número de cédula / identificación","",false);fieldBox(c,"Cédula / identificación",identification,"▤");
   address=field("Dirección del cliente","",false);fieldBox(c,"Dirección",address,"⌂");
   item=field("Ej.: televisor Samsung 43 pulgadas","",false);fieldBox(c,"Artículo en garantía",item,"⬡");
   serial=field("Marca, modelo, serie / IMEI, estado y accesorios","",false);fieldBox(c,"Detalles del artículo",serial,"▣");
  }
  EditText amount=field("Monto RD$","3000",true);fieldBox(c,"Monto (RD$)",amount,"◉");
  EditText rate=field("Interés del plazo (%)","10",true);fieldBox(c,"Interés total para el período (%)",rate,"%");
  EditText days=field("Días del empeño","7",true);fieldBox(c,"Duración (días)",days,"▣");
  LinearLayout presets=row();LinearLayout.LayoutParams pr=new LinearLayout.LayoutParams(-1,-2);pr.setMargins(0,11,0,8);root.addView(presets,pr);
  for(int duration:new int[]{7,15,30}){
    int percent=(int)presetRate(duration);
    TextView choice=txt(duration+" días  •  "+percent+"%",12,lime,true);choice.setGravity(Gravity.CENTER);choice.setPadding(3,12,3,12);
    choice.setBackground(shape(0xff11331d,12,0xff315a3a));
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(3,0,3,0);presets.addView(choice,cp);
    choice.setOnClickListener(v->{days.setText(String.valueOf(duration));rate.setText(String.valueOf(percent));});
  }
  TextView periodTip=small("El porcentaje elegido corresponde al plazo completo. No se divide entre 30 días.",0xffa9c0ad);periodTip.setPadding(0,5,0,9);root.addView(periodTip);
  final EditText n=name,t=phone,it=item,ci=identification,ad=address,se=serial;
  if(calc){
   LinearLayout results=panel();
   results.addView(txt("RESUMEN DEL EMPEÑO",15,lime,true));
   TextView loanText=txt("Capital prestado: —",17,Color.WHITE,true);loanText.setPadding(0,13,0,5);results.addView(loanText);
   TextView periodText=txt("Interés del plazo (7 días): —",16,0xffb8d5c2,false);periodText.setPadding(0,3,0,6);results.addView(periodText);
   TextView gainText=txt("TU GANANCIA: —",21,lime,true);gainText.setPadding(0,12,0,12);results.addView(gainText);
   TextView totalText=txt("TOTAL QUE PAGA EL CLIENTE: —",20,Color.WHITE,true);results.addView(totalText);
   TextView explanation=small("La garantía cubre el riesgo: su valor no se suma al pago ni cambia el interés.",0xffaac2b1);explanation.setPadding(0,15,0,9);results.addView(explanation);
   Runnable calculate=()->{try{
    long a=cents(amount);double r=Double.parseDouble(rate.getText().toString());int d=Integer.parseInt(days.getText().toString());
    if(a<=0||!Double.isFinite(r)||r<0||r>100||d<1||d>3650)throw new Exception();
    long gain=termInterest(a,r);
    loanText.setText("Capital prestado: "+money(a));
    periodText.setText("Interés del período de "+d+" días: "+String.format(Locale.US,"%.2f",r)+"% del capital");
    gainText.setText("TU GANANCIA: "+money(gain));
    totalText.setText("TOTAL QUE PAGA EL CLIENTE: "+money(a+gain));
   }catch(Exception ex){loanText.setText("Capital prestado: —");periodText.setText("Revisa el interés y el plazo");gainText.setText("TU GANANCIA: —");totalText.setText("TOTAL QUE PAGA EL CLIENTE: —");}};
   android.text.TextWatcher autoCalculate=new android.text.TextWatcher(){
    public void beforeTextChanged(CharSequence s,int st,int count,int after){}
    public void onTextChanged(CharSequence s,int st,int before,int count){calculate.run();}
    public void afterTextChanged(android.text.Editable e){}
   };
   amount.addTextChangedListener(autoCalculate);rate.addTextChangedListener(autoCalculate);days.addTextChangedListener(autoCalculate);
   calculate.run();
   button("▦  ACTUALIZAR CÁLCULO",calculate);
   TextView note=small("Interés del plazo = capital × tasa pactada / 100. Tasas de ejemplo configuradas según tu solicitud, pendientes de validar legalmente.",0xffb0c1b4);note.setPadding(2,16,2,9);root.addView(note);
  }else{
   button("✓  REGISTRAR EMPEÑO",()->{try{
    long a=cents(amount);double r=Double.parseDouble(rate.getText().toString());int d=Integer.parseInt(days.getText().toString());
    if(a<=0||!Double.isFinite(r)||r<0||r>100||d<1||d>3650)throw new Exception();
    long quick=cents(rapidValue);if(quick<=0){msg("Introduce un valor de venta rápida válido");return;}
    if(a>quick*(20+pct.getProgress())/100){new AlertDialog.Builder(this).setTitle("Préstamo superior a lo sugerido").setMessage("El monto supera el porcentaje recomendado. Revisa el riesgo antes de continuar.").setPositiveButton("Entendido",null).show();return;}
    if(n.getText().toString().trim().isEmpty()||it.getText().toString().trim().isEmpty()||a>available()){msg("Completa cliente y garantía; verifica el saldo disponible");return;}
    JSONObject x=new JSONObject();x.put("name",n.getText().toString().trim());x.put("phone",t.getText().toString());x.put("identification",ci.getText().toString());x.put("address",ad.getText().toString());x.put("item",it.getText().toString().trim());x.put("serial",se.getText().toString());x.put("quickValue",quick);x.put("loanPercent",20+pct.getProgress());x.put("amount",a);x.put("balance",a);x.put("rate",r);x.put("rateMode","term");x.put("date",LocalDate.now().toString());x.put("last",LocalDate.now().toString());x.put("due",LocalDate.now().plusDays(d).toString());x.put("accrued",0);x.put("payments",new JSONArray());loans.put(x);save();home();
   }catch(Exception ex){msg("Revisa los datos numéricos");}});
   TextView balance=small("Saldo disponible para prestar: "+money(available()),0xffa9c3b3);balance.setGravity(Gravity.CENTER);balance.setPadding(0,12,0,7);root.addView(balance);
  }
  footer(calc?2:1);
 }


 void list(){list("Todos");}
 void list(String filter){
  screen("Empeños y vencimientos");
  EditText search=field("Buscar cliente o garantía...","",false);
  LinearLayout tabs=row();LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.setMargins(0,13,0,7);root.addView(tabs,tp);
  for(String fl:new String[]{"Todos","Activos","Próximos","Vencidos"}){
   TextView tab=txt(fl,12,fl.equals(filter)?0xff09160b:0xffd6e7dc,true);tab.setGravity(Gravity.CENTER);tab.setPadding(4,12,4,12);tab.setBackground(shape(fl.equals(filter)?0xff35e876:0xff1a2a20,11,0xff3c5444));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(2,0,2,0);tabs.addView(tab,p);tab.setOnClickListener(v->list(fl));
  }
  LinearLayout results=column();root.addView(results);renderLoans(results,filter,"");
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){renderLoans(results,filter,s.toString());}public void afterTextChanged(android.text.Editable e){}});
  footer(3);
 }
 void renderLoans(LinearLayout target,String filter,String query){
  target.removeAllViews();int count=0;LocalDate now=LocalDate.now();
  for(int k=loans.length()-1;k>=0;k--){
   JSONObject x=loans.optJSONObject(k);if(x==null)continue;
   String name=x.optString("name"),item=x.optString("item");
   if(!(name+" "+item).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))continue;
   long balance=x.optLong("balance");long remaining=9999;try{remaining=ChronoUnit.DAYS.between(now,LocalDate.parse(x.optString("due")));}catch(Exception ignored){}
   boolean closed=balance<=0;String status=closed?"Pagado":remaining<0?"Vencido":remaining<=7?"Próximo":"Activo";
   if(filter.equals("Activos")&&closed)continue;
   if(filter.equals("Próximos")&&(closed||remaining<0||remaining>7))continue;
   if(filter.equals("Vencidos")&&(closed||remaining>=0))continue;
   LinearLayout box=column();box.setPadding(13,13,13,13);box.setBackground(shape(0xff15221b,15,0xff395344));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.setMargins(0,7,0,5);target.addView(box,bp);
   LinearLayout top=row();TextView client=txt("♙  "+name,16,Color.WHITE,true);top.addView(client,new LinearLayout.LayoutParams(0,-2,1));
   int statusColor=closed?0xffa4b2aa:remaining<0?0xffff776d:remaining<=7?0xffffd44d:lime;
   TextView badge=txt(status,12,statusColor,true);badge.setPadding(9,4,9,4);badge.setBackground(shape(0xff0b1610,12,statusColor));top.addView(badge);box.addView(top);
   TextView product=small("    "+item,0xffadbdaf);product.setPadding(0,6,0,6);box.addView(product);
   box.addView(txt("    "+money(balance),19,Color.WHITE,true));
   TextView due=small("▣  Vence: "+x.optString("due")+"  ·  "+(remaining<0?Math.abs(remaining)+" días de atraso":remaining+" días restantes"),statusColor);due.setPadding(0,10,0,0);box.addView(due);
   final int index=k;box.setOnClickListener(v->detail(index));count++;
  }
  if(count==0){TextView empty=txt("▣\nNo se encontraron empeños",17,0xff9db7a5,false);empty.setGravity(Gravity.CENTER);empty.setPadding(0,50,0,50);target.addView(empty);}
 }

 long accrued(JSONObject x){
  if("term".equals(x.optString("rateMode"))){
   // En préstamos a tasa fija, el interés del plazo se carga una vez y luego
   // los pagos pendientes se mantienen en accrued.
   if(x.optBoolean("termCharged",false))return x.optLong("accrued");
   return x.optLong("accrued")+termInterest(x.optLong("balance"),x.optDouble("rate"));
  }
  return x.optLong("accrued")+interest(x.optLong("balance"),x.optDouble("rate"),
   Math.max(0,ChronoUnit.DAYS.between(LocalDate.parse(x.optString("last")),LocalDate.now())));
 }

 void detail(int k){
  JSONObject x=loans.optJSONObject(k);if(x==null){list();return;}
  screen("Detalle de empeño");
  LinearLayout client=panel();client.addView(txt("♙  "+x.optString("name"),20,Color.WHITE,true));
  client.addView(small("☎  "+x.optString("phone"),0xffbbd7c4));
  fieldRow(client,"⬡  Garantía",x.optString("item"));
  if(x.has("serial"))fieldRow(client,"▤  Marca / serie",x.optString("serial"));
  if(x.has("quickValue"))fieldRow(client,"◇  Valor venta rápida",money(x.optLong("quickValue")));
  fieldRow(client,"▣  Fecha del empeño",x.optString("date"));
  fieldRow(client,"▣  Fecha de vencimiento",x.optString("due"));
  long g=accrued(x);fieldRow(client,"◉  Capital pendiente",money(x.optLong("balance")));
  fieldRow(client,"%  Interés acumulado",money(g));
  button("↓  DESCARGAR PLANILLA PDF",()->exportContract(x,false));
  button("↗  ENVIAR PLANILLA POR WHATSAPP",()->exportContract(x,true));
  LinearLayout pay=panel();pay.addView(txt("REGISTRAR PAGO",15,lime,true));
  EditText payment=field("Monto recibido (RD$)","",true);fieldBox(pay,"Importe recibido",payment,"◉");
  button("▣  REGISTRAR PAGO",()->{
   try{long a=cents(payment),b=x.optLong("balance"),i=accrued(x);if(a<=0||a>b+i)throw new Exception();
    long ip=Math.min(a,i),cp=a-ip;JSONObject p=new JSONObject();p.put("date",LocalDate.now().toString());p.put("interest",ip);p.put("principal",cp);
    x.optJSONArray("payments").put(p);x.put("balance",b-cp);x.put("accrued",i-ip);if("term".equals(x.optString("rateMode")))x.put("termCharged",true);x.put("last",LocalDate.now().toString());save();detail(k);
   }catch(Exception ex){msg("Pago inválido o superior a la deuda");}
  });
  LinearLayout history=panel();history.addView(txt("◷  HISTORIAL DE PAGOS",16,lime,true));
  JSONArray ps=x.optJSONArray("payments");if(ps==null||ps.length()==0){TextView none=small("Todavía no se han registrado pagos.",0xffa8b6ac);none.setPadding(0,15,0,3);history.addView(none);}
  else for(int j=ps.length()-1;j>=0;j--){JSONObject p=ps.optJSONObject(j);fieldRow(history,p.optString("date"),"Interés "+money(p.optLong("interest"))+"  •  Capital "+money(p.optLong("principal")));}
  footer(3);
 }
 void fieldRow(LinearLayout area,String name,String value){LinearLayout r=row();r.setPadding(2,12,2,12);TextView left=txt(name,13,0xffafc2b3,false);r.addView(left,new LinearLayout.LayoutParams(0,-2,1));TextView right=txt(value,13,Color.WHITE,true);right.setGravity(Gravity.RIGHT);r.addView(right,new LinearLayout.LayoutParams(0,-2,1));area.addView(r);View line=new View(this);line.setBackgroundColor(0xff2b4434);area.addView(line,new LinearLayout.LayoutParams(-1,1));}
 void capitalScreen(){
  screen("Capital aportado");
  LinearLayout main=panel();main.addView(txt("CAPITAL ACTUAL",14,0xffb8d2bf,true));TextView val=txt(money(initial),30,lime,true);val.setPadding(0,12,0,9);main.addView(val);
  LinearLayout edit=panel();edit.addView(txt("✎  ACTUALIZAR CAPITAL",16,Color.WHITE,true));EditText e=field("Monto total aportado",String.format(Locale.US,"%.2f",initial/100.0),true);fieldBox(edit,"Capital en RD$",e,"◉");
  button("▣  GUARDAR CAPITAL",()->{try{long n=cents(e);if(n<0||n+earnings(false)<outstanding())throw new Exception();initial=n;save();home();}catch(Exception ex){msg("Capital inválido: no puede ser menor al capital prestado neto");}});
  LinearLayout summary=panel();summary.addView(txt("▥  RESUMEN FINANCIERO",16,Color.WHITE,true));
  fieldRow(summary,"Capital inicial",money(initial));fieldRow(summary,"Capital prestado",money(outstanding()));fieldRow(summary,"Disponible",money(available()));
  footer(0);
 }
 void reports(){
  screen("Reportes");
  LinearLayout stats=row();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,9);root.addView(stats,p);
  reportTile(stats,"▣  Disponible",money(available()));reportTile(stats,"◉  Prestado",money(outstanding()));
  LinearLayout stats2=row();root.addView(stats2,new LinearLayout.LayoutParams(-1,-2));
  reportTile(stats2,"%  Intereses del mes",money(earnings(true)));reportTile(stats2,"↗  Intereses totales",money(earnings(false)));
  LinearLayout summary=panel();summary.addView(txt("▥  RENDIMIENTO DEL NEGOCIO",16,lime,true));
  fieldRow(summary,"Empeños registrados",String.valueOf(loans.length()));
  int active=0,closed=0,overdue=0;for(int i=0;i<loans.length();i++){JSONObject x=loans.optJSONObject(i);if(x==null)continue;if(x.optLong("balance")<=0){closed++;continue;}active++;try{if(LocalDate.parse(x.optString("due")).isBefore(LocalDate.now()))overdue++;}catch(Exception ignored){}}
  fieldRow(summary,"Empeños activos",String.valueOf(active));fieldRow(summary,"Empeños pagados",String.valueOf(closed));fieldRow(summary,"Empeños vencidos",String.valueOf(overdue));
  LinearLayout goal=panel();goal.addView(txt("META MENSUAL DE INTERESES",14,Color.WHITE,true));TextView amount=txt(money(earnings(true))+" / RD$5,000.00",19,lime,true);amount.setPadding(0,13,0,13);goal.addView(amount);
  ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(500000);progress.setProgress((int)Math.min(500000,earnings(true)));progress.setProgressTintList(android.content.res.ColorStateList.valueOf(lime));goal.addView(progress,new LinearLayout.LayoutParams(-1,9));
  footer(4);
 }

 void exportContract(JSONObject loan,boolean whatsapp){
  try{
   java.io.File pdf=ContractPdf.create(this,loan);
   if(!whatsapp && android.os.Build.VERSION.SDK_INT>=29){
    android.content.ContentValues values=new android.content.ContentValues();
    values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"EmpeñaYa_Contrato_"+System.currentTimeMillis()+".pdf");
    values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"application/pdf");
    values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,android.os.Environment.DIRECTORY_DOWNLOADS+"/EmpeñaYa");
    Uri saved=getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
    if(saved==null)throw new Exception("No fue posible guardar el PDF");
    try(java.io.FileInputStream in=new java.io.FileInputStream(pdf);java.io.OutputStream out=getContentResolver().openOutputStream(saved)){
     if(out==null)throw new Exception("No fue posible abrir la descarga");
     byte[] buf=new byte[8192];int read;while((read=in.read(buf))!=-1)out.write(buf,0,read);
    }catch(Exception error){getContentResolver().delete(saved,null,null);throw error;}
    new AlertDialog.Builder(this).setTitle("Planilla descargada").setMessage("Archivo guardado en Descargas / EmpeñaYa. Puedes enviarlo por WhatsApp o imprimirlo.").setPositiveButton("Aceptar",null).setNeutralButton("Compartir", (dialog,which)->shareContract(saved,false)).show();
    return;
   }
   Uri uri=Uri.parse("content://com.empenaya.app.pdf/contract/"+pdf.getName());
   shareContract(uri,whatsapp);
  }catch(Exception ex){msg("No se pudo preparar la planilla: "+ex.getMessage());}
 }
 void shareContract(Uri uri,boolean whatsapp){
  Intent send=new Intent(Intent.ACTION_SEND);send.setType("application/pdf");
  send.putExtra(Intent.EXTRA_STREAM,uri);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
  send.setClipData(android.content.ClipData.newUri(getContentResolver(),"Planilla de empeño",uri));
  if(whatsapp)send.setPackage("com.whatsapp");
  try{startActivity(Intent.createChooser(send,whatsapp?"Enviar planilla por WhatsApp":"Guardar o compartir PDF"));}
  catch(android.content.ActivityNotFoundException ex){send.setPackage(null);startActivity(Intent.createChooser(send,"Compartir planilla PDF"));}
 }
 void reportTile(LinearLayout parent,String title,String amount){
  LinearLayout tile=column();tile.setPadding(12,16,9,17);tile.setBackground(shape(0xff10291b,17,0xff336c47));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(3,3,3,3);parent.addView(tile,p);tile.addView(txt(title,12,0xffc1d6c6,true));TextView value=txt(amount,17,lime,true);value.setPadding(0,12,0,0);tile.addView(value);
 }

}
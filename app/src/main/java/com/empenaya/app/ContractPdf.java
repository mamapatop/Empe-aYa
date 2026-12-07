package com.empenaya.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

/** Planilla tamaño carta, una página, con espacios de firma manual. */
public final class ContractPdf {
 private ContractPdf(){}
 static final int DARK=Color.rgb(12,31,22), GREEN=Color.rgb(31,142,76), GRAY=Color.rgb(88,101,93);
 static Paint ink=new Paint(3);
 static void text(Canvas c,String s,float x,float y,float size,int color,boolean bold){
  ink.setColor(color);ink.setTextSize(size);ink.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));
  c.drawText(s==null?"":s,x,y,ink);
 }
 static void line(Canvas c,float x,float y,float xx){ink.setColor(Color.rgb(183,198,188));ink.setStrokeWidth(.7f);c.drawLine(x,y,xx,y,ink);}
 static void rect(Canvas c,float x,float y,float w,float h,int color){ink.setStyle(Paint.Style.FILL);ink.setColor(color);c.drawRect(x,y,x+w,y+h,ink);}
 static void heading(Canvas c,String number,String title,float y){
  rect(c,36,y-13,540,18,Color.rgb(234,247,238));
  text(c,number+"  "+title,44,y,10,DARK,true);
 }
 static void field(Canvas c,String label,String value,float x,float y,float width){
  text(c,label.toUpperCase(Locale.ROOT),x,y,7.4f,GRAY,true);
  if(value!=null&&!value.trim().isEmpty()){
   ink.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));ink.setTextSize(10);
   String v=value.replace('\n',' ').trim();while(ink.measureText(v)>width-7&&v.length()>3)v=v.substring(0,v.length()-2);
   text(c,v,x,y+16,10,DARK,false);
  }
  line(c,x,y+20,x+width);
 }
 static String money(long cents){return String.format(Locale.US,"RD$%,.2f",cents/100.0);}
 static void wrap(Canvas c,String sentence,float x,float y,float width,float leading,int size,int color){
  ink.setTextSize(size);ink.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
  StringBuilder row=new StringBuilder();float yy=y;
  for(String word:sentence.split("\\s+")){
   String candidate=row.length()==0?word:row+" "+word;
   if(ink.measureText(candidate)>width&&row.length()>0){text(c,row.toString(),x,yy,size,color,false);yy+=leading;row=new StringBuilder(word);}
   else row=new StringBuilder(candidate);
  }
  if(row.length()>0)text(c,row.toString(),x,yy,size,color,false);
 }
 static File create(Context context,JSONObject x)throws Exception{
  File dir=new File(context.getCacheDir(),"contracts");if(!dir.exists()&&!dir.mkdirs())throw new Exception("No se pudo crear la carpeta");
  File file=new File(dir,"contrato_"+UUID.randomUUID().toString()+".pdf");
  PdfDocument doc=new PdfDocument();
  PdfDocument.Page page=doc.startPage(new PdfDocument.PageInfo.Builder(612,792,1).create());
  Canvas c=page.getCanvas();rect(c,0,0,612,792,Color.WHITE);
  rect(c,0,0,612,65,DARK);rect(c,0,65,612,4,GREEN);
  text(c,"EY",36,39,22,Color.rgb(89,237,137),true);
  text(c,"EMPEÑA YA",81,32,20,Color.WHITE,true);
  text(c,"CONTRATO Y RECIBO DE EMPEÑO",81,49,9,Color.rgb(200,228,208),true);
  text(c,"FORMULARIO DE UNA PÁGINA",425,49,8,Color.WHITE,false);
  boolean blank=!x.has("amount") && !x.has("name");
  String date=blank?"":x.optString("date",LocalDate.now().toString());
  String due=x.optString("due","");
  String number=blank?"":"EY-"+date.replace("-","")+"-"+Math.abs(x.optString("name","").hashCode()%10000);
  field(c,"N.º de operación",number,36,87,250);field(c,"Fecha",date,326,87,250);
  heading(c,"1","DATOS DEL CLIENTE",134);
  field(c,"Nombre completo",x.optString("name"),36,152,540);
  field(c,"Cédula / identificación",x.optString("identification"),36,191,251);
  field(c,"Teléfono",x.optString("phone"),324,191,252);
  field(c,"Dirección",x.optString("address"),36,229,540);
  heading(c,"2","ARTÍCULO ENTREGADO EN GARANTÍA",274);
  field(c,"Artículo / marca / modelo",x.optString("item"),36,294,540);
  field(c,"Número de serie / IMEI / características / accesorios",x.optString("serial"),36,334,540);
  heading(c,"3","CONDICIONES DEL PRÉSTAMO",381);
  long amount=x.optLong("amount"), days=0;
  try{days=ChronoUnit.DAYS.between(LocalDate.parse(date),LocalDate.parse(due));}catch(Exception ignored){}
  double rate=x.optDouble("rate",0);
  long interest="term".equals(x.optString("rateMode"))?Math.round(amount*rate/100.0):Math.round(amount*rate/100.0*days/30.0);
  field(c,"Monto prestado",blank?"":money(amount),36,403,163);
  field(c,"Interés ("+("term".equals(x.optString("rateMode"))?"del plazo":"mensual")+") (%)",blank?"":String.format(Locale.US,"%.2f %%",rate),217,403,162);
  field(c,"Plazo (días)",blank?"":String.valueOf(days),397,403,179);
  field(c,"Fecha de vencimiento",due,36,445,163);
  field(c,"Interés del plazo",blank?"":money(interest),217,445,162);
  field(c,"Total del plazo",blank?"":money(amount+interest),397,445,179);
  heading(c,"4","ACUERDOS, VENCIMIENTO Y PRÓRROGA",495);
  String clause="El cliente declara que entrega voluntariamente el artículo como garantía y que está facultado para hacerlo. Las partes confirman el monto, interés, plazo, estado del artículo y vencimiento. Incumplimiento: si no se paga en la fecha acordada y no existe una prórroga firmada, el acreedor podrá iniciar el procedimiento legal de ejecución de la garantía, que puede conducir a su venta o adjudicación conforme a la ley aplicable. El artículo no pasa automáticamente a ser propiedad del acreedor por el solo vencimiento. Prórroga: solo será válida si ambas partes firman un acuerdo escrito con nueva fecha y condiciones. Los pagos, la devolución del bien y la ejecución se documentarán por escrito.";
  wrap(c,clause,39,510,533,11.9f,8,DARK);
  heading(c,"5","ENTREGA Y FIRMAS",659);
  field(c,"Nombre y firma del cliente","",36,679,250);
  field(c,"Nombre y firma de quien recibe","",326,679,250);
  field(c,"Fecha y hora de entrega","",36,716,250);
  field(c,"Observaciones","",326,716,250);
  text(c,"Modelo administrativo sujeto a revisión legal antes de su uso comercial. Imprimir dos ejemplares firmados.",36,767,7.3f,GRAY,false);
  doc.finishPage(page);
  try(FileOutputStream out=new FileOutputStream(file)){doc.writeTo(out);}finally{doc.close();}
  return file;
 }
}

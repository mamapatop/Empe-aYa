package com.empenaya.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Comparte únicamente los PDF generados en el directorio temporal de contratos. */
public final class ContractProvider extends ContentProvider {
 @Override public boolean onCreate(){return true;}
 private File resolve(Uri uri)throws FileNotFoundException{
  if(!"com.empenaya.app.pdf".equals(uri.getAuthority())||uri.getPathSegments().size()!=2||
    !"contract".equals(uri.getPathSegments().get(0)))throw new FileNotFoundException("Ruta no válida");
  String name=uri.getLastPathSegment();
  if(name==null||!name.matches("contrato_[a-f0-9-]{36}\\.pdf"))throw new FileNotFoundException("Archivo no permitido");
  File file=new File(new File(getContext().getCacheDir(),"contracts"),name);
  if(!file.isFile())throw new FileNotFoundException("Planilla no disponible");
  return file;
 }
 @Override public String getType(Uri uri){return "application/pdf";}
 @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String order){
  try{
   File f=resolve(uri);
   String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
   MatrixCursor out=new MatrixCursor(cols);Object[] values=new Object[cols.length];
   for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))values[i]="EmpeñaYa_Planilla.pdf";else if(OpenableColumns.SIZE.equals(cols[i]))values[i]=f.length();}
   out.addRow(values);return out;
  }catch(Exception e){return null;}
 }
 @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  if(!"r".equals(mode))throw new FileNotFoundException("Solo lectura");
  return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
 @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}

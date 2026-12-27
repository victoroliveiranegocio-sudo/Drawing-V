package com.victor.drawingv.core;
import android.app.AlertDialog;import android.content.*;
import android.os.Build;import java.io.*;
import java.text.SimpleDateFormat;import java.util.*;
/** Relatorio de falha proprio (1.62): se algo inesperado escapar
 *  das contencoes e derrubar o app, a pilha fica gravada num
 *  arquivo pequeno no aparelho (sem dados pessoais: versao,
 *  aparelho, thread e pilha de codigo). Na proxima abertura ele
 *  pode compartilhar/copiar para mandar aqui, ou apagar. O
 *  handler nunca engole o crash: grava e delega ao sistema
 *  (o aviso "falhas continuas" continua sendo do Android). */
public final class CrashReport{
 private CrashReport(){}
 private static boolean installed=false;
 private static boolean shownThisSession=false;
 static File file(Context c){
  File d=new File(c.getFilesDir(),"crash");d.mkdirs();
  return new File(d,"last-crash.txt");}
 public static synchronized void install(Context ctx){
  if(installed)return;installed=true;
  final Context app=ctx.getApplicationContext();
  final Thread.UncaughtExceptionHandler prev=
   Thread.getDefaultUncaughtExceptionHandler();
  Thread.setDefaultUncaughtExceptionHandler((thread,error)->{
   try{write(app,thread,error);}catch(Throwable ignored){}
   if(prev!=null)prev.uncaughtException(thread,error);
   else{android.os.Process.killProcess(android.os.Process.myPid());
    System.exit(10);}});
 }
 static void write(Context c,Thread thread,Throwable error)
   throws Exception{
  StringWriter sw=new StringWriter();
  PrintWriter pw=new PrintWriter(sw);
  pw.println("DRAWING V — relatório de falha");
  pw.println("Quando: "+new SimpleDateFormat(
   "yyyy-MM-dd HH:mm:ss",Locale.ROOT).format(new Date()));
  try{pw.println("Versão: "+c.getPackageManager()
   .getPackageInfo(c.getPackageName(),0).versionName);}
  catch(Exception ignored){}
  pw.println("Aparelho: "+Build.MANUFACTURER+" "+Build.MODEL
   +" · Android "+Build.VERSION.RELEASE+" (API "
   +Build.VERSION.SDK_INT+")");
  pw.println("Thread: "+(thread==null?"?":thread.getName()));
  pw.println();
  if(error!=null)error.printStackTrace(pw);
  pw.flush();
  String text=sw.toString();
  if(text.length()>32768)text=text.substring(0,32768)+"\n…(cortado)";
  File f=file(c);
  try(FileOutputStream o=new FileOutputStream(f)){
   o.write(text.getBytes("UTF-8"));}
 }
 public static boolean has(Context c){
  File f=file(c);return f.exists()&&f.length()>0;}
 public static String read(Context c){
  try(FileInputStream in=new FileInputStream(file(c));
      ByteArrayOutputStream b=new ByteArrayOutputStream()){
   byte[]buf=new byte[8192];int n;
   while((n=in.read(buf))>0&&b.size()<=32768)b.write(buf,0,n);
   return b.toString("UTF-8");}
  catch(Exception e){return "";}}
 public static void clear(Context c){file(c).delete();}
 public static void share(Host h){
  String text=read(h.activity());
  if(text.isEmpty()){h.toast("Nenhum relatório guardado");return;}
  Intent i=new Intent(Intent.ACTION_SEND);
  i.setType("text/plain");
  i.putExtra(Intent.EXTRA_SUBJECT,"DRAWING V — relatório de falha");
  i.putExtra(Intent.EXTRA_TEXT,text);
  try{h.activity().startActivity(
   Intent.createChooser(i,"Enviar relatório de falha"));}
  catch(Exception e){h.toast("Sem app para enviar");}
  Motion.activityFade(h.activity());
 }
 public static void copy(Host h){
  String text=read(h.activity());
  if(text.isEmpty()){h.toast("Nenhum relatório guardado");return;}
  ClipboardManager cm=(ClipboardManager)h.activity()
   .getSystemService(Context.CLIPBOARD_SERVICE);
  if(cm!=null)cm.setPrimaryClip(
   ClipData.newPlainText("DRAWING V — relatório de falha",text));
  h.toast("Relatório copiado");
 }
 /** Na abertura seguinte a uma falha: oferece enviar, uma vez
  *  por sessao. "Depois" mantem o arquivo (volta na proxima
  *  abertura e fica na Ajuda); compartilhar/apagar limpa. */
 public static void offerIfAny(Host h){
  if(shownThisSession||!has(h.activity()))return;
  shownThisSession=true;
  Motion.showDialog(new AlertDialog.Builder(h.activity())
   .setTitle("O app fechou por uma falha")
   .setMessage("Guardei um relatório técnico pequeno (versão, "
    +"aparelho e onde quebrou, sem seus dados). Enviar para "
    +"corrigir na raiz?")
   .setPositiveButton("Enviar relatório",(d,w)->{
    share(h);clear(h.activity());})
   .setNeutralButton("Copiar",(d,w)->copy(h))
   .setNegativeButton("Depois",null));
 }
}

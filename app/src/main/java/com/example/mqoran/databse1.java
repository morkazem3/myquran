package com.example.mqoran;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class databse1 extends SQLiteOpenHelper {


    public final String path="data/data/com.example.mqoran/databases/";
    public final String Name="dbtest.db";
    public SQLiteDatabase mydb;

    private final Context mycontext;

    public databse1(Context context) {
        super(context, "dbtest", null, 1);
        mycontext=context;

    }

///////////////////////

///////////////

    @Override
    public void onCreate(SQLiteDatabase arg0) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onUpgrade(SQLiteDatabase arg0, int arg1, int arg2) {
        // TODO Auto-generated method stub

    }

    public void database(){

        boolean checkdb=checkdb();

        if(checkdb){


        }else{

            this.getReadableDatabase();

            try{
                copydatabase();
            }catch(IOException e){


            }

        }



    }

    public void open(){

        mydb=SQLiteDatabase.openDatabase(path+Name, null, SQLiteDatabase.OPEN_READWRITE);

    }

    public void close(){
        mydb.close();
    }


    public boolean checkdb(){

        SQLiteDatabase db=null;
        try{
            db=SQLiteDatabase.openDatabase(path+Name, null, SQLiteDatabase.OPEN_READONLY);
        }
        catch(SQLException e)
        {

        }
        return db !=null ? true:false ;

    }

    public void copydatabase() throws IOException{
        OutputStream myOutput = new FileOutputStream(path+Name);
        byte[] buffer = new byte[10000];
        int length;

        InputStream myInput = mycontext.getAssets().open("dbtest");
        while ((length = myInput.read(buffer)) > 0) {
            myOutput.write(buffer, 0, length);
        }
        myInput.close();
        myOutput.flush();
        myOutput.close();
    }
    public String Display5(int row,int fild){
        Cursor cu= mydb.query("users2", null, null, null, null, null, null);
        cu.moveToPosition(row);
        String name=cu.getString(fild);
        cu.close();
        return name;
    }
    public String Display55(int row,int fild){
        Cursor cu= mydb.query("users2", null, null, null, null, null, null);
        cu.moveToPosition(row -1);
        String name=cu.getString(fild);

        cu.close();
        return name;
    }




    //////////////

    public List<String> getMultipleColumnValues(int row, int[] columnIndexes) {
        List<String> values = new ArrayList<>();
        Cursor cu = mydb.query("users", null, null, null, null, null, null);
        if (cu.moveToPosition(row)) {
            for (int colIndex : columnIndexes) {
                values.add(cu.getString(colIndex));
            }
        }
        cu.close();
        return values;
    }

    ////////////


    public String Display(int row,int fild,int shso){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    public String Displaynmsh(int row,int fild,int shso){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where shso ="+shso, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name = cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    // برای نمایش  نشانه و جزء
    public String Displaynmsh50joz(int row,int fild,int shso,int jozn){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
//        Cursor cu = mydb.rawQuery("select * from users where shso ="+shso+"'And  jabeid =\"+jabeidk,, null);
        Cursor cu = mydb.rawQuery("select * from users where shso = '"+ shso+"' And joz ="+jozn, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name = cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }


//333333333333
    public String Display3vor(int row,int fild,int jabeidk , int bk34){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where bk3 != '' AND bk3 = '"+ bk34+"' And jabeid ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    //برای نمایش جزو
    public String Displayjoz(int row,int fild,int jabeidk , int bk34){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where joz1 != '' AND joz1 = '"+ bk34+"' And joz ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    //برای نمایش جزو نباشد و سوره باشد
    public String Displaysorh114(int row,int fild,int jabeidk , int bk34){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where joz4 != '' AND joz4 = '"+ bk34+"' And jabeid ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    //برای نمایش جزو و ریست جزو
    public String Displayjozrest(int row,int fild, int bk34){
        Cursor cu = mydb.rawQuery("select * from users where  joz ="+bk34, null);
        cu.moveToPosition(row);
        String name=cu.getString(fild);
        cu.close();
        return name;
    }
    //برای نمایش جزو نباشد سوره باشد
    public String Displaysorhrest(int row,int fild, int bk34){
        Cursor cu = mydb.rawQuery("select * from users where  jabeid ="+bk34, null);
        cu.moveToPosition(row);
        String name=cu.getString(fild);
        cu.close();
        return name;
    }
    public String Display3nshanh(int row,int fild,int jabeidk , int bk34){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where bk3 != '' AND bk3 = '"+ bk34+"' And shso ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }

    //برای نمایش مرور نشانه  و خانه و جزء هم نشان بدهد

    public String Display3nshanhjoz(int row,int fild,int jabeidk,int jozn , int bk34){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where bk3 != '' AND bk3 = '"+ bk34+"'AND joz = '"+ jozn+"' And shso ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }




    public int jabecount3vor(int jabeid, int bk33){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bk3 != '' AND bk3 = '"+ bk33+"' And jabeid ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    //برای نمایش اعداد جزو
    public int jabecountjoz(int jabeid, int bk33){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where joz1 != '' AND joz1 = '"+ bk33+"' And joz ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
////


    //برای نمایش اعداد جزو
    public int jabecountsorh1vjoz4(int sorh1, int sojoz4){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where joz4 != '' AND joz4 = '"+ sojoz4+"' And jabeid ="+sorh1, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    public int jabecount3nshanh(int jabeid, int bk33){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bk3 != '' AND bk3 = '"+ bk33+"' And shso ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    // برای نشان شمارش نشان و خوب یا عالی و جزو
    public int jabecount3nshanhjoz2(int jabeid, int bk33, int joz3){
        Cursor cu = mydb.rawQuery("select count(*) from users where bk3 != '' AND bk3 = '"+ bk33+"'AND joz = '"+ joz3+"' And shso ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }


    public String Display22Ayande(int row,int fild,int shso,String Tarikh2){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso + " AND KALM != '' AND KALM > '"+ Tarikh2 +"'", null);


        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    public String Display23Gozashte(int row,int fild,int shso,String Tarikh2){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso + " AND KALM != '' AND KALM < '"+ Tarikh2 +"'", null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }

//    33333333333
    public String Display23Gozashte2(int row,int fild,int shso,String Tarikhe1 ,String Tarikhe2){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
//     Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso + " AND KALM != '' AND KALM < '"+ Tarikh2 +"'", null);
        Cursor cu = mydb.rawQuery("select * from users where joz5 ="+shso + " AND KALM != '' AND KALM between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"'", null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
//    public String jabecount2(int shso2){
//        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
//        Cursor cu = mydb.rawQuery("select * from users2 where shso2 ="+shso2, null);
//        cu.moveToPosition(0);
//        //cu.moveToFirst();
//        String count=cu.getCount()+"";
//
//        //s=c.getString(c.getColumnIndex("columnName"));
//        return count;
//    }
    public String jabecount(int shso){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso, null);
        //Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso+" limit 100", null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        String count=cu.getCount()+"";
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return count;
    }
    public String jabecountjoz(int shsoz){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where joz ="+shsoz, null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        String count=cu.getCount()+"";
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return count;
    }
    public int jabesum(){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select sum(BKALM) from users", null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        int sum=cu.getInt(0);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return sum;
    }

    public String jabecount22(int shso22){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where shso ="+shso22, null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        String count=cu.getCount()+"";
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return count;
    }
// برای جمع تعداد نشانه هر جزء
    public int jabecountnshjoz(int jabeid, int bk33){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where shso != '' AND shso = '"+ bk33+"' And joz ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    public String Display10(int row,int fild,int id2){
        Cursor cu = mydb.rawQuery("select * from users where id ="+id2, null);
        cu.moveToPosition(row);
           String name=cu.getString(fild);
        cu.close();
        return name;
    }
    public String Display1(int row,int fild,int id2){

        Cursor cu = mydb.rawQuery("select * from users2 where id2 ="+id2, null);
        cu.moveToPosition(row);

        String name=cu.getString(fild);
        cu.close();
        return name;
    }
    public String Display11(int row, int fild) {
        Cursor cu = mydb.rawQuery("SELECT * FROM users2", null);
        if (cu.moveToPosition(row-1)) {
            String name = cu.getString(fild);
            cu.close();
            return name;
        } else {
            cu.close();
            return null; // یا "" یا هر مقدار پیش‌فرض که می‌خواهید
        }
    }

    public String Display2(int row,int fild,int id3){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users3 where id3 ="+id3, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    public String Displaytmakarm(int row,int fild,int id3){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users3 where id ="+id3, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);

        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }



    public int DisplayTedadeRadNaShodeAzTarikh(int jabeid,String TarikheAlan){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where KALM != '' AND KALM < '"+ TarikheAlan+"' And jabeid ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    public int DisplayTedademoroornashdebeinTarikh2(int jabeid,String Tarikhe1,String Tarikhe2){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where KALM != '' AND KALM between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"' And joz5 ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }

    public void upda(int id, int jabe){
        ContentValues cv = new ContentValues();
        cv.put("jabeid",jabe);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }
    //حفظ کامل و ناقص ستون 9 bk6
    public void upbk6s9(int id, int jabe){
        ContentValues cv = new ContentValues();
        cv.put("bk6",jabe);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }
    //شمارش ستون 9 حفظ کامل و ناقص چند تاست
    public String jabecount9(int shso9){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where bk6 ="+shso9, null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        String count=cu.getCount()+"";
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return count;
    }

    public void updarang(int id, int shso){
        ContentValues cv = new ContentValues();
        cv.put("shso",shso);
        mydb.update("users", cv, "id="+id, null);
    }
    public void updarang2(int id, int shso){
        ContentValues cv = new ContentValues();
        cv.put("bk2",shso);
        mydb.update("users", cv, "id="+id, null);
    }

    public void updarang22(int id, String shso){
        ContentValues cv = new ContentValues();
        cv.put("bk2",shso);
        mydb.update("users", cv, "id="+id, null);
    }
    public void updateTarikh(int id, String tarikh){
        ContentValues cv = new ContentValues();
        cv.put("KALM",tarikh);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }
    public void updateTarikh82(int id, String tarikh){
        ContentValues cv = new ContentValues();
        cv.put("teay",tarikh);
//        cv.put("jabeid",jabe);
        mydb.update("users2", cv, "id="+id, null);
    }
    public void updak(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("bkalm",jabe2);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }
    public void updansh(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("shso",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }    public void upda3(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("bk3",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }
    //برای زخیره مرور آذاد جزو
    public void updajoz1(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz1",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }
    //برای زخیره مرور آذاد جزو نباشد سوره باشد
    public void updajoz4(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz4",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }
    //برای تعداد مرور های صعیف
    public void updajoz2(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz2",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }
    //برای تعداد مرور های درست
    public void updajoz3(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz3",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }

    public void upbk4(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("bk4",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }

    // فراموش شده امروز
    public void updateTarikh2(int id, String tarikh){
        ContentValues cv = new ContentValues();
        cv.put("bn1",tarikh);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }
    public void upbk5(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("bk5",jabe2);
        mydb.update("users", cv, "id="+id, null);

    }

    public int DisplayTedadeRadNaShodeAzTarikh22(int jabeid,String TarikheAlan){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bn1 != '' AND bn1 > '"+ TarikheAlan+"' And jabeid ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    public int DisplayTedademoroornashdebeinTarikh22(int jabeid,String Tarikhe1,String Tarikhe2){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bn1 != '' AND bn1 between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"' And jabeid ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    // تعداد تجعبه فراموش شده
    public int DisplayTedademoroornashdebeinTarikh223(int jabeid,String Tarikhe1,String Tarikhe2){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bn1 != '' AND bn1 between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"' And bk5 ="+jabeid, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    //نمایش فراموش شده
    public int DisplayTedademoroornashdebeinTarikh223farnma(String Tarikhe1,String Tarikhe2){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where bn1 != '' AND bn1 between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"'", null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }
    //نمایش فراموش شده
    public String Display23Gozashte2nmafar(int row,int fild,String Tarikhe1 ,String Tarikhe2){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
//     Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso + " AND KALM != '' AND KALM < '"+ Tarikh2 +"'", null);
        Cursor cu = mydb.rawQuery("select * from users where  bn1 != '' AND bn1 between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"'", null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }

    public String Display23Gozashtefar22(int row,int fild,int shso,String Tarikhe1 ,String Tarikhe2){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
//     Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso + " AND KALM != '' AND KALM < '"+ Tarikh2 +"'", null);
        Cursor cu = mydb.rawQuery("select * from users where bk5 ="+shso + " AND bn1 != '' AND bn1 between '"+ Tarikhe1+"' AND  '"+ Tarikhe2+"'", null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }
    //برای زخیره یاداشت هر آیه
    public void updajoz9ya1(int id, String jabe2){
        ContentValues cv = new ContentValues();
        cv.put("jozt9",jabe2);
        mydb.update("users", cv, "id="+id, null);
    }
    public void updarestshso(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("shso",jabe2);
        mydb.update("users", cv, "", null);
    }
// برای 114 سوره مثل جزو باشد
    public int jabecountjoz114 (int jabeidh,int joz1h){
//		String id1 = null;
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select count(*) from users where jabeid != '' AND jabeid = '"+ jabeidh+"' And joz1 ="+joz1h, null);
        cu.moveToPosition(0);
        int name=cu.getInt(0);
        cu.close();
        return name;
    }

    //برای نمایش جزو
    public String Displayjoz114(int row,int fild,int jabeidk , int bk34){
              Cursor cu = mydb.rawQuery("select * from users where joz1 != '' AND joz1 = '"+ bk34+"' And jabeid ="+jabeidk, null);
        cu.moveToPosition(row);
        //cu.moveToFirst();
        String name=cu.getString(fild);
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return name;
    }

    //برای نمایش جزو و ریست جزو
    public String Displayjozrest114(int row,int fild, int bk34){
        Cursor cu = mydb.rawQuery("select * from users where  jabeid ="+bk34, null);
        cu.moveToPosition(row);
        String name=cu.getString(fild);
        cu.close();
        return name;
    }
    ///////// لابتنر از ستون شماره سوره به ستنون جزئjoz5
    public void updajoz5(int id, int jabe){
        ContentValues cv = new ContentValues();
        cv.put("joz5",jabe);
//        cv.put("jabeid",jabe);
        mydb.update("users", cv, "id="+id, null);
    }

    public String jabecountjoz5(int shso){
        //Cursor cu= mydb.query("users", null, null, null, null, null, null);
        Cursor cu = mydb.rawQuery("select * from users where joz5 ="+shso, null);
        //Cursor cu = mydb.rawQuery("select * from users where jabeid ="+shso+" limit 100", null);
        cu.moveToPosition(0);
        //cu.moveToFirst();
        String count=cu.getCount()+"";
        cu.close();
        //s=c.getString(c.getColumnIndex("columnName"));
        return count;
    }
    // ریست جزو و سوره ها
    public void updajoz1re(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz1",jabe2);
        mydb.update("users", cv, "", null);
    }
    ///
    public void updarestshso2joz5(int id, int jabe2){
        ContentValues cv = new ContentValues();
        cv.put("joz5",jabe2);
        mydb.update("users", cv, "", null);
    }



    public String Displayjozk(int row,int fild,int jabeidk ){
//          Cursor cu = mydb.rawQuery("select * from users where   MAX(joz2)  AND joz2 > ?", new String[]{String.valueOf(jabeidk)});
//        Cursor cu = mydb.rawQuery("SELECT MAX(joz2) FROM users WHERE joz2 != '' AND joz2 > ?", new String[]{String.valueOf(jabeidk)});
//    Cursor cu = mydb.rawQuery("SELECT * FROM users WHERE joz2 != '' AND CAST(joz2 AS INTEGER) > " + jabeidk, null);
        Cursor cu = mydb.rawQuery("select * from users where   joz2 != '' AND joz2 >= '"+ jabeidk +"'", null);
        cu.moveToPosition(row);

        String name=cu.getString(fild);
        cu.close();

        return name;
    }

    public String findLargestJoz2(int jabeidk ) {
        String largestValue = "-1"; // مقدار پیشفرض در صورتی که عددی پیدا نشود
        Cursor cursor = null;

        try {
            // اجرای کوئری برای پیدا کردن بزرگترین عدد
            cursor = mydb.rawQuery("SELECT MAX(joz2) FROM users WHERE joz2 != '' AND joz2 > ?", new String[]{String.valueOf(jabeidk)});


            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    largestValue = cursor.getString(0); // دریافت بزرگترین مقدار
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // مدیریت خطا
        } finally {
            if (cursor != null) {
                cursor.close(); // بستن cursor
            }
        }

        return largestValue; // برگرداندن بزرگترین مقدار
    }
/// یک آی دی دو ستون را بگیرم
public int getIdByTwoColumnsCondition(String column1, int value1, String column2, int value2, String idColumnName, int rowIndex) {
    int id = -1;
    String query = "SELECT " + idColumnName + " FROM users WHERE " + column1 + " = ? AND " + column2 + " = ?";
    Cursor cu = mydb.rawQuery(query, new String[]{String.valueOf(value1), String.valueOf(value2)});

    if (cu != null && cu.moveToPosition(rowIndex)) {  // اینجا ردیف دلخواه
        int index = cu.getColumnIndex(idColumnName);
        if (index != -1) {
            id = cu.getInt(index);
        }
    }

    if (cu != null) cu.close();
    return id;
}


    /// فقط بک ردیف ستون نشان میدهد
    public int countRowsByCondition(String columnName, String value) {
        String query = "SELECT COUNT(*) FROM users WHERE " + columnName + " = ?";
        Cursor cu = mydb.rawQuery(query, new String[]{value});
        int count = 0;
        if (cu.moveToFirst()) {
            count = cu.getInt(0);
        }
        cu.close();
        return count;
    }  // ذخیره اعداد
    public void updateColumn(int id, String column, int value) {
        ContentValues cv = new ContentValues();
        cv.put(column, value);
        mydb.update("users", cv, "id=?", new String[]{String.valueOf(id)});
    }  // ذخیره حروف
    public void updateColumn2(int id, String column, String value) {
        ContentValues cv = new ContentValues();
        cv.put(column, value);
        mydb.update("users", cv, "id=?", new String[]{String.valueOf(id)});
    }
    /////// کد شرط دو ستون جمع نعداد مثلا 3 چقدر میشود
    public int count2ston(String columnName1, String value1, String columnName2, String value2) {
        String query = "SELECT COUNT(*) FROM users WHERE " + columnName1 + " = ? AND " + columnName2 + " = ?";
        Cursor cu = mydb.rawQuery(query, new String[]{value1, value2});
        int count = 0;
        if (cu.moveToFirst()) {
            count = cu.getInt(0);
        }
        cu.close();
        return count;
    }


    ////////////////  05
    public List<Integer> getFirst100FromColumn4() {
        List<Integer> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("users", null, null, null, null, null, null, "100"); // فقط 100 ردیف

        while (cursor.moveToNext()) {
            list.add(cursor.getInt(5));  // ستون شماره 4 (index از 0 شروع میشه)
        }

        cursor.close();
        db.close();
        return list;
    }

    ////////////05  برای نمایش 6236 شماره آیه
    public List<String> getFirst500Items() {
        List<String> list = new ArrayList<>();
        Cursor cursor = mydb.rawQuery("SELECT * FROM users2 LIMIT 500", null);

        if (cursor.moveToFirst()) {
            do {
                // فرض کنیم ستون اول، نام یا مقدار قابل نمایش باشد
                String value = cursor.getString(3); // یا هر ایندکس دلخواه
                list.add(value);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }


    ////////2222222222

}

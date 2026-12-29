package com.example.amlak;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;

public class PropertyFormActivity extends Activity {
    EditText title,address,price,area,rooms,phone,notes;
    Spinner type;
    TextView photoLabel;
    String photo="";
    int index=-1;
    final int PICK_IMAGE=44;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        index=getIntent().getIntExtra("index",-1);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,18,18,18);
        ScrollView sc=new ScrollView(this); sc.addView(root);
        title=field(root,"عنوان ملک");
        address=field(root,"آدرس");
        price=field(root,"قیمت");
        area=field(root,"متراژ");
        rooms=field(root,"تعداد اتاق");
        phone=field(root,"شماره تماس مالک");
        type=new Spinner(this);
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"فروش","رهن و اجاره","رهن کامل","اجاره"}));
        root.addView(type);
        notes=field(root,"توضیحات");
        Button image=new Button(this); image.setText("انتخاب عکس از گالری"); root.addView(image);
        photoLabel=new TextView(this); root.addView(photoLabel);
        image.setOnClickListener(v->{ Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT); in.addCategory(Intent.CATEGORY_OPENABLE); in.setType("image/*"); startActivityForResult(in,PICK_IMAGE); });
        Button save=new Button(this); save.setText(index<0?"ذخیره ملک":"ذخیره تغییرات"); root.addView(save);
        save.setOnClickListener(v->save());
        if(index>=0) load();
        setContentView(sc);
    }

    EditText field(LinearLayout parent,String hint){
        EditText e=new EditText(this); e.setHint(hint); e.setSingleLine(false); parent.addView(e); return e;
    }
    void load(){
        JSONObject o=PropertyStorage.getProperties(this).optJSONObject(index); if(o==null){finish();return;}
        title.setText(o.optString("title")); address.setText(o.optString("address"));
        price.setText(o.optString("price")); area.setText(o.optString("area")); rooms.setText(o.optString("rooms"));
        phone.setText(o.optString("phone")); notes.setText(o.optString("notes")); photo=o.optString("photo","");
        String t=o.optString("type","فروش");
        for(int i=0;i<type.getCount();i++) if(type.getItemAtPosition(i).toString().equals(t)) type.setSelection(i);
        photoLabel.setText(photo.isEmpty()?"عکسی انتخاب نشده":"عکس انتخاب شده است");
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==PICK_IMAGE && res==RESULT_OK && data!=null && data.getData()!=null){
            Uri uri=data.getData(); photo=uri.toString();
            try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
            photoLabel.setText("عکس انتخاب شد");
        }
    }
    void save(){
        String t=title.getText().toString().trim(), a=address.getText().toString().trim(), p=price.getText().toString().trim();
        if(t.isEmpty()||a.isEmpty()||p.isEmpty()){Toast.makeText(this,"عنوان، آدرس و قیمت الزامی است",Toast.LENGTH_SHORT).show();return;}
        JSONObject o=new JSONObject();
        try{
            o.put("title",t);o.put("address",a);o.put("price",p);
            o.put("area",area.getText().toString().trim());o.put("rooms",rooms.getText().toString().trim());
            o.put("phone",phone.getText().toString().trim());o.put("type",String.valueOf(type.getSelectedItem()));
            o.put("notes",notes.getText().toString().trim());o.put("photo",photo);
        }catch(Exception e){Toast.makeText(this,"خطا در ذخیره اطلاعات",Toast.LENGTH_SHORT).show();return;}
        if(index<0) PropertyStorage.addProperty(this,o); else PropertyStorage.updateProperty(this,index,o);
        Toast.makeText(this,"اطلاعات ذخیره شد",Toast.LENGTH_SHORT).show();finish();
    }
}

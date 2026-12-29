package com.example.amlak;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout list;
    EditText search;
    Spinner category;
    JSONArray data;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,18,18,12);
        root.setBackgroundColor(0xFFF4F6F8);

        TextView title = new TextView(this);
        title.setText("املاک من");
        title.setTextSize(27); title.setGravity(Gravity.CENTER);
        title.setTextColor(0xFF17324D); title.setPadding(8,12,8,18);
        root.addView(title);

        Button add = new Button(this); add.setText("＋ ثبت ملک جدید");
        root.addView(add);
        add.setOnClickListener(v -> startActivity(new Intent(this, PropertyFormActivity.class)));

        search = new EditText(this);
        search.setSingleLine(true); search.setHint("جست‌وجو: عنوان، آدرس یا شماره تماس");
        root.addView(search);

        category = new Spinner(this);
        String[] cats = {"همه املاک","فروش","رهن و اجاره","رهن کامل","اجاره"};
        category.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, cats));
        root.addView(category);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){ render(); }
            public void afterTextChanged(android.text.Editable e){}
        });
        category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> p){}
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ render(); }
        });
    }

    @Override protected void onResume(){ super.onResume(); render(); }

    int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    void render() {
        if (list == null) return;
        list.removeAllViews();
        data = PropertyStorage.getProperties(this);
        String q = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        String cat = category == null ? "همه املاک" : String.valueOf(category.getSelectedItem());
        int shown=0;
        for(int i=0;i<data.length();i++){
            JSONObject o=data.optJSONObject(i); if(o==null) continue;
            String type=o.optString("type","فروش");
            if(!cat.equals("همه املاک") && !type.equals(cat)) continue;
            String hay=(o.optString("title")+" "+o.optString("address")+" "+o.optString("phone")).toLowerCase(Locale.ROOT);
            if(!hay.contains(q)) continue;
            shown++;
            final int index=i;
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(18,14,18,14); card.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.setMargins(0,8,0,8); card.setLayoutParams(cp);
            TextView info=new TextView(this);
            info.setText(o.optString("title")+"\n"+type+"  |  "+o.optString("price")+
                "\nآدرس: "+o.optString("address")+
                "\nمتراژ: "+o.optString("area")+" متر  |  اتاق: "+o.optString("rooms")+
                "\nتماس: "+o.optString("phone"));
            info.setTextSize(16); info.setTextColor(0xFF263746); card.addView(info);
            String photo=o.optString("photo","");
            ImageView image=new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(190)));
            boolean shownPhoto = false;
            if(!photo.isEmpty()){
                try {
                    image.setImageURI(Uri.parse(photo));
                    shownPhoto = image.getDrawable() != null;
                } catch(Exception ignored) {}
            }
            if(!shownPhoto) image.setImageResource(R.drawable.property_placeholder);
            card.addView(image);
            LinearLayout actions=new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
            Button edit=new Button(this); edit.setText("ویرایش");
            edit.setOnClickListener(v->{ Intent in=new Intent(this,PropertyFormActivity.class); in.putExtra("index",index); startActivity(in); });
            actions.addView(edit,new LinearLayout.LayoutParams(0,-2,1));
            Button call=new Button(this); call.setText("تماس");
            call.setOnClickListener(v->{ String phone=o.optString("phone"); if(!phone.isEmpty()) startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(phone)))); else Toast.makeText(this,"شماره تماس ثبت نشده است",Toast.LENGTH_SHORT).show(); });
            actions.addView(call,new LinearLayout.LayoutParams(0,-2,1));
            Button del=new Button(this); del.setText("حذف");
            del.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setMessage("این ملک حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(d,w)->{PropertyStorage.deleteProperty(this,index);render();}).show());
            actions.addView(del,new LinearLayout.LayoutParams(0,-2,1));
            card.addView(actions); list.addView(card);
        }
        if(shown==0){ TextView empty=new TextView(this); empty.setText("ملکی مطابق جست‌وجو پیدا نشد."); empty.setGravity(Gravity.CENTER); empty.setPadding(10,30,10,30); list.addView(empty); }
    }
}

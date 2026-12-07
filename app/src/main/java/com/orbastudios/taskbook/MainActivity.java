package com.orbastudios.taskbook;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.view.WindowInsets;
import android.text.InputFilter;
import android.text.InputType;
public final class MainActivity extends Activity {
 private SharedPreferences prefs; private TaskBook book; private LinearLayout root,rows; private EditText entry; private TextView count; private boolean readOnly;
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
 @Override public void onCreate(Bundle state){super.onCreate(state);
  prefs=getSharedPreferences("tasks",MODE_PRIVATE);
  try{book=TaskBook.decode(prefs.getString("book","TB1\n"));}catch(RuntimeException ex){book=new TaskBook();readOnly=true;}
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(16),dp(16),dp(16));
  root.setOnApplyWindowInsetsListener((v,insets)->{int l=insets.getSystemWindowInsetLeft(),t=insets.getSystemWindowInsetTop(),r=insets.getSystemWindowInsetRight(),b=insets.getSystemWindowInsetBottom(); v.setPadding(l+dp(16),t+dp(16),r+dp(16),b+dp(16));return insets;});
  TextView header=new TextView(this);header.setText("ORBA Görev Defteri");header.setTextSize(26);root.addView(header);
  count=new TextView(this);root.addView(count);
  entry=new EditText(this);entry.setHint("Yeni görev");entry.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|InputType.TYPE_TEXT_FLAG_MULTI_LINE);entry.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});root.addView(entry);
  Button add=new Button(this);add.setText("Görev ekle");root.addView(add);
  ScrollView scroll=new ScrollView(this);rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);scroll.addView(rows);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  TextView footer=new TextView(this);footer.setText("Çevrimdışı • Veriler yalnız bu cihazda");root.addView(footer);setContentView(root);
  add.setEnabled(!readOnly);entry.setEnabled(!readOnly);
  add.setOnClickListener(v->{TaskBook next=copy();if(!next.add(entry.getText().toString())){entry.setError("1–500 karakter, en fazla 1000 görev");return;}if(save(next))entry.setText("");});
  render();
 }
 private TaskBook copy(){return TaskBook.decode(book.encode());}
 private boolean save(TaskBook next){if(readOnly)return false;if(!prefs.edit().putString("book",next.encode()).commit()){Toast.makeText(this,"Kayıt başarısız; değişiklik uygulanmadı.",Toast.LENGTH_LONG).show();render();return false;}book=next;render();return true;}
 private void render(){rows.removeAllViews();int completed=0;for(int i=0;i<book.size();i++)if(book.done(i))completed++;
  count.setText(readOnly?"Veri okunamadı. Mevcut kayıt korunuyor.":(book.size()-completed)+" açık • "+completed+" tamamlandı");
  for(int i=0;i<book.size();i++){final int index=i;LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);CheckBox task=new CheckBox(this);task.setText(book.title(i));task.setChecked(book.done(i));task.setEnabled(!readOnly);row.addView(task,new LinearLayout.LayoutParams(0,-2,1));
   task.setOnCheckedChangeListener((button,checked)->{TaskBook next=copy();next.toggle(index);save(next);});
   Button remove=new Button(this);remove.setText("Sil");remove.setContentDescription("Görevi sil: "+book.title(i));remove.setEnabled(!readOnly);row.addView(remove);remove.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Görev silinsin mi?").setMessage(book.title(index)).setNegativeButton("Vazgeç",null).setPositiveButton("Sil",(d,w)->{TaskBook next=copy();next.remove(index);save(next);}).show());rows.addView(row);
  }
 }
}

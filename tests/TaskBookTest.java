package com.orbastudios.taskbook;
public class TaskBookTest {
 public static void main(String[] args) {
  TaskBook b=new TaskBook();
  if(b.add("  ")) throw new AssertionError("blank accepted");
  if(!b.add("Türkçe\nnot")) throw new AssertionError("valid task refused");
  if(!b.add("İkinci")) throw new AssertionError("second task refused");
  b.toggle(0);
  TaskBook c=TaskBook.decode(b.encode());
  if(c.size()!=2 || !c.done(0) || !c.title(0).equals("Türkçe\nnot")) throw new AssertionError("roundtrip lost data");
  c.remove(1);
  if(c.size()!=1 || !c.done(0)) throw new AssertionError("delete lost task");
  try {TaskBook.decode("broken"); throw new AssertionError("invalid data accepted");} catch(IllegalArgumentException expected){}
  System.out.println("6 scenario groups PASS");
 }
}

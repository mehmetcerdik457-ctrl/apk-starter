package com.orbastudios.taskbook;
import java.util.ArrayList;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
public final class TaskBook {
 private final ArrayList<String> titles=new ArrayList<>();
 private final ArrayList<Boolean> states=new ArrayList<>();
 public boolean add(String s){if(s==null)return false; s=s.trim(); if(s.isEmpty()||s.length()>500||size()>=1000)return false; titles.add(s);states.add(false);return true;}
 public int size(){return titles.size();}
 public String title(int i){return titles.get(i);}
 public boolean done(int i){return states.get(i);}
 public void toggle(int i){states.set(i,!done(i));}
 public void remove(int i){titles.remove(i);states.remove(i);}
 public String encode(){StringBuilder out=new StringBuilder("TB1\n");for(int i=0;i<size();i++)out.append(done(i)?'1':'0').append(':').append(Base64.getEncoder().encodeToString(title(i).getBytes(StandardCharsets.UTF_8))).append('\n');return out.toString();}
 public static TaskBook decode(String data){if(data==null||!data.startsWith("TB1\n")||!data.endsWith("\n"))throw new IllegalArgumentException("format"); TaskBook b=new TaskBook(); for(String row:data.substring(4).split("\n")){if(row.isEmpty())continue;if(row.length()<3||row.charAt(1)!=':'||(row.charAt(0)!='0'&&row.charAt(0)!='1'))throw new IllegalArgumentException("row"); String s=new String(Base64.getDecoder().decode(row.substring(2)),StandardCharsets.UTF_8);if(!b.add(s))throw new IllegalArgumentException("task");if(row.charAt(0)=='1')b.toggle(b.size()-1);}return b;}
}

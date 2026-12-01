package com.veluvara.translatorlab;
import java.util.Arrays;
public class SpeechChunksTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    private static byte[] frame(int sample){byte[] b=new byte[640];for(int i=0;i<b.length;i+=2){b[i]=(byte)sample;b[i+1]=(byte)(sample>>8);}return b;}
    private static void phrase(SpeechChunks q,int sample){check(q.accept(frame(sample)));for(int i=0;i<60;i++)check(q.accept(frame(0)));}
    public static void main(String[] args){
        SpeechChunks q=new SpeechChunks();for(int i=0;i<1000;i++)check(q.accept(frame(0)));check(q.poll()==null);
        phrase(q,1000);byte[] first=q.poll();check(first.length==(15+60)*640);check(q.poll()==null);
        phrase(q,1000);phrase(q,2000);byte[] a=q.poll(),b=q.poll();check(a[1]==3 && b[1]==7);
        for(int i=0;i<4;i++)phrase(q,1000);check(q.accept(frame(1000)));boolean accepted=true;for(int i=0;i<60;i++)accepted=q.accept(frame(0));check(!accepted);
        q.clear();check(q.poll()==null);
        for(int i=0;i<750;i++)check(q.accept(frame(1000)));check(q.poll().length==480000);
        q.clear();phrase(q,1000);q.clear();check(q.poll()==null);
        System.out.println("SpeechChunks: silence, pre-roll, FIFO, overflow, clear, maximum duration passed");
    }
}

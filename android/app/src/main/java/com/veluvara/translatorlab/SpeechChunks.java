package com.veluvara.translatorlab;

import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;

/** PCM16 mono 16 kHz. Bounded RAM only; energy gate is not a speech classifier. */
final class SpeechChunks {
    private final ArrayDeque<byte[]> queue=new ArrayDeque<>();
    private final ArrayDeque<byte[]> lead=new ArrayDeque<>();
    private ByteArrayOutputStream phrase;
    private int silence;
    synchronized boolean accept(byte[] frame) {
        long energy=0;
        for(int i=0;i+1<frame.length;i+=2){int sample=(short)((frame[i]&255)|(frame[i+1]<<8));energy+=(long)sample*sample;}
        boolean loud=energy/Math.max(1,frame.length/2)>160L*160L;
        if(phrase==null){lead.add(frame);while(lead.size()>15)lead.remove();if(!loud)return true;
            phrase=new ByteArrayOutputStream();for(byte[] b:lead)phrase.write(b,0,b.length);lead.clear();silence=0;
        }else phrase.write(frame,0,frame.length);
        silence=loud?0:silence+frame.length;
        if(silence>=38400 || phrase.size()>=480000){
            if(queue.size()>=4)return false;
            queue.add(phrase.toByteArray());phrase=null;silence=0;
        }
        return true;
    }
    synchronized byte[] poll(){return queue.poll();}
    synchronized void clear(){queue.clear();lead.clear();phrase=null;silence=0;}
}

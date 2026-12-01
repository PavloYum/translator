package com.veluvara.translatorlab;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.ParcelFileDescriptor;
import java.io.IOException;
import java.util.Arrays;

/** Owns capture independently from recognition/translation/TTS. */
final class ConversationAudio implements AutoCloseable {
    private final SpeechChunks chunks=new SpeechChunks();
    private final AudioRecord recorder;
    private volatile boolean running=true;
    volatile String failure;
    ConversationAudio(android.content.Context context) {
        if(context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)throw new SecurityException("Microphone permission denied");
        int minimum=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
        recorder=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(6400,minimum));
        if(recorder.getState()!=AudioRecord.STATE_INITIALIZED){recorder.release();throw new IllegalStateException("capture unavailable");}
        try{recorder.startRecording();}catch(RuntimeException e){recorder.release();throw e;}
        new Thread(()->{
            try{byte[] frame=new byte[640];while(running){int n=recorder.read(frame,0,frame.length);if(!running)break;
                if(n<=0){failure="Ошибка захвата микрофона";break;}
                if(!chunks.accept(Arrays.copyOf(frame,n))){failure="Очередь речи заполнена. Перевод не успевает: остановите и повторите разговор.";break;}
            }}catch(RuntimeException e){if(running)failure="Микрофон прервал запись";}
            finally{running=false;recorder.release();}
        },"conversation-capture").start();
    }
    byte[] poll(){return chunks.poll();}
    static ParcelFileDescriptor[] pipe(byte[] pcm) throws IOException {
        ParcelFileDescriptor[] ends=ParcelFileDescriptor.createPipe();
        new Thread(()->{try(ParcelFileDescriptor.AutoCloseOutputStream out=new ParcelFileDescriptor.AutoCloseOutputStream(ends[1])){out.write(pcm);}catch(IOException ignored){/* Session cancelled. */}},"speech-pcm").start();
        return ends;
    }
    public void close(){running=false;try{recorder.stop();}catch(IllegalStateException ignored){}chunks.clear();}
}

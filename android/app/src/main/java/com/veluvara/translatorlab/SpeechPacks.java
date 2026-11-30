package com.veluvara.translatorlab;

import java.util.*;

/** Exact locales requested by the RU/DE switch recognizer. */
final class SpeechPacks {
    static List<String> missing(Collection<String> installed){
        List<String> missing=new ArrayList<>();
        for(String wanted:Arrays.asList("ru-RU","de-DE")){
            boolean found=false;
            for(String tag:installed)if(wanted.equalsIgnoreCase(tag.replace('_','-'))){found=true;break;}
            if(!found)missing.add(wanted);
        }
        return missing;
    }
}

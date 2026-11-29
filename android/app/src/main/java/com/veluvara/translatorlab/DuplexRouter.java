package com.veluvara.translatorlab;

import java.util.Locale;

/** Conservative routing of Android's language/switch events. Never guesses from text. */
final class DuplexRouter {
    private int active;
    private int detected=-1, firstConfident=-1;
    private boolean rejected=false;
    DuplexRouter(int initial){this.active=initial;}
    static int index(String tag){
        if(tag==null)return -1;
        String base=Locale.forLanguageTag(tag.replace('_','-')).getLanguage();
        return "ru".equals(base)?0:"de".equals(base)?1:-1;
    }
    void observe(String tag,int confidence,int switchResult){
        if(switchResult==2 || switchResult==3){rejected=true;return;}
        if(confidence<2){detected=-1;return;}
        int next=index(tag);
        if(next<0){rejected=true;return;}
        if(switchResult!=1 && next!=active){rejected=true;return;}
        if(firstConfident>=0 && firstConfident!=next){rejected=true;return;}
        if(switchResult==1)active=next;
        if(firstConfident<0)firstConfident=next;
        detected=next;
    }
    int source(){return rejected?-1:detected;}
    int target(){return source()<0?-1:1-source();}
}

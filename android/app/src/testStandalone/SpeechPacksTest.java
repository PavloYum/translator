package com.veluvara.translatorlab;
import java.util.*;
public class SpeechPacksTest {
    static int checks=0;
    static void check(List<String> actual,String... expected){checks++;if(!actual.equals(Arrays.asList(expected)))throw new AssertionError(actual.toString());}
    public static void main(String[] args){
        check(SpeechPacks.missing(Collections.emptyList()),"ru-RU","de-DE");
        check(SpeechPacks.missing(Arrays.asList("ru-RU")),"de-DE");
        check(SpeechPacks.missing(Arrays.asList("de-DE")),"ru-RU");
        check(SpeechPacks.missing(Arrays.asList("ru-RU","de-DE")));
        check(SpeechPacks.missing(Arrays.asList("RU_ru","DE_de")));
        check(SpeechPacks.missing(Arrays.asList("ru-RU","de-AT")),"de-DE");
        check(SpeechPacks.missing(Arrays.asList("en-US")),"ru-RU","de-DE");
        System.out.println("Speech package planning: "+checks+" checks passed");
    }
}

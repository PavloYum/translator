package com.veluvara.translatorlab;
public class DuplexRouterTest {
    private static int checks=0;
    private static void equal(int expected,int actual){checks++;if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        DuplexRouter ru=new DuplexRouter(0);equal(-1,ru.source());ru.observe("ru-RU",3,0);equal(0,ru.source());equal(1,ru.target());
        DuplexRouter de=new DuplexRouter(0);de.observe("de-DE",3,1);equal(1,de.source());equal(0,de.target());de.observe("de-DE",3,0);equal(1,de.source());
        DuplexRouter back=new DuplexRouter(1);back.observe("ru-RU",2,1);equal(0,back.source());equal(1,back.target());
        DuplexRouter noSwitch=new DuplexRouter(0);noSwitch.observe("de-DE",3,0);equal(-1,noSwitch.source());
        DuplexRouter missing=new DuplexRouter(0);missing.observe("de-DE",3,3);equal(-1,missing.source());
        DuplexRouter failed=new DuplexRouter(0);failed.observe("ru-RU",3,2);equal(-1,failed.source());
        DuplexRouter weak=new DuplexRouter(0);weak.observe("ru-RU",1,0);equal(-1,weak.source());
        DuplexRouter mixed=new DuplexRouter(0);mixed.observe("ru-RU",3,0);mixed.observe("de-DE",3,1);equal(-1,mixed.source());
        DuplexRouter other=new DuplexRouter(0);other.observe("en-US",3,1);equal(-1,other.source());
        DuplexRouter uncertain=new DuplexRouter(0);uncertain.observe("ru-RU",3,0);uncertain.observe("ru-RU",0,0);equal(-1,uncertain.source());
        DuplexRouter mixedGap=new DuplexRouter(0);mixedGap.observe("ru-RU",3,0);mixedGap.observe("ru-RU",0,0);mixedGap.observe("de-DE",3,1);equal(-1,mixedGap.source());
        equal(1,DuplexRouter.index("de_AT"));equal(-1,DuplexRouter.index(null));
        System.out.println("Duplex routing: "+checks+" checks passed");
    }
}

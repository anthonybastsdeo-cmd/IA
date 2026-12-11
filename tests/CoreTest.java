package br.aura.superai;
import java.util.*;
public class CoreTest {
    static int calls;
    static NeuralCore.Engine testDouble(String id,boolean fail){return new NeuralCore.Engine(){public String id(){return id;}public String generate(String s,String p,int t)throws Exception{calls++;if(fail)throw new java.io.IOException("test failure");return "unit-test fixture "+id;}};}
    public static void main(String[] args)throws Exception{
        List<NeuralCore.Engine> engines=new ArrayList<>();for(int i=0;i<20;i++)engines.add(testDouble("test-"+i,false));
        for(NeuralCore.Mode m:NeuralCore.Mode.values()){calls=0;NeuralCore.Result r=NeuralCore.run("test",m,engines,()->false);if(calls!=m.calls||r.used.isEmpty())throw new AssertionError(m+" calls="+calls);}
        calls=0;NeuralCore.Result single=NeuralCore.run("test",NeuralCore.Mode.OMEGA,engines.subList(0,1),()->false);if(calls!=1||single.used.size()!=1)throw new AssertionError("single model not council");
        List<NeuralCore.Engine> fallback=Arrays.asList(testDouble("fail",true),testDouble("ok",false));NeuralCore.Result r=NeuralCore.run("test",NeuralCore.Mode.PRO,fallback,()->false);if(r.failures!=1||!r.used.contains("ok"))throw new AssertionError("fallback");
        try{NeuralCore.run("test",NeuralCore.Mode.FLASH,Collections.emptyList(),()->false);throw new AssertionError("empty accepted");}catch(java.io.IOException expected){}
        try{NeuralCore.run("test",NeuralCore.Mode.OMEGA,engines,()->true);throw new AssertionError("cancel ignored");}catch(java.io.IOException expected){}
        System.out.println("PASS: four budgets, one-model degradation, failure handling, empty catalog, cancellation (unit test doubles only).");
    }
}

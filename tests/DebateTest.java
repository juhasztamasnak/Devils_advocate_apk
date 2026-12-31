package hu.ordogugyvedje.jatek;

import java.util.*;
import java.util.zip.*;

public class DebateTest {
    public static void main(String[] args) throws Exception {
        Random random = new Random(123);
        int simulations = 0;
        for (int size=1; size<=3; size++) for (int count=size*2; count<=20; count++) {
            ArrayList<String> names = new ArrayList<>();
            for (int i=0; i<count; i++) names.add("Name"+i);
            Party p = new Party(names);
            for (int r=0; r<100; r++) {
                p.draw(random,size);
                Debate d = new Debate(p.draw(random,size), (r%4)<2, random);
                assert p.rounds == r;
                assert d.preparing == (size > 1);
                assert d.tasks.length == ((r%4)<2 ? size*2 : 0);
                assert new HashSet<>(Arrays.asList(d.tasks)).size() == d.tasks.length;
                int jury=0;
                for (int i=0; i<count; i++) if (!d.contains(i)) jury++;
                assert jury == count-size*2;
                p.accept(d.slots);
                assert p.rounds == r+1;
                for (int length=2;length<=3;length++) {
                    int[] talks=new int[count];
                    for(int i=0;i<d.turns(length);i++) {
                        assert d.speaker(i)==d.slots[i%(2*size)];
                        talks[d.speaker(i)]++;
                    }
                    for(int id:d.slots) assert talks[id]==(size==1 ? length : length-1);
                }
                int[] expected=p.scores.clone();
                d.credit(p,r%2);
                d.credit(p,1-r%2);
                for(int i=r%2;i<d.slots.length;i+=2)expected[d.slots[i]]++;
                for(int i=0;i<d.tasks.length;i++){
                    d.review(p,i,i%2==0);
                    d.review(p,i,true);
                    if (i%2==0) expected[d.slots[i]]++;
                }
                assert Arrays.equals(p.scores,expected);
                simulations++;
            }
        }
        if (args.length > 0) try (ZipFile apk = new ZipFile(args[0])) {
            for (Deck.Card card : Deck.CARDS) {
                ZipEntry audio = apk.getEntry("assets/"+Narration.asset(card.statement));
                assert audio != null && audio.getSize()>0 && audio.getMethod()==ZipEntry.STORED;
            }
        }
        System.out.println("PASS: "+simulations+" rounds" + (args.length > 0 ? ", 330 packed audio matches" : ""));
    }
}


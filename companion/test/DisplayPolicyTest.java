package local.pico.sleep;

public final class DisplayPolicyTest {
    public static void main(String[] args) {
        DisplayPolicy p = new DisplayPolicy();
        assert !p.blank(true,true,"1","10",0);
        assert !p.blank(true,true,"1","10",9999);
        assert p.blank(true,true,"1","10",10000);
        assert !p.blank(true,true,"0","10",10100);
        assert !p.blank(true,true,"1","10",10200);
        assert p.blank(true,true,"1","10",20200);
        assert !p.blank(false,true,"1","10",20300);
        assert !p.blank(true,true,"1","10",20400);
        assert !p.blank(true,true,"1","65535",99999999);
        assert !p.blank(true,true,"1","bad",99999999);
        assert !p.blank(true,true,"?","0",99999999);
        assert !p.blank(true,false,"1","0",99999999);
        assert p.blank(true,true,"1","0",99999999);
        System.out.println("Display policy passed");
    }
}

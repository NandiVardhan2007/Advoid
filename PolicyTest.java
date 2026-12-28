package dev.adavoid.web;
class PolicyTest {
    public static void main(String[] args) {
        assert Policy.block("m.youtube.com","/pagead/1");
        assert Policy.block("ADS.DOUBLECLICK.NET","/");
        assert Policy.block("googlesyndication.com","/");
        assert !Policy.block("notdoubleclick.net","/");
        assert !Policy.block("youtube.com.example.org","/pagead/");
        assert !Policy.block("m.youtube.com","/youtubei/v1/player");
        assert !Policy.block("rr.googlevideo.com","/videoplayback");
        System.out.println("7 network checks passed");
    }
}

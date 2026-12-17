package io.aster.skywarp;

/** Provides per-destination Wiki links instead of the generic Travel Scrolls index. */
public final class WikiLinks {
    private WikiLinks() {}

    public static String pageFor(Destination d) {
        return DestinationGuides.get(d).wikiUrl();
    }

    public static String buttonFor(Destination d) {
        String method = DestinationGuides.get(d).method();
        return method.contains("无需卷轴") || method.contains("访问解锁")
                || method.contains("活动期间") || method.contains("当前不可获取")
                ? "百科  ↗  查看地点原文" : "百科  ↗  查看卷轴原文";
    }
}

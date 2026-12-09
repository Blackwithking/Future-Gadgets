package com.futuregadgets.item;

/** 天气箱可插入的三张天气卡片；对应原版三种天气。 */
public enum WeatherKind {
    CLEAR("clear"),
    RAIN("rain"),
    THUNDER("thunder");

    private final String id;

    WeatherKind(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String itemTranslationKey() {
        return "item.futuregadgets.weather_card_" + id;
    }

    public String tooltipKey() {
        return "tooltip.futuregadgets.weather_card_" + id;
    }

    public String messageKey() {
        return "message.futuregadgets.weather_box_set_" + id;
    }
}

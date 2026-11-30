// ===== From Globals.java: MET Norway symbol_code -> [day icon, night icon] map, and month name resources
    public static final HashMap<String, Integer[]> weatherIcons = new HashMap<String, Integer[]>() { // from class: com.stario.launcher.Globals.3
        {
            put("clearsky", new Integer[]{Integer.valueOf(C1486R.drawable.ic_clear), Integer.valueOf(C1486R.drawable.ic_clear_night)});
            put("cloudy", new Integer[]{Integer.valueOf(C1486R.drawable.ic_cloudy)});
            put("fair", new Integer[]{Integer.valueOf(C1486R.drawable.ic_partly_cloudy), Integer.valueOf(C1486R.drawable.ic_partly_cloudy_night)});
            put("fog", new Integer[]{Integer.valueOf(C1486R.drawable.ic_fog)});
            Integer valueOf = Integer.valueOf(C1486R.drawable.ic_heavy_rain);
            put("heavyrain", new Integer[]{valueOf});
            Integer valueOf2 = Integer.valueOf(C1486R.drawable.ic_rain_thunderstorm);
            put("heavyrainandthunder", new Integer[]{valueOf2});
            Integer valueOf3 = Integer.valueOf(C1486R.drawable.ic_rain_sun);
            Integer valueOf4 = Integer.valueOf(C1486R.drawable.ic_rain_night);
            put("heavyrainshowers", new Integer[]{valueOf3, valueOf4});
            put("heavyrainshowersandthunder", new Integer[]{valueOf2});
            Integer valueOf5 = Integer.valueOf(C1486R.drawable.ic_sleet);
            put("heavysleet", new Integer[]{valueOf5});
            put("heavysleetandthunder", new Integer[]{valueOf2});
            put("heavysleetshowers", new Integer[]{valueOf});
            put("heavysleetshowersandthunder", new Integer[]{valueOf2});
            put("heavysnow", new Integer[]{Integer.valueOf(C1486R.drawable.ic_blowing_snow)});
            Integer valueOf6 = Integer.valueOf(C1486R.drawable.ic_snow);
            put("heavysnowandthunder", new Integer[]{valueOf6});
            put("heavysnowshowers", new Integer[]{valueOf6});
            Integer valueOf7 = Integer.valueOf(C1486R.drawable.ic_hail);
            put("heavysnowshowersandthunder", new Integer[]{valueOf7});
            Integer valueOf8 = Integer.valueOf(C1486R.drawable.ic_rain);
            put("lightrain", new Integer[]{valueOf8});
            put("lightrainandthunder", new Integer[]{valueOf2});
            put("lightrainshowers", new Integer[]{valueOf3, valueOf4});
            put("lightrainshowersandthunder", new Integer[]{Integer.valueOf(C1486R.drawable.ic_scattered_thunderstorm)});
            put("lightsleet", new Integer[]{valueOf5});
            put("lightsleetandthunder", new Integer[]{valueOf2});
            put("lightsleetshowers", new Integer[]{valueOf2});
            put("lightsnow", new Integer[]{valueOf6});
            put("lightsnowandthunder", new Integer[]{valueOf6});
            put("lightsnowshowers", new Integer[]{valueOf6});
            put("lightssleetshowersandthunder", new Integer[]{valueOf5});
            put("lightssnowshowersandthunder", new Integer[]{valueOf7});
            put("partlycloudy", new Integer[]{Integer.valueOf(C1486R.drawable.ic_cloudy_clear), Integer.valueOf(C1486R.drawable.ic_cloudy_clear_night)});
            put("rain", new Integer[]{valueOf8});
            put("rainandthunder", new Integer[]{Integer.valueOf(C1486R.drawable.ic_sever_thunderstorm)});
            put("rainshowers", new Integer[]{valueOf3, valueOf4});
            put("rainshowersandthunder", new Integer[]{valueOf2});
            put("sleet", new Integer[]{valueOf5});
            put("sleetandthunder", new Integer[]{valueOf5});
    ... (map continues; see Globals.java line 78-146 in the decompile)
    public static final int[] months = {C1486R.string.month_january, C1486R.string.month_february, C1486R.string.month_march, C1486R.string.month_april, C1486R.string.month_may, C1486R.string.month_june, C1486R.string.month_july, C1486R.string.month_august, C1486R.string.month_september, C1486R.string.month_october, C1486R.string.month_november, C1486R.string.month_december};

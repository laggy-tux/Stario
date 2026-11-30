// ===== Greeting + date + weather chip: extracted from HomeScreen.java (jadx). C1486R == R. Line numbers refer to the full decompiled file.
// ----- fields and view wiring (60-80)
    public BroadcastReceiver receiver;
    public SharedPreferences sharedPreferences;
    public ShortcutsAdapter shortcutsAdapter;
    public CustomRecyclerView shortcutsRecycler;
    private TextView weather;
    private ImageView weatherIcon;
    private TextView welcome;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        final ViewGroup viewGroup2 = (ViewGroup) layoutInflater.inflate(C1486R.layout.home_screen, viewGroup, false);
        this.sharedPreferences = viewGroup2.getContext().getSharedPreferences("AppSettings", 0);
        ((Activity) viewGroup2.getContext()).getWindowManager().getDefaultDisplay().getMetrics(new DisplayMetrics());
        this.home = (ConstraintLayout) viewGroup2.findViewById(C1486R.id.home);
        this.date = (TextView) viewGroup2.findViewById(C1486R.id.date);
        this.weather = (TextView) viewGroup2.findViewById(C1486R.id.weather);
        this.welcome = (TextView) viewGroup2.findViewById(C1486R.id.welcome);
        this.weatherIcon = (ImageView) viewGroup2.findViewById(C1486R.id.weather_icon);
        final Vibrator vibrator = (Vibrator) viewGroup2.getContext().getSystemService("vibrator");
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.stario.launcher.HomeScreen$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener

// ----- click handlers: date/greeting -> calendar, weather -> weather.com, long-press -> location picker (193-232)
    /* synthetic */ void m515lambda$onCreateView$0$comstariolauncherHomeScreen(Vibrator vibrator, View view) {
        try {
            Uri.Builder buildUpon = CalendarContract.CONTENT_URI.buildUpon();
            buildUpon.appendPath("time");
            ContentUris.appendId(buildUpon, Calendar.getInstance().getTimeInMillis());
            Intent data = new Intent("android.intent.action.VIEW").setData(buildUpon.build());
            data.setFlags(268435456);
            startActivity(data, ActivityOptions.makeClipRevealAnimation(view, 0, 0, view.getWidth(), view.getHeight()).toBundle());
            if (this.sharedPreferences.getBoolean("vibrations", true)) {
                vibrator.vibrate(VibrationEffect.createOneShot(1L, 255));
            }
        } catch (Exception unused) {
        }
    }

    /* renamed from: lambda$onCreateView$1$com-stario-launcher-HomeScreen, reason: not valid java name */
    /* synthetic */ void m516lambda$onCreateView$1$comstariolauncherHomeScreen(Vibrator vibrator, View view) {
        double[] dArr;
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            vibrator.vibrate(VibrationEffect.createOneShot(1L, 255));
        }
        if (!this.data.containsKey("location") || (dArr = (double[]) this.data.get("location")) == null) {
            return;
        }
        ActivityOptions makeScaleUpAnimation = ActivityOptions.makeScaleUpAnimation(view, 0, 0, view.getWidth(), view.getHeight());
        if (Build.VERSION.SDK_INT >= 33) {
            makeScaleUpAnimation.setSplashScreenStyle(1);
        }
        view.getContext().startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://weather.com/weather/today/l/" + dArr[0] + "," + dArr[1])), makeScaleUpAnimation.toBundle());
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            vibrator.vibrate(VibrationEffect.createOneShot(1L, 255));
        }
    }

    /* renamed from: lambda$onCreateView$2$com-stario-launcher-HomeScreen, reason: not valid java name */
    /* synthetic */ boolean m517lambda$onCreateView$2$comstariolauncherHomeScreen(Vibrator vibrator, View view) {
        if (this.sharedPreferences.getBoolean("vibrations", true)) {
            vibrator.vibrate(VibrationEffect.createOneShot(1L, 255));
        }
        startActivityForResult(new Intent(this.weather.getContext(), (Class<?>) LocationPickerActivity.class), LOCATION_REQUEST_CODE, ActivityOptions.makeSceneTransitionAnimation((Activity) this.weather.getContext(), new Pair[0]).toBundle());

// ----- location picker result (305-316)
    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == LOCATION_REQUEST_CODE && i2 == -1) {
            Bundle extras = intent.getExtras();
            if (extras.containsKey("lat") && extras.containsKey("lon")) {
                SharedPreferences.Editor edit = this.sharedPreferences.edit();
                edit.putString("latCoord", String.valueOf(extras.getDouble("lat")));
                edit.putString("lonCoord", String.valueOf(extras.getDouble("lon")));
                edit.apply();
                this.data.clear();
            }

// ----- onResume: greeting, date, background weather fetch, UI update (319-402)

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        Calendar calendar = Calendar.getInstance();
        final Resources resources = this.date.getContext().getResources();
        int i = calendar.get(5);
        int i2 = i % 10;
        int i3 = (i2 != 1 || i == 11) ? (i2 != 2 || i == 12) ? (i2 != 3 || i == 13) ? C1486R.string.number_suffix_th : C1486R.string.number_suffix_rd : C1486R.string.number_suffix_nd : C1486R.string.number_suffix_st;
        String language = Locale.getDefault().getLanguage();
        if (language.equals("ro") || language.equals("el") || language.equals("sk") || language.equals("fr") || language.equals("de") || language.equals("fi") || language.equals("it") || language.equals("lv") || language.equals("tr") || language.equals(SVGParser.XML_STYLESHEET_ATTR_ALTERNATE_NO) || language.equals("nl") || language.equals("hu")) {
            this.date.setText(i + " " + resources.getString(Globals.months[calendar.get(2)]));
        } else {
            this.date.setText(resources.getString(Globals.months[calendar.get(2)]) + " " + i + resources.getString(i3));
        }
        String string = resources.getString(C1486R.string.good_morning);
        if (12 <= calendar.get(11) && 18 >= calendar.get(11)) {
            string = resources.getString(C1486R.string.good_afternoon);
        } else if (18 <= calendar.get(11)) {
            string = resources.getString(C1486R.string.good_evening);
        }
        this.welcome.setText(string);
        new Thread(new Runnable() { // from class: com.stario.launcher.HomeScreen$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                HomeScreen.this.m523lambda$onResume$10$comstariolauncherHomeScreen(resources);
            }
        }).start();
        CustomRecyclerView customRecyclerView = this.shortcutsRecycler;
        if (customRecyclerView != null) {
            customRecyclerView.invalidate();
        }
        super.onResume();
    }

    /* renamed from: lambda$onResume$10$com-stario-launcher-HomeScreen, reason: not valid java name */
    /* synthetic */ void m523lambda$onResume$10$comstariolauncherHomeScreen(final Resources resources) {
        double[] locationInfo;
        try {
            long currentTimeMillis = System.currentTimeMillis();
            if (!this.data.containsKey("time") || !this.data.containsKey("ip") || !this.data.containsKey("location") || !this.data.containsKey("weatherData") || this.data.get("location") == null || this.data.get("weatherData") == null || currentTimeMillis - ((Long) this.data.get("time")).longValue() > 900000) {
                this.data.put("time", Long.valueOf(currentTimeMillis));
                if (this.sharedPreferences.contains("latCoord") && this.sharedPreferences.contains("lonCoord")) {
                    locationInfo = new double[]{Double.parseDouble(this.sharedPreferences.getString("latCoord", "0")), Double.parseDouble(this.sharedPreferences.getString("lonCoord", "0"))};
                } else {
                    String publicIPAddress = getPublicIPAddress(this.date.getContext());
                    locationInfo = getLocationInfo(publicIPAddress);
                    this.data.put("ip", publicIPAddress);
                }
                JSONObject weatherInfo = getWeatherInfo(locationInfo);
                this.data.put("location", locationInfo);
                this.data.put("weatherData", weatherInfo);
            }
            if (this.data.get("weatherData") != null) {
                JSONObject jSONObject = ((JSONObject) ((JSONObject) this.data.get("weatherData")).getJSONObject("properties").getJSONArray("timeseries").get(0)).getJSONObject("data");
                final double d = jSONObject.getJSONObject("instant").getJSONObject("details").getDouble("air_temperature");
                final String string = jSONObject.getJSONObject("next_1_hours").getJSONObject("summary").getString("symbol_code");
                ((Activity) this.weather.getContext()).runOnUiThread(new Runnable() { // from class: com.stario.launcher.HomeScreen$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeScreen.this.m524lambda$onResume$9$comstariolauncherHomeScreen(d, string, resources);
                    }
                });
            }
        } catch (Exception e) {
            Log.e("HomeScreen", "onResume: ", e);
        }
    }

    /* renamed from: lambda$onResume$9$com-stario-launcher-HomeScreen, reason: not valid java name */
    /* synthetic */ void m524lambda$onResume$9$comstariolauncherHomeScreen(double d, String str, Resources resources) {
        TextView textView = this.weather;
        StringBuilder sb = new StringBuilder();
        if (this.sharedPreferences.getBoolean("imperial", false)) {
            d = (d * 1.7999999523162842d) + 32.0d;
        }
        textView.setText(sb.append(Math.round(d)).append(this.sharedPreferences.getBoolean("imperial", false) ? "°F" : "°C").toString());
        ((View) this.weather.getParent()).setVisibility(0);
        if (this.weatherIcon != null) {
            if (str.length() > 0) {
                this.weatherIcon.setImageDrawable(resources.getDrawable(getIconForTimeOfDay(Globals.weatherIcons.get(str)), this.date.getContext().getTheme()));
                this.weatherIcon.setVisibility(0);
            } else {
                this.weatherIcon.setVisibility(8);
            }

// ----- helpers: icon by time of day, public IP, IP geolocation, MET Norway forecast (425-542)

    private int getIconForTimeOfDay(Integer[] numArr) {
        int i;
        if (numArr == null) {
            return C1486R.drawable.ic_clear;
        }
        if (numArr.length == 2 && ((i = Calendar.getInstance().get(11)) < 6 || i > 19)) {
            return numArr[1].intValue();
        }
        return numArr[0].intValue();
    }

    public void isDrawerEnabled(boolean z) {
        CustomCoordinatorLayout customCoordinatorLayout = this.coordinatorLayout;
        if (customCoordinatorLayout != null) {
            if (z) {
                customCoordinatorLayout.setProxyView(this.home);
            } else {
                customCoordinatorLayout.setProxyView(null);
            }
        }
    }

    public static String getPublicIPAddress(Context context) {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
        if (activeNetworkInfo == null || !activeNetworkInfo.isAvailable() || !activeNetworkInfo.isConnected()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("http://checkip.amazonaws.com/").openConnection();
            httpURLConnection.setRequestProperty("User-Agent", "Android-device");
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setRequestProperty("Content-type", "application/json");
            httpURLConnection.connect();
            if (httpURLConnection.getResponseCode() == 200) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new BufferedInputStream(httpURLConnection.getInputStream())));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    }
                    sb.append(readLine);
                }
            }
            httpURLConnection.disconnect();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static double[] getLocationInfo(String str) {
        if (str == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("http://ip-api.com/json/" + str).openConnection();
            httpURLConnection.setRequestProperty("User-Agent", "Android-device");
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setRequestProperty("Content-type", "application/json");
            httpURLConnection.connect();
            if (httpURLConnection.getResponseCode() == 200) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new BufferedInputStream(httpURLConnection.getInputStream())));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    }
                    sb.append(readLine);
                }
            }
            httpURLConnection.disconnect();
            JSONObject jSONObject = new JSONObject(sb.toString());
            return new double[]{jSONObject.getDouble("lat"), jSONObject.getDouble("lon")};
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JSONObject getWeatherInfo(double[] dArr) {
        if (dArr == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=" + dArr[0] + "&lon=" + dArr[1]).openConnection();
            httpURLConnection.setRequestProperty("User-Agent", "Android-device");
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setRequestMethod("GET");
            httpURLConnection.setRequestProperty("Content-type", "application/json");
            httpURLConnection.connect();
            if (httpURLConnection.getResponseCode() == 200) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new BufferedInputStream(httpURLConnection.getInputStream())));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    }
                    sb.append(readLine);
                }
            }
            httpURLConnection.disconnect();
            return new JSONObject(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

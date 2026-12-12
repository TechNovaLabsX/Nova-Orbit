package io.technovalabsx.novaorbit;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;
import android.view.Gravity;
import android.view.Window;
import java.util.Locale;
import io.technovalabsx.novaorbit.preview.R;

final class OrbitUi {
    static final String INTRO_SEEN = "notification_intro_seen_v1";
    private static final String LANGUAGE = "orbit_ui_language_v1";
    private final Activity activity;
    private AlertDialog intro;
    OrbitUi(Activity activity){this.activity=activity;}
    private SharedPreferences prefs(){return activity.getPreferences(Context.MODE_PRIVATE);}
    String language(){
        String saved=prefs().getString(LANGUAGE,"system");
        return "en".equals(saved)||"ta".equals(saved)?saved:"system";
    }
    void setLanguage(String choice){
        if("system".equals(choice)||"en".equals(choice)||"ta".equals(choice))
            prefs().edit().putString(LANGUAGE,choice).apply();
    }
    String text(int id){
        String choice=language();
        if("system".equals(choice))return activity.getString(id);
        Configuration local=new Configuration(activity.getResources().getConfiguration());
        local.setLocales(new LocaleList(Locale.forLanguageTag(choice)));
        return activity.createConfigurationContext(local).getString(id);
    }
    void showNotificationIntro(Runnable onEnable){
        if(Build.VERSION.SDK_INT<33||activity.isFinishing()||activity.isDestroyed()||intro!=null)return;
        if(prefs().getBoolean(INTRO_SEEN,false)||prefs().getBoolean("notification_asked",false)||
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)return;
        AlertDialog prompt=new AlertDialog.Builder(activity)
            .setTitle(text(R.string.orbit_notification_intro_title))
            .setMessage(text(R.string.orbit_notification_intro_body))
            .setNegativeButton(text(R.string.orbit_notification_skip),null)
            .setPositiveButton(text(R.string.orbit_notification_enable),(dialog,which)->onEnable.run()).create();
        prompt.setOnDismissListener(dialog->{if(intro==prompt)intro=null;});
        prompt.setCanceledOnTouchOutside(true);
        intro=prompt;
        Window window=prompt.getWindow();
        if(window!=null)window.setGravity(Gravity.CENTER);
        prompt.show();
        prefs().edit().putBoolean(INTRO_SEEN,true).apply();
    }
    void dismiss(){if(intro!=null)intro.dismiss();}
}

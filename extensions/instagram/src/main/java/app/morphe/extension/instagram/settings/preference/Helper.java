/*
    * Copyright (C) 2026 piko <https://github.com/crimera/piko>
    *
    * This file is part of piko.
    *
    * Any modifications, derivatives, or substantial rewrites of this file
    * must retain this copyright notice and the piko attribution
    * in the source code and version control history.
*/


package app.morphe.extension.instagram.settings.preference;

import android.content.Context;
import android.preference.Preference;

import app.morphe.extension.instagram.utils.SharedPref;
import app.morphe.extension.instagram.settings.preference.widgets.SwitchPref;
import app.morphe.extension.instagram.settings.preference.widgets.ListPref;
import app.morphe.extension.instagram.settings.preference.widgets.ButtonPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.constants.Strings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.Logger;


public class Helper {
    private final Context context;

    public Helper(Context context) {
        this.context = context;
    }

    public Preference switchPreference(String title, String summary, BooleanSetting setting) {
        SwitchPref preference = new SwitchPref(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setKey(setting.key);
        preference.setDefaultValue(setting.defaultValue);
        preference.setSingleLineTitle(false);
        return preference;
    }

    public Preference listPreference(String title, String summary, StringSetting setting) {
        ListPref preference = new ListPref(context);
        String key = setting.key;
        preference.setTitle(title);
        preference.setDialogTitle(title);
        preference.setSummary(summary);
        preference.setKey(key);
        preference.setDefaultValue(setting.defaultValue);
        preference.setSingleLineTitle(false);
        return preference;
    }

    public Preference buttonPreference(String title, String summary, String setting) {
        ButtonPref preference = new ButtonPref(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setKey(setting);
        preference.setSingleLineTitle(false);
        return preference;
    }


    public boolean setValue(Preference preference, Object newValue) {
        String key = preference.getKey();
        try {
            if (newValue != null) {
                String newValClass = newValue.getClass().getSimpleName();

                if (newValClass.equals("Boolean")) {
                    boolean newBooleanValue = (Boolean) newValue;
                    if (hidesAllNavigationButtons(key, newBooleanValue)) {
                        Utils.showToastShort(Strings.HIDE_NAVIGATION_KEEP_ONE);
                        return false;
                    }
                    SharedPref.setBooleanPerf(key, newBooleanValue);
                } else if (newValClass.equals("String")) {
                    SharedPref.setStringPref(key, (String) newValue);
                }
            }
            return true;

        } catch (Exception ex) {
            Utils.showToastShort(ex.toString());
            Logger.printException(() -> "Failed setting pref: ", ex);
        }
        return false;
    }

    private boolean hidesAllNavigationButtons(String changedKey, boolean newValue) {
        if (!newValue || !isNavigationButtonSetting(changedKey)) return false;

        return isNavigationButtonHidden(Settings.HIDE_NAVIGATION_FEED, changedKey, newValue)
                && isNavigationButtonHidden(Settings.HIDE_NAVIGATION_REELS, changedKey, newValue)
                && isNavigationButtonHidden(Settings.HIDE_NAVIGATION_DIRECT, changedKey, newValue)
                && isNavigationButtonHidden(Settings.HIDE_NAVIGATION_SEARCH, changedKey, newValue)
                && isNavigationButtonHidden(Settings.HIDE_NAVIGATION_CREATE, changedKey, newValue)
                && isNavigationButtonHidden(Settings.HIDE_NAVIGATION_PROFILE, changedKey, newValue);
    }

    private boolean isNavigationButtonHidden(BooleanSetting setting, String changedKey, boolean newValue) {
        return setting.key.equals(changedKey) ? newValue : SharedPref.getBooleanPerf(setting);
    }

    private boolean isNavigationButtonSetting(String key) {
        return Settings.HIDE_NAVIGATION_FEED.key.equals(key)
                || Settings.HIDE_NAVIGATION_REELS.key.equals(key)
                || Settings.HIDE_NAVIGATION_DIRECT.key.equals(key)
                || Settings.HIDE_NAVIGATION_SEARCH.key.equals(key)
                || Settings.HIDE_NAVIGATION_CREATE.key.equals(key)
                || Settings.HIDE_NAVIGATION_PROFILE.key.equals(key);
    }

}

package net.kdt.pojavlaunch;

import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.extra.ExtraConstants;
import net.kdt.pojavlaunch.extra.ExtraCore;
import net.kdt.pojavlaunch.lifecycle.ContextAwareDoneListener;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.tasks.AsyncMinecraftDownloader;
import net.kdt.pojavlaunch.tasks.AsyncVersionList;
import net.kdt.pojavlaunch.tasks.MinecraftDownloader;
import net.kdt.pojavlaunch.value.MinecraftAccount;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

public final class LamBridge {

    private LamBridge() {
    }

    public static void init() {
        new AsyncVersionList().getVersionList(
                versions -> ExtraCore.setValue(ExtraConstants.RELEASE_TABLE, versions), false);
    }

    /** Возвращает null, если запуск начался, иначе текст ошибки. */
    public static String launchSelected(BaseActivity activity) {
        if (ProgressLayout.hasProcesses()) {
            return "Сейчас идут фоновые задачи, подожди";
        }

        if (LauncherProfiles.mainProfileJson == null) {
            try {
                LauncherProfiles.load();
            } catch (Throwable ignored) {
            }
        }

        String selectedProfile = LauncherPreferences.DEFAULT_PREF
                .getString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, "");

        if (LauncherProfiles.mainProfileJson == null
                || !LauncherProfiles.mainProfileJson.profiles.containsKey(selectedProfile)) {
            return "Профиль не выбран. Создай его в Amethyst";
        }

        MinecraftProfile profile = LauncherProfiles.mainProfileJson.profiles.get(selectedProfile);
        if (profile == null || profile.lastVersionId == null
                || "Unknown".equals(profile.lastVersionId)) {
            return "В профиле не выбрана версия";
        }

        MinecraftAccount account;
        try {
            account = PojavProfile.getCurrentProfileContent(activity, null);
        } catch (Throwable t) {
            account = null;
        }
        if (account == null) {
            return "Нет выбранного аккаунта. Войди в Amethyst";
        }
        if (account.isDemo()) {
            return "Демо-аккаунт в этом тесте не поддерживается";
        }

        String normalizedVersionId =
                AsyncMinecraftDownloader.normalizeVersionId(profile.lastVersionId);
        JMinecraftVersionList.Version version =
                AsyncMinecraftDownloader.getListedVersion(normalizedVersionId);

        new MinecraftDownloader().start(
                activity,
                version,
                normalizedVersionId,
                new ContextAwareDoneListener(activity, normalizedVersionId)
        );
        return null;
    }
}

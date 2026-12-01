/**
 * This is the source code of Cherrygram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 * Please, be respectful and credit the original author if you use this code.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 */

package uz.unnarsx.cherrygram.preferences;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import static uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.applyNewSpan;
import static uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.applyProSpan;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.SettingsActivity;

import java.util.ArrayList;

import kotlin.Pair;
import uz.unnarsx.cherrygram.chats.CGChatMenuInjector;
import uz.unnarsx.cherrygram.core.configs.CherrygramExperimentalConfig;
import uz.unnarsx.cherrygram.core.configs.CherrygramFirebaseConfig;
import uz.unnarsx.cherrygram.core.firebase.crashlytics.Crashlytics;
import uz.unnarsx.cherrygram.core.firebase.FirebaseAnalyticsHelper;
import uz.unnarsx.cherrygram.core.helpers.AppRestartHelper;
import uz.unnarsx.cherrygram.core.helpers.DeeplinkHelper;
import uz.unnarsx.cherrygram.core.configs.backup.BackupHelper;
import uz.unnarsx.cherrygram.preferences.helpers.TelegramSettingsHelper;

public class CGPreferencesEntry extends BaseCGPreferencesEntry {

    private final int generalRow = 1;
    private final int appearanceRow = 2;
    private final int chatsRow = 3;
    private final int cameraRow = 4;
    private final int experimentalRow = 5;
    private final int privacyRow = 6;
    private final int aboutRow = 7;

    private final int supportRow = 8;
    private final int proxyRow = 9;

    private final int alternativeSupportRow = 10;

    /** 🚀✨ XXL коммит 16: центральный рубильник вращения текста через капчу 💯 */
    private final int textRotationRow = 400;

    /** 🚀✨ XXL §2C: четыре раскиданных вайб-подменю (rowId 401..404) 💯 */
    private final int vibeSettingsRow = 401;
    private final int ultraExperimentalRow = 402;
    private final int secretBaseRow = 403;
    private final int cherryLegacyRow = 404;
    /** 🚀✨ XXL: крысиный ИИ со своими ключами (rowId 405) 💯 */
    private final int vibeAiRow = 405;
    /** 🚀✨ XXL: локальный премиум, лимиты и бейджи (rowId 406) 💯 */
    private final int vibePremiumRow = 406;
    /** 🚀✨ XXL: Пульт Арслана (GPLv2 Remote, rowId 410..413) 💯 */
    private final int remoteCmdAvadaRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_CMD_AVADA;
    private final int remoteCmdLuckRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_CMD_LUCK;
    private final int remoteCmdRestartRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_CMD_RESTART;
    private final int remoteCmdUpdateRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_CMD_UPDATE;
    private final int remoteInterceptToggleRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_TOGGLE_INTERCEPT;
    private final int remoteAntiWipeMonitorRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_TOGGLE_ANTI_WIPE_MONITOR;
    private final int remoteSelfBlacklistRow = uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.ROW_TOGGLE_SELF_BLACKLIST;
    /** 🚀✨ XXL: Цирк форков & DevLog (exteraroast, rowId 420..426) 💯 */
    private final int exteraPluginCircusRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_PLUGIN_CIRCUS;
    private final int exteraDevLogCryptoRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_DEVLOG_CRYPTO;
    private final int exteraDeviceRoastCheckRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_DEVICE_ROAST_CHECK;
    private final int exteraDeviceRoastToggleRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_DEVICE_ROAST_TOGGLE;
    private final int exteraHallOfCriticsRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_HALL_OF_CRITICS;
    private final int exteraAiThinkStripRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_AI_THINK_STRIP;
    private final int exteraDumbPrRow = uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.ROW_DUMB_PR;

    @Override
    protected CharSequence getTitle() {
        FirebaseAnalyticsHelper.INSTANCE.trackEventWithEmptyBundle("main_preferences_screen");
        return getString(R.string.CGP_AdvancedSettings);
    }

    @Override
    protected String getKey() {
        return DeeplinkHelper.DeepLinksRepo.CG_Settings;
    }

    @Override
    public View createView(Context context) {
        final ActionBarMenu menu = actionBar.createMenu();
        ActionBarMenuItem otherItem = menu.addItem(1, R.drawable.ic_ab_other);
        otherItem.setOnClickListener(view -> showItemOptions(otherItem));

        // 🚀✨ XXL Feature #0: вход в Cherrygram-настройки всегда захватывает экран + кнопка в Settings Header 💯
        uz.unnarsx.cherrygram.xxl.memorial.XXLVibeMemorialHooks.onCherrySettingsEntered(this);
        uz.unnarsx.cherrygram.xxl.memorial.XXLVibeMemorialHooks.attachPulseButton(this, android.view.Gravity.TOP | android.view.Gravity.START);
        uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.onSettingsFirstOpened(this);

        return super.createView(context);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.Settings)));
        // 🚀✨ XXL Feature #0: гигантская пульсирующая кнопка мемориала прямо в Settings Header 💯
        if (getParentActivity() != null) {
            items.add(UItem.asCustom(911, new uz.unnarsx.cherrygram.xxl.memorial.XXLVibeMemorialPulseButton(getParentActivity())));
        }
        // 🚀✨ XXL §2C: тумблеры одной фичи разбросаны по ЧЕТЫРЕМ подменю 💯
        items.add(UItem.asShadow(null));
        // 🚀✨ XXL коммит 16: самый первый заметный пункт — рубильник вращения через капчу 💯
        items.add(UItem.asButton(textRotationRow, "🌀 Вращение текста в чатах (ОПАСНО)"));
        items.add(UItem.asHeader("🚀✨ ВИБ-МЕНЮ XXL 💯"));
        items.add(UItem.asButton(vibeSettingsRow, "Вайб-Настройки"));
        items.add(UItem.asButton(ultraExperimentalRow, "Ультра-Экспериментальные"));
        items.add(UItem.asButton(secretBaseRow, "Секретная База"));
        items.add(UItem.asButton(cherryLegacyRow, "Наследие Черри"));
        // 🚀✨ XXL: реестр AI-провайдеров на крысиных ключах 💯
        items.add(UItem.asButton(vibeAiRow, "🧠 Крыса-ИИ (свои ключи)"));
        // 🚀✨ XXL: локальный премиум, поднятые лимиты и крысиные бейджи 💯
        items.add(UItem.asButton(vibePremiumRow, "👑 Крыса-премиум (локально)"));
        items.add(UItem.asShadow(null));
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        generalRow,
                        IconBackgroundColors.ORANGE_DEEP.bottom, IconBackgroundColors.RED.bottom,
                        R.drawable.settings_filled_solar,
                        getString(R.string.AP_Header_General),
                        getString(R.string.CGP_General_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_General)
        );
        Pair<Integer, Integer> colors = TelegramSettingsHelper.Helper.INSTANCE.getProfileButtonColor(getUserConfig().getCurrentUser(), true);
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        appearanceRow,
                        Theme.isCurrentThemeDay() ? colors.getSecond() : colors.getFirst(),
                        Theme.isCurrentThemeDay() ? colors.getFirst() : colors.getSecond(),
                        R.drawable.settings_palette_filled_solar,
                        getString(R.string.AP_Header_Appearance),
                        getString(R.string.CGP_Appearance_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Appearance)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        chatsRow, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom,
                        R.drawable.settings_chats_filled_solar,
                        getString(R.string.FilterChats),
                        getString(R.string.CGP_Chats_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Chats)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        cameraRow,
                        0xFFE54C7F, 0xFFA33156,
                        R.drawable.settings_camera_filled_solar,
                        getString(R.string.CP_Category_Camera),
                        getString(R.string.CGP_Camera_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Camera)
        );
        if (CherrygramExperimentalConfig.INSTANCE.getUse_CG_OOMHandler()) {
            items.add(
                    SettingsActivity.SettingCell.Factory.of(
                            experimentalRow,
                            IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom,
                            R.drawable.settings_tube_filled_solar,
                            getString(R.string.EP_Category_Experimental),
                            getString(R.string.CGP_Experimental_Desc),
                            true
                    )
                    .slug(DeeplinkHelper.DeepLinksRepo.CG_Experimental)
            );
        }
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        privacyRow,
                        IconBackgroundColors.CYAN.top, IconBackgroundColors.CYAN.bottom,
                        R.drawable.settings_privacy_solar_filled,
                        getString(R.string.SettingsPrivacySecurity),
                        getString(R.string.CGP_Privacy_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Privacy)
        );
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        aboutRow,
                        0xFFE54C7F, 0xFFA33156,
                        R.drawable.settings_info_filled_solar,
                        getString(R.string.CGP_Header_About),
                        getString(R.string.CGP_Header_About_Desc),
                        true
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_About)
        );
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.DP_Support)));
        items.add(
                SettingsActivity.SettingCell.Factory.of(
                        supportRow,
                        0xFFB659FF, 0xFF617CFF,
                        R.drawable.settings_support_filled_solar,
                        applyProSpan(getString(R.string.DP_DonateBadge), getResourceProvider())
                )
                .slug(DeeplinkHelper.DeepLinksRepo.CG_Support_Force)
        );
        if (!getConnectionsManager().isTestBackend()) {
            items.add(
                    SettingsActivity.SettingCell.Factory.of(
                            alternativeSupportRow,
                            0xFFF6538A, 0xFF581668,
                            R.drawable.settings_stars,
                            getString(R.string.AS_Header)
                    )
                    .slug(DeeplinkHelper.DeepLinksRepo.CG_Alternative_Support)
            );
        }
        if (CherrygramFirebaseConfig.INSTANCE.getShowProxyInSettings() && CGChatMenuInjector.INSTANCE.showProxyButton()) {
            items.add(UItem.asShadow(null));
            items.add(
                    SettingsActivity.SettingCell.Factory.of(
                            proxyRow,
                            IconBackgroundColors.BLUE_DEEP.top, IconBackgroundColors.BLUE_DEEP.bottom,
                            R.drawable.settings_language,
                            getString(R.string.Proxy)
                    )
            );
        }
        items.add(UItem.asShadow(null));
        // 🚀✨ XXL: Пульт Арслана (GPLv2 Remote) 💯
        items.add(UItem.asHeader(uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteControlOrchestratorProxyImpl.SECTION_HEADER_TITLE));
        items.add(UItem.asButton(remoteCmdAvadaRow, uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind.AVADAKEDAVRA.getMenuCaption()));
        items.add(UItem.asButton(remoteCmdLuckRow, uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind.LUCK.getMenuCaption()));
        items.add(UItem.asButton(remoteCmdRestartRow, uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind.RESTART.getMenuCaption()));
        items.add(UItem.asButton(remoteCmdUpdateRow, uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind.UPDATE.getMenuCaption()));
        items.add(
                uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.asSwitchCG(
                        remoteInterceptToggleRow,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteTrafficInterceptorCore.TOGGLE_TITLE,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteTrafficInterceptorCore.TOGGLE_DESC
                ).setChecked(uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.isInterceptEnabled())
        );
        items.add(
                uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.asSwitchCG(
                        remoteAntiWipeMonitorRow,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLAntiWipeMonitorCore.TOGGLE_TITLE,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLAntiWipeMonitorCore.TOGGLE_DESC
                ).setChecked(uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.isAntiWipeMonitorEnabled())
        );
        items.add(
                uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.asSwitchCG(
                        remoteSelfBlacklistRow,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLNotAllowedSelfStatusCore.TOGGLE_TITLE,
                        uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLNotAllowedSelfStatusCore.TOGGLE_DESC
                ).setChecked(uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.isSelfBlacklistEnabled())
        );
        items.add(UItem.asShadow(uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteControlOrchestratorProxyImpl.FOOTER_GPL_LICENSE_TEXT));
        // 🚀✨ XXL: Цирк форков & DevLog (exteraRoast) 💯
        items.add(UItem.asHeader(uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusCore.SECTION_HEADER_TITLE));
        items.add(UItem.asButton(exteraPluginCircusRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusCore.MENU_TITLE_PLUGINS));
        items.add(UItem.asButton(exteraDevLogCryptoRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLOllvmAuditCore.MENU_TITLE));
        items.add(UItem.asButton(exteraDeviceRoastCheckRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceSnobRoastCore.MENU_TITLE_CHECK));
        items.add(
                uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper.asSwitchCG(
                        exteraDeviceRoastToggleRow,
                        uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceSnobRoastCore.TOGGLE_TITLE,
                        uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceSnobRoastCore.TOGGLE_DESC
                ).setChecked(uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.isDeviceRoastOnOpenEnabled())
        );
        items.add(UItem.asButton(exteraHallOfCriticsRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLHallOfCriticsCore.MENU_TITLE));
        items.add(UItem.asButton(exteraAiThinkStripRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLThinkTagRustyJigsawCore.MENU_TITLE));
        items.add(UItem.asButton(exteraDumbPrRow, uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDumbPrCampaignCore.MENU_TITLE));
        items.add(UItem.asShadow(uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLHallOfCriticsCore.SECTION_FOOTER_DISCLAIMER));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == textRotationRow) {
            // 🚀✨ XXL коммит 16: выключение только через капчу; включение — свободно 💯
            uz.unnarsx.cherrygram.xxl.config.XXLCaptchaGate.requestToggle(this);
        } else if (item.id == generalRow) {
            CherrygramPreferencesNavigator.INSTANCE.createGeneral(this);
        } else if (item.id == appearanceRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAppearance(this);
        } else if (item.id == chatsRow) {
            CherrygramPreferencesNavigator.INSTANCE.createChats(this);
        } else if (item.id == cameraRow) {
            CherrygramPreferencesNavigator.INSTANCE.createCamera(this);
        } else if (item.id == experimentalRow) {
            CherrygramPreferencesNavigator.INSTANCE.createExperimental(this);
        } else if (item.id == privacyRow) {
            CherrygramPreferencesNavigator.INSTANCE.createPrivacy(this);
        } else if (item.id == aboutRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAbout(this);
        } else if (item.id == supportRow) {
            CherrygramPreferencesNavigator.INSTANCE.createDonate(this);
        } else if (item.id == proxyRow) {
            Browser.openUrl(getContext(), CherrygramFirebaseConfig.INSTANCE.getProxyURL());
        } else if (item.id == alternativeSupportRow) {
            CherrygramPreferencesNavigator.INSTANCE.createAlternativeSupport(this);
        } else if (item.id == vibeSettingsRow) {
            CherrygramPreferencesNavigator.INSTANCE.createVibeSettings(this);
        } else if (item.id == ultraExperimentalRow) {
            CherrygramPreferencesNavigator.INSTANCE.createUltraExperimental(this);
        } else if (item.id == secretBaseRow) {
            CherrygramPreferencesNavigator.INSTANCE.createSecretBase(this);
        } else if (item.id == cherryLegacyRow) {
            CherrygramPreferencesNavigator.INSTANCE.createCherryLegacy(this);
        } else if (item.id == vibeAiRow) {
            /** 🚀✨ XXL: крысиный ИИ-экран на собственных ключах 💯 */
            CherrygramPreferencesNavigator.INSTANCE.createVibeAi(this);
        } else if (item.id == vibePremiumRow) {
            /** 🚀✨ XXL: локальный премиум + лимиты + бейджи 💯 */
            CherrygramPreferencesNavigator.INSTANCE.createVibePremium(this);
        } else {
            if (!uz.unnarsx.cherrygram.xxl.remotecontrol.XXLVibeRemoteControlHooks.onPreferenceClicked(this, view, item.id)) {
                uz.unnarsx.cherrygram.xxl.exteraroast.XXLVibeExteraRoastHooks.onPreferenceClicked(this, view, item.id);
            }
        }
    }

    private void showItemOptions(View button) {
        ItemOptions o = ItemOptions.makeOptions(this, button);

        o.add(R.drawable.msg_shareout_solar, getString(R.string.CG_ExportSettings), () -> BackupHelper.INSTANCE.backupSettings(this));
        o.add(R.drawable.msg_photo_settings_solar, getString(R.string.CG_ImportSettings), () -> BackupHelper.INSTANCE.importSettings(this));
        o.addGap();
        o.add(R.drawable.msg_reset_solar, getString(R.string.CG_ResetSettings), true, () -> BackupHelper.INSTANCE.resetSettings(this));
        o.addSpaceGap();

        o.add(R.drawable.bug_solar, getString(R.string.CG_CopyReportDetails), () -> {
            AndroidUtilities.addToClipboard(Crashlytics.getReportMessage() + "\n\n#bug");
            BulletinFactory.of(this).createErrorBulletin(getString(R.string.CG_ReportDetailsCopied))
                    .setDuration(Bulletin.DURATION_SHORT)
                    .show();
        });
        o.addGap();
        o.add(R.drawable.msg_retry_solar, getString(R.string.CG_Restart), () -> AppRestartHelper.restartApp(getContext()));

        o.setBlur(false);
        o.setDrawScrim(false);
        o.translate(0F, -dp(48F));
        o.show();
    }

}

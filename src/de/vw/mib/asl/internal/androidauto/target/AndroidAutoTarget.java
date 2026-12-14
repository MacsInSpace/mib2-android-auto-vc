/*
 * Decompiled with CFR 0.152.
 */
package de.vw.mib.asl.internal.androidauto.target;

import de.adi961.miblogger.MIBLogger;
import de.macsinspace.vcaa.CarPlayNowPlaying;
import de.macsinspace.vcaa.Variant;
import de.vw.mib.asl.api.androidauto.ASLAndroidAutoFactory;
import de.vw.mib.asl.api.exboxm.ASLExboxmFactory;
import de.vw.mib.asl.api.exboxm.guidance.ExboxGuidanceManager;
import de.vw.mib.asl.api.navbap.ASLNavBAPFactory;
import de.vw.mib.asl.api.navigation.ASLNavigationFactory;
import de.vw.mib.asl.api.navigation.ASLNavigationServices;
import de.vw.mib.asl.framework.api.displaymanagement.ASLDisplaymanagementFactory;
import de.vw.mib.asl.framework.api.displaymanagement.displayable.DisplayableService;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxy;
import de.vw.mib.asl.framework.api.dsiproxy.DSIProxyFactory;
import de.vw.mib.asl.framework.api.dsiproxy.DSIServiceStateListener;
import de.vw.mib.asl.framework.internal.framework.AbstractASLTarget;
import de.vw.mib.asl.framework.internal.framework.ServiceManager;
import de.vw.mib.asl.framework.internal.framework.dsi.util.RuntimeGeneratedConstants;
import de.vw.mib.asl.internal.androidauto.api.impl.ASLAndroidAutoExBoxServiceImpl;
import de.vw.mib.asl.internal.androidauto.api.impl.ExboxGuidanceListenerImpl;
import de.vw.mib.asl.internal.media.clients.player.TrackInfo;
import de.vw.mib.genericevents.EventGeneric;
import de.vw.mib.genericevents.GenericEvents;
import de.vw.mib.log4mib.LogMessage;
import de.vw.mib.threads.AsyncServiceFactory;
import de.vw.mib.util.Util;
import generated.de.vw.mib.asl.internal.ListManager;
import generated.de.vw.mib.asl.internal.avdc.audio.bap.mediabrowser.transformer.AVDCAudioBapMediaBrowserActiveTrackInfoCollector;
import generated.de.vw.mib.asl.internal.avdc.audio.transformer.AVDCAudioCurrentTrackInfoCollector;
import org.dsi.ifc.androidauto2.*;
import org.dsi.ifc.base.DSIListener;
import org.dsi.ifc.global.ResourceLocator;
import org.osgi.framework.ServiceReference;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class AndroidAutoTarget
        extends AbstractASLTarget
        implements DSIServiceStateListener {
    private TimerHandler timerHandler;
    private ASLHandler aslHandler;
    private ASLEventHandler aslEventHandler;
    private DSIHandler dsihandler;
    private AudioHandler audioHandler;
    private AndroidAutoGlobalProperties properties;
    private StartupHandler startupHandler;
    private NavigationListener navigationListener;
    private RequestHandler requestHandler;
    private SpeechHandler speechHandler;
    private KeyHandler keyHandler;
    private PopupHandler popupHandler;
    private DisplayableListener displayableListener;
    private ASLNavigationServices navServices;
    private ExboxGuidanceListenerImpl exboxGuidanceListenerImpl;
    private DisplayableService dispService;
    private DSIAndroidAuto2 dsiAndroidAuto2;
    private DSIListener dsiAndroidAuto2Listener;
    private boolean targetStarted = false;
    boolean dsiSmartPhoneIntegrationAvailable = false;
    private /*final*/ String _classname = "AndroidAutoTarget";
    private ASLAndroidAutoExBoxServiceImpl apiImpl;
    private NavigationHandler navigationHandler;
    // Set when registration reset the nav focus to native rather than the phone asking for it
    private boolean navFocusResetByRegistration = false;
    private AVDCAudioCurrentTrackInfoCollector avdcAudioCurrentTrackInfoCollector = new AVDCAudioCurrentTrackInfoCollector();

    /*final*/ int[] OBSERVED_EVENTS = new int[]{
            6100005,
            6100006,
            6100016,
            6100017,
            6100025,
            4000045,
            4000015,
            4000024,
            4000021,
            4000007,
            4300038,
    };
    /*final*/ int[] DSI_ANDROIDAUTO2_ATTR = new int[]{ 1, 6, 2 , 3, 4 , 5 , 7 , 8 };
    static /* synthetic */ Class class$org$dsi$ifc$androidauto2$DSIAndroidAuto2;
    static /* synthetic */ Class class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener;
    static /* synthetic */ Class class$de$vw$mib$threads$AsyncServiceFactory;
    static /* synthetic */ Class class$de$vw$mib$popup$PopupInformationHandler;

    private int albumCounter = 0;
    // The last track (title, artist, album) and when its cover came in, so a
    // cover is only cleared on a real track change (mib-cluster-map #69).
    private String lastTrackKey = null;
    private long lastCoverMs = 0;
    private static final long COVER_KEEP_MS = 3000;

    public AndroidAutoTarget(GenericEvents genericEvents, int n, String string) {
        super(genericEvents, n, string);
        MIBLogger.getInstance().trace("Target AndroidAuto - Initialising Target AndroidAuto (1)");

        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - Initialising Target AndroidAuto (1)!");
        }
        this.initHandler();
    }

    public AndroidAutoTarget(GenericEvents genericEvents, String string) {
        super(genericEvents, string);
        MIBLogger.getInstance().trace("Target AndroidAuto - Initialising Target AndroidAuto (2)!");

        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - Initialising Target AndroidAuto (2)!");
        }
        this.initHandler();
    }

    public AndroidAutoTarget(GenericEvents genericEvents, int n) {
        super(genericEvents, n);
        MIBLogger.getInstance().trace("Target AndroidAuto - Initialising Target AndroidAuto (3)!");


        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - Initialising Target AndroidAuto (3)!");
        }
        this.initHandler();
    }

    private void initHandler() {
        if (this.isTraceEnabled()) {
            this.trace("AndroidAutoTarget::initHandler()");
        }
        this.properties = new AndroidAutoGlobalProperties();
        this.startupHandler = new StartupHandler(this);
        this.audioHandler = new AudioHandler(this, this.properties, this.startupHandler);
        this.speechHandler = new SpeechHandler(this, ServiceManager.bundleContext, this.properties, this.startupHandler, this.audioHandler);
        this.requestHandler = new RequestHandler(this, this.properties, this.startupHandler, this.audioHandler, this.speechHandler);
        this.dsihandler = new DSIHandler(this, this.audioHandler, this.requestHandler);
        this.aslHandler = new ASLHandler(this, this.properties, this.startupHandler, this.audioHandler, this.speechHandler);
        this.aslEventHandler = new ASLEventHandler(this, this.audioHandler, this.aslHandler);
        this.popupHandler = new PopupHandler(this);
        this.displayableListener = new DisplayableListener(this, this.properties, this.startupHandler);
        this.keyHandler = new KeyHandler(this, this.properties, this.startupHandler, this.speechHandler);
        this.navigationListener = new NavigationListener(this, this.properties, this.startupHandler);
        this.timerHandler = new TimerHandler(this, this.audioHandler, this.requestHandler);
        ExboxGuidanceManager exboxGuidanceManager = ASLExboxmFactory.getExboxmApi().getExboxGuidanceManager();
        this.exboxGuidanceListenerImpl = new ExboxGuidanceListenerImpl(this.navigationListener, exboxGuidanceManager);
        this.navigationHandler = new NavigationHandler();
        this.requestHandler.initNavigationListener(this.navigationListener);
        this.aslHandler.initNavigationListener(this.navigationListener);
        this.audioHandler.initTimerHandler(this.timerHandler);
        this.requestHandler.initTimerHandler(this.timerHandler);
        this.aslHandler.initTimerHandler(this.timerHandler);
        this.requestHandler.initExBoxNavServices(this.exboxGuidanceListenerImpl);

        MIBLogger.getInstance().info("VCAndroidAuto mod available (MacsInSpace fork 0.1.5-beta7"
                + (Variant.MUSIC_ONLY ? ", music only)" : ")"));
    }


    // @Override
    public void gotEvent(EventGeneric eventGeneric) {
        if (this.aslEventHandler == null) {
            if (this.isTraceEnabled()) {
                this.warn("Target AndroidAuto - got an event! target is not fully startet yet - event will be ignored");
            }
        } else {
            if (this.isTraceEnabled()) {
                this.trace("Target AndroidAuto - got an event! target is set, call event handling");
            }
            this.aslEventHandler.handleEvent(eventGeneric);
        }
    }

    public void initializeDSI() {
        MIBLogger.getInstance().trace("initializeDSI()");
        if (this.isTraceEnabled()) {
            this.trace().append("AndroidAutoTarget").append(".initializeDSI()").log();
        }
        DSIProxy object = DSIProxyFactory.getDSIProxyAPI().getDSIProxy();
        this.dsiAndroidAuto2 = (DSIAndroidAuto2) object.getService(this, class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2);
        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - createDSIListenerMethodAdapter! ");
        }
        this.dsiAndroidAuto2Listener = object.getAdapterFactory().createDSIListenerMethodAdapter(this, class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2Listener")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener);
        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - createDSIListenerMethodAdapter finished!");
        }
        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - Listener is set, now add response listener!");
        }
        object.addResponseListener(this, class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2Listener")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener, this.dsiAndroidAuto2Listener);
        if (this.isTraceEnabled()) {
            this.trace("Target AndroidAuto - service set, now set notification!");
        }
        this.dsiAndroidAuto2.setNotification(this.DSI_ANDROIDAUTO2_ATTR, this.dsiAndroidAuto2Listener);

        MIBLogger.getInstance().recheckConfig();
        if (Variant.MUSIC_ONLY) {
            // Navigation stays with the stock code: no focus reset, no turn data.
            MIBLogger.getInstance().info("DSI registered (music only, nav focus left to stock)");
            return;
        }
        this.navigationHandler.clearBeforeNativeFocus();
        this.dsihandler.handleDsiAndroidAuto2NavFocusRequestNotification(Constants.NAVFOCUS_NATIVE, 1);
        this.navigationHandler.navigationFocus(Constants.NAVFOCUS_NATIVE);
        this.navFocusResetByRegistration = true;
        MIBLogger.getInstance().info("DSI registered, nav focus reset to native");
    }

    // After sleep the DSI registers again and the focus reset above makes the
    // car think Android Auto has no route, while the phone keeps navigating and
    // does not ask for focus again. Turn data proves it is navigating.
    private void restoreProjectedFocusIfReset() {
        if (!this.navFocusResetByRegistration) {
            return;
        }
        this.navFocusResetByRegistration = false;
        MIBLogger.getInstance().info("turn data after a focus reset, restoring projected nav focus");
        this.dsihandler.handleDsiAndroidAuto2NavFocusRequestNotification(Constants.NAVFOCUS_PROJECTED, 1);
        this.navigationHandler.navigationFocus(Constants.NAVFOCUS_PROJECTED);
    }

    private void deInitializeDSI() {
        if (this.dsiAndroidAuto2Listener != null) {
            DSIProxyFactory.getDSIProxyAPI().getDSIProxy().removeResponseListener(this, class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2Listener")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2Listener, this.dsiAndroidAuto2Listener);
        }
        this.dsiAndroidAuto2Listener = null;
    }

    public DSIAndroidAuto2 getDSIAndroidAuto2() {
        if (!this.startupHandler.isDSI2Registered()) {
            this.warn().append("AndroidAutoTarget").append(".getDSIAndroidAuto2() Invalid DSI instance").log();
        }
        return this.dsiAndroidAuto2;
    }

    public void startup() {
        MIBLogger.getInstance().trace("startup()");
        if (this.isTraceEnabled()) {
            this.trace().append("AndroidAutoTarget").append(".startup()").log();
        }
        DSIProxyFactory.getDSIProxyAPI().getDSIProxy().addServiceStateListener(class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2, this);
        this.addObservers(this.OBSERVED_EVENTS);
        this.targetStarted = true;
        ServiceReference[] serviceReferenceArray = ServiceManager.bundleContext.getServiceReferences((class$de$vw$mib$threads$AsyncServiceFactory == null ? (class$de$vw$mib$threads$AsyncServiceFactory = AndroidAutoTarget.class$("de.vw.mib.threads.AsyncServiceFactory")) : class$de$vw$mib$threads$AsyncServiceFactory).getName(), "(MIBThreadId=3)");
        AsyncServiceFactory asyncServiceFactory = (AsyncServiceFactory) ServiceManager.bundleContext.getService(serviceReferenceArray[0]);
        ServiceManager.bundleContext.registerService((class$de$vw$mib$popup$PopupInformationHandler == null ? (class$de$vw$mib$popup$PopupInformationHandler = AndroidAutoTarget.class$("de.vw.mib.popup.PopupInformationHandler")) : class$de$vw$mib$popup$PopupInformationHandler).getName(), asyncServiceFactory.create(this.popupHandler, new Class[]{class$de$vw$mib$popup$PopupInformationHandler == null ? (class$de$vw$mib$popup$PopupInformationHandler = AndroidAutoTarget.class$("de.vw.mib.popup.PopupInformationHandler")) : class$de$vw$mib$popup$PopupInformationHandler}), null);
        if (this.exboxGuidanceListenerImpl != null) {
            this.exboxGuidanceListenerImpl.startup();
        }
        CarPlayNowPlaying.start(this);
    }

    public void shutdown() {
        MIBLogger.getInstance().trace("shutdown()");

        if (this.isTraceEnabled()) {
            this.trace().append("AndroidAutoTarget").append(".shutdown()").log();
        }
        if (this.targetStarted) {
            DSIProxyFactory.getDSIProxyAPI().getDSIProxy().removeServiceStateListener(class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 == null ? (class$org$dsi$ifc$androidauto2$DSIAndroidAuto2 = AndroidAutoTarget.class$("org.dsi.ifc.androidauto2.DSIAndroidAuto2")) : class$org$dsi$ifc$androidauto2$DSIAndroidAuto2, this);
            this.removeObservers(this.OBSERVED_EVENTS);
            this.deInitializeDSI();
            this.targetStarted = false;
        }
        if (this.exboxGuidanceListenerImpl != null) {
            this.exboxGuidanceListenerImpl.shutdown();
        }
        CarPlayNowPlaying.stop();
    }

    // @Override
    public int getClassifier() {
        return 8388678;
    }

    // @Override
    public int getSubClassifier() {
        return 1;
    }

    // @Override
    public int getDefaultTargetId() {
        return 1590002;
    }


    // @Override
    public void registered(String string, int n) {
        MIBLogger.getInstance().trace("registered()" );
        String string2 = string.intern();
        if (this.isTraceEnabled()) {
            LogMessage logMessage = this.trace();
            logMessage.append("AndroidAutoTarget").append(".registered(").append(Util.isNullOrEmpty(string2) ? "<null>" : string).append(", ").append(n).append(")").log();
        }
        if (string2.equals(RuntimeGeneratedConstants.SERVICE_TS_NS[2])) {
            this.initializeDSI();
            this.audioHandler.registerTargetToEntertainmentManager();
            this.startupHandler.setDSI2Registered(true);
            this.navServices = ASLNavigationFactory.getNavigationApi().getASLNavigationServices(this.navigationListener);
            this.navigationListener.initNavServices(this.navServices);
            this.apiImpl = (ASLAndroidAutoExBoxServiceImpl) ASLAndroidAutoFactory.getAndroidAutoApi().getExBoxService();
            this.apiImpl.setTarget(this);
        }
        if (this.isTraceEnabled()) {
            this.trace(new StringBuffer().append("==> startuphandler.isDSI2Registered() = ").append(this.startupHandler.isDSI2Registered()).toString());
        }
        this.dispService = ASLDisplaymanagementFactory.getDisplaymanagementApi().getDisplayableService();
        this.trace(new StringBuffer().append("dispService           = ").append(this.dispService).toString());
        this.trace(new StringBuffer().append("displayableListener   = ").append(this.displayableListener).toString());
        if (this.dispService != null) {
            this.trace("TargetAndroidAutoDSI#dispService.addListener( displayableListener );");
            this.dispService.addListener(this.displayableListener);
        }
    }

    // @Override
    public void unregistered(String string, int n) {
        String string2 = string.intern();
        if (this.isTraceEnabled()) {
            LogMessage logMessage = this.trace();
            logMessage.append("AndroidAutoTarget").append(".unregistered(").append(Util.isNullOrEmpty(string2) ? "<null>" : string).append(", ").append(n).append(")").log();
        }
        if (string2.equals(RuntimeGeneratedConstants.SERVICE_TS_NS[2])) {
            MIBLogger.getInstance().info("DSI unregistered");
            this.deInitializeDSI();
            this.startupHandler.setDSI2Registered(false);
        }
        if (this.dispService != null) {
            this.trace("TargetAndroidAutoDSI#dispService.removeListener( displayableListener );");
            this.dispService.removeListener(this.displayableListener);
        }
    }

    public RequestHandler getRequestHandler() {
        return this.requestHandler;
    }

    public void dsiAndroidAuto2VideoFocusRequestNotification(int n, int n2) {
        MIBLogger.getInstance().trace("n:" + n + " n2: "+ n2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#videoFocusRequestNotification called");
        }
        this.dsihandler.handleDsiAndroidAuto2VideoFocusRequestNotification(n, n2);
    }

    public void dsiAndroidAuto2VideoAvailable(boolean bl, int n) {
        MIBLogger.getInstance().trace("n:" + n + " bl: " + bl);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#videoAvailable called");
        }
        this.dsihandler.handleDsiAndroidAuto2VideoAvailable(bl, n);
    }

    public void dsiAndroidAuto2AudioFocusRequestNotification(int n, int n2) {
        MIBLogger.getInstance().trace("n:" + n + " n2: "+ n2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#audioFocusRequestNotification called");
        }
        this.dsihandler.handleDsiAndroidAuto2AudioFocusRequestNotification(n, n2);
    }

    public void dsiAndroidAuto2AudioAvailable(int n, boolean bl, int n2) {
        MIBLogger.getInstance().trace("n:" + n + " bl: " + bl + " n2: "+ n2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#audioAvailable called");
        }
        this.dsihandler.handleDsiAndroidAuto2AudioAvailable(n, bl, n2);
    }

    public void dsiAndroidAuto2VoiceSessionNotification(int n, int n2) {
        MIBLogger.getInstance().trace("n:" + n + " n2: "+ n2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#voiceSessionNotification called");
        }
        this.dsihandler.handleDsiAndroidAuto2VoiceSessionNotification(n, n2);
    }

    public void dsiAndroidAuto2MicrophoneRequestNotification(int n, int n2) {
        MIBLogger.getInstance().trace("n:" + n + " n2: "+ n2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#microphoneRequestNotification called");
        }
        this.dsihandler.handleDsiAndroidAuto2MicrophoneRequestNotification(n, n2);
    }

    public void dsiAndroidAuto2NavFocusRequestNotification(int focus, int valid) {
        MIBLogger.getInstance().trace("focus:" + focus + " n2: "+ valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#navFocusRequestNotification called");
        }
        if (valid == 1 && !Variant.MUSIC_ONLY && focus == Constants.NAVFOCUS_NATIVE) {
            this.navigationHandler.clearBeforeNativeFocus();
        }
        this.dsihandler.handleDsiAndroidAuto2NavFocusRequestNotification(focus, valid);

        if (valid == 1 && !Variant.MUSIC_ONLY) {
            this.navFocusResetByRegistration = false;
            MIBLogger.getInstance().info("nav focus from phone: " + focus);
            this.navigationHandler.navigationFocus(focus);
        }
    }

    public void dsiAndroidAuto2UpdateCallState(CallState[] callStateArray, int n) {
        MIBLogger.getInstance().trace("n:" + n + " callStateArray.length: " + callStateArray.length);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateCallState called");
        }
    }

    public void dsiAndroidAuto2UpdateTelephonyState(TelephonyState telephonyState, int n) {
        MIBLogger.getInstance().trace("n:" + n + " telephonyState: " + telephonyState);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateTelephonyState called");
        }
    }

    public void dsiAndroidAuto2UpdateNowPlayingData(TrackData trackData, int valid) {
        MIBLogger.getInstance().debug("trackData: " + trackData + " valid: " + valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateNowPlayingData called");
        }

        if (valid != 1) return;

        // The cover is cleared only when the track really changes, and not
        // when its cover came in just before the track data (the phone can
        // send them in either order). Clearing it on a repeat of the same
        // track, or after the new cover, left the cockpit with no cover
        // while the head unit showed one (mib-cluster-map #69).
        String key = trackData.title + "\u0001" + trackData.artist + "\u0001" + trackData.album;
        boolean changed = !key.equals(lastTrackKey);
        lastTrackKey = key;
        long sinceCover = System.currentTimeMillis() - lastCoverMs;

        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__title= trackData.title;
        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__album = trackData.album;
        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__artist = trackData.artist;
        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__total_time = trackData.duration;
        if (changed) {
            if (lastCoverMs > 0 && sinceCover >= 0 && sinceCover < COVER_KEEP_MS) {
                MIBLogger.getInstance().info("cover: new track, cover kept (it came " + sinceCover + " ms before the track)");
            } else {
                TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__is_cover_available = false;
                MIBLogger.getInstance().info("cover: new track, waiting for its cover");
            }
        }
        TrackInfo.CURRENT_TRACK_INFO.updateList(TrackInfo.mMetaInfos);
    }

    public void dsiAndroidAuto2UpdatePlaybackState(PlaybackInfo playbackInfo, int valid) {
        MIBLogger.getInstance().trace("playbackInfo: " + playbackInfo + " valid: " + valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updatePlaybackState called");
        }
    }

    public void dsiAndroidAuto2UpdatePlayposition(int timePosition, int valid) {
        MIBLogger.getInstance().trace("timePosition:" + timePosition + " valid: " + valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateServiceStatus called");
        }
    }

    public void dsiAndroidAuto2UpdateCoverArtUrl(ResourceLocator resourceLocator, int n) {
        MIBLogger.getInstance().debug("resourceLocator: " + resourceLocator + " n: " + n);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateCoverArtUrl called");
        }

        if(n != 1) return;

        albumCounter++;

        ResourceLocator cover = copyToIcab(resourceLocator);
        if (cover == null) return;
        lastCoverMs = System.currentTimeMillis();
        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__cover = cover;
        TrackInfo.mMetaInfos[0].avdc_audio_current_track_info__is_cover_available = true;
        TrackInfo.CURRENT_TRACK_INFO.updateList(TrackInfo.mMetaInfos);

        AVDCAudioBapMediaBrowserActiveTrackInfoCollector[] mActiveTrackInfo = (AVDCAudioBapMediaBrowserActiveTrackInfoCollector[])ListManager.getGenericASLList(810015).getDSIObjects();
        mActiveTrackInfo[0].avdc_audio_bap_mediabrowser_entry_id = albumCounter;
        mActiveTrackInfo[0].avdc_audio_bap_mediabrowser_abs_pos = albumCounter;
        ListManager.getGenericASLList(810015).updateList(mActiveTrackInfo);
    }

    // Each cover gets its own file name (two names in turn). The cockpit's
    // picture server only sends a cover again when its path changes, so with
    // one fixed name a new track could keep the old cover or none
    // (mib-cluster-map #69). The file is written whole under a temporary name
    // first, so the cockpit never reads half a picture.
    private ResourceLocator copyToIcab(ResourceLocator input) {
        if (input == null || input.url == null) return null;
        String path = "/var/app/icab/tmp/0_gal_" + (albumCounter % 2 == 0 ? "a" : "b") + ".png";
        File tmp = new File(path + ".part");
        File dst = new File(path);
        FileInputStream fis = null;
        FileOutputStream fos = null;
        int total = 0;
        boolean ok = false;
        try {
            fis = new FileInputStream(input.url);
            fos = new FileOutputStream(tmp);
            byte[] buffer = new byte[8192];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
                total += length;
            }
            ok = total > 0;
        } catch (IOException e) {
            MIBLogger.getInstance().info("cover: copy failed " + e);
        } finally {
            try { if (fis != null) fis.close(); } catch (IOException e) { }
            try { if (fos != null) fos.close(); } catch (IOException e) { ok = false; }
        }
        if (ok) {
            dst.delete();
            ok = tmp.renameTo(dst);
        }
        if (!ok) {
            tmp.delete();
            MIBLogger.getInstance().info("cover: not used (" + total + " bytes from " + input.url + ")");
            return null;
        }
        MIBLogger.getInstance().info("cover: " + total + " bytes, sent as " + path);
        return new ResourceLocator(path);
    }


    public void dsiAndroidAuto2UpdateNavigationNextTurnEvent(String road, int turnSide, int event, int turnAngle, int turnNumber, int valid) {
        MIBLogger.getInstance().debug(" road: " + road + " turnSide: " + turnSide + " event: " + event + " turnAngle: " + turnAngle + " turnNumber: " + turnNumber + " valid: " + valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateNavigationNextTurnEvent called");
        }

        if (valid == 1 && !Variant.MUSIC_ONLY) {
            this.restoreProjectedFocusIfReset();
            this.navigationHandler.handleNextTurnEvent(road, turnSide, event, turnAngle, turnNumber);
        }
    }

    public void dsiAndroidAuto2UpdateNavigationNextTurnDistance(int distanceMeters, int timeSeconds, int valid) {
        MIBLogger.getInstance().trace(" distanceMeters: " + distanceMeters + " timeSeconds: " + timeSeconds + " valid: " + valid);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#updateNavigationNextTurnDistance called");
        }

        if (valid == 1 && !Variant.MUSIC_ONLY) {
            this.restoreProjectedFocusIfReset();
            this.navigationHandler.handleUpdateNextTurnDistanceEvent(distanceMeters, timeSeconds);
        }
    }

    public void dsiAndroidAuto2SetExternalDestination(double d2, double d3, String string, String string2) {
        MIBLogger.getInstance().info(" d2: " + d2 + " d3: " + d3 + " string: " + string + " string2: " + string2);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#setExternalDestination called");
        }
    }

    public void dsiAndroidAuto2BluetoothPairingRequest(String string, int n) {
        MIBLogger.getInstance().trace(" string: " + string + " n: " + n);
        if (this.isTraceEnabled()) {
            this.trace("TargetAndroidAuto2DSI#bluetoothPairingRequest called");
        }
    }

    static /* synthetic */ Class class$(String string) {
        try {
            return Class.forName(string);
        } catch (ClassNotFoundException classNotFoundException) {
            try {
                throw new NoClassDefFoundError().initCause(classNotFoundException);
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        }
    }
}


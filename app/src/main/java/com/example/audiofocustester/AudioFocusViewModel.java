package com.example.audiofocustester;

import android.app.Application;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class AudioFocusViewModel extends AndroidViewModel {
    
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;
    private MutableLiveData<String> focusState = new MutableLiveData<>();
    private MutableLiveData<Boolean> hasFocus = new MutableLiveData<>();
    
    // AudioFocus related constants
    public static final int CONTENT_TYPE_MUSIC = AudioAttributes.CONTENT_TYPE_MUSIC;
    public static final int CONTENT_TYPE_SPEECH = AudioAttributes.CONTENT_TYPE_SPEECH;
    
    public static final int AUDIOFOCUS_GAIN = AudioManager.AUDIOFOCUS_GAIN;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE;
    
    public AudioFocusViewModel(@NonNull Application application) {
        super(application);
        audioManager = (AudioManager) application.getSystemService(Context.AUDIO_SERVICE);
        focusState.setValue("No focus request made");
        hasFocus.setValue(false);
    }
    
    public LiveData<String> getFocusState() {
        return focusState;
    }
    
    public LiveData<Boolean> getHasFocus() {
        return hasFocus;
    }
    
    // AudioFocus Change Listener
    private AudioManager.OnAudioFocusChangeListener audioFocusChangeListener = 
        new AudioManager.OnAudioFocusChangeListener() {
            @Override
            public void onAudioFocusChange(int focusChange) {
                String stateText = "";
                boolean hasAudioFocus = false;
                
                switch (focusChange) {
                    case AudioManager.AUDIOFOCUS_GAIN:
                        stateText = "AUDIOFOCUS_GAIN - Full focus gained";
                        hasAudioFocus = true;
                        break;
                    case AudioManager.AUDIOFOCUS_LOSS:
                        stateText = "AUDIOFOCUS_LOSS - Focus lost permanently";
                        hasAudioFocus = false;
                        break;
                    case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                        stateText = "AUDIOFOCUS_LOSS_TRANSIENT - Focus lost temporarily";
                        hasAudioFocus = false;
                        break;
                    case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                        stateText = "AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK - Focus lost, can duck";
                        hasAudioFocus = false;
                        break;
                    default:
                        stateText = "Unknown focus change: " + focusChange;
                        hasAudioFocus = false;
                        break;
                }
                
                focusState.postValue(stateText);
                hasFocus.postValue(hasAudioFocus);
            }
        };
    
    /**
     * Request audio focus
     * @param contentType CONTENT_TYPE_MUSIC or CONTENT_TYPE_SPEECH
     * @param focusGain Focus gain type (AUDIOFOCUS_GAIN, etc.)
     * @return true if focus request was successful
     */
    public boolean requestAudioFocus(int contentType, int focusGain) {
        int result;
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // For API 26+, use AudioFocusRequest
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(contentType)
                .build();
            
            audioFocusRequest = new AudioFocusRequest.Builder(focusGain)
                .setAudioAttributes(audioAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener(audioFocusChangeListener)
                .build();
            
            result = audioManager.requestAudioFocus(audioFocusRequest);
        } else {
            // For older API versions, use deprecated method
            result = audioManager.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                focusGain
            );
        }
        
        String resultText = "";
        switch (result) {
            case AudioManager.AUDIOFOCUS_REQUEST_GRANTED:
                resultText = "AUDIOFOCUS_REQUEST_GRANTED - Focus request successful";
                hasFocus.setValue(true);
                break;
            case AudioManager.AUDIOFOCUS_REQUEST_FAILED:
                resultText = "AUDIOFOCUS_REQUEST_FAILED - Focus request failed";
                hasFocus.setValue(false);
                break;
            case AudioManager.AUDIOFOCUS_REQUEST_DELAYED:
                resultText = "AUDIOFOCUS_REQUEST_DELAYED - Focus request delayed";
                hasFocus.setValue(false);
                break;
            default:
                resultText = "Unknown request result: " + result;
                hasFocus.setValue(false);
                break;
        }
        
        focusState.setValue(resultText);
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }
    
    /**
     * Abandon audio focus
     * @return true if abandon was successful
     */
    public boolean abandonAudioFocus() {
        int result;
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && audioFocusRequest != null) {
            result = audioManager.abandonAudioFocusRequest(audioFocusRequest);
        } else {
            result = audioManager.abandonAudioFocus(audioFocusChangeListener);
        }
        
        String resultText = "";
        switch (result) {
            case AudioManager.AUDIOFOCUS_REQUEST_GRANTED:
                resultText = "AUDIOFOCUS_ABANDON_GRANTED - Focus abandoned successfully";
                hasFocus.setValue(false);
                break;
            case AudioManager.AUDIOFOCUS_REQUEST_FAILED:
                resultText = "AUDIOFOCUS_ABANDON_FAILED - Focus abandon failed";
                break;
            default:
                resultText = "Unknown abandon result: " + result;
                break;
        }
        
        focusState.setValue(resultText);
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }
    
    /**
     * Get content type from string
     */
    public int getContentTypeFromString(String contentTypeStr) {
        switch (contentTypeStr) {
            case "MUSIC":
                return CONTENT_TYPE_MUSIC;
            case "SPEECH":
                return CONTENT_TYPE_SPEECH;
            default:
                return CONTENT_TYPE_MUSIC;
        }
    }
    
    /**
     * Get focus gain from string
     */
    public int getFocusGainFromString(String focusGainStr) {
        switch (focusGainStr) {
            case "AUDIOFOCUS_GAIN":
                return AUDIOFOCUS_GAIN;
            case "AUDIOFOCUS_GAIN_TRANSIENT":
                return AUDIOFOCUS_GAIN_TRANSIENT;
            case "AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK":
                return AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
            case "AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE":
                return AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE;
            default:
                return AUDIOFOCUS_GAIN;
        }
    }
}
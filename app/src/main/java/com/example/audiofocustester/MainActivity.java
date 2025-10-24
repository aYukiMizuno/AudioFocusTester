package com.example.audiofocustester;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

public class MainActivity extends AppCompatActivity {

    private AudioFocusViewModel audioFocusViewModel;
    private Spinner contentTypeSpinner;
    private Spinner focusGainSpinner;
    private Button requestFocusButton;
    private Button abandonFocusButton;
    private TextView focusStateText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize ViewModel
        audioFocusViewModel = new ViewModelProvider(this).get(AudioFocusViewModel.class);
        
        // Initialize UI components
        initializeViews();
        
        // Set up UI listeners
        setupListeners();
        
        // Observe ViewModel data
        observeViewModel();
    }
    
    private void initializeViews() {
        contentTypeSpinner = findViewById(R.id.content_type_spinner);
        focusGainSpinner = findViewById(R.id.focus_gain_spinner);
        requestFocusButton = findViewById(R.id.request_focus_button);
        abandonFocusButton = findViewById(R.id.abandon_focus_button);
        focusStateText = findViewById(R.id.focus_state_text);
    }
    
    private void setupListeners() {
        requestFocusButton.setOnClickListener(v -> {
            String contentTypeStr = contentTypeSpinner.getSelectedItem().toString();
            String focusGainStr = focusGainSpinner.getSelectedItem().toString();
            
            int contentType = audioFocusViewModel.getContentTypeFromString(contentTypeStr);
            int focusGain = audioFocusViewModel.getFocusGainFromString(focusGainStr);
            
            audioFocusViewModel.requestAudioFocus(contentType, focusGain);
        });
        
        abandonFocusButton.setOnClickListener(v -> {
            audioFocusViewModel.abandonAudioFocus();
        });
    }
    
    private void observeViewModel() {
        audioFocusViewModel.getFocusState().observe(this, focusState -> {
            focusStateText.setText("Focus State: " + focusState);
        });
        
        audioFocusViewModel.getHasFocus().observe(this, hasFocus -> {
            // You can add visual feedback here if needed
            // For example, change button colors or enable/disable buttons
            requestFocusButton.setEnabled(!hasFocus);
            abandonFocusButton.setEnabled(hasFocus);
        });
    }
}
package com.softwyx.scrabla.ui.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.softwyx.scrabla.R;
import com.softwyx.scrabla.network.android.AndroidHostNetworkManager;

public class GameSetupActivity extends Activity{
    private static final String TAG = "GameSetupActivity";

    private Button   hostGameButton;
    private Button   joinGameButton;
    private EditText playerNameEdit;
    private EditText hostIPEdit;
    private EditText hostPortEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_setup);
        initializeUI();
    }

    private void initializeUI(){
        hostGameButton = findViewById(R.id.host_game_button);
        joinGameButton = findViewById(R.id.join_game_button);
        playerNameEdit = findViewById(R.id.player_name_edit);
        hostIPEdit     = findViewById(R.id.host_ip_edit);
        hostPortEdit   = findViewById(R.id.host_port_edit);
        hostGameButton.setOnClickListener(v -> hostGame());
        joinGameButton.setOnClickListener(v -> joinGame());
        // Set default values
        playerNameEdit.setText("Player");
        hostPortEdit.setText(String.valueOf(AndroidHostNetworkManager.getDefaultPort()));
    }

    private void hostGame(){
        String playerName = playerNameEdit.getText()
                                          .toString()
                                          .trim();
        if(playerName.isEmpty()){
            showError("Please enter a player name");
            return;
        }
        Intent intent = new Intent(this, ScrabbleGameActivity.class);
        intent.putExtra("IS_HOST", true);
        intent.putExtra("PLAYER_ID", "HOST_" + System.currentTimeMillis());
        intent.putExtra("PLAYER_NAME", playerName);
        startActivity(intent);
    }

    private void joinGame(){
        String playerName = playerNameEdit.getText()
                                          .toString()
                                          .trim();
        String hostIP = hostIPEdit.getText()
                                  .toString()
                                  .trim();
        String portStr = hostPortEdit.getText()
                                     .toString()
                                     .trim();
        if(playerName.isEmpty()){
            showError("Please enter a player name");
            return;
        }
        if(hostIP.isEmpty()){
            showError("Please enter host IP address");
            return;
        }
        int port;
        try{
            port = Integer.parseInt(portStr);
        }
        catch(NumberFormatException e){
            showError("Invalid port number");
            return;
        }
        Intent intent = new Intent(this, ScrabbleGameActivity.class);
        intent.putExtra("IS_HOST", false);
        intent.putExtra("PLAYER_ID", "PLAYER_" + System.currentTimeMillis());
        intent.putExtra("PLAYER_NAME", playerName);
        intent.putExtra("HOST_IP", hostIP);
        intent.putExtra("HOST_PORT", port);
        startActivity(intent);
    }

    private void showError(String message){
        Toast.makeText(this, message, Toast.LENGTH_SHORT)
             .show();
    }
}

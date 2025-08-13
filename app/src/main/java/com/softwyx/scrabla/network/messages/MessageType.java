package com.softwyx.scrabla.network.messages;

public enum MessageType{
    HEARTBEAT,
    HEARTBEAT_RESPONSE,
    MOVE,
    GAME_STATE_UPDATE,
    PLAYER_JOINED,
    PLAYER_LEFT,
    PLAYER_RECONNECTED,
    GAME_ENDED,
    ERROR,
    BLANK_TILE_SELECTION
}

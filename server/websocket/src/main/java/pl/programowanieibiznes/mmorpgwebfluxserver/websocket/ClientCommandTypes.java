package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

public class ClientCommandTypes {

    public static final byte SHOW_MESSAGE = (byte) 0x00;
    public static final byte SHOW_MAP = (byte) 0x01;
    public static final byte SHOW_START_WALK_LEFT = (byte) 0x02;
    public static final byte SHOW_START_WALK_UP = (byte) 0x03;
    public static final byte SHOW_START_WALK_RIGHT = (byte) 0x04;
    public static final byte SHOW_START_WALK_DOWN = (byte) 0x05;
    public static final byte SHOW_FINISH_WALK = (byte) 0x06;
    public static final byte SHOW_TAKE_OLD_POSITION = (byte) 0x07;
    public static final byte SHOW_GAME_COMMUNICATE = (byte) 0x08;
    public static final byte SHOW_NEW_CHUNK = (byte) 0x09;
    public static final byte SHOW_ROTATE_LEFT = (byte) 0x0A;
    public static final byte SHOW_ROTATE_UP = (byte) 0x0B;
    public static final byte SHOW_ROTATE_RIGHT = (byte) 0x0C;
    public static final byte SHOW_ROTATE_DOWN = (byte) 0x0D;
    public static final byte SHOW_SPAWN_NEW_PLAYER = (byte) 0x0E;
    public static final byte SHOW_REMOVE_PLAYER = (byte) 0x0F;
    public static final byte SHOW_NEW_VISIBLE_PLAYER = (byte) 0x10;
    public static final byte SHOW_ONLINE_PLAYERS = (byte) 0x11;
    public static final byte SHOW_SOUND = (byte) 0x12;
    public static final byte SHOW_TARGET_LOSS = (byte) 0x13;
    public static final byte SHOW_CLEAR_TARGET = (byte) 0x14;
    public static final byte SHOW_NEW_TARGET = (byte) 0x15;
    public static final byte SHOW_PLAYER_DEAD = (byte) 0x16;
    public static final byte SHOW_REMOVE_ITEM = (byte) 0x17;
    public static final byte SHOW_ADD_ITEM = (byte) 0x18;
    public static final byte SHOW_NEW_EXP = (byte) 0x19;
    public static final byte SHOW_UPGRADED_HEALTH = (byte) 0x1A;
    public static final byte SHOW_UPGRADED_STRENGTH = (byte) 0x1B;
    public static final byte SHOW_UPGRADED_MELEE_TECHNIQUE = (byte) 0x1C;
    public static final byte SHOW_UPGRADED_MELEE_ATTACK_SPEED = (byte) 0x1D;
    public static final byte SHOW_UPGRADED_SHIELD_TECHNIQUE = (byte) 0x1E;
    public static final byte SHOW_UPGRADED_REFLEX = (byte) 0x1F;
    public static final byte SHOW_UPGRADED_PRECISION = (byte) 0x20;
    public static final byte SHOW_UPGRADED_WALKING_SPEED = (byte) 0x21;
    public static final byte SHOW_NEW_HEALTH = (byte) 0x22;
    public static final byte SHOW_NEW_CAPACITY = (byte) 0x23;

    private ClientCommandTypes() {
    }
}
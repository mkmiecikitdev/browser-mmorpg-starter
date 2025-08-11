package pl.programowanieibiznes.mmorpgwebfluxserver.websocket;

public class ServerCommandTypes {

    public static final byte SEND_MESSAGE = (byte) 0x00;
    public static final byte WALK_LEFT = (byte) 0x01;
    public static final byte WALK_UP = (byte) 0x02;
    public static final byte WALK_RIGHT = (byte) 0x03;
    public static final byte WALK_DOWN = (byte) 0x04;
    public static final byte REFRESH_MAP = (byte) 0x05;
    public static final byte ROTATE_LEFT = (byte) 0x06;
    public static final byte ROTATE_UP = (byte) 0x07;
    public static final byte ROTATE_RIGHT = (byte) 0x08;
    public static final byte ROTATE_DOWN = (byte) 0x09;
    public static final byte GET_PLAYER = (byte) 0x0A;
    public static final byte DO_USE_ACTION = (byte) 0x0B;
    public static final byte MOVE_ITEM = (byte) 0x0C;
    public static final byte INCREASE_HEALTH = (byte) 0x0D;
    public static final byte INCREASE_STRENGTH = (byte) 0x0E;
    public static final byte INCREASE_MELEE_TECHNIQUE = (byte) 0x0F;
    public static final byte INCREASE_MELEE_ATTACK_SPEED = (byte) 0x10;
    public static final byte INCREASE_SHIELD_TECHNIQUE = (byte) 0x11;
    public static final byte INCREASE_REFLEX = (byte) 0x12;
    public static final byte INCREASE_PRECISION = (byte) 0x13;
    public static final byte INCREASE_WALKING_SPEED = (byte) 0x14;
    public static final byte DO_LONG_WALK_ACTION = (byte) 0x15;

    private ServerCommandTypes() {
    }
}
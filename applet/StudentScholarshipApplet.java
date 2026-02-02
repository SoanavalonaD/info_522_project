package card;

import javacard.framework.*;

public class StudentScholarshipApplet extends Applet {

    // CLA byte
    public final static byte SCHOLARSHIP_CLA = (byte) 0xB0;

    // INS bytes
    public final static byte INS_VERIFY_PIN = (byte) 0x10;
    public final static byte INS_GET_INFO = (byte) 0x20;
    public final static byte INS_GET_BALANCE = (byte) 0x30;
    public final static byte INS_DEBIT = (byte) 0x40;
    public final static byte INS_GET_PIN_TRIES = (byte) 0x50;

    // PIN configuration
    private final static byte PIN_TRY_LIMIT = (byte) 0x03;
    private final static byte MAX_PIN_SIZE = (byte) 0x04;
    private OwnerPIN pin;

    // Student Data
    private byte[] studentID; // Fixed size for simplicity, e.g., 8 bytes
    private byte scholarshipType; // 0x01: Total, 0x02: Partial
    private short balance;
    private short ceiling;
    private boolean isValid;

    private StudentScholarshipApplet() {
        pin = new OwnerPIN(PIN_TRY_LIMIT, MAX_PIN_SIZE);
        // Default PIN logic should be handled during install or a setup APDU
        // For simulation, let's set a default PIN: 1234
        byte[] defaultPin = {(byte) 0x01, (byte) 0x02, (byte) 0x03, (byte) 0x04};
        pin.update(defaultPin, (short) 0, (byte) 0x04);

        // Mock initialization
        studentID = new byte[]{'S', 'T', 'U', '1', '2', '3', '4', '5'};
        scholarshipType = (byte) 0x01; // Total
        balance = (short) 5000; // 5000 units
        ceiling = (short) 1000; // Max 1000 per debit (or per period)
        isValid = true;

        register();
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new StudentScholarshipApplet();
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buffer = apdu.getBuffer();

        if (buffer[ISO7816.OFFSET_CLA] != SCHOLARSHIP_CLA) {
            ISOException.throwIt(ISO7816.SW_CLA_NOT_SUPPORTED);
        }

        switch (buffer[ISO7816.OFFSET_INS]) {
            case INS_VERIFY_PIN:
                verifyPIN(apdu);
                break;
            case INS_GET_INFO:
                getInfo(apdu);
                break;
            case INS_GET_BALANCE:
                getBalance(apdu);
                break;
            case INS_DEBIT:
                debit(apdu);
                break;
            case INS_GET_PIN_TRIES:
                getPinTries(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void verifyPIN(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        byte byteRead = (byte) (apdu.setIncomingAndReceive());

        if (pin.check(buffer, ISO7816.OFFSET_CDATA, byteRead) == false) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
    }

    private void getInfo(APDU apdu) {
        if (!pin.isValidated()) {
            ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
        }

        byte[] buffer = apdu.getBuffer();
        short le = apdu.setOutgoing();

        // Data: ID (8) + Type (1) + Validity (1) = 10 bytes
        Util.arrayCopyNonAtomic(studentID, (short) 0, buffer, (short) 0, (short) 8);
        buffer[8] = scholarshipType;
        buffer[9] = (byte) (isValid ? 0x01 : 0x00);

        apdu.setOutgoingLength((short) 10);
        apdu.sendBytes((short) 0, (short) 10);
    }

    private void getBalance(APDU apdu) {
        if (!pin.isValidated()) {
            ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
        }

        byte[] buffer = apdu.getBuffer();
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) 2);

        buffer[0] = (byte) (balance >> 8);
        buffer[1] = (byte) (balance & 0xFF);

        apdu.sendBytes((short) 0, (short) 2);
    }

    private void debit(APDU apdu) {
        if (!pin.isValidated()) {
            ISOException.throwIt(ISO7816.SW_SECURITY_STATUS_NOT_SATISFIED);
        }

        if (!isValid) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED); // scholarship expired
        }

        byte[] buffer = apdu.getBuffer();
        byte byteRead = (byte) (apdu.setIncomingAndReceive());

        if (byteRead < 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        short amount = Util.getShort(buffer, ISO7816.OFFSET_CDATA);

        if (amount > ceiling) {
            ISOException.throwIt(ISO7816.SW_FILE_FULL); // Use custom SW for "Ceiling reached"? Let's use 0x6A84 or similar.
            // For simplicity, let's just use some standard SWs or check later in Host.
        }

        if (amount > balance) {
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }

        balance -= amount;
    }

    private void getPinTries(APDU apdu) {
        byte[] buffer = apdu.getBuffer();
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) 1);
        buffer[0] = pin.getTriesRemaining();
        apdu.sendBytes((short) 0, (short) 1);
    }

    public boolean select() {
        if (pin.getTriesRemaining() == 0) {
            return false;
        }
        return true;
    }

    public void deselect() {
        pin.reset();
    }
}

package host;

import javax.smartcardio.*;
import java.util.List;

/**
 * This class handles the actual APDU communication with the Java Card.
 * It uses the standard javax.smartcardio library.
 */
public class APDUCommunicator {

    private CardChannel channel;
    private final byte CLA = (byte) 0xB0;

    public APDUCommunicator() {
        try {
            TerminalFactory factory = TerminalFactory.getDefault();
            List<CardTerminal> terminals = factory.terminals().list();
            if (terminals.isEmpty()) {
                System.out.println("Aucun lecteur de carte trouvé.");
                return;
            }
            // Use the first terminal
            CardTerminal terminal = terminals.get(0);
            Card card = terminal.connect("*");
            channel = card.getBasicChannel();

            // Select the applet (assuming AID is known)
            byte[] aid = { (byte) 0x01, (byte) 0x02, (byte) 0x03, (byte) 0x04, (byte) 0x05, (byte) 0x00 };
            CommandAPDU selectCommand = new CommandAPDU(0x00, 0xA4, 0x04, 0x00, aid);
            ResponseAPDU response = channel.transmit(selectCommand);
            if (response.getSW() != 0x9000) {
                System.out.println("Échec de la sélection de l'applet.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean verifyPIN(byte[] pin) {
        try {
            CommandAPDU verifyCommand = new CommandAPDU(CLA, (byte) 0x10, 0x00, 0x00, pin);
            ResponseAPDU response = channel.transmit(verifyCommand);
            return response.getSW() == 0x9000;
        } catch (CardException e) {
            return false;
        }
    }

    public short getBalance() {
        try {
            CommandAPDU getBalanceCommand = new CommandAPDU(CLA, (byte) 0x30, 0x00, 0x00, 0x02);
            ResponseAPDU response = channel.transmit(getBalanceCommand);
            if (response.getSW() == 0x9000) {
                byte[] data = response.getData();
                return (short) (((data[0] & 0xFF) << 8) | (data[1] & 0xFF));
            }
        } catch (CardException e) {
        }
        return -1;
    }

    public boolean debit(short amount) {
        try {
            byte[] data = new byte[] { (byte) (amount >> 8), (byte) (amount & 0xFF) };
            CommandAPDU debitCommand = new CommandAPDU(CLA, (byte) 0x40, 0x00, 0x00, data);
            ResponseAPDU response = channel.transmit(debitCommand);
            return response.getSW() == 0x9000;
        } catch (CardException e) {
            return false;
        }
    }
}

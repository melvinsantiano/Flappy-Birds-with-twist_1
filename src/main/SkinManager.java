import java.awt.Image;
import javax.swing.ImageIcon;

public class SkinManager {
    private static final Image[] skins = {
        new ImageIcon("src/assets/images/birds/bird1.png").getImage(),
        new ImageIcon("src/assets/images/birds/bird2.png").getImage(),
        new ImageIcon("src/assets/images/birds/bird3.png").getImage(),
        new ImageIcon("src/assets/images/birds/bird4.png").getImage(),
        new ImageIcon("src/assets/images/birds/bird5.png").getImage(),
        new ImageIcon("src/assets/images/birds/bird6.png").getImage()
    };

    public static Image getSkin(int index) {
        if (index >= 0 && index < skins.length) {
            return skins[index];
        }
        return skins[0]; // fallback
    }
}

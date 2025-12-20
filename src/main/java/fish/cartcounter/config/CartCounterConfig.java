package fish.cartcounter.config;

import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import net.minecraft.util.Identifier;

public class CartCounterConfig extends Config {

    public CartCounterConfig() {
        super(Identifier.of("cartcounter", "config"));
    }

    public Display display = new Display();
    public Colors colors = new Colors();
    public Keybinds keybinds = new Keybinds();

    public static class Display extends ConfigSection {

        public ValidatedBoolean enabled = new ValidatedBoolean(true);

        public ValidatedInt textScale = new ValidatedInt(90, 200, 10);

        public ValidatedInt xOffset = new ValidatedInt(-99, 100, -200);

        public ValidatedInt yOffset = new ValidatedInt(0, 100, -100);

        public ValidatedInt textYOffset = new ValidatedInt(7, 16, 0);

        public ValidatedBoolean showInCreative = new ValidatedBoolean(false);

        public ValidatedBoolean showInSpectator = new ValidatedBoolean(false);
    }

    public static class Colors extends ConfigSection {

        public ValidatedInt redThreshold = new ValidatedInt(3, 64, 0);

        public ValidatedInt orangeThreshold = new ValidatedInt(5, 64, 0);

        public ValidatedInt greenThreshold = new ValidatedInt(6, 64, 0);

        public ValidatedColor redColor = new ValidatedColor(255, 85, 85);

        public ValidatedColor orangeColor = new ValidatedColor(255, 170, 0);

        public ValidatedColor greenColor = new ValidatedColor(85, 255, 85);
    }

    public static class Keybinds extends ConfigSection {

        public ValidatedBoolean showToggleMessage = new ValidatedBoolean(true);
    }

    public float getTextScale() {
        return display.textScale.get() / 100.0f;
    }

    public int getColorForCount(int count) {
        if (count <= colors.redThreshold.get()) {
            return colors.redColor.get().toInt();
        } else if (count <= colors.orangeThreshold.get()) {
            return colors.orangeColor.get().toInt();
        } else {
            return colors.greenColor.get().toInt();
        }
    }
}
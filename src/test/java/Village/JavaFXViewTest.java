package Village;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.JavaFx.JavaFXView;
import Village.Exceptions.VillageException;
import Village.JavaFx.VillageIcons;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires headless pour {@link JavaFXView} et {@link VillageIcons}.
 */
public class JavaFXViewTest {

    @Test
    void javafxViewIsSafeWithoutToolkitInitialized() throws VillageException {
        JavaFXView view = new JavaFXView();
        SantaVillage village = SantaVillage.createDefaultVillage();

        assertDoesNotThrow(() -> view.render(null));
        assertDoesNotThrow(() -> view.render(village));
        assertDoesNotThrow(() -> view.onVillageUpdated(village));
        assertDoesNotThrow(view::displayError);
        assertDoesNotThrow(() -> view.displayErrorMessage("Test erreur"));
        assertDoesNotThrow(() -> view.selectInspectorTab(1));
        assertDoesNotThrow(view::renderMapNow);
        assertDoesNotThrow(view::shutdown);

        village.simulateTick();
        assertDoesNotThrow(() -> view.onVillageUpdated(village));
    }

    @Test
    void villageIconsProvidesLabelsAndColorsForAllEntities() {
        SantaVillage village = SantaVillage.createDefaultVillage();

        for (Building b : village.getBuildings()) {
            String label = VillageIcons.buildingCategoryLabel(b);
            assertNotNull(label);
            assertFalse(label.isBlank());
            assertNotNull(VillageIcons.buildingAccentColor(b));
        }

        for (Character c : village.getCharacters()) {
            String role = VillageIcons.characterRoleLabel(c);
            assertNotNull(role);
            assertFalse(role.isBlank());
            assertNotNull(VillageIcons.characterAccentColor(c));
        }

        for (Food f : Food.values()) {
            assertFalse(VillageIcons.foodLabel(f).isBlank());
            assertNotNull(VillageIcons.foodColor(f));
        }

        for (CleanlinessLevel cl : CleanlinessLevel.values()) {
            assertFalse(VillageIcons.cleanlinessLabel(cl).isBlank());
        }
    }
}

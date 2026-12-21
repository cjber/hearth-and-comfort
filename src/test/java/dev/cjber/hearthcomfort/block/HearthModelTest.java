package dev.cjber.hearthcomfort.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HearthModelTest {
  @Test
  void blockstateCoversAllFacingsLitAndLogStates() throws Exception {
    try (InputStream in =
        getClass().getResourceAsStream("/assets/hearthcomfort/blockstates/hearth.json")) {
      assertNotNull(in, "hearth blockstate resource");
      JsonObject variants =
          JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
              .getAsJsonObject()
              .getAsJsonObject("variants");
      assertEquals(40, variants.size());

      Map<String, Integer> rotations = Map.of("north", 0, "east", 90, "south", 180, "west", 270);
      for (Map.Entry<String, Integer> facing : rotations.entrySet()) {
        for (boolean lit : new boolean[] {false, true}) {
          for (int logs = 0; logs <= 4; logs++) {
            String key = "facing=" + facing.getKey() + ",lit=" + lit + ",logs=" + logs;
            JsonObject variant = variants.getAsJsonObject(key);
            assertNotNull(variant, key);

            String expectedModel =
                lit
                    ? "hearthcomfort:block/hearth_lit"
                    : logs == 0
                        ? "hearthcomfort:block/hearth_empty"
                        : "hearthcomfort:block/hearth_logs";
            assertEquals(expectedModel, variant.get("model").getAsString(), key);

            JsonElement y = variant.get("y");
            int rotation = y == null ? 0 : y.getAsInt();
            assertEquals(facing.getValue(), rotation, key);
          }
        }
      }
    }
  }
}

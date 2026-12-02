package cc.goonclient.jtokens.parsers.composite;

import cc.goonclient.jtokens.objects.Dimension;
import cc.goonclient.jtokens.parsers.Parser;
import cc.goonclient.jtokens.parsers.json.StringParser;
import cc.goonclient.jtokens.parsers.type.DimensionParser;
import cc.goonclient.jtokens.parsers.type.FontFamilyParser;
import cc.goonclient.jtokens.parsers.type.FontWeightParser;
import cc.goonclient.jtokens.objects.Typography;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;

public class TypographyParser extends Parser<Typography> {
    public static TypographyParser INSTANCE = new TypographyParser();

    @Override
    protected Typography parseValue(JsonElement element, HashMap<String, Object> values) {
        JsonObject object = element.getAsJsonObject();
        String[] fontFamily = FontFamilyParser.INSTANCE.parse(object.get("fontFamily"), values);
        Dimension fontSize = DimensionParser.INSTANCE.parse(object.get("fontSize"), values);
        int fontWeight = FontWeightParser.INSTANCE.parse(object.get("fontWeight"), values);
        Dimension letterSpacing = DimensionParser.INSTANCE.parse(object.get("letterSpacing"), values);
        float lineHeight = Float.parseFloat(StringParser.INSTANCE.parse(object.get("lineHeight"), values));
        return new Typography(fontFamily, fontSize, fontWeight, letterSpacing, lineHeight);
    }
}

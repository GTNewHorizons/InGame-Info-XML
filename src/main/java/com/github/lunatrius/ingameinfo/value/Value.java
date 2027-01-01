package com.github.lunatrius.ingameinfo.value;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.github.lunatrius.ingameinfo.client.gui.InfoText;
import com.github.lunatrius.ingameinfo.tag.Tag;
import com.github.lunatrius.ingameinfo.tag.registry.TagRegistry;
import com.github.lunatrius.ingameinfo.value.registry.ValueRegistry;

public abstract class Value {

    protected InfoText parent;
    private String name = null;
    private String[] aliases = new String[0];
    protected String value = "";
    public final List<Value> values = new ArrayList<>();

    public Value setName(String name) {
        this.name = name;
        return this;
    }

    public String getName() {
        return this.name;
    }

    public Value setAliases(String... aliases) {
        this.aliases = aliases;
        return this;
    }

    public String[] getAliases() {
        return this.aliases;
    }

    public String getType() {
        return ValueRegistry.INSTANCE.forClass(getClass());
    }

    public Value setRawValue(String value, boolean isText) {
        this.value = "";
        return this;
    }

    public String getRawValue(boolean isText) {
        return this.value;
    }

    // Predicts Double.parseDouble without throwing. Not Guava 17 Doubles.tryParse: that allocates a regex
    // Matcher per call (and does not trim). Hex is passed through to parseDouble.
    protected static boolean looksLikeDouble(String str) {
        if (str == null) return false;
        String s = str.trim();
        int n = s.length();
        int i = s.startsWith("-") || s.startsWith("+") ? 1 : 0;
        if (s.startsWith("NaN", i)) return n == i + 3;
        if (s.startsWith("Infinity", i)) return n == i + 8;
        if (s.startsWith("0x", i) || s.startsWith("0X", i)) return true;
        int j = skipDigits(s, i);
        int digits = j - i;
        if (j < n && s.charAt(j) == '.') {
            int k = skipDigits(s, j + 1);
            digits += k - j - 1;
            j = k;
        }
        if (digits == 0) return false;
        if (j < n && (s.charAt(j) == 'e' || s.charAt(j) == 'E')) {
            j++;
            if (j < n && (s.charAt(j) == '+' || s.charAt(j) == '-')) j++;
            int k = skipDigits(s, j);
            if (k == j) return false;
            j = k;
        }
        if (j < n && "fFdD".indexOf(s.charAt(j)) >= 0) j++;
        return j == n;
    }

    private static int skipDigits(String s, int i) {
        while (i < s.length() && s.charAt(i) >= '0' && s.charAt(i) <= '9') i++;
        return i;
    }

    protected static boolean looksLikeInt(String s) {
        if (s == null) return false;
        int len = s.length();
        if (len == 0 || len > 11) return false;
        int i = 0;
        char c0 = s.charAt(0);
        if (c0 == '-' || c0 == '+') {
            if (len == 1) return false;
            i = 1;
        }
        for (; i < len; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    protected String replaceVariables(String str) {
        if (str == null) return null;
        int start = str.indexOf('{');
        if (start == -1) return str;
        int end = str.indexOf('}', start + 1);
        if (end == -1) return str;
        if (str.startsWith("ICON", start + 1) && str.indexOf('{', end + 1) == -1) {
            return str;
        }
        StringBuilder builder = new StringBuilder(str.length() + 16);
        int last = 0;
        while (start != -1) {
            end = str.indexOf('}', start + 1);
            if (end == -1) break;
            if (str.startsWith("ICON", start + 1)) {
                start = str.indexOf('{', end + 1);
                continue;
            }
            builder.append(str, last, start);
            String var = str.substring(start + 1, end);
            builder.append(getVariableValue(var));
            last = end + 1;
            start = str.indexOf('{', last);
        }
        if (last == 0) return str;
        builder.append(str, last, str.length());
        return builder.toString();
    }

    public abstract boolean isSimple();

    public abstract boolean isValidSize();

    public abstract String getValue();

    public boolean isValid() {
        return true;
    }

    protected String getValue(int index) {
        return this.values.get(index).getReplacedValue();
    }

    protected int getIntValue() {
        return Integer.parseInt(getReplacedValue());
    }

    protected int getIntValue(int index) {
        return Integer.parseInt(getValue(index));
    }

    protected double getDoubleValue() {
        return Double.parseDouble(getReplacedValue());
    }

    protected double getDoubleValue(int index) {
        return Double.parseDouble(getValue(index));
    }

    protected boolean getBooleanValue() {
        return Boolean.parseBoolean(getReplacedValue());
    }

    protected boolean getBooleanValue(int index) {
        return Boolean.parseBoolean(getValue(index));
    }

    protected String getVariableValue(String var) {
        try {
            Tag tag = TagRegistry.INSTANCE.getTag(var);
            String value = tag.getValue();
            if (value == null) {
                return "{" + var + "}";
            }
            if (value.isEmpty()) {
                value = tag.getValue(this.parent);
            }

            return value;
        } catch (Exception e) {
            return "<ERROR>";
        }
    }

    public String getReplacedValue() {
        return replaceVariables(getValue());
    }

    @Override
    public String toString() {
        return String.format(Locale.ENGLISH, "[%s] '%s'", getClass(), this.value);
    }

    public void setParent(InfoText parent) {
        this.parent = parent;
        for (Value value : values) {
            value.setParent(parent);
        }
    }

    public static Value fromString(String str) {
        return ValueRegistry.INSTANCE.forName(str);
    }

    public static String toString(Value value) {
        return ValueRegistry.INSTANCE.forClass(value.getClass());
    }
}

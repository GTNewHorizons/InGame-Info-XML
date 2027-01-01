package com.github.lunatrius.ingameinfo.value;

import java.util.Locale;

import com.github.lunatrius.ingameinfo.value.registry.ValueRegistry;

public abstract class ValueMath extends ValueComplex {

    @Override
    public boolean isValidSize() {
        return this.values.size() == 2;
    }

    /** Int arithmetic if both operands are ints, else double, else "0". */
    protected final String arithmetic(char op) {
        try {
            final String s0 = getValue(0);
            final String s1 = getValue(1);
            if (looksLikeInt(s0) && looksLikeInt(s1)) {
                try {
                    final int a = Integer.parseInt(s0);
                    final int b = Integer.parseInt(s1);
                    return String.valueOf(op == '+' ? a + b : op == '-' ? a - b : a * b);
                } catch (NumberFormatException ignored) {}
            }
            if (looksLikeDouble(s0) && looksLikeDouble(s1)) {
                final double a = Double.parseDouble(s0);
                final double b = Double.parseDouble(s1);
                return String.valueOf(op == '+' ? a + b : op == '-' ? a - b : a * b);
            }
            return "0";
        } catch (Exception e) {
            return "0";
        }
    }

    public static class ValueAdd extends ValueMath {

        @Override
        public String getValue() {
            return arithmetic('+');
        }
    }

    public static class ValueSub extends ValueMath {

        @Override
        public String getValue() {
            return arithmetic('-');
        }
    }

    public static class ValueMul extends ValueMath {

        @Override
        public String getValue() {
            return arithmetic('*');
        }
    }

    public static class ValueDiv extends ValueMath {

        @Override
        public String getValue() {
            try {
                double arg0 = getDoubleValue(0);
                double arg1 = getDoubleValue(1);
                return String.valueOf(arg0 / arg1);
            } catch (Exception e) {
                return "0";
            }
        }
    }

    public static class ValueRound extends ValueMath {

        @Override
        public String getValue() {
            try {
                double arg0 = getDoubleValue(0);
                int arg1 = getIntValue(1);
                double dec = Math.pow(10, arg1);
                if (arg1 > 0) {
                    return String.format(Locale.ENGLISH, "%." + arg1 + "f", arg0);
                }
                return String.valueOf((int) (Math.round(arg0 * dec) / dec));
            } catch (Exception e2) {
                return "0";
            }
        }
    }

    public static class ValueMod extends ValueMath {

        @Override
        public String getValue() {
            try {
                double arg0 = getDoubleValue(0);
                double arg1 = getDoubleValue(1);
                return String.valueOf(Math.round((arg0 % arg1) * 10e6) / 10e6);
            } catch (Exception e2) {
                return "0";
            }
        }
    }

    public static class ValueModi extends ValueMath {

        @Override
        public String getValue() {
            try {
                int arg0 = getIntValue(0);
                int arg1 = getIntValue(1);
                return String.valueOf(arg0 % arg1);
            } catch (Exception e2) {
                return "0";
            }
        }
    }

    public static class ValuePercent extends ValueMath {

        @Override
        public String getValue() {
            try {
                double arg0 = getDoubleValue(0);
                double arg1 = getDoubleValue(1);
                return String.valueOf(arg0 / arg1 * 100);
            } catch (Exception e) {
                return "0";
            }
        }
    }

    public static void register() {
        ValueRegistry.INSTANCE.register(new ValueAdd().setName("add"));
        ValueRegistry.INSTANCE.register(new ValueSub().setName("sub"));
        ValueRegistry.INSTANCE.register(new ValueMul().setName("mul"));
        ValueRegistry.INSTANCE.register(new ValueDiv().setName("div"));
        ValueRegistry.INSTANCE.register(new ValueRound().setName("round"));
        ValueRegistry.INSTANCE.register(new ValueMod().setName("mod").setAliases("modulo"));
        ValueRegistry.INSTANCE.register(new ValueModi().setName("modi").setAliases("modint", "moduloi", "moduloint"));
        ValueRegistry.INSTANCE.register(new ValuePercent().setName("pct").setAliases("percent", "percentage"));
    }
}

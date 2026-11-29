package com.github.lunatrius.ingameinfo.integration.thaumcraft.tag;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.github.lunatrius.ingameinfo.tag.TagIntegration;
import com.github.lunatrius.ingameinfo.tag.registry.TagRegistry;

import baubles.api.BaublesApi;
import thaumcraft.api.IWarpingGear;
import thaumcraft.common.Thaumcraft;

public abstract class TagThaumcraft extends TagIntegration {

    @Override
    public String getCategory() {
        return "thaumcraft";
    }

    public static class WarpPerm extends TagThaumcraft {

        @Override
        public String getValue() {
            try {
                return String.valueOf(Thaumcraft.proxy.getPlayerKnowledge().getWarpPerm(player.getCommandSenderName()));
            } catch (Throwable e) {
                log(this, e);
            }
            return "-1";
        }
    }

    public static class WarpSticky extends TagThaumcraft {

        @Override
        public String getValue() {
            try {
                return String
                        .valueOf(Thaumcraft.proxy.getPlayerKnowledge().getWarpSticky(player.getCommandSenderName()));
            } catch (Throwable e) {
                log(this, e);
            }
            return "-1";
        }
    }

    public static class WarpTemp extends TagThaumcraft {

        @Override
        public String getValue() {
            try {
                return String.valueOf(Thaumcraft.proxy.getPlayerKnowledge().getWarpTemp(player.getCommandSenderName()));
            } catch (Throwable e) {
                log(this, e);
            }
            return "-1";
        }
    }

    public static class WarpTotal extends TagThaumcraft {

        @Override
        public String getValue() {
            try {
                return String
                        .valueOf(Thaumcraft.proxy.getPlayerKnowledge().getWarpTotal(player.getCommandSenderName()));
            } catch (Throwable e) {
                log(this, e);
            }
            return "-1";
        }
    }

    public static class WarpEquipped extends TagThaumcraft {

        @Override
        public String getValue() {
            if (player == null) return "0";

            try {
                int warp = getItemWarp(player.getCurrentEquippedItem());
                for (ItemStack armor : player.inventory.armorInventory) {
                    warp += getItemWarp(armor);
                }

                IInventory baubles = BaublesApi.getBaubles(player);
                if (baubles != null) {
                    for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
                        warp += getItemWarp(baubles.getStackInSlot(slot));
                    }
                }
                return String.valueOf(warp);
            } catch (Throwable e) {
                log(this, e);
            }
            return "-1";
        }

        private static int getItemWarp(ItemStack stack) {
            if (stack != null && stack.getItem() instanceof IWarpingGear gear) {
                return gear.getWarp(stack, player);
            }
            return 0;
        }
    }

    public static void register() {
        TagRegistry.INSTANCE.register(new WarpPerm().setName("tcwarpperm"));
        TagRegistry.INSTANCE.register(new WarpSticky().setName("tcwarpsticky"));
        TagRegistry.INSTANCE.register(new WarpTemp().setName("tcwarptemp"));
        TagRegistry.INSTANCE.register(new WarpTotal().setName("tcwarptotal"));
        TagRegistry.INSTANCE.register(new WarpEquipped().setName("tcwarpequipped"));
    }
}

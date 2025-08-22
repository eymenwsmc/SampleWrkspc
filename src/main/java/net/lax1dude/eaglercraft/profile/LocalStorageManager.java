package net.lax1dude.eaglercraft.profile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import net.lax1dude.eaglercraft.Base64;
import net.lax1dude.eaglercraft.EagRuntime;
import net.minecraft.src.NBTBase;
import net.minecraft.src.NBTTagCompound;

public class LocalStorageManager {

    public static NBTTagCompound gameSettingsStorage = null;
    public static NBTTagCompound profileSettingsStorage = null;

    public static void loadStorage() {
        byte[] g = EagRuntime.getStorage("g");
        byte[] p = EagRuntime.getStorage("p");

        if(g != null) {
            try {
                NBTBase t = NBTBase.readNamedTag(new DataInputStream(new ByteArrayInputStream(g)));
                if(t != null && t instanceof NBTTagCompound) {
                    gameSettingsStorage = (NBTTagCompound)t;
                }
            }catch(IOException e) {
                ;
            }
        }

        if(p != null) {
            try {
                NBTBase t = NBTBase.readNamedTag(new DataInputStream(new ByteArrayInputStream(p)));
                if(t != null && t instanceof NBTTagCompound) {
                    profileSettingsStorage = (NBTTagCompound)t;
                }
            }catch(IOException e) {
                ;
            }
        }

        if(gameSettingsStorage == null) gameSettingsStorage = new NBTTagCompound();
        if(profileSettingsStorage == null) profileSettingsStorage = new NBTTagCompound();

    }

    public static void saveStorageG() {
        try {
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            NBTBase.writeNamedTag(gameSettingsStorage, new DataOutputStream(s));
            EagRuntime.setStorage("g", s.toByteArray());
        } catch (IOException e) {
            ;
        }
    }

    public static void saveStorageP() {
        try {
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            NBTBase.writeNamedTag(profileSettingsStorage, new DataOutputStream(s));
            EagRuntime.setStorage("p", s.toByteArray());
        } catch (IOException e) {
            ;
        }
    }

    public static String dumpConfiguration() {
        try {
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            NBTBase.writeNamedTag(gameSettingsStorage, new DataOutputStream(s));
            return Base64.encodeBase64String(s.toByteArray());
        } catch(Throwable e) {
            return "<error>";
        }
    }

}
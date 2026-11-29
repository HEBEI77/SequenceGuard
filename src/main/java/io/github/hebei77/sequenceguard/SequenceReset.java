package io.github.hebei77.sequenceguard;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

import org.bukkit.Bukkit;

/**
 * Calls RandomSequences directly instead of the /random command.
 *
 * <p>On 26.3 the command requires a level-backed CommandSourceStack:
 * resetSequence calls source.getLevel() before touching the sequences,
 * and console-style senders (including Bukkit.createCommandSender)
 * have a null level, so the command throws before the reset happens.
 * A silent sender swallows the error message, which makes the failure
 * invisible in logs.
 *
 * <p>26.x server jars are unobfuscated, so the reflective call is
 * stable: CraftServer.getServer() -> MinecraftServer.getRandomSequences()
 * -> RandomSequences. Every reset method takes the world seed; since
 * includeWorldSeed is false in what we do, the seed argument is
 * irrelevant to the derivation, and 0 is passed.
 */
final class SequenceReset {

    private final Object randomSequences;
    private final MethodHandle resetOne;
    private final MethodHandle resetOneNoSalt;
    private final MethodHandle setSeedDefaults;
    private final MethodHandle clear;
    private final MethodHandle identifierParse;

    SequenceReset() throws ReflectiveOperationException {
        Object minecraftServer = serverHandle();
        Method getRs = minecraftServer.getClass().getMethod("getRandomSequences");
        getRs.setAccessible(true);
        randomSequences = getRs.invoke(minecraftServer);

        MethodHandles.Lookup lookup = MethodHandles.lookup();
        Class<?> rs = randomSequences.getClass();
        Class<?> id = Class.forName("net.minecraft.resources.Identifier");
        resetOne = lookup.unreflect(
            rs.getMethod("reset", id, long.class, int.class, boolean.class, boolean.class));
        resetOneNoSalt = lookup.unreflect(
            rs.getMethod("reset", id, long.class));
        setSeedDefaults = lookup.unreflect(
            rs.getMethod("setSeedDefaults", int.class, boolean.class, boolean.class));
        clear = lookup.unreflect(rs.getMethod("clear"));
        identifierParse = lookup.unreflect(id.getMethod("parse", String.class));
    }

    /**
     * Reset one sequence with a fresh salt:
     * {@code random reset <id> <salt> false true}.
     */
    void reset(String sequence, int salt) throws Throwable {
        Object key = identifierParse.invoke(sequence);
        resetOne.invoke(randomSequences, key, 0L, salt, false, true);
    }

    /**
     * Reset every sequence: {@code random reset * <salt> false true}.
     * New defaults salt every sequence created after this; clear()
     * drops the existing ones so their state dies now.
     */
    void resetAll(int salt) throws Throwable {
        setSeedDefaults.invoke(randomSequences, salt, false, true);
        clear.invoke(randomSequences);
    }

    private static Object serverHandle() throws ReflectiveOperationException {
        Object craftServer = Bukkit.getServer();
        Method getServer = craftServer.getClass().getMethod("getServer");
        getServer.setAccessible(true);
        return getServer.invoke(craftServer);
    }
}

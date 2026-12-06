// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Bounded mixed-radix brute force. The caller owns the worker/thread policy.
 * Each block depends on the recovered prefix. Verify the assembled raw bytes against
 * the original full hash before disclosing anything. No recovered-address disk cache. */
public final class AddressReconstructor {
    private AddressReconstructor() {}
    private static final long MAX_PER_ADDRESS = 2_000_000;

    public static final class Result {
        public final String address;
        public final long attempts;
        public final long maximum;
        Result(String address, long attempts, long maximum) {
            this.address = address; this.attempts = attempts; this.maximum = maximum;
        }
        public String formatted() {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < address.length(); i += 2) {
                if (i != 0) s.append(' ');
                s.append(address.substring(i, i + 2).toUpperCase(Locale.ROOT));
            }
            return s.toString();
        }
    }

    private static final class Block {
        final int index;
        final String algorithm, nonce;
        final String[] pools, salts;
        final byte[] target;
        final long maximum;
        Block(String descriptor) {
            String[] fields = descriptor.split(",", -1);
            if (fields.length != 6) throw invalid();
            index = Integer.parseInt(fields[0]);
            algorithm = fields[1]; nonce = fields[2];
            if (!Arrays.asList("SHA-256", "SHA-512", "SHA3-256", "SHA3-512").contains(algorithm)
                    || !nonce.matches("[0-9a-f]{24}")) throw invalid();
            pools = fields[3].split("/", -1); salts = fields[4].split("/", -1);
            if (pools.length < 1 || pools.length > 8 || salts.length < 1 || salts.length > 256) throw invalid();
            long n = salts.length;
            for (String pool : pools) {
                if (!pool.matches("[0-9a-f]{1,16}")) throw invalid();
                int seen = 0;
                for (int i = 0; i < pool.length(); i++) {
                    int bit = 1 << Character.digit(pool.charAt(i), 16);
                    if ((seen & bit) != 0) throw invalid();
                    seen |= bit;
                }
                n *= pool.length();
                if (n > MAX_PER_ADDRESS) throw invalid();
            }
            Set<String> uniqueSalts = new HashSet<>();
            for (String salt : salts) if (!salt.matches("[0-9a-f]{6}") || !uniqueSalts.add(salt)) throw invalid();
            int bytes = algorithm.endsWith("256") ? 32 : 64;
            if (!fields[5].matches("[0-9a-f]{" + bytes * 2 + "}")) throw invalid();
            target = new byte[bytes];
            for (int i = 0; i < bytes; i++) target[i] = (byte) Integer.parseInt(fields[5].substring(i*2, i*2+2),16);
            maximum = n;
        }
    }
    private static IllegalArgumentException invalid() { return new IllegalArgumentException("Invalid JPM2 fragment metadata"); }
    private static Block[] blocks(JpmFragmentBook.Entry e) {
        String[] encoded = e.descriptor.split(";", -1);
        if (encoded.length < 1 || encoded.length > 16) throw invalid();
        Block[] ordered = new Block[encoded.length];
        long cost = 0; int length = 0;
        for (String text : encoded) {
            Block b = new Block(text);
            if (b.index < 0 || b.index >= ordered.length || ordered[b.index] != null) throw invalid();
            ordered[b.index] = b;
            length += b.pools.length; cost += b.maximum;
        }
        if (length != 16 || cost > MAX_PER_ADDRESS) throw invalid();
        return ordered;
    }
    private static void checkInterrupted() {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException("JPM2 recovery cancelled");
    }
    public static Result recover(String key) {
        JpmFragmentBook.Entry e = JpmFragmentBook.entry(key);
        return recover(key, e, false);
    }
    // Package-visible for tests of the portable SHA3 backend and corrupted data.
    static Result recover(String key, JpmFragmentBook.Entry e, boolean portableSha3) {
        Block[] blocks = blocks(e);
        StringBuilder prefix = new StringBuilder(16);
        long[] attempts = {0}; long maximum = 0;
        for (Block b : blocks) {
            checkInterrupted();
            maximum += b.maximum;
            prefix.append(search(key, prefix.toString(), b, attempts, portableSha3));
        }
        String address = prefix.toString();
        if (!JpmHash.address(address).equals(e.hash)) throw new IllegalStateException("JPM2 full hash mismatch: " + key);
        return new Result(address, attempts[0], maximum);
    }
    public static long maximum(String key) {
        long count = 0;
        for (Block b : blocks(JpmFragmentBook.entry(key))) count += b.maximum;
        return count;
    }
    private static String search(String key, String previous, Block b, long[] attempts, boolean portableSha3) {
        MessageDigest provider = null;
        try {
            if (!(portableSha3 && b.algorithm.startsWith("SHA3-"))) provider = MessageDigest.getInstance(b.algorithm);
        } catch (NoSuchAlgorithmException ex) {
            if (!b.algorithm.startsWith("SHA3-")) throw new IllegalStateException("Missing hash provider", ex);
        }
        for (String salt : b.salts) {
            byte[] fixed = ("JPM2|" + key + "|" + b.index + "|" + b.nonce + "|" + previous + "|" + salt + "|").getBytes(StandardCharsets.US_ASCII);
            byte[] input = Arrays.copyOf(fixed, fixed.length + b.pools.length);
            int[] digits = new int[b.pools.length];
            for (int i = 0; i < digits.length; i++) input[fixed.length+i] = (byte)b.pools[i].charAt(0);
            while (true) {
                if ((attempts[0]++ & 255) == 0) checkInterrupted();
                byte[] hash = provider == null ? JpmHash.sha3(input, b.target.length) : provider.digest(input);
                if (MessageDigest.isEqual(hash, b.target)) {
                    return new String(input, fixed.length, digits.length, StandardCharsets.US_ASCII);
                }
                // Mixed-radix odometer: each character has its own alphabet and cardinality.
                int position = digits.length - 1;
                for (; position >= 0; position--) {
                    if (++digits[position] < b.pools[position].length()) {
                        input[fixed.length+position] = (byte)b.pools[position].charAt(digits[position]);
                        break;
                    }
                    digits[position] = 0;
                    input[fixed.length+position] = (byte)b.pools[position].charAt(0);
                }
                if (position < 0) break;
            }
        }
        throw new IllegalStateException("JPM2 fragment has no preimage: " + key + " / " + b.index);
    }
}

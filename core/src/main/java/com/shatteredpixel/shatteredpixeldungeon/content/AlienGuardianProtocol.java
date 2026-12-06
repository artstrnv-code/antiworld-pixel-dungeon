// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

/** Shared balance constants and corrupted diagnostic lines. No game dependencies. */
public final class AlienGuardianProtocol {
    private AlienGuardianProtocol() {}
    public static final int HEALTH=750, PHASE_HEALTH=100;
    public static final int BLAST_DELAY=2, BLAST_PERIOD=3, SUMMON_PERIOD=4;
    public static final int FIRST_PHASE_CAP=8, EMERGENCY_CAP=16;
    public static final float EMERGENCY_RESISTANCE=.5f;
    private static final String[] LOGS={
        "┘п╬я┌я▐ п╠я▀ п╬п╢п╦п╫ п╥п╟п╨п╬п╫п╫я▀п╧ я│я┌я─п╬п╦я┌п╣п╩я▄п╫я▀п╧ я┘п╬п╢.",
        "- п²п╟ 99/99 я┐я─п╬п╡п╫я▐я┘, пЁп╢п╣ Undo п╫п╣ п╥п╟п©я─п╣я┴я▒п╫, п©п╬я│п╩п╣ п©п╬я│я┌п╟п╫п╬п╡п╨п╦ п╡п╬я│я│я┌п╟п╫п╬п╡п╩п╣п╫я▀ п╥п╬п╩п╬я┌п╬, я┘п╬п╢, я┌п╟п╧п╪п╣я─я▀, п╡п╬п╢п╟, п╫п╟пЁя─п╟п╢я▀ п╦ я└п╩п╟пЁп╦ п©п╬п╠п╣п╢я▀/п©п╬я─п╟п╤п╣п╫п╦я▐. пёя─п╬п╡п╣п╫я▄ 19 п╫п╟п╪п╣я─п╣п╫п╫п╬ п╥п╟п©я─п╣я┴п╟п╬я│я┌я▄я▌ п╢п╣п╧я│я┌п╡п╦п╧, п╡я▀п©п╬п╩п╫п╣п╫п╫п╬п╧ п╡ я─п╣п╟п╩я▄п╫п╬п╪ п╦пЁя─п╬п╡п╬п╪ п╢п╡п╦п╤п╨п╣ я│ `won=true`: 1, 2, 13, 17, 18, 22, 23, 53, 54, 58, 59, 83, 95, 100.",
        "- **86/100: п©п╬п╠п╣п╢п╟ п²п∙ п╢п╬п╨п╟п╥п╟п╫п╟ п╡ я█я┌п╬п╪ п©я─п╬пЁп╬п╫п╣.** п²п╣я┌ п╫п╦ п╢п╬п╨п╟п╥п╟я┌п╣п╩я▄я│я┌п╡п╟ п╫п╣п╬п©я─я┘п╬п╢п╦п╪п╬я│я┌п╦, п╫п╦ пЁп╟я─п╟п╫я┌п╦п╦ п╦я│п©я─п╟п╡п╫п╬я│я┌п╦ п╡я│п╣я┘ пЁп╬п╩п╬п╡п╬п╩п╬п╪п╬п╨.",
        "- п▒я─п╟я┐п╥п╣я─п╫я▀п╧ п╡п╦п╥я┐п╟п╩я▄п╫я▀п╧ п╥п╟п©я┐я│п╨ Chromium п╥п╟п╠п╩п╬п╨п╦я─п╬п╡п╟п╫ п╬п╨я─я┐п╤п╣п╫п╦п╣п╪ (`ERR_BLOCKED_BY_ADMINISTRATOR`); п╥п╢п╣я│я▄ п©я─п╬п╡п╣я─п╣п╫я▀ п©я─п╟п╡п╦п╩п╟╟ п╫п╣ п╬я┌п╬п╠я─п╟п╤п╣п╫п╦п╣ п╠я─п╟я┐п╥п╣я─п╟.",
        "п°п╣я┌п╬п╢ п©я─п╬п╡п╣я─п╨п╦: `п©п╟я─я│п╦п╫пЁ п╨п╟я─я┌я▀ Б├▓ п╫п╟я┤п╟п╩я▄п╫п╬п╣ я│п╬"
    };
    public static int logCount(){return LOGS.length;}
    public static String log(int index){return LOGS[index];}
    public static int healthFloor(boolean emergency,boolean started){return !emergency||!started?PHASE_HEALTH:0;}
}

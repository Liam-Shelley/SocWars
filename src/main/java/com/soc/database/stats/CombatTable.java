package com.soc.database.stats;

import java.util.UUID;

public abstract class CombatTable extends BaseGameTable {
    protected int kills = 0;
    public void grantKill() { this.kills++; }
    protected int deaths = 0;
    public void grantDeath() { this.deaths++; }

    protected long damageDealt = 0;
    public void dealDamage(int damage) { this.damageDealt += damage; }
    protected long damageTaken = 0;
    public void takeDamage(int damage) { this.damageTaken += damage; }

    protected int arrowsShot = 0;
    public void shootArrow() { this.arrowsShot++; }
    protected int arrowsHit = 0;
    public void hitArrow() { this.arrowsHit++; }

    protected int fireballsShot = 0;
    public void shootFireball() { this.fireballsShot++; }

    protected int t1chestsOpened = 0;
    public void openT1Chest() {
        this.t1chestsOpened++;
        this.addXp(5);
    }
    protected int t2chestsOpened = 0;
    public void openT2Chest() {
        this.t2chestsOpened++;
        this.addXp(10);
    }
    protected int t3chestsOpened = 0;
    public void openT3Chest() {
        this.t3chestsOpened++;
        this.addXp(20);
    }
    protected int t4chestsOpened = 0;
    public void openT4Chest() {
        this.t4chestsOpened++;
        this.addXp(30);
    }
    public void openChest(int tier) {
        switch (tier) {
            case 1 -> this.openT1Chest();
            case 2 -> this.openT2Chest();
            case 3 -> this.openT3Chest();
            case 4 -> this.openT4Chest();
        }
    }

    protected CombatTable(UUID player) {
        super(player);
    }

    public int getKills() {
        return this.kills;
    }
}

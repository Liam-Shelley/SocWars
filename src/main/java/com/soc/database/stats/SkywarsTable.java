package com.soc.database.stats;

import java.util.UUID;

public class SkywarsTable extends CombatTable {
    @Override
    public void win() {
        this.wins++;
        this.addXp(1000);
    }
    @Override
    public void lose() {
        this.losses++;
        this.addXp(30);
    }

    @Override
    public void grantKill() {
        this.kills++;
        this.addXp(75);
    }
    @Override
    public void grantDeath() {
        this.deaths++;
        this.addXp(5);
    }

    @Override
    public void dealDamage(int damage) {
        this.damageDealt += damage;
        this.addXp(damage);
    }

    @Override
    public void hitArrow() {
        this.arrowsHit++;
        this.addXp(8);
    }

    @Override
    public void shootFireball() {
        this.fireballsShot++;
        this.addXp(1);
    }

    protected int timesEliminated = 0;
    public void eliminate() {
        this.timesEliminated++;
        this.addXp(5);
    }
    protected int eliminations = 0;
    public void grantElimination() {
        this.eliminations++;
        this.addXp(200);
    }

    protected int voidDeaths = 0;
    public void fallInVoid() {
        this.voidDeaths++;
    }

    public SkywarsTable(UUID player) {
        super(player);
    }

    public SkywarsTable() {
        this(null);
    }

    @Override
    public String getTableName() {
        return "SKYWARS";
    }

    @Override
    public int getKills() {
        return super.kills + this.eliminations;
    }
}

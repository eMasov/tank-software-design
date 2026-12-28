package ru.mipt.bit.platformer;

import java.util.function.Consumer;

public final class ShootCommand implements Runnable {
    private final Tank shooter;
    private final int damage;
    private final Consumer<Bullet> register;

    public ShootCommand(Tank shooter, int damage, Consumer<Bullet> register) {
        this.shooter = shooter;
        this.damage = damage;
        this.register = register;
    }

    @Override
    public void run() {
        shooter.shoot(damage, register);
    }
}

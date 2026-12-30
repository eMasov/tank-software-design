package ru.mipt.bit.platformer;

/** Domain. Три состояния по доле оставшихся жизней. Состояния не хранят данные танка. */
enum DamageState implements TankState {
    LIGHT {
        @Override
        public float stepDuration(float normalDuration) {
            return normalDuration;
        }
    },
    MEDIUM {
        @Override
        public float stepDuration(float normalDuration) {
            return normalDuration * 2;
        }
    },
    HEAVY {
        @Override
        public float stepDuration(float normalDuration) {
            return normalDuration * 3;
        }

        @Override
        public boolean canShoot() {
            return false;
        }
    };

    static DamageState forHealth(int health, int maxHealth) {
        // Сравниваем доли без деления и округления на границах 15% и 70%.
        if (health * 100L > maxHealth * 70L) {
            return LIGHT;
        }
        if (maxHealth > 0 && health * 100L >= maxHealth * 15L) {
            return MEDIUM;
        }
        return HEAVY;
    }
}

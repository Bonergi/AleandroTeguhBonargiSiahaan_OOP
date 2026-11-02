package com.bonergi.frontend.commands;

import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.systems.BulletManager;

public class ShootCommand implements Command {
    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null && !player.isDestroyed()) {
            player.shootBullet(bulletManager);
        }
    }
}

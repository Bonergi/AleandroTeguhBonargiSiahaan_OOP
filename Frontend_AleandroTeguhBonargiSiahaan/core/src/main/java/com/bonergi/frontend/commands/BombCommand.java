package com.bonergi.frontend.commands;

import com.bonergi.frontend.objects.GameObject;
import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.systems.BulletManager;

import java.util.List;

public class BombCommand implements Command {
    private List<GameObject> entities;

    public BombCommand() {}

    public BombCommand(List<GameObject> entities) {
        this.entities = entities;
    }

    public void setEntities(List<GameObject> entities) {
        this.entities = entities;
    }

    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null && !player.isDestroyed()) {
            player.useBomb(bulletManager, entities);
        }
    }
}

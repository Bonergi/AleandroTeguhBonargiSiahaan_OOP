package com.bonergi.frontend.commands;

import com.bonergi.frontend.objects.Player;
import com.bonergi.frontend.objects.systems.BulletManager;

public interface Command {
    void execute(Player player, BulletManager bulletManager);
}

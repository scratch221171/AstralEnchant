package net.scratch221171.astralenchant.compat.create;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.create.handler.CreateEngineeringHandler;

public class CreateCompat {
    public static void registerCreateEvents() {
        // Createがレンチを判定するのと同じ順番。これより遅いと、ハンドルなどの操作が先に行われる
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, CreateEngineeringHandler::onRightClickBlock);
    }
}

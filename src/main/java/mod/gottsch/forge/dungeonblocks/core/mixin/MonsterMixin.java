/*
 * This file is part of  DungeonBlocks.
 * Copyright (c) 2026 Mark Gottschling (gottsch)
 *
 * All rights reserved.
 *
 * DungeonBlocks is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * DungeonBlocks is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with DungeonBlocks.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */
package mod.gottsch.forge.dungeonblocks.core.mixin;

import mod.gottsch.forge.dungeonblocks.core.block.SpawnNeutralLight;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets monsters spawn in the light of a {@link SpawnNeutralLight}, by leaving block light out of the
 * darkness check where such a block is all that lights the spot. The sky's part is vanilla's.
 *
 * <p>The target is named twice, its development name and its SRG one, with {@code remap = false}, in
 * place of a refmap: a mod that depends on this one then runs in development without any mixin setup
 * of its own.
 *
 * @author Mark Gottschling on 12/28/2026
 */
@Mixin(Monster.class)
public abstract class MonsterMixin {

    @Inject(method = {"isDarkEnoughToSpawn", "m_219009_"}, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private static void dungeonblocks_ignoreNeutralLight(ServerLevelAccessor accessor, BlockPos pos, RandomSource random,
                                                         CallbackInfoReturnable<Boolean> cir) {
        // world generation passes a WorldGenRegion, whose light is not ready to be followed
        if (!(accessor instanceof ServerLevel level) || !SpawnNeutralLight.isOnlyLight(level, pos)) {
            return;
        }
        int sky = level.getBrightness(LightLayer.SKY, pos);
        if (sky > random.nextInt(32)) {
            cir.setReturnValue(false);
            return;
        }
        int light = Math.max(0, sky - (level.isThundering() ? 10 : level.getSkyDarken()));
        cir.setReturnValue(light <= level.dimensionType().monsterSpawnLightTest().sample(random));
    }
}

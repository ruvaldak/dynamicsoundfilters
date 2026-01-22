/*
 * Copyright (c) 2023 Andre Schweiger
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.andre111.dynamicsf.mixin;

import java.util.Iterator;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import me.andre111.dynamicsf.DynamicSoundFilters;
import me.andre111.dynamicsf.interfaces.SourceWithID;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;

@Mixin(SoundEngine.class)
public abstract class MixinSoundSystem {

    // SHADOW: Allows us to access private fields directly
    @Shadow
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Inject(
        method = "tickInGameSound()V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;isStopped()Z",
            ordinal = 0
        ),
        // We still need locals here because we are inside a loop iteration
        locals = LocalCapture.CAPTURE_FAILHARD
    )
    public void onTickInGameSound(CallbackInfo ci, 
                    Iterator<Map.Entry<SoundInstance, ChannelAccess.ChannelHandle>> iterator,
                    Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> entry,
                    ChannelAccess.ChannelHandle channelHandle,
                    SoundInstance soundInstance) {
        
        channelHandle.execute(source -> {
            SourceWithID sourceWithID = (SourceWithID) source;
            DynamicSoundFilters.getFilterManager().updateSoundInstance(soundInstance, sourceWithID.getID());
        });
    }
    
    /**
     * IMPROVED: No longer captures 17 fragile local variables.
     * Instead, it looks up the handle from the map we shadowed above.
     */
    @Inject(
        method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/ChannelAccess$ChannelHandle;execute(Ljava/util/function/Consumer;)V",
            ordinal = 0
        )
    )
    public void onPlay(SoundInstance soundInstance, CallbackInfoReturnable<?> cir) {
        // Robust Lookup: Retrieve the handle directly from the map
        ChannelAccess.ChannelHandle channelHandle = this.instanceToChannel.get(soundInstance);
        
        if (channelHandle != null) {
            channelHandle.execute(source -> {
                SourceWithID sourceWithID = (SourceWithID) source;
                DynamicSoundFilters.getFilterManager().updateSoundInstance(soundInstance, sourceWithID.getID());
            });
        }
    }
}
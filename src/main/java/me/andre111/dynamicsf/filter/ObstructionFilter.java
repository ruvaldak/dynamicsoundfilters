/*
 * Copyright (c) 2023 Andre Schweiger
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.andre111.dynamicsf.filter;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.lwjgl.openal.EXTEfx;

import me.andre111.dynamicsf.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ObstructionFilter {
	private static int id = -1;
	
	private static boolean enabled = false;
	private static Map<SoundInstance, Float> obstructions = new HashMap<>();
	private static Queue<SoundInstance> toScan = new ConcurrentLinkedQueue<>();
	
	public static void reinit() {
		if(id > 0) EXTEfx.alDeleteFilters(id);
		
		id = EXTEfx.alGenFilters();
		if(id <= 0) return;
		
		// set fixed parameters
        EXTEfx.alFilteri(id, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_LOWPASS);
	}
	
	public static void updateGlobal(Minecraft client) {
		LiquidFilter.updateGlobal(client);
		
		if(client.level != null && client.player != null && client.isRunning()) {
			update(client);
		} else {
			reset();
		}
	}
	
	public static boolean updateSoundInstance(SoundInstance soundInstance) {
		if(id == -1) reinit();
		
		// process liquid filter
		float lowPassGain = 1.0f;
		float lowPassGainHF = 1.0f;
		if(LiquidFilter.updateSoundInstance(soundInstance)) {
			lowPassGain = LiquidFilter.getLowPassGain();
			lowPassGainHF = LiquidFilter.getLowPassGainHF();
		}
		
		// process this filter
		if(enabled && soundInstance.getAttenuation() == Attenuation.LINEAR) {
			Float obstructionAmount = obstructions.get(soundInstance);
			if(obstructionAmount == null) {
				toScan.add(soundInstance);
				obstructionAmount = 0.0f;
			}
			
			if(obstructionAmount > 0.01) {
				lowPassGain = lowPassGain * (1.0f - obstructionAmount);
				lowPassGainHF = lowPassGainHF * (1.0f - Mth.sqrt(obstructionAmount));
			}
		}
		if(lowPassGain >= 1.0f && lowPassGainHF >= 1.0f) return false;

        lowPassGain = Mth.clamp(lowPassGain, EXTEfx.AL_LOWPASS_MIN_GAIN, EXTEfx.AL_LOWPASS_MAX_GAIN);
        lowPassGainHF = Mth.clamp(lowPassGainHF, EXTEfx.AL_LOWPASS_MIN_GAINHF, EXTEfx.AL_LOWPASS_MAX_GAINHF);
		
        EXTEfx.alFilterf(id, EXTEfx.AL_LOWPASS_GAIN, lowPassGain);
        EXTEfx.alFilterf(id, EXTEfx.AL_LOWPASS_GAINHF, lowPassGainHF);
        
        return true;
	}
	
	public static int getID() {
		return id;
	}
	
	private static void reset() {
		enabled = false;
		obstructions.clear();
	}

	private static void update(Minecraft client) {
		enabled = Config.getData().obstructionFilter.enabled;
		if(!enabled) return;
		if(id == -1) reinit();
		
		// remove finished / stopped sounds
		obstructions.entrySet().removeIf(entry -> !client.getSoundManager().isActive(entry.getKey()));
		
		// add new sounds
		SoundInstance newSoundInstance = null;
		while((newSoundInstance = toScan.poll()) != null) obstructions.put(newSoundInstance, 0.0f);
		
		// update sound obstructions
		for(Map.Entry<SoundInstance, Float> e : obstructions.entrySet()) {
			float currentAmount = e.getValue();
			float nextAmount = getObstructionAmount(client, e.getKey());
			e.setValue((currentAmount * 3.0f + nextAmount) / 4.0f);
		}
	}
	
	private static float getObstructionAmount(Minecraft client, SoundInstance soundInstance) {
		float obstructionStep = Config.getData().obstructionFilter.obstructionStep;
		float obstructionMax = Config.getData().obstructionFilter.obstructionMax;
		
		// determine and validate positions
		Vec3 playerPosD = client.player.position().add(0, client.player.getEyeHeight(client.player.getPose()), 0);
		Vec3 soundPosD = new Vec3(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ());
		Vec3 currentPosD = soundPosD;
		if(Double.isNaN(playerPosD.x) || Double.isNaN(playerPosD.y) || Double.isNaN(playerPosD.z)) return 0;
		if(Double.isNaN(soundPosD.x) || Double.isNaN(soundPosD.y) || Double.isNaN(soundPosD.z)) return 0;
		BlockPos playerPos = BlockPos.containing(playerPosD);
		BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos(soundPosD.x, soundPosD.y, soundPosD.z);
		
		// check obstruction
		float obstruction = 0.0f;
		for(int i=0; i<100; i++) {
			// store previous positions and check for completion
			Vec3 prevPosD = currentPosD;
			if(playerPos.equals(currentPos)) return obstruction;
			
			// find smallest full block step "along line"
			boolean changeX = currentPos.getX() != playerPos.getX();
			boolean changeY = currentPos.getY() != playerPos.getY();
			boolean changeZ = currentPos.getZ() != playerPos.getZ();
			int nextBlockX = currentPos.getX() + (changeX ? (currentPos.getX() < playerPos.getX() ? 1 : -1) : 0);
			int nextBlockY = currentPos.getY() + (changeY ? (currentPos.getY() < playerPos.getY() ? 1 : -1) : 0);
			int nextBlockZ = currentPos.getZ() + (changeZ ? (currentPos.getZ() < playerPos.getZ() ? 1 : -1) : 0);
			double progressPercentX = changeX ? Math.abs((nextBlockX - soundPosD.x) / (playerPos.getX() - soundPosD.x)) : Double.POSITIVE_INFINITY;
			double progressPercentY = changeY ? Math.abs((nextBlockY - soundPosD.y) / (playerPos.getY() - soundPosD.y)) : Double.POSITIVE_INFINITY;
			double progressPercentZ = changeZ ? Math.abs((nextBlockZ - soundPosD.z) / (playerPos.getZ() - soundPosD.z)) : Double.POSITIVE_INFINITY;
			double progressPercent = Math.min(Math.min(progressPercentX, progressPercentY), progressPercentZ);
			
			// go to next block position
			currentPosD = new Vec3(soundPosD.x + (playerPosD.x - soundPosD.x) * progressPercent, soundPosD.y + (playerPosD.y - soundPosD.y) * progressPercent, soundPosD.z + (playerPosD.z - soundPosD.z) * progressPercent);
			currentPos.set(currentPosD.x, currentPosD.y, currentPosD.z);
			
			// check for obstruction and add amount
			BlockState blockState = client.level.getBlockState(currentPos);
			if(blockState.isCollisionShapeFullBlock(client.level, currentPos)) {
				Identifier blockID = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());
				float newObstruction = Config.getData().obstructionFilter.highObstructionBlocks.contains(blockID) ? obstructionStep * 2.0f : obstructionStep;
				obstruction += newObstruction * currentPosD.distanceTo(prevPosD);
				if(obstruction > obstructionMax) return obstructionMax;
			}
		}
		
		return obstruction;
	}
}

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
package me.andre111.dynamicsf.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

public class ConfigDataReverbFilter {
	public static final List<Identifier> DEFAULT_LOW_REVERB_BLOCKS = new ArrayList<>();
	public static final List<Identifier> DEFAULT_HIGH_REVERB_BLOCKS = new ArrayList<>();
	static {
		for(Block block : BuiltInRegistries.BLOCK) {
			Identifier blockID = BuiltInRegistries.BLOCK.getKey(block);
			BlockState state = block.defaultBlockState();
			
			// special overrides
			if(state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).isEmpty()) {
				continue;
			}
			if(block instanceof FlowerPotBlock) {
				DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
				continue;
			}
			
			SoundType soundGroup = state.getSoundType();
			// Groups in comments are skipped -> mid reverb
			// INTENTIONALLY_EMPTY
			if(soundGroup == SoundType.WOOD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// GRAVEL
			if(soundGroup == SoundType.GRASS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.LILY_PAD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.STONE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.METAL) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.GLASS) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.WOOL) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// SAND
			if(soundGroup == SoundType.SNOW) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.POWDER_SNOW) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// LADDER, ANVIL
			if(soundGroup == SoundType.SLIME_BLOCK) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.HONEY_BLOCK) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.WET_GRASS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// CORAL, BAMBOO, BAMBOO_SAPLING, SCAFFOLDING
			if(soundGroup == SoundType.SWEET_BERRY_BUSH) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.CROP) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.HARD_CROP) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.VINE) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.NETHER_WART) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// LANTERN, NETHER_STEM, NYLIUM, FUNGUS
			if(soundGroup == SoundType.ROOTS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SHROOMLIGHT) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.WEEPING_VINES) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.TWISTING_VINES) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// SOUL_SAND, SOUL_SOIL
			if(soundGroup == SoundType.BASALT) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// WART_BLOCK, NETHERRACK
			if(soundGroup == SoundType.NETHER_BRICKS) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// NETHER_SPROUTS, NETHER_ORE
			if(soundGroup == SoundType.BONE_BLOCK) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.NETHERITE_BLOCK) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.ANCIENT_DEBRIS) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.LODESTONE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// CHAIN, NETHER_GOLD_ORE
			if(soundGroup == SoundType.GILDED_BLACKSTONE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// CANDLE
			if(soundGroup == SoundType.AMETHYST) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// AMETHYST_CLUSTER, SMALL_AMETHYST_BUD, MEDIUM_AMETHYST_BUD, LARGE_AMETHYST_BUD
			if(soundGroup == SoundType.TUFF) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.CALCITE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.DRIPSTONE_BLOCK) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.POINTED_DRIPSTONE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.COPPER) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.CAVE_VINES) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SPORE_BLOSSOM) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.AZALEA) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.FLOWERING_AZALEA) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.MOSS_CARPET) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.PINK_PETALS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.MOSS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.BIG_DRIPLEAF) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SMALL_DRIPLEAF) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// ROOTED_DIRT, HANGING_ROOTS
			if(soundGroup == SoundType.AZALEA_LEAVES) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SCULK_SENSOR) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SCULK_CATALYST) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SCULK) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SCULK_VEIN) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.SCULK_SHRIEKER) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// GLOW_LICHEN
			if(soundGroup == SoundType.DEEPSLATE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.DEEPSLATE_BRICKS) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.DEEPSLATE_TILES) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.POLISHED_DEEPSLATE) DEFAULT_HIGH_REVERB_BLOCKS.add(blockID);
			// FROGLIGHT, FROGSPAWN
			if(soundGroup == SoundType.MANGROVE_ROOTS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.MUDDY_MANGROVE_ROOTS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.MUD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.MUD_BRICKS) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.PACKED_MUD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// HANGING_SIGN, NETHER_WOOD_HANGING_SIGN, BAMBOO_WOOD_HANGING_SIGN
			if(soundGroup == SoundType.BAMBOO_WOOD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.NETHER_WOOD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.CHERRY_WOOD) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// CHERRY_SAPLING
			if(soundGroup == SoundType.CHERRY_LEAVES) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// CHERRY_WOOD_HANGING_SIGN
			if(soundGroup == SoundType.CHISELED_BOOKSHELF) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			// SUSPICIOUS_SAND, SUSPICIOUS_GRAVEL, DECORATED_POT, DECORATED_POT_SHATTER
			if(soundGroup == SoundType.SPONGE) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
			if(soundGroup == SoundType.WET_SPONGE) DEFAULT_LOW_REVERB_BLOCKS.add(blockID);
		}
	}
	
	public boolean enabled = true;
	
	public float reverbPercent = 1.0f;
	
	public int maxBlocks = 1024;
	public boolean checkSky = true;
	
	public List<String> dimensionBaseReverb = Arrays.asList("minecraft:the_nether;1.0");
	public List<Identifier> lowReverbBlocks = new ArrayList<>(DEFAULT_LOW_REVERB_BLOCKS);
	public List<Identifier> highReverbBlocks = new ArrayList<>(DEFAULT_HIGH_REVERB_BLOCKS);
	
	public float density = 0.2f;
	public float diffusion = 0.6f;
	public float gain = 0.15f;
	public float gainHF = 0.8f;
	public float minDecayTime = 0.1f;
	public float decayHFRatio = 0.7f;
	public float airAbsorptionGainHF = 0.99f;
	public float reflectionsGainBase = 0.05f;
	public float reflectionsGainMultiplier = 0.05f;
	public float reflectionsDelayMultiplier = 0.025f;
	public float lateReverbGainBase = 1.26f;
	public float lateReverbGainMultiplier = 0.1f;
	public float lateReverbDelayMultiplier = 0.01f;
	
	
	//-----------------------------------------------------------------------
	private transient boolean cached = false;
	private transient Map<Identifier, Float> dimensionBaseReverbMap = new HashMap<>();
	
	private void calculateCache() {
		if(!cached) {
			dimensionBaseReverbMap = ConfigHelper.parseToMap(dimensionBaseReverb, Identifier::parse, Float::parseFloat);
			
			cached = true;
		}
	}
	
	public void recalculateCache() {
		cached = false;
		calculateCache();
	}
	
	public float getDimensionBaseReverb(Identifier dimension) {
		calculateCache();
		
		if(dimensionBaseReverbMap.containsKey(dimension)) {
			return dimensionBaseReverbMap.get(dimension);
		}
		
		return 0f;
	}
	
}

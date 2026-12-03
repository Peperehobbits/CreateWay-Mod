package com.peperehobbits.createwaymod.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.Optional;

public class MercuryUraniumVeinFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation MERCURY_STONE =
        ResourceLocation.fromNamespaceAndPath("stellaris", "mercury_stone");
    private static final ResourceLocation MERCURY_URANIUM_ORE =
        ResourceLocation.fromNamespaceAndPath("stellaris", "mercury_uranium_ore");
    private static final ResourceLocation RAW_URANIUM_BLOCK =
        ResourceLocation.fromNamespaceAndPath("createnuclear", "raw_uranium_block");

    public MercuryUraniumVeinFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        Optional<Block> hostBlock = BuiltInRegistries.BLOCK.getOptional(MERCURY_STONE);
        Optional<Block> oreBlock = BuiltInRegistries.BLOCK.getOptional(MERCURY_URANIUM_ORE);
        if (hostBlock.isEmpty() || oreBlock.isEmpty()) {
            return false;
        }

        BlockState hostState = hostBlock.get().defaultBlockState();
        BlockState oreState = oreBlock.get().defaultBlockState();
        Optional<BlockState> rawUraniumState = BuiltInRegistries.BLOCK.getOptional(RAW_URANIUM_BLOCK)
            .map(Block::defaultBlockState);

        BlockPos origin = context.origin();
        RandomSource random = context.random();
        int centerX = origin.getX();
        int centerY = origin.getY();
        int centerZ = origin.getZ();
        int placedBlocks = 0;
        BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();

        for (int step = 0; step < 32; step++) {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x * x + y * y + z * z > 2 || random.nextInt(4) == 0) {
                            continue;
                        }

                        candidate.set(centerX + x, centerY + y, centerZ + z);
                        if (!context.level().getBlockState(candidate).is(hostState.getBlock())) {
                            continue;
                        }

                        BlockState state = rawUraniumState.isPresent() && random.nextInt(8) == 0
                            ? rawUraniumState.get()
                            : oreState;
                        if (context.level().setBlock(candidate, state, 2)) {
                            placedBlocks++;
                        }
                    }
                }
            }

            centerX = clamp(centerX + random.nextInt(3) - 1, origin.getX() - 5, origin.getX() + 5);
            centerY = clamp(centerY + random.nextInt(3) - 1, origin.getY() - 4, origin.getY() + 4);
            centerZ = clamp(centerZ + random.nextInt(3) - 1, origin.getZ() - 5, origin.getZ() + 5);
        }

        return placedBlocks > 0;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

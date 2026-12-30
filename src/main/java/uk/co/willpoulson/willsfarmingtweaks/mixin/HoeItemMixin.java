package uk.co.willpoulson.willsfarmingtweaks.mixin;


import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HoeItem.class)
public class HoeItemMixin {

    @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
    private void harvestCropsWithHoe(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        World world = context.getWorld();

        // Exit if not on the server or the world is not a ServerWorld
        if (world.isClient() || !(world instanceof ServerWorld)) {
            return;
        }

        BlockPos pos = context.getBlockPos();
        Block block = world.getBlockState(pos).getBlock();

        // Exit if the block is not a crop or the crop is not mature
        if (
            !(block instanceof CropBlock cropBlock) ||
            !cropBlock.isMature(world.getBlockState(pos)))
        {
            return;
        }

        // Get the radius for the hoe, exit if it's not a valid hoe
        Item hoeItem = context.getStack().getItem();
        int radius = getRadiusForHoe(hoeItem);
        if (radius < 0) {
            return;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        boolean harvested = false;

        PlayerEntity player = context.getPlayer();
        if (player == null) return;
        if (player.isSneaking()) radius = 0;

        // Iterate through nearby blocks within the specified radius
        // Visit the clicked crop first, then expand by one square ring at a time.
        harvest:
        for (int ring = 0; ring <= radius; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    if (context.getStack().isEmpty()) break harvest;
                    BlockPos nearbyPos = pos.add(dx, 0, dz);
                    if (!serverWorld.isChunkLoaded(nearbyPos) || !serverWorld.canPlayerModifyAt(player, nearbyPos)) continue;
                    BlockState before = serverWorld.getBlockState(nearbyPos);
                    if (!(before.getBlock() instanceof CropBlock crop) || !crop.isMature(before)) continue;
                    if (!serverWorld.setBlockState(nearbyPos, crop.withAge(0))) continue;
                    Block.dropStacks(before, serverWorld, nearbyPos);
                    context.getStack().damage(1, player, p -> p.sendToolBreakStatus(context.getHand()));
                    harvested = true;
                }
            }
        }

        if (harvested) {
            serverWorld.playSound(
                null,
                pos,
                SoundEvents.BLOCK_CROP_BREAK,
                SoundCategory.BLOCKS,
                1.0F,
                1.0F
            );

            cir.setReturnValue(ActionResult.SUCCESS);
        }
    }

    @Unique
    private int getRadiusForHoe(Item hoeItem) {
        if (hoeItem == Items.WOODEN_HOE) {
            return 0; // Single block
        } else if (hoeItem == Items.STONE_HOE) {
            return 1; // 3x3 area
        } else if (hoeItem == Items.IRON_HOE || hoeItem == Items.GOLDEN_HOE) {
            return 2; // 5x5 area
        } else if (hoeItem == Items.DIAMOND_HOE) {
            return 3; // 7x7 area
        } else if (hoeItem == Items.NETHERITE_HOE) {
            return 4; // 9x9 area
        } else {
            return -1; // Not a valid hoe
        }
    }
}
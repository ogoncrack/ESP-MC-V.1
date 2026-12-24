package dev.baselocator;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Scanner {
    record Target(AABB box, Category category) {}
    record Anchor(Vec3 point, Category category) {}

    static List<Target> blocks = List.of();
    static List<Anchor> groups = List.of();

    static void scan(Minecraft mc) {
        Map<BlockPos, Category> found = new HashMap<>();
        List<Target> targets = new ArrayList<>();
        BlockPos me = mc.player.blockPosition();
        int r = Config.range;
        for (int cx = (me.getX() - r) >> 4; cx <= (me.getX() + r) >> 4; cx++) {
            for (int cz = (me.getZ() - r) >> 4; cz <= (me.getZ() + r) >> 4; cz++) {
                if (!(mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) continue;
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection s = sections[i];
                    if (s.hasOnlyAir() || !s.maybeHas(st -> Category.of(st) != null)) continue;
                    int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
                    for (int n = 0; n < 4096; n++) {
                        int x = n & 15, z = (n >> 4) & 15, y = n >> 8;
                        Category c = Category.of(s.getBlockState(x, y, z));
                        if (c == null || !c.enabled) continue;
                        BlockPos pos = new BlockPos((cx << 4) + x, baseY + y, (cz << 4) + z);
                        if (!pos.closerThan(me, r)) continue;
                        found.put(pos, c);
                        targets.add(new Target(new AABB(pos).deflate(0.05), c));
                    }
                }
            }
        }
        blocks = targets;
        groups = group(found);
    }

    /** One anchor per cluster of touching same-category blocks, to cut tracer clutter. */
    private static List<Anchor> group(Map<BlockPos, Category> found) {
        List<Anchor> result = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (Map.Entry<BlockPos, Category> start : found.entrySet()) {
            if (!seen.add(start.getKey())) continue;
            Deque<BlockPos> queue = new ArrayDeque<>(List.of(start.getKey()));
            double x = 0, y = 0, z = 0;
            int count = 0;
            while (!queue.isEmpty()) {
                BlockPos p = queue.pop();
                x += p.getX() + 0.5;
                y += p.getY() + 0.5;
                z += p.getZ() + 0.5;
                count++;
                for (BlockPos next : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) {
                    if (found.get(next) == start.getValue() && !seen.contains(next)) {
                        BlockPos copy = next.immutable();
                        seen.add(copy);
                        queue.add(copy);
                    }
                }
            }
            result.add(new Anchor(new Vec3(x / count, y / count, z / count), start.getValue()));
        }
        return result;
    }
}

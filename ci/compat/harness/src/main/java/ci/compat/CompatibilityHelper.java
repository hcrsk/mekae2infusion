package ci.compat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
/** Runs the original persistence assertions on a production ServerLevel. */
public record CompatibilityHelper(ServerLevel getLevel, BlockPos origin) {
    public BlockPos absolutePos(BlockPos relative) { return origin.offset(relative); }
    public void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public void succeed() {}
}

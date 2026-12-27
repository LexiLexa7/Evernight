package evernight.modules.impl;

import arc.math.geom.Point2;
import arc.struct.IntSet;
import evernight.modules.api.BlockListSetting;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.world.Block;
import mindustry.world.Build;
import mindustry.world.Tile;
import mindustry.world.blocks.ConstructBlock;
import java.util.List;

import static mindustry.core.World.toTile;

public final class BlockSpawnerModule extends SpawnerModule<Block>{
    private static final int placementRadius = 8;

    public BlockSpawnerModule(){
        super("Block Spawner", "Place selected blocks near the cursor in single player or as host.",
            BlockListSetting.builder("evernight-block-spawner")
                .name("Blocks")
                .description("Choose blocks in placement order. Search by name or ID.")
                .filter(block -> block.placeablePlayer && block.canBeBuilt() && !block.isFloor() && !block.isAir())
                .defaultValue("copper-wall"));
    }

    @Override
    protected void spawn(Block type, Unit owner, float x, float y){
        place(type, owner, x, y, 0, null);
    }

    @Override
    protected void spawnAll(List<Block> selected, Unit owner, float x, float y){
        IntSet placed = new IntSet();
        for(Block type : selected){
            trySpawn(type, () -> place(type, owner, x, y, placementRadius, placed));
        }
    }

    private void place(Block type, Unit owner, float x, float y, int radius, IntSet placed){
        if(type.isBanned() || !type.unlockedNowHost() || !type.isPlaceable() || !type.environmentBuildable()
            || type.isOverPlacementLimit(owner.team)) return;

        int tx = toTile(x - type.offset), ty = toTile(y - type.offset);
        byte rotation = type.rotate && Vars.control != null && Vars.control.input != null ? (byte)Vars.control.input.rotation : 0;
        if(tryPlace(type, owner, tx, ty, rotation, placed)) return;
        for(int r = 1; r <= radius; r++){
            for(int dx = -r; dx <= r; dx++){
                if(tryPlace(type, owner, tx + dx, ty - r, rotation, placed)
                    || tryPlace(type, owner, tx + dx, ty + r, rotation, placed)) return;
            }
            for(int dy = 1 - r; dy < r; dy++){
                if(tryPlace(type, owner, tx - r, ty + dy, rotation, placed)
                    || tryPlace(type, owner, tx + r, ty + dy, rotation, placed)) return;
            }
        }
    }

    private boolean tryPlace(Block type, Unit owner, int x, int y, byte rotation, IntSet placed){
        Team team = owner.team;
        if(!Build.validPlace(type, team, x, y, rotation)) return false;
        Tile tile = Vars.world.tile(x, y);
        if(placed != null){
            int offset = type.sizeOffset;
            for(int dx = 0; dx < type.size; dx++){
                for(int dy = 0; dy < type.size; dy++){
                    if(placed.contains(Point2.pack(x + offset + dx, y + offset + dy))) return false;
                }
            }
            tile.getLinkedTilesAs(type, other -> placed.add(other.pos()));
        }
        ConstructBlock.constructed(tile, type, owner, rotation, team, null);
        return true;
    }
}

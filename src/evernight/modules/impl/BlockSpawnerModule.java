package evernight.modules.impl;

import arc.math.geom.Point2;
import arc.struct.IntSet;
import evernight.modules.api.BlockListSetting;
import mindustry.Vars;
import mindustry.game.Rules;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.world.Block;
import mindustry.world.Build;
import mindustry.world.Tile;
import mindustry.world.blocks.ConstructBlock;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BuildVisibility;
import java.util.List;

import static mindustry.core.World.toTile;

public final class BlockSpawnerModule extends SpawnerModule<Block>{
    private static final int placementRadius = 8;

    public BlockSpawnerModule(){
        super("Block Spawner", "Place selected blocks and cores in single player or as host.",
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
        if(type.isBanned() || !type.environmentBuildable() || type.isOverPlacementLimit(owner.team)) return;
        if(!(type instanceof CoreBlock) && (!type.unlockedNowHost() || !type.isPlaceable())) return;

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
        if(!validPlace(type, team, x, y, rotation)) return false;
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

    private boolean validPlace(Block type, Team team, int x, int y, int rotation){
        if(!(type instanceof CoreBlock)) return Build.validPlace(type, team, x, y, rotation);

        Rules rules = Vars.state.rules;
        boolean original = rules.coreBuildAndConfig;
        boolean revealed = type.buildVisibility == BuildVisibility.coreZoneOnly && rules.revealedBlocks.add(type);
        rules.coreBuildAndConfig = true;
        try{
            return type.isPlaceable() && Build.validPlace(type, team, x, y, rotation);
        }finally{
            rules.coreBuildAndConfig = original;
            if(revealed) rules.revealedBlocks.remove(type);
        }
    }
}

package evernight.modules.api;

import mindustry.Vars;
import mindustry.world.Block;

public final class BlockListSetting extends ContentListSetting<Block>{
    private BlockListSetting(Builder builder){
        super(builder);
    }

    @Override
    protected int registrySize(){
        return Vars.content.blocks().size;
    }

    @Override
    protected void collect(){
        for(Block block : Vars.content.blocks()){
            add(block, block.name, label(block), block.name, block);
        }
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends ContentListSetting.Builder<Block, Builder>{
        private Builder(String key){
            super(key);
        }

        @Override
        public BlockListSetting build(){
            return new BlockListSetting(this);
        }
    }
}

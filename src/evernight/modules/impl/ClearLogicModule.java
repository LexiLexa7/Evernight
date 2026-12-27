package evernight.modules.impl;

import evernight.modules.api.Category;
import evernight.modules.api.Module;
import evernight.utils.ProcessorWipe;
import mindustry.Vars;

public class ClearLogicModule extends Module{
    public ClearLogicModule(){
        super("Clear logic", "Clears processor code and links, canvases and messages once", Category.WORLD);
    }

    @Override
    public void onEnable(){
        if(Vars.player == null || Vars.state == null || !Vars.state.isGame()){
            setEnabled(false, "Clear logic: open a world first");
            return;
        }

        String message = "Clear logic: interrupted";
        try{
            ProcessorWipe.clear();
            message = "Clear logic: finished";
        }finally{
            setEnabled(false, message);
        }
    }

    @Override
    public void onUpdate(){
    }
}

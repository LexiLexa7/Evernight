package evernight.modules.api;

import arc.Core;
import arc.util.Strings;

public final class DoubleSetting extends Setting<Double>{
    private final double minValue;
    private final double maxValue;
    private final double stepValue;
    private static final int maxDecimals = 8;
    private final double sliderMin, sliderMax;
    private final boolean onSliderRelease, noSlider;
    private final int decimalPlaces;

    private DoubleSetting(Builder builder){
        super(builder);

        double min = Double.isNaN(builder.minValue) ? Math.min(0.0, builder.defaultValue) : builder.minValue;
        double max = Double.isNaN(builder.maxValue) ? Math.max(builder.defaultValue, min + 1.0) : builder.maxValue;

        if(min > max){
            double swap = min;
            min = max;
            max = swap;
        }

        this.minValue = min;
        this.maxValue = max;
        this.stepValue = builder.stepValue > 0.0 ? builder.stepValue : 0.01;
        sliderMin = Math.max(min, builder.sliderMin);
        sliderMax = Math.min(max, builder.sliderMax);
        noSlider = builder.noSlider || sliderMin >= sliderMax;
        onSliderRelease = builder.onSliderRelease;
        decimalPlaces = builder.decimalPlaces < 0 ? decimals() : builder.decimalPlaces;
        this.value = normalize(builder.defaultValue);
    }

    public double minValue(){
        return minValue;
    }

    public double maxValue(){
        return maxValue;
    }

    public double stepValue(){
        return stepValue;
    }

    public float floatValue(){
        return value == null ? (float)defaultValue.doubleValue() : value.floatValue();
    }

    public int intValue(){
        return (int)Math.round(floatValue());
    }

    public double sliderMin(){
        return sliderMin;
    }

    public double sliderMax(){
        return sliderMax;
    }

    public boolean onSliderRelease(){
        return onSliderRelease;
    }

    public boolean noSlider(){
        return noSlider;
    }

    @Override
    public void load(){
        if(Core.settings == null) return;

        Object stored = Core.settings.get(key, null);
        double loaded;

        if(stored instanceof Number number){
            loaded = number.doubleValue();
        }else if(stored instanceof String text){
            try{
                loaded = Double.parseDouble(text);
            }catch(NumberFormatException e){
                loaded = defaultValue;
            }
        }else{
            loaded = defaultValue;
        }

        value = normalize(loaded);
    }

    @Override
    public String displayValue(){
        return format(value);
    }

    public String format(double number){
        return Strings.fixed((float)number, decimalPlaces);
    }

    private int decimals(){
        double step = Math.abs(stepValue);
        int decimals = 0;

        while(decimals < maxDecimals && Math.abs(step - Math.round(step)) > 0.000001){
            step *= 10.0;
            decimals++;
        }

        return decimals;
    }

    @Override
    protected Double normalize(Double next){
        double result = next == null || !Double.isFinite(next) ? defaultValue : next;
        result = Math.max(minValue, Math.min(maxValue, result));
        return result;
    }

    @Override
    protected void save(){
        if(Core.settings == null) return;

        Core.settings.put(key, floatValue());
    }

    public static Builder builder(String key){
        return new Builder(key);
    }

    public static final class Builder extends Setting.Builder<Double, Builder>{
        private double minValue = Double.NaN;
        private double maxValue = Double.NaN;
        private double stepValue = 0.01;
        private double sliderMin = Double.NEGATIVE_INFINITY, sliderMax = Double.POSITIVE_INFINITY;
        private boolean noSlider, onSliderRelease;
        private int decimalPlaces = -1;

        private Builder(String key){
            super(key);
        }

        public Builder min(double min){
            minValue = min;
            return this;
        }

        public Builder max(double max){
            maxValue = max;
            return this;
        }

        public Builder defaultValue(double defaultValue){
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder range(double min, double max){
            this.minValue = min;
            this.maxValue = max;
            return this;
        }

        public Builder step(double step){
            this.stepValue = step;
            return this;
        }

        public Builder sliderMin(double min){
            sliderMin = min;
            return this;
        }

        public Builder sliderMax(double max){
            sliderMax = max;
            return this;
        }

        public Builder sliderRange(double min, double max){
            return sliderMin(Math.min(min, max)).sliderMax(Math.max(min, max));
        }

        public Builder decimalPlaces(int places){
            decimalPlaces = Math.max(0, Math.min(maxDecimals, places));
            return this;
        }

        public Builder onSliderRelease(){
            onSliderRelease = true;
            return this;
        }

        public Builder noSlider(){
            noSlider = true;
            return this;
        }

        public DoubleSetting build(){
            return new DoubleSetting(this);
        }
    }
}

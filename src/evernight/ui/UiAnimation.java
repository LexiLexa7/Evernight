package evernight.ui;

final class UiAnimation{
    private final float speed;
    private final float threshold;
    private float value;

    UiAnimation(float initialValue, float speed, float threshold){
        this.value = initialValue;
        this.speed = speed;
        this.threshold = threshold;
    }

    float update(float target, float delta){
        float difference = target - value;

        if(Math.abs(difference) <= threshold){
            value = target;
            return value;
        }

        float clampedDelta = Math.max(0f, Math.min(delta, 0.1f));
        value += difference * (1f - (float)Math.exp(-speed * clampedDelta));

        if(Math.abs(target - value) <= threshold){
            value = target;
        }

        return value;
    }
}

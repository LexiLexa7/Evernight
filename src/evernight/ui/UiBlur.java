package evernight.ui;

import arc.Core;
import arc.graphics.Gl;
import arc.graphics.Texture;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.util.Log;

final class UiBlur{
    private static final String vertexShader = """
        attribute vec4 a_position;
        attribute vec4 a_color;
        uniform mat4 u_projTrans;
        varying vec4 v_color;
        void main(){
            v_color = a_color;
            v_color.a = v_color.a * (255.0 / 254.0);
            gl_Position = u_projTrans * a_position;
        }
        """;
    private static final String fragmentShader = """
        varying vec4 v_color;
        uniform sampler2D u_texture;
        uniform vec2 u_screenSize;
        uniform float u_radius;
        const vec3 weights = vec3(0.40262, 0.24420, 0.05449);

        vec3 blurRow(vec2 uv, vec2 dx){
            return weights.x * texture2D(u_texture, uv).rgb
                 + weights.y * (texture2D(u_texture, uv + dx).rgb + texture2D(u_texture, uv - dx).rgb)
                 + weights.z * (texture2D(u_texture, uv + 2.0 * dx).rgb + texture2D(u_texture, uv - 2.0 * dx).rgb);
        }

        void main(){
            vec2 uv = gl_FragCoord.xy / u_screenSize;
            vec2 dx = vec2(u_radius / u_screenSize.x, 0.0);
            vec2 dy = vec2(0.0, u_radius / u_screenSize.y);
            vec3 sum = weights.x * blurRow(uv, dx)
                     + weights.y * (blurRow(uv + dy, dx) + blurRow(uv - dy, dx))
                     + weights.z * (blurRow(uv + 2.0 * dy, dx) + blurRow(uv - 2.0 * dy, dx));
            gl_FragColor = vec4(sum, 1.0) * v_color;
        }
        """;

    private static Texture capture;
    private static TextureRegion region;
    private static Shader shader;
    private static long capturedFrame = -1;
    private static boolean unavailable;

    private UiBlur(){
    }

    static void capture(){
        if(unavailable) return;

        int width = Core.graphics.getBackBufferWidth();
        int height = Core.graphics.getBackBufferHeight();
        if(width <= 0 || height <= 0) return;

        long frame = Core.graphics.getFrameId();
        if(capture != null && capturedFrame == frame && capture.width == width && capture.height == height) return;

        Draw.flush();
        if(shader == null){
            try{
                shader = new Shader(vertexShader, fragmentShader);
            }catch(IllegalArgumentException error){
                unavailable = true;
                Log.warn("Evernight: UI blur disabled: @", error.getMessage());
                return;
            }
        }
        if(capture == null || capture.width != width || capture.height != height){
            release();
            capture = new Texture(width, height);
            capture.setFilter(Texture.TextureFilter.linear);
            capture.setWrap(Texture.TextureWrap.clampToEdge);
            region = new TextureRegion(capture);
        }

        capture.bind(0);
        Gl.copyTexSubImage2D(Gl.texture2d, 0, 0, 0, 0, 0, width, height);
        capturedFrame = frame;
    }

    static void release(){
        if(capture != null) capture.dispose();
        capture = null;
        region = null;
    }

    static void dispose(){
        release();
        if(shader != null) shader.dispose();
        shader = null;
    }

    static void draw(float x, float y, float width, float height, float alpha){
        if(capture == null || width <= 0f || height <= 0f || alpha <= 0f) return;

        float radius = Math.max(1f, capture.height / 1080f * UiTheme.blurRadius);
        Draw.shader(shader);
        shader.bind();
        shader.setUniformf("u_screenSize", capture.width, capture.height);
        shader.setUniformf("u_radius", radius);
        Draw.color(1f, 1f, 1f, alpha);
        Draw.rect(region, x + width / 2f, y + height / 2f, width, height);
        Draw.color();
        Draw.shader();
    }
}

package br.aura.superai;
import android.graphics.*;import android.graphics.drawable.Drawable;import android.os.Build;
final class GlassDrawable extends Drawable {
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG); float x=.5f,y=.12f; final float radius; final boolean advanced; private RuntimeShader shader;
    GlassDrawable(float r,boolean a){radius=r;advanced=a; if(a&&Build.VERSION.SDK_INT>=33)try{shader=new RuntimeShader("uniform float2 size; uniform float2 touch; half4 main(float2 p){float2 uv=p/size; float2 v=uv-touch; float d=length(v); float edge=1.0-smoothstep(0.0,0.08,min(min(uv.x,1.0-uv.x),min(uv.y,1.0-uv.y))); float2 bend=uv+v*edge*0.14; float light=exp(-5.0*d*d); float wave=0.5+0.5*sin(8.0*bend.x+5.0*bend.y); float3 col=mix(float3(0.035,0.09,0.17),float3(0.12,0.31,0.55),wave*0.55+light*0.35); float spec=pow(max(0.0,1.0-abs(uv.x+uv.y-0.45-touch.x*0.5)),18.0); col+=float3(0.28,0.43,0.56)*edge*light+float3(0.09,0.16,0.23)*spec; return half4(col*0.88,0.88);}");}catch(RuntimeException ignored){shader=null;}}
    void touch(float a,float b){x=Math.max(0,Math.min(1,a));y=Math.max(0,Math.min(1,b));invalidateSelf();}
    public void draw(Canvas c){RectF r=new RectF(getBounds());if(r.width()<=0||r.height()<=0)return;
        if(shader!=null&&c.isHardwareAccelerated()){shader.setFloatUniform("size",r.width(),r.height());shader.setFloatUniform("touch",x,y);paint.setShader(shader);}else paint.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,new int[]{0xDF24476A,0xD9132744,0xEC0B1D35},null,Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);c.drawRoundRect(r,radius,radius,paint);paint.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,new int[]{0xA9B6E9FF,0x267EB6FF,0x6183B6DD},null,Shader.TileMode.CLAMP));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f);r.inset(1,1);c.drawRoundRect(r,radius,radius,paint);paint.setShader(null);paint.setStyle(Paint.Style.FILL);}
    public void setAlpha(int a){paint.setAlpha(a);invalidateSelf();}public void setColorFilter(ColorFilter f){paint.setColorFilter(f);invalidateSelf();}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}

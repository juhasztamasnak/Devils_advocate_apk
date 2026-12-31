package hu.ordogugyvedje.jatek;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.content.Context;

final class Stage extends Drawable {
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fold = new Path();
    private Shader light, silk;
    private float width, height;

    protected void onBoundsChange(Rect b) {
        width = b.width();
        height = Math.max(1, Math.min(b.height(), width * 1.65f));
        light = new RadialGradient(width/2, 0, height * .8f,
            new int[]{0xff751e2c, 0xff310f19, 0xff100e12}, null, Shader.TileMode.CLAMP);
        silk = new LinearGradient(0,0, Math.max(1,width*.07f), -width*.012f,
            new int[]{0xff27030d,0xff821426,0xffb53441,0xff580b1b,0xff27030d},null,Shader.TileMode.REPEAT);
        fold.reset();
        fold.moveTo(0,0);
        fold.lineTo(width*.32f,0);
        fold.quadTo(width*.22f,height*.24f,width*.045f,height*.31f);
        fold.lineTo(width*.08f,height*.48f);
        fold.lineTo(0,height*.68f);
        fold.close();
    }
    public void draw(Canvas c) {
        brush.setShader(light);
        c.drawRect(getBounds(),brush);
        brush.setShader(silk);
        c.drawPath(fold,brush);
        c.save();
        c.scale(-1,1,width/2,0);
        c.drawPath(fold,brush);
        c.restore();
    }
    public int getOpacity() { return PixelFormat.OPAQUE; }
    public void setAlpha(int a) { brush.setAlpha(a); invalidateSelf(); }
    public void setColorFilter(ColorFilter f) { brush.setColorFilter(f); invalidateSelf(); }

    static final class Seal extends View {
        private final Paint gold = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path lines = new Path(), solid = new Path();
        Seal(Context context) {
            super(context);
            gold.setColor(0xffedc789);
            lines.addCircle(70,55,48,Path.Direction.CW);
            lines.moveTo(70,87); lines.lineTo(70,14);
            lines.moveTo(20,42); lines.cubicTo(48,29,53,47,70,39);
            lines.cubicTo(87,47,92,29,120,42);
            for (int x : new int[]{28,112}) {
                lines.moveTo(x-18,66); lines.lineTo(x,39); lines.lineTo(x+18,66);
                solid.moveTo(x-21,66); solid.quadTo(x,94,x+21,66); solid.close();
            }
            solid.moveTo(41,6); solid.quadTo(70,53,99,6); solid.quadTo(70,68,41,6);
            solid.moveTo(70,1); solid.lineTo(77,19); solid.lineTo(70,15); solid.lineTo(63,19); solid.close();
            solid.moveTo(70,75); solid.quadTo(70,87,93,90); solid.lineTo(47,90); solid.quadTo(70,87,70,75);
        }
        protected void onDraw(Canvas c) {
            float s = Math.min(getWidth()/140f,getHeight()/110f);
            c.save(); c.translate((getWidth()-140*s)/2,0); c.scale(s,s);
            gold.setStyle(Paint.Style.STROKE); gold.setStrokeWidth(1.7f);
            c.drawPath(lines,gold);
            gold.setStyle(Paint.Style.FILL); c.drawPath(solid,gold);
            c.restore();
        }
    }
}


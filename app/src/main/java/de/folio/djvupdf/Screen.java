package de.folio.djvupdf;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;

final class Screen {
    static final int PAPER=0xfff5f3eb, INK=0xff153c3a, TEAL=0xff12645f, MUTED=0xff526562, WHITE=0xfffffefa, AMBER=0xfff5bd79;
    final MainActivity a;
    Screen(MainActivity a){this.a=a;}
    int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    GradientDrawable box(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout col(){LinearLayout v=new LinearLayout(a);v.setOrientation(LinearLayout.VERTICAL);return v;}
    void pad(View v,int x,int y){v.setPaddingRelative(dp(x),dp(y),dp(x),dp(y));}
    LinearLayout card(LinearLayout parent,int color){
        LinearLayout c=col();c.setBackground(box(color,20));pad(c,16,14);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);parent.addView(c,p);return c;
    }
    TextView label(LinearLayout area,String s,int sp,int color,boolean strong){
        TextView t=new TextView(a);t.setText(s);t.setTextSize(sp);t.setTextColor(color);
        if(strong)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        area.addView(t);return t;
    }
    TextView section(LinearLayout area,int res){TextView t=label(area,a.getString(res),17,INK,true);t.setPadding(0,0,0,dp(6));return t;}
    Button button(LinearLayout parent,String label,int color,int ink,Runnable action){
        Button b=new Button(a);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(ink);
        b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));pad(b,12,6);b.setElevation(0);
        b.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x24487e77),box(color,12),null));
        b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(parent.getOrientation()==LinearLayout.HORIZONTAL?0:-1,-2);
        if(parent.getOrientation()==LinearLayout.HORIZONTAL){p.weight=1;if(parent.getChildCount()>0)p.setMarginStart(dp(6));}
        p.topMargin=dp(6);parent.addView(b,p);return b;
    }
    Button soft(LinearLayout p,int label,Runnable action){return button(p,a.getString(label),0xffe5eeea,INK,action);}
    LinearLayout row(LinearLayout p){LinearLayout r=new LinearLayout(a);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);p.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;}
    ScrollView scroll(LinearLayout content){ScrollView s=new ScrollView(a);s.setFillViewport(false);s.addView(content);return s;}
}

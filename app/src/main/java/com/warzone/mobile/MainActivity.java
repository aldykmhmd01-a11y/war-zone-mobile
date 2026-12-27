package com.warzone.mobile;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.opengl.*;
import java.nio.*;
import java.net.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    GameView game;
    TextView info;
    EditText ip;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);
        FrameLayout root = new FrameLayout(this);
        game = new GameView(this);
        root.addView(game);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12,8,12,8);
        panel.setBackgroundColor(0x990b1218);
        ip = new EditText(this); ip.setSingleLine(true); ip.setText("192.168.1.1");
        ip.setHint("IP المضيف"); ip.setTextColor(Color.WHITE); ip.setHintTextColor(0xffcccccc);
        panel.addView(ip, new LinearLayout.LayoutParams(220,48));
        LinearLayout buttons = new LinearLayout(this);
        Button host = new Button(this); host.setText("إنشاء غرفة");
        host.setOnClickListener(v -> { game.net.startHost(); toast("الغرفة بدأت - المنفذ 2456"); });
        Button join = new Button(this); join.setText("انضمام");
        join.setOnClickListener(v -> { game.net.join(ip.getText().toString()); toast("محاولة الاتصال..."); });
        buttons.addView(host); buttons.addView(join); panel.addView(buttons);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        root.addView(panel,pp);
        info = new TextView(this); info.setText("WAR ZONE 3D  •  Wi-Fi LAN");
        info.setTextColor(Color.WHITE); info.setTextSize(16);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.RIGHT);
        root.addView(info,ip);
        setContentView(root);
    }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    @Override protected void onPause(){super.onPause();game.onPause();}
    @Override protected void onResume(){super.onResume();game.onResume();}

    static class GameView extends GLSurfaceView {
        Renderer3D renderer; Net net = new Net();
        float joyX, joyY; boolean fire=false;
        GameView(MainActivity a){super(a);setEGLContextClientVersion(2);renderer=new Renderer3D();setRenderer(renderer);setRenderMode(RENDERMODE_CONTINUOUSLY);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            float x=e.getX(), y=e.getY(); int w=getWidth(),h=getHeight();
            if(e.getAction()==MotionEvent.ACTION_UP){joyX=joyY=0;fire=false;return true;}
            if(x<w*0.48f && y>h*0.35f){float dx=(x-w*0.22f)/(w*0.22f),dy=(y-h*0.72f)/(h*0.25f);float l=(float)Math.sqrt(dx*dx+dy*dy);if(l>1){dx/=l;dy/=l;}joyX=dx;joyY=dy;}
            if(x>w*0.72f && y>h*0.48f)fire=true;
            renderer.setControl(joyX,joyY,fire);
            return true;
        }
    }
    static class Renderer3D implements GLSurfaceView.Renderer {
        FloatBuffer vertices; int program, pos, color; float px=0,pz=0,joyX,joyY; boolean fire;
        final float[] cube={
            -1,-1,-1, 1,-1,-1, 1,1,-1, -1,-1,-1, 1,1,-1, -1,1,-1,
            -1,-1,1, 1,1,1, 1,-1,1, -1,-1,1, -1,1,1, 1,1,1,
            -1,-1,-1, -1,1,-1, -1,1,1, -1,-1,-1, -1,1,1, -1,-1,1,
            1,-1,-1, 1,-1,1, 1,1,1, 1,-1,-1, 1,1,1, 1,1,-1,
            -1,1,-1, 1,1,-1, 1,1,1, -1,1,-1, 1,1,1, -1,1,1,
            -1,-1,-1, 1,-1,1, 1,-1,-1, -1,-1,-1, -1,-1,1, 1,-1,1};
        String vs="attribute vec3 a; uniform mat4 m; void main(){gl_Position=m*vec4(a,1.0);}";
        String fs="precision mediump float; uniform vec4 c; void main(){gl_FragColor=c;}";
        void setControl(float x,float y,boolean f){joyX=x;joyY=y;fire=f;}
        int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
        public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl, javax.microedition.khronos.egl.EGLConfig c){
            program=GLES20.glCreateProgram();GLES20.glAttachShader(program,shader(35633,vs));GLES20.glAttachShader(program,shader(35632,fs));GLES20.glLinkProgram(program);
            pos=GLES20.glGetAttribLocation(program,"a");color=GLES20.glGetUniformLocation(program,"c");
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);GLES20.glClearColor(.48f,.59f,.66f,1);
            ByteBuffer bb=ByteBuffer.allocateDirect(cube.length*4).order(ByteOrder.nativeOrder());vertices=bb.asFloatBuffer();vertices.put(cube).position(0);
        }
        public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);}
        float[] identity(){float[] m=new float[16];android.opengl.Matrix.setIdentityM(m,0);return m;}
        void draw(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b,float[] vp){
            float[] m=identity();android.opengl.Matrix.translateM(m,0,x,y,z);android.opengl.Matrix.scaleM(m,0,sx,sy,sz);float[] out=new float[16];android.opengl.Matrix.multiplyMM(out,0,vp,0,m,0);
            GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program,"m"),1,false,out,0);GLES20.glUniform4f(color,r,g,b,1);
            vertices.position(0);GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,0,vertices);GLES20.glEnableVertexAttribArray(pos);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
        }
        public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl){
            px+=joyX*.11f;pz+=joyY*.11f;GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);GLES20.glUseProgram(program);
            float[] p=new float[16],v=identity(),vp=new float[16];android.opengl.Matrix.perspectiveM(p,0,62,1.65f,.1f,250);android.opengl.Matrix.setLookAtM(v,0,px,5,pz+10,px,0,pz,0,1,0);android.opengl.Matrix.multiplyMM(vp,0,p,0,v,0);
            draw(0,-1,0,90,1,90,.37f,.29f,.19f,vp);
            for(int i=0;i<22;i++){float x=(float)Math.sin(i*17.3)*42,z=(float)Math.cos(i*11.7)*42;draw(x,1,z,2.4f,2,2.4f,.48f,.41f,.31f,vp);}
            for(int i=0;i<35;i++){float x=(float)Math.sin(i*7.1)*65,z=(float)Math.cos(i*13.2)*65;draw(x,1.2f,z,.8f,1.2f,.8f,.18f,.25f,.15f,vp);}
            draw(px,1,pz,.48f,1,.48f,.16f,.28f,.18f,vp);
            if(fire){draw(px,1,pz-3,.12f,.12f,1,.9f,.6f,.1f,vp);}
        }
    }
    static class Net {
        DatagramSocket socket; volatile boolean running;
        void startHost(){try{if(socket!=null)socket.close();socket=new DatagramSocket(2456);running=true;new Thread(()->{byte[] b=new byte[256];while(running){try{DatagramPacket p=new DatagramPacket(b,b.length);socket.receive(p);socket.send(new DatagramPacket(p.getData(),p.getLength(),p.getAddress(),p.getPort()));}catch(Exception e){break;}}}).start();}catch(Exception ignored){}}
        void join(String host){new Thread(()->{try{DatagramSocket s=new DatagramSocket();s.setSoTimeout(2000);byte[] b="WARZONE".getBytes();InetAddress a=InetAddress.getByName(host);s.send(new DatagramPacket(b,b.length,a,2456));byte[] r=new byte[64];s.receive(new DatagramPacket(r,r.length));s.close();}catch(Exception ignored){}}).start();}
    }
}

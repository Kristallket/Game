package org.Kristall;

import org.lwjgl.BufferUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL20.*;

public class Texture {
    private int id;
    private int wight;
    private int height;

    public Texture(String fileName){
        BufferedImage bi;
        try {
            bi= ImageIO.read(new File(fileName));
            wight=bi.getWidth();
            height=bi.getHeight();

            int[] pixels_raw = new int[height*wight*4];
            pixels_raw = bi.getRGB(0,0,wight,height,null,0, wight);

            ByteBuffer pixels = BufferUtils.createByteBuffer(wight*height*4);

            for (int w=0;w<wight;w++){
                for (int h=0;h<height;h++){
                    int pixel = pixels_raw[w*wight+h];
                    pixels.put((byte) ((pixel >> 16)& 0xFF)); //R
                    pixels.put((byte) ((pixel >> 8)& 0xFF));//G
                    pixels.put((byte) (pixel & 0xFF));//B
                    pixels.put((byte) ((pixel >> 24)& 0xFF));//Alpha
                }
            }

            pixels.flip();

            id = glGenTextures();

            glBindTexture(GL_TEXTURE_2D,id);

            glTexParameterf(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
            glTexParameterf(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);

            glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,wight,height,0,GL_RGBA,GL_UNSIGNED_BYTE,pixels);
        }catch (IOException e){
            e.printStackTrace();
        }
    }
public void bind(int sampler){
        if(sampler>=0 && sampler <=31) {
            glActiveTexture(GL_TEXTURE0 + sampler);
            glBindTexture(GL_TEXTURE_2D, id);
        }
    }
}

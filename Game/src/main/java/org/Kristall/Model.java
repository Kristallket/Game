package org.Kristall;
import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;


public class Model {
    private int drawCount;
    private int vId;
    private int tId;
    private int vaoId;
    
    public Model(float[] vertices,float[] texture){
        drawCount = vertices.length/3;

        // Создаем VAO
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);

        // Создаем VBO для вершин
        vId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER,vId);
        glBufferData(GL_ARRAY_BUFFER,createBuffer(vertices),GL_STATIC_DRAW);
        glVertexAttribPointer(0,3,GL_FLOAT,false,0,0);

        // Создаем VBO для текстурных координат
        tId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER,tId);
        glBufferData(GL_ARRAY_BUFFER,createBuffer(texture),GL_STATIC_DRAW);
        glVertexAttribPointer(1,2,GL_FLOAT,false,0,0);

        glBindBuffer(GL_ARRAY_BUFFER,0);
        glBindVertexArray(0);
    }

    public void render(){
        glBindVertexArray(vaoId);
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);

        glDrawArrays(GL_TRIANGLES,0,drawCount);

        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);
        glBindVertexArray(0);
    }

    private FloatBuffer createBuffer(float[] data){
        FloatBuffer buffer = BufferUtils.createFloatBuffer(data.length);
        buffer.put(data);
        buffer.flip();
        return buffer;
    }
}

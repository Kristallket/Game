package org.Kristall;

import org.lwjgl.BufferUtils;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class FullscreenQuad {
    private int vaoId;
    private int vboId;
    
    public FullscreenQuad() {
        createQuad();
    }
    
    private void createQuad() {
        // Вершины для полноэкранного квада (в NDC координатах)
        float[] vertices = {
            -1.0f, -1.0f, 0.0f, 0.0f,  // левый нижний
             1.0f, -1.0f, 1.0f, 0.0f,  // правый нижний
             1.0f,  1.0f, 1.0f, 1.0f,  // правый верхний
            -1.0f,  1.0f, 0.0f, 1.0f   // левый верхний
        };
        
        // Индексы для двух треугольников
        int[] indices = {
            0, 1, 2,
            2, 3, 0
        };
        
        // Создаем VAO
        vaoId = glGenVertexArrays();
        glBindVertexArray(vaoId);
        
        // Создаем VBO для вершин
        vboId = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, createBuffer(vertices), GL_STATIC_DRAW);
        
        // Настраиваем атрибуты вершин
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * 4, 0);        // позиция
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * 4, 2 * 4);   // текстурные координаты
        
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);
        
        // Создаем EBO для индексов
        int eboId = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboId);
        IntBuffer indexBuffer = BufferUtils.createIntBuffer(indices.length);
        indexBuffer.put(indices);
        indexBuffer.flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);
        
        glBindVertexArray(0);
    }
    
    public void render() {
        glBindVertexArray(vaoId);
        glDrawElements(GL_TRIANGLES, 6, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
    }
    
    private FloatBuffer createBuffer(float[] data) {
        FloatBuffer buffer = BufferUtils.createFloatBuffer(data.length);
        buffer.put(data);
        buffer.flip();
        return buffer;
    }
    
    public void cleanup() {
        glDeleteVertexArrays(vaoId);
        glDeleteBuffers(vboId);
    }
}

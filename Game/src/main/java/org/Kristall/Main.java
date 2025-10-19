package org.Kristall;

import org.joml.Math;
import org.joml.Matrix4f;
import org.lwjgl.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.*;
import org.lwjgl.opengl.*;
import org.lwjgl.system.*;


import java.awt.*;
import java.nio.*;
import java.util.HashSet;
import java.util.Set;

import static org.lwjgl.glfw.Callbacks.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

public class Main {

    Toolkit toolkit = Toolkit.getDefaultToolkit();
    Dimension screenSize = toolkit.getScreenSize();
    private int width = screenSize.width;
    private int height = screenSize.height;
    // The window handle
    private long window;
    private int winWidth = 800;
    private int winHeight = 800;
    private int posXwin= width-winWidth-30;
    private int posYwin=height-winHeight-30;

    private float posX=0.0f;
    private float posY=0.0f;
    private float posZ=0.0f;

    private float angleX= 0.0f;
    private float angleY= 0.0f;
    private float angleZ= 0.0f;

    private Set<Integer> pressedKeys = new HashSet<>();

    private long lastTime = System.nanoTime();
    private int frames = 0;
    private int fps;




    public void run() {
        System.out.println("Hello LWJGL " + Version.getVersion() + "!");

        init();
        loop();
        // Free the window callbacks and destroy the window
        glfwFreeCallbacks(window);
        glfwDestroyWindow(window);

        // Terminate GLFW and free the error callback
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    private void init() {
        // Setup an error callback. The default implementation
        // will print the error message in System.err.
        GLFWErrorCallback.createPrint(System.err).set();

        // Initialize GLFW. Most GLFW functions will not work before doing this.
        if ( !glfwInit() )
            throw new IllegalStateException("Unable to initialize GLFW");

        // Configure GLFW
        glfwDefaultWindowHints(); // optional, the current window hints are already the default
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE); // the window will stay hidden after creation
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);// the window will be resizable
        glfwWindowHint(GLFW_DECORATED,GLFW_FALSE);


        // Create the window
        window = glfwCreateWindow(winWidth, winHeight, "Hello World!", NULL, NULL);
        if ( window == NULL )
            throw new RuntimeException("Failed to create the GLFW window");

        GLFW.glfwSetKeyCallback(window, new GLFWKeyCallback() {
            @Override
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (action == GLFW.GLFW_PRESS) {
                    pressedKeys.add(key);
                } else if (action == GLFW.GLFW_RELEASE) {
                    pressedKeys.remove(key);
                }
            }
        });

        // Get the thread stack and push a new frame
        try ( MemoryStack stack = stackPush() ) {
            IntBuffer pWidth = stack.mallocInt(1); // int*
            IntBuffer pHeight = stack.mallocInt(1); // int*

            // Get the window size passed to glfwCreateWindow
            glfwGetWindowSize(window, pWidth, pHeight);

            // Get the resolution of the primary monitor
            GLFWVidMode vidmode = glfwGetVideoMode(glfwGetPrimaryMonitor());

            // Center the window
            glfwSetWindowPos(
                    window,
                    (vidmode.width() - pWidth.get(0)) / 2,
                    (vidmode.height() - pHeight.get(0)) / 2
            );

        } // the stack frame is popped automatically

        // Make the OpenGL context current
        glfwMakeContextCurrent(window);
        // Enable v-sync
        glfwSwapInterval(1);

        // Make the window visible
        glfwShowWindow(window);
    }



    private void loop() {

        // This line is critical for LWJGL's interoperation with GLFW's
        // OpenGL context, or any context that is managed externally.
        // LWJGL detects the context that is current in the current thread,
        // creates the GLCapabilities instance and makes the OpenGL
        // bindings available for use.
        GL.createCapabilities();
        glEnable(GL_TEXTURE_2D);

        float[] vertices= new float[]{
                -1,1,1,
                -1,-1,1,
                1,1,1,

                1,1,1,
                -1,-1,1,
                1,-1,1,


                1,-1,1,
                1,1,1,
                1,1,-1,

                1,1,-1,
                1,-1,1,
                1,-1,-1,


                1,-1,-1,
                -1,1,-1,
                1,1,-1,

                1,-1,-1,
                -1,-1,-1,
                -1,1,-1,


                -1,-1,-1,
                -1,1,1,
                -1,1,-1,

                -1,-1,-1,
                -1,-1,1,
                -1,1,1,


                -1,1,1,
                1,1,-1,
                -1,1,-1,

                1,1,-1,
                -1,1,1,
                1,1,1,


                -1,-1,1,
                -1,-1,-1,
                1,-1,-1,

                1,-1,-1,
                -1,-1,1,
                1,-1,1
        };

        float[] texture =new float[]{
                0,0,
                0,0.33f,
                0.33f,0,

                0.33f,0,
                0,0.33f,
                0.33f,0.33f,


                0.33f,0.66f,
                0.33f,0.33f,
                0.66f,0.33f,

                0.66f,0.33f,
                0.33f,0.66f,
                0.66f,0.66f,


                0f,0.66f,
                0.33f,0.33f,
                0f,0.33f,

                0f,0.66f,
                0.33f,0.66f,
                0.33f,0.33f,


                0.66f,0.66f,
                1f,0.33f,
                0.66f,0.33f,

                0.66f,0.66f,
                1f,0.66f,
                1f,0.33f,


                0.33f,0.33f,
                0.66f,0.0f,
                0.33f,0f,

                0.66f,0f,
                0.33f,0.33f,
                0.66f,0.33f,


                1f,0f,
                1f,0.33f,
                0.66f,0.33f,

                0.66f,0.33f,
                1f,0f,
                0.66f,0f,
        };
        Model model =new Model(vertices,texture);

        Shader shader = new Shader("shader");

        Texture tex=new Texture("./res/Test.png");

        float k;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer widthBuffer = stack.mallocInt(1);
            IntBuffer heightBuffer = stack.mallocInt(1);

            GLFW.glfwGetWindowSize(window, widthBuffer, heightBuffer);

            int width = widthBuffer.get(0);
            int height = heightBuffer.get(0);
            k= (float) width /height;
        }



        glEnable(GL_DEPTH_TEST);
        Matrix4f projection = new Matrix4f().perspective((float) Math.toRadians(45),
                k,0.1f,100f);
        FloatBuffer fb = BufferUtils.createFloatBuffer(16);
        projection.get(fb);
        // Set the clear color
        glClearColor(0.0f, 0.0f, 0.0f, 0.0f);

        // Run the rendering loop until the user has attempted to close
        // the window or has pressed the ESCAPE key.
        while ( !glfwWindowShouldClose(window) ) {
            glfwSetWindowPos(window, posXwin,posYwin);
                glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // clear the framebuffer

                if (pressedKeys.contains(GLFW.GLFW_KEY_W)) {
                    posY += 0.01f;
                }
                if (pressedKeys.contains(GLFW.GLFW_KEY_A)) {
                    posX += 0.01f;
                }
                if (pressedKeys.contains(GLFW.GLFW_KEY_S)) {
                    posY -= 0.01f;
                }
                if (pressedKeys.contains(GLFW.GLFW_KEY_D)) {
                    posX -= 0.01f;
                }
            if (pressedKeys.contains(GLFW_KEY_SPACE)) {
                posZ += 0.01f;
            }
            if (pressedKeys.contains(GLFW_KEY_LEFT_SHIFT)) {
                posZ -= 0.01f;
            }
                if (pressedKeys.contains(GLFW_KEY_ESCAPE)) {
                    glfwSetWindowShouldClose(window, true);
                }


                // Создаем матрицу модели-вида
                Matrix4f modelview = new Matrix4f();
                modelview.translate(posX, posZ, posY - 5);
                modelview.rotate((float) Math.toRadians(angleX), 0f, 1f, 0f);
                modelview.scale(0.33f, 0.33f, 0.33f);
                
                // Конвертируем матрицы в массивы
                FloatBuffer projectionBuffer = BufferUtils.createFloatBuffer(16);
                FloatBuffer modelviewBuffer = BufferUtils.createFloatBuffer(16);
                projection.get(projectionBuffer);
                modelview.get(modelviewBuffer);

                float[] projectionArray = new float[16];
                float[] modelviewArray = new float[16];
                projectionBuffer.get(projectionArray);
                modelviewBuffer.get(modelviewArray);

            tex.bind(0);
            shader.bind();
            shader.setUniform("sampler",0);
            shader.setUniform("projection", projectionArray);
            shader.setUniform("modelview", modelviewArray);
            model.render();



            glfwSwapBuffers(window);// swap the color buffers
                // Poll for window events. The key callback above will only be
                // invoked during this call.
                glfwPollEvents();

            frames++;
            if (System.nanoTime() - lastTime >= 1_000_000_000) {
                // Устанавливаем новое значение FPS
                fps = frames;
                // Сбрасываем счетчик кадров и обновляем время
                frames = 0;
                lastTime = System.nanoTime();
                System.out.println(fps);
            }
angleX+=1;
        }
    }

    public static void main(String[] args) {
        new Main().run();
    }

}
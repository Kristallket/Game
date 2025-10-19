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
    // Настраиваемые параметры разрешений
    private int renderWidth = 360;   // Разрешение рендеринга в FBO
    private int renderHeight = 240;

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
    
    // FBO компоненты
    private FBO fbo;
    private FullscreenQuad quad;
    private Shader fboShader;
    private Shader simpleShader; // Простой шейдер без эффектов
    private boolean crtEffectEnabled = true; // Включен ли ЭЛТ эффект
    
    // Настройки интенсивности ЭЛТ эффектов
    private float blurIntensity = 1.0f;
    private float glowIntensity = 1.0f;
    private float scanlineIntensity = 1.0f;
    private float vignetteIntensity = 1.0f;
    private float contrastIntensity = 1.0f;




    public void run() {
        System.out.println("Hello LWJGL " + Version.getVersion() + "!");

        init();
        loop();
        
        // Очистка ресурсов
        if (fbo != null) fbo.cleanup();
        if (quad != null) quad.cleanup();
        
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
        window = glfwCreateWindow(width, height, "Hello World!", NULL, NULL);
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
        fboShader = new Shader("crt"); // ЭЛТ шейдер
        simpleShader = new Shader("fbo"); // Простой шейдер

        Texture tex=new Texture("./res/Test.png");
        
        // инициализируем FBO компоненты
        fbo = new FBO(renderWidth, renderHeight);
        quad = new FullscreenQuad();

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

            // Обработка ввода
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
            
            // Переключение ЭЛТ эффекта
            if (pressedKeys.contains(GLFW_KEY_T)) {
                crtEffectEnabled = !crtEffectEnabled;
                System.out.println("ЭЛТ эффект: " + (crtEffectEnabled ? "ВКЛ" : "ВЫКЛ"));
            }
            
            // Управление интенсивностью эффектов
            // Размытие (Q/E)
            if (pressedKeys.contains(GLFW_KEY_Q)) {
                blurIntensity = Math.max(0.0f, blurIntensity - 0.1f);
                System.out.println("Размытие: " + String.format("%.1f", blurIntensity));
            }
            if (pressedKeys.contains(GLFW_KEY_E)) {
                blurIntensity = Math.min(2.0f, blurIntensity + 0.1f);
                System.out.println("Размытие: " + String.format("%.1f", blurIntensity));
            }
            
            // Свечение (R/F)
            if (pressedKeys.contains(GLFW_KEY_R)) {
                glowIntensity = Math.max(0.0f, glowIntensity - 0.1f);
                System.out.println("Свечение: " + String.format("%.1f", glowIntensity));
            }
            if (pressedKeys.contains(GLFW_KEY_F)) {
                glowIntensity = Math.min(2.0f, glowIntensity + 0.1f);
                System.out.println("Свечение: " + String.format("%.1f", glowIntensity));
            }
            
            // Сканирующие линии (Y/H)
            if (pressedKeys.contains(GLFW_KEY_Y)) {
                scanlineIntensity = Math.max(0.0f, scanlineIntensity - 0.1f);
                System.out.println("Сканирующие линии: " + String.format("%.1f", scanlineIntensity));
            }
            if (pressedKeys.contains(GLFW_KEY_H)) {
                scanlineIntensity = Math.min(2.0f, scanlineIntensity + 0.1f);
                System.out.println("Сканирующие линии: " + String.format("%.1f", scanlineIntensity));
            }
            
            // Виньетирование (U/J)
            if (pressedKeys.contains(GLFW_KEY_U)) {
                vignetteIntensity = Math.max(0.0f, vignetteIntensity - 0.1f);
                System.out.println("Виньетирование: " + String.format("%.1f", vignetteIntensity));
            }
            if (pressedKeys.contains(GLFW_KEY_J)) {
                vignetteIntensity = Math.min(2.0f, vignetteIntensity + 0.1f);
                System.out.println("Виньетирование: " + String.format("%.1f", vignetteIntensity));
            }
            
            // Контрастность (I/K)
            if (pressedKeys.contains(GLFW_KEY_I)) {
                contrastIntensity = Math.max(0.0f, contrastIntensity - 0.1f);
                System.out.println("Контрастность: " + String.format("%.1f", contrastIntensity));
            }
            if (pressedKeys.contains(GLFW_KEY_K)) {
                contrastIntensity = Math.min(2.0f, contrastIntensity + 0.1f);
                System.out.println("Контрастность: " + String.format("%.1f", contrastIntensity));
            }
            
            // Сброс всех настроек (G)
            if (pressedKeys.contains(GLFW_KEY_G)) {
                blurIntensity = 1.0f;
                glowIntensity = 1.0f;
                scanlineIntensity = 1.0f;
                vignetteIntensity = 1.0f;
                contrastIntensity = 1.0f;
                System.out.println("Настройки сброшены к значениям по умолчанию");
            }
            
            // изменение разрешений рендеринга
            if (pressedKeys.contains(GLFW_KEY_1)) {
                if (renderWidth != 256 || renderHeight != 224) {
                    renderWidth = 256; renderHeight = 224; // Очень низкое разрешение
                    recreateFBO();
                }
            }
            if (pressedKeys.contains(GLFW_KEY_2)) {
                if (renderWidth != 360 || renderHeight != 240) {
                    renderWidth = 360; renderHeight = 240; // Среднее разрешение
                    recreateFBO();
                }
            }
            if (pressedKeys.contains(GLFW_KEY_3)) {
                if (renderWidth != 640 || renderHeight != 480) {
                    renderWidth = 640; renderHeight = 480; // Высокое разрешение
                    recreateFBO();
                }
            }
            fbo.bind();
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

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
            shader.setUniformMatrix("projection", projectionArray);
            shader.setUniformMatrix("modelview", modelviewArray);
            model.render();
            
            fbo.unbind();
            

            glViewport(0, 0, width, height);
            glClear(GL_COLOR_BUFFER_BIT);
            
            // Отключаем тест глубины для полноэкранного квада
            glDisable(GL_DEPTH_TEST);
            
            fbo.bindTexture(0);
            
            if (crtEffectEnabled) {
                fboShader.bind();
                fboShader.setUniform("fboTexture", 0);
                fboShader.setUniform("resolution", new float[]{width, height});
                fboShader.setUniform("time", angleX * 0.01f);
                fboShader.setUniform("blurIntensity", blurIntensity);
                fboShader.setUniform("glowIntensity", glowIntensity);
                fboShader.setUniform("scanlineIntensity", scanlineIntensity);
                fboShader.setUniform("vignetteIntensity", vignetteIntensity);
                fboShader.setUniform("contrastIntensity", contrastIntensity);
            } else {
                simpleShader.bind();
                simpleShader.setUniform("fboTexture", 0);
            }
            
            quad.render();
            
            // Включаем тест глубины обратно
            glEnable(GL_DEPTH_TEST);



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
angleX+=0.1f;
        }
    }

    private void recreateFBO() {
        if (fbo != null) {
            fbo.cleanup();
        }
        fbo = new FBO(renderWidth, renderHeight);
    }

    public static void main(String[] args) {
        new Main().run();
    }

}
#version 120

uniform sampler2D fboTexture;
uniform vec2 resolution;
uniform float time;

// Настройки интенсивности эффектов
uniform float blurIntensity;
uniform float glowIntensity;
uniform float scanlineIntensity;
uniform float vignetteIntensity;
uniform float contrastIntensity;

varying vec2 texCoords;

// Функция для горизонтального размытия
vec3 horizontalBlur(sampler2D tex, vec2 uv, float blurAmount) {
    vec3 color = vec3(0.0);
    float totalWeight = 0.0;
    
    // Создаем горизонтальное размытие
    for(float i = -3.0; i <= 3.0; i += 1.0) {
        float weight = exp(-i * i / (2.0 * blurAmount * blurAmount));
        vec2 offset = vec2(i / resolution.x, 0.0);
        color += texture2D(tex, uv + offset).rgb * weight;
        totalWeight += weight;
    }
    
    return color / totalWeight;
}

// Функция для эффекта свечения
vec3 glowEffect(vec3 color, float intensity) {
    return color + color * color * intensity;
}

// Функция для анимированных сканирующих линий
vec3 scanlines(vec3 color, vec2 uv) {
    // Анимированные сканирующие линии
    float scanlineY = uv.y * resolution.y;
    float scanlinePhase = time * 2; // Скорость анимации
    float scanline = sin(scanlineY * 0.7 + scanlinePhase) * scanlineIntensity * 0.04 + (1.0 - scanlineIntensity * 0.04);
    
    // Дополнительные тонкие линии для более реалистичного эффекта
    float fineScanline = sin(scanlineY * 2.1 + scanlinePhase * 1.3) * scanlineIntensity * 0.02 + (1.0 - scanlineIntensity * 0.02);
    
    return color * scanline * fineScanline;
}

// Функция для эффекта кривизны экрана
vec2 crtCurve(vec2 uv) {
    uv = uv * 2.0 - 1.0;
    vec2 offset = uv.yx / vec2(6.0, 4.0);
    uv = uv + uv * offset * offset;
    uv = uv * 0.5 + 0.5;
    return uv;
}

void main() {
    vec2 uv = texCoords;
    
    // Применяем кривизну экрана
    uv = crtCurve(uv);
    
    // Проверяем, что координаты в пределах экрана
    if(uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    
    // Получаем базовый цвет
    vec3 color = texture2D(fboTexture, uv).rgb;
    
    // Применяем горизонтальное размытие с настраиваемой интенсивностью
    if (blurIntensity > 0.0) {
        color = horizontalBlur(fboTexture, uv, 1.5 * blurIntensity);
    }
    
    // Применяем эффект свечения с настраиваемой интенсивностью
    if (glowIntensity > 0.0) {
        color = glowEffect(color, 0.3 * glowIntensity);
    }
    
    // Применяем анимированные сканирующие линии с настраиваемой интенсивностью
    if (scanlineIntensity > 0.0) {
        color = scanlines(color, uv);
    }
    
    // Добавляем затемнение по краям с настраиваемой интенсивностью
    if (vignetteIntensity > 0.0) {
        float vignette = 1.0 - length(uv - 0.5) * 0.8 * vignetteIntensity;
        color *= vignette;
    }
    
    // Увеличиваем контрастность с настраиваемой интенсивностью
    if (contrastIntensity > 0.0) {
        color = pow(color, vec3(1.0 - contrastIntensity * 0.2));
    }
    
    gl_FragColor = vec4(color, 1.0);
}

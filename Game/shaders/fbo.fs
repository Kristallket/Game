#version 120

uniform sampler2D fboTexture;

varying vec2 texCoords;

void main() {
    gl_FragColor = texture2D(fboTexture, texCoords);
}

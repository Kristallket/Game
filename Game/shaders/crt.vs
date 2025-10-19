#version 120

attribute vec2 position;
attribute vec2 texCoord;

varying vec2 texCoords;

void main() {
    texCoords = texCoord;
    gl_Position = vec4(position, 0.0, 1.0);
}

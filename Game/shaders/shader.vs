#version 120

attribute vec3 vertices;
attribute vec2 textures;

uniform mat4 projection;
uniform mat4 modelview;

varying vec2 texcrds;

void main(){
    texcrds = textures;
    gl_Position = projection * modelview * vec4(vertices, 1.0);
}
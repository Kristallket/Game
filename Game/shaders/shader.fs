#version 120

uniform sampler2D sampler;

varying vec2 texcrds;

void main() {
  gl_FragColor = texture2D(sampler,texcrds);
}
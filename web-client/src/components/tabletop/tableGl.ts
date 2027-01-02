import type { Vec3 } from '../dice/diceMath'

/** Linear RGB. */
export type Tint = readonly [number, number, number]

const PITCH = (64 * Math.PI) / 180
const FOV = (22 * Math.PI) / 180
/** Where a spot on the table lies on screen, in piece radii from the throw's centre (close to it). */
export const TABLE_FORESHORTENING = Math.sin(PITCH)

/** The light everything on the table shares. */
export const ENVIRONMENT = `
// A dark studio: one large softbox overhead, a cool strip to the left, a warm one behind.
float box(vec2 p, vec2 size, float blur) {
  vec2 d = smoothstep(size + blur, size - blur, abs(p));
  return d.x * d.y;
}
vec3 studio(vec3 d, float rough) {
  float blur = 0.05 + rough * 0.7;
  vec3 light = mix(vec3(0.035, 0.04, 0.06), vec3(0.17, 0.19, 0.25), smoothstep(-0.5, 1.0, d.y));
  if (d.y > 0.02) {
    vec2 above = d.xz / (d.y + 0.15);
    light += vec3(1.0, 0.97, 0.92) * 3.4 * box(above - vec2(-0.72, -0.72), vec2(0.48, 0.34), blur);
    light += vec3(0.95, 0.97, 1.0) * 1.3 * box(above - vec2(0.75, 0.25), vec2(0.16, 0.55), blur);
  }
  light += vec3(0.45, 0.65, 1.0) * 1.5 * box(vec2(d.z + 0.1, d.y - 0.25) , vec2(0.5, 0.10), blur) * step(d.x, 0.0);
  light += vec3(1.0, 0.72, 0.42) * 1.5 * box(vec2(d.x - 0.2, d.y - 0.18), vec2(0.6, 0.09), blur) * step(d.z, 0.0);
  return light;
}
vec3 film(vec3 x) {
  return pow(clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0), vec3(1.0 / 2.2));
}`

/** A burst of sparks: draw [SPARKS] points. */
export const SPARKS = 90
export const SPARK_VERTEX = `#version 300 es
uniform mat4 uCamera; uniform vec3 uCentre; uniform float uBurst, uPixels;
out float vHeat;
float hash(float n) { return fract(sin(n * 127.1) * 43758.5453); }
void main() {
  float id = float(gl_VertexID);
  float angle = hash(id) * 6.2832, speed = 2.2 + hash(id + 50.0) * 4.5, rise = 3.0 + hash(id + 90.0) * 5.5;
  float life = 0.55 + hash(id + 130.0) * 0.65;
  float slow = (1.0 - exp(-uBurst * 2.2)) / 2.2;
  vec3 p = uCentre + vec3(cos(angle) * speed * slow, rise * slow - 3.2 * uBurst * uBurst, sin(angle) * speed * slow);
  vHeat = max(0.0, 1.0 - uBurst / life);
  gl_Position = uCamera * vec4(p, 1.0);
  gl_PointSize = uPixels * (0.045 + 0.08 * hash(id + 170.0)) * sqrt(vHeat) * 2.0;
}`
export const SPARK_FRAGMENT = `#version 300 es
precision highp float;
in float vHeat; uniform float uOpacity;
out vec4 colour;
void main() {
  float d = length(gl_PointCoord - 0.5) * 2.0;
  float core = exp(-d * d * 7.0), halo = exp(-d * d * 2.2) * smoothstep(1.0, 0.6, d);
  colour = vec4(vec3(1.0, 0.93, 0.75) * core + vec3(1.0, 0.55, 0.15) * halo * 0.5, 0.0) * vHeat * uOpacity;
}`

export interface TableView {
  readonly camera: Float32Array
  readonly eye: Vec3
  /** A piece's radius in canvas pixels. */
  readonly pixelRadius: number
}

/** Size the canvas and lay the camera out so a piece resting on the table is `radius` CSS pixels in radius. */
export function fitTable(
  gl: WebGL2RenderingContext,
  { width, height, radius, centreY }: { width: number; height: number; radius: number; centreY: number },
): TableView {
  const { canvas } = gl
  const density = Math.min(window.devicePixelRatio || 1, 2)
  canvas.width = Math.round(width * density)
  canvas.height = Math.round(height * density)
  gl.viewport(0, 0, canvas.width, canvas.height)
  const focal = 1 / Math.tan(FOV / 2)
  const distance = ((height / 2) * focal) / radius
  const [sin, cos] = [Math.sin(PITCH), Math.cos(PITCH)]
  const near = distance * 0.2
  const far = distance * 3
  const x = (focal * height) / width
  // Camera axes: right = x, up = (0, cos, -sin), back = (0, sin, cos). The last row shifts the
  // vanishing point, so the throw can be centred above the middle of the screen.
  const shift = 1 - (2 * centreY) / height
  const a = (near + far) / (near - far)
  const b = (2 * near * far) / (near - far)
  return {
    pixelRadius: radius * density,
    eye: [0, distance * sin, distance * cos],
    camera: new Float32Array([
      x, 0, 0, 0,
      0, focal * cos - shift * sin, a * sin, -sin,
      0, -focal * sin - shift * cos, a * cos, -cos,
      0, shift * distance, -a * distance + b, distance,
    ]),
  }
}

export class Program {
  private readonly program: WebGLProgram
  private readonly locations = new Map<string, WebGLUniformLocation | null>()

  constructor(private readonly gl: WebGL2RenderingContext, vertex: string, fragment: string) {
    const program = gl.createProgram()
    for (const [type, source] of [[gl.VERTEX_SHADER, vertex], [gl.FRAGMENT_SHADER, fragment]] as const) {
      const shader = gl.createShader(type)!
      gl.shaderSource(shader, source)
      gl.compileShader(shader)
      if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) throw new Error(gl.getShaderInfoLog(shader) ?? 'shader')
      gl.attachShader(program, shader)
    }
    gl.linkProgram(program)
    if (!gl.getProgramParameter(program, gl.LINK_STATUS)) throw new Error(gl.getProgramInfoLog(program) ?? 'link')
    this.program = program
  }

  use() { this.gl.useProgram(this.program) }
  at(name: string): WebGLUniformLocation | null {
    if (!this.locations.has(name)) this.locations.set(name, this.gl.getUniformLocation(this.program, name))
    return this.locations.get(name)!
  }
  float(name: string, value: number) { this.gl.uniform1f(this.at(name), value) }
  vec3(name: string, value: Vec3) { this.gl.uniform3f(this.at(name), ...value) }
  matrix(name: string, value: Float32Array) { this.gl.uniformMatrix4fv(this.at(name), false, value) }
}

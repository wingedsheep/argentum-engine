import type { Vec3 } from './diceMath'
import { FLOATS_PER_VERTEX, buildMesh, engravings, shapeFor } from './diceShapes'
import type { Pose } from './diceThrow'

/** Linear RGB. */
export type Tint = readonly [number, number, number]

export interface DieLook {
  readonly sides: number
  readonly natural: number
  readonly tint: Tint
}

export interface DieFrame {
  readonly pose: Pose
  readonly opacity: number
  /** 0 to 1: how brightly the rolled number burns. */
  readonly glow: number
  /** 0 to 1: how far the die has gone dull, for a roll that was ignored. */
  readonly faded: number
  /** Seconds since a natural 20 landed, or negative. */
  readonly burst: number
}

const PITCH = (64 * Math.PI) / 180
const FOV = (22 * Math.PI) / 180
const CELL = 128
const ATLAS_COLUMNS = 5
const ATLAS_ROWS = 4
const SPARKS = 90

const ENVIRONMENT = `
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

const DIE_VERTEX = `#version 300 es
layout(location=0) in vec3 aPosition;
layout(location=1) in vec3 aNormal;
layout(location=2) in vec3 aTangent;
layout(location=3) in vec2 aCell;
layout(location=4) in float aSlot;
uniform mat4 uCamera;
uniform vec4 uRotation;
uniform vec3 uCentre;
out vec3 vWorld; out vec3 vNormal; out vec3 vTangent; out vec3 vObject; out vec2 vCell;
flat out float vSlot;
vec3 turn(vec3 v) { vec3 t = 2.0 * cross(uRotation.xyz, v); return v + uRotation.w * t + cross(uRotation.xyz, t); }
void main() {
  vWorld = turn(aPosition) + uCentre;
  vNormal = turn(aNormal); vTangent = turn(aTangent);
  vObject = aPosition; vCell = aCell; vSlot = aSlot;
  gl_Position = uCamera * vec4(vWorld, 1.0);
}`

const DIE_FRAGMENT = `#version 300 es
precision highp float;
in vec3 vWorld; in vec3 vNormal; in vec3 vTangent; in vec3 vObject; in vec2 vCell;
flat in float vSlot;
uniform vec3 uEye; uniform vec3 uTint; uniform vec4 uRotation; uniform vec3 uCentre; uniform float uSeed;
uniform float uOpacity, uGlow, uFaded;
uniform sampler2D uNumerals;
uniform float uLit[20];
out vec4 colour;
${ENVIRONMENT}
vec3 unturn(vec3 v) { vec3 q = -uRotation.xyz; vec3 t = 2.0 * cross(q, v); return v + uRotation.w * t + cross(q, t); }
float hash(vec3 p) { p = fract(p * 0.3183 + 0.1); p *= 17.0; return fract(p.x * p.y * p.z * (p.x + p.y + p.z)); }
float noise(vec3 p) {
  vec3 i = floor(p), f = fract(p); f = f * f * (3.0 - 2.0 * f);
  return mix(mix(mix(hash(i), hash(i + vec3(1,0,0)), f.x), mix(hash(i + vec3(0,1,0)), hash(i + vec3(1,1,0)), f.x), f.y),
             mix(mix(hash(i + vec3(0,0,1)), hash(i + vec3(1,0,1)), f.x), mix(hash(i + vec3(0,1,1)), hash(i + vec3(1,1,1)), f.x), f.y), f.z);
}
float cloud(vec3 p) { return noise(p) * 0.55 + noise(p * 2.1 + 3.7) * 0.3 + noise(p * 4.3 + 8.1) * 0.15; }
vec2 atlas(vec2 cell) {
  vec2 at = vec2(mod(vSlot, ${ATLAS_COLUMNS}.0), floor(vSlot / ${ATLAS_COLUMNS}.0));
  return (at + vec2(cell.x, 1.0 - cell.y)) / vec2(${ATLAS_COLUMNS}.0, ${ATLAS_ROWS}.0);
}
float engraved(vec2 cell, float soft) { return textureLod(uNumerals, atlas(cell), soft).r; }
void main() {
  vec3 N = normalize(vNormal);
  vec3 V = normalize(uEye - vWorld);
  float ink = 0.0, groove = 0.0, lit = 0.0, halo = 0.0;
  // Taken out here: inside the branch the edge of a cell would read as a jump, and draw a seam.
  vec2 per = vec2(1.0, -1.0) / vec2(${ATLAS_COLUMNS}.0, ${ATLAS_ROWS}.0);
  vec2 across = dFdx(vCell) * per, down = dFdy(vCell) * per;
  if (vSlot > -0.5 && all(greaterThan(vCell, vec2(0.02))) && all(lessThan(vCell, vec2(0.98)))) {
    ink = textureGrad(uNumerals, atlas(vCell), across, down).r;
    lit = uLit[int(vSlot + 0.5)];
    vec3 T = normalize(vTangent), B = cross(N, T);
    float e = 0.018;
    vec2 slope = vec2(engraved(vCell + vec2(e, 0.0), 1.6) - engraved(vCell - vec2(e, 0.0), 1.6),
                      engraved(vCell + vec2(0.0, e), 1.6) - engraved(vCell - vec2(0.0, e), 1.6));
    float inside = smoothstep(0.02, 0.12, min(min(vCell.x, vCell.y), min(1.0 - vCell.x, 1.0 - vCell.y)));
    slope *= inside;
    groove = engraved(vCell, 2.6) * (1.0 - ink) * inside;
    halo = engraved(vCell, 3.4) * (1.0 - ink) * inside * lit;
    N = normalize(N + (T * slope.x + B * slope.y) * 0.5);
  }
  // The studio is near, not infinitely far, so a flat face catches a sweep of light, not one value.
  vec3 R = normalize(reflect(-V, N) + (vWorld - uCentre) * vec3(0.55, 0.15, 0.55));
  float facing = max(dot(N, V), 0.0);
  float edge = step(vSlot, -0.5);
  float fresnel = mix(0.045, 0.11, edge) + 0.9 * pow(1.0 - facing, 5.0);

  // Resin: look a little way in along the refracted ray, where the pigment swirls.
  vec3 inward = unturn(refract(-V, N, 0.66));
  vec3 p = vObject * 1.5 + uSeed;
  vec3 warp = vec3(noise(p * 1.3), noise(p * 1.3 + 5.2), noise(p * 1.3 + 9.4)) * 1.5;
  float shallow = cloud(p + warp + inward * 0.35);
  float deep = cloud(p * 0.8 + warp + inward * 1.25 + 11.0);
  float vein = smoothstep(0.10, 0.0, abs(shallow - 0.5)) * 0.6;
  vec3 dark = uTint * uTint * 0.12 + uTint * 0.07;
  vec3 pigment = mix(dark, uTint, smoothstep(0.3, 0.72, deep) * 0.75);
  pigment += (uTint * 0.7 + 0.05) * vein * smoothstep(0.35, 0.7, deep);
  float key = max(dot(N, normalize(vec3(-0.35, 0.85, 0.3))), 0.0);
  // Light that entered at the top leaves through the far, lower side.
  float through = pow(max(dot(-V, normalize(vec3(0.3, -0.7, -0.5))), 0.0), 2.0) * (1.0 - facing * 0.5);
  vec3 resin = pigment * (0.10 + 0.88 * key * key) + uTint * through * 0.16;
  resin *= 1.0 - groove * 0.55;
  resin = resin * (1.0 - fresnel) + studio(R, 0.06) * fresnel * 1.4 + studio(R, 0.5) * 0.012;

  // Gilded numerals, set into the face.
  vec3 gold = vec3(1.0, 0.74, 0.34);
  vec3 inlay = gold * (0.34 + 0.5 * key) + gold * studio(R, 0.32) * 0.5;
  inlay += vec3(1.0, 0.82, 0.5) * uGlow * lit * 0.8;
  vec3 c = mix(resin, inlay, ink);
  c += vec3(1.0, 0.6, 0.2) * halo * uGlow * 0.4;

  // The table shades the underside.
  c *= mix(0.45, 1.0, smoothstep(0.0, 0.7, vWorld.y));
  float grey = dot(c, vec3(0.3, 0.55, 0.15));
  c = mix(c, vec3(grey) * 0.5, uFaded * 0.85);
  colour = vec4(film(c), 1.0) * uOpacity;
}`

const SHADOW_VERTEX = `#version 300 es
uniform mat4 uCamera; uniform vec3 uCentre;
out vec2 vAt;
void main() {
  vAt = (vec2(gl_VertexID & 1, gl_VertexID >> 1) * 2.0 - 1.0) * 3.2;
  gl_Position = uCamera * vec4(uCentre.x + vAt.x, 0.0, uCentre.z + vAt.y, 1.0);
}`
const SHADOW_FRAGMENT = `#version 300 es
precision highp float;
in vec2 vAt;
uniform vec3 uCentre; uniform vec3 uTint; uniform float uOpacity, uFaded, uBurst;
out vec4 colour;
void main() {
  float lift = max(uCentre.y - 0.75, 0.0);
  // The key light comes from the upper left, so the shadow slides right as the die rises.
  vec2 at = vAt - vec2(0.16, -0.10) - vec2(0.35, -0.2) * lift;
  float r = length(at);
  float soft = 0.55 + lift * 0.55;
  float shade = 0.72 / (1.0 + lift * 0.8) * (1.0 - smoothstep(0.95 - soft, 0.95 + soft, r));
  float contact = 0.5 * exp(-lift * 5.0) * (1.0 - smoothstep(0.55, 1.05, length(vAt)));
  float dark = 1.0 - (1.0 - shade) * (1.0 - contact);
  // Coloured light spilling through the resin.
  float spill = exp(-dot(at - vec2(0.55, -0.25), at - vec2(0.55, -0.25)) * 1.6) * exp(-lift * 1.5) * (1.0 - uFaded);
  vec3 light = pow(uTint, vec3(0.45)) * spill * 0.34;
  if (uBurst >= 0.0) {
    float ring = uBurst * 4.6;
    float d = length(vAt);
    light += vec3(1.0, 0.72, 0.3) * exp(-pow((d - ring) * 5.0, 2.0)) * max(0.0, 1.0 - uBurst * 1.5) * 0.8;
    light += vec3(1.0, 0.62, 0.22) * exp(-d * d * 0.7) * exp(-uBurst * 1.6) * 0.5;
  }
  colour = vec4(light, dark * smoothstep(3.2, 2.0, length(vAt))) * uOpacity;
}`

const SPARK_VERTEX = `#version 300 es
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
const SPARK_FRAGMENT = `#version 300 es
precision highp float;
in float vHeat; uniform float uOpacity;
out vec4 colour;
void main() {
  float d = length(gl_PointCoord - 0.5) * 2.0;
  float core = exp(-d * d * 7.0), halo = exp(-d * d * 2.2) * smoothstep(1.0, 0.6, d);
  colour = vec4(vec3(1.0, 0.93, 0.75) * core + vec3(1.0, 0.55, 0.15) * halo * 0.5, 0.0) * vHeat * uOpacity;
}`

/** Gold-leaf numerals, white on black, one atlas cell per label slot. */
function drawNumerals(labels: readonly number[], readsCorner: boolean): HTMLCanvasElement {
  const canvas = document.createElement('canvas')
  canvas.width = CELL * ATLAS_COLUMNS
  canvas.height = CELL * ATLAS_ROWS
  const g = canvas.getContext('2d')!
  g.fillStyle = '#000'
  g.fillRect(0, 0, canvas.width, canvas.height)
  g.fillStyle = '#fff'
  g.textAlign = 'center'
  g.textBaseline = 'alphabetic'
  const family = getComputedStyle(document.documentElement).getPropertyValue('--font-display') || 'Georgia, serif'
  labels.forEach((label, slot) => {
    const text = String(label)
    const x = ((slot % ATLAS_COLUMNS) + 0.5) * CELL
    const y = (Math.floor(slot / ATLAS_COLUMNS) + 0.5) * CELL
    let size = CELL * 0.86
    g.font = `700 ${size}px ${family}`
    const wide = g.measureText(text).width
    if (wide > CELL * 0.84) g.font = `700 ${(size *= (CELL * 0.84) / wide)}px ${family}`
    const box = g.measureText(text)
    const baseline = y + (box.actualBoundingBoxAscent - box.actualBoundingBoxDescent) / 2
    g.fillText(text, x, baseline)
    // A 6 and a 9 need telling apart once the die is lying on its side.
    if (!readsCorner && (text === '6' || text === '9') && labels.length > 6) {
      g.fillRect(x - size * 0.2, baseline + size * 0.1, size * 0.4, size * 0.07)
    }
  })
  return canvas
}

interface Loaded {
  readonly vao: WebGLVertexArrayObject
  readonly count: number
  readonly numerals: WebGLTexture
  readonly lit: Float32Array
  readonly tint: Tint
  readonly seed: number
}

/** Draws a handful of dice onto a transparent canvas laid over the board. */
export class DiceRenderer {
  private readonly die: Program
  private readonly shadow: Program
  private readonly spark: Program
  private readonly dice: readonly Loaded[]
  private camera: Float32Array = new Float32Array(16)
  private eye: Vec3 = [0, 1, 0]
  private dieRadius = 1

  /** Null when the browser has no WebGL2 to give. */
  static create(canvas: HTMLCanvasElement, looks: readonly DieLook[]): DiceRenderer | null {
    const gl = canvas.getContext('webgl2', { alpha: true, antialias: true, premultipliedAlpha: true })
    if (!gl) return null
    try {
      return new DiceRenderer(gl, looks)
    } catch (error) {
      console.warn('Dice: falling back to flat results.', error)
      return null
    }
  }

  private constructor(private readonly gl: WebGL2RenderingContext, looks: readonly DieLook[]) {
    this.die = new Program(gl, DIE_VERTEX, DIE_FRAGMENT)
    this.shadow = new Program(gl, SHADOW_VERTEX, SHADOW_FRAGMENT)
    this.spark = new Program(gl, SPARK_VERTEX, SPARK_FRAGMENT)
    const meshes = new Map<object, { vao: WebGLVertexArrayObject; count: number }>()
    const textures = new Map<string, WebGLTexture>()
    this.dice = looks.map((look, i) => {
      const shape = shapeFor(look.sides)
      let mesh = meshes.get(shape)
      if (!mesh) {
        const { vertices, count } = buildMesh(shape)
        mesh = { vao: this.upload(vertices), count }
        meshes.set(shape, mesh)
      }
      const labels = engravings(look.sides, look.natural)
      const key = `${labels.length}:${labels.join()}`
      let numerals = textures.get(key)
      if (!numerals) textures.set(key, (numerals = this.texture(drawNumerals(labels, shape.readsCorner))))
      const lit = new Float32Array(20)
      labels.forEach((label, slot) => { if (label === look.natural) lit[slot] = 1 })
      return { ...mesh, numerals, lit, tint: look.tint, seed: i * 7.31 + look.natural }
    })
    gl.enable(gl.BLEND)
    gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA)
    gl.enable(gl.CULL_FACE)
  }

  /** Lay the camera out so a die resting on the table is `dieRadius` CSS pixels in radius. */
  resize(width: number, height: number, dieRadius: number, centreY: number) {
    const { canvas } = this.gl
    const density = Math.min(window.devicePixelRatio || 1, 2)
    canvas.width = Math.round(width * density)
    canvas.height = Math.round(height * density)
    this.gl.viewport(0, 0, canvas.width, canvas.height)
    this.dieRadius = dieRadius * density
    const focal = 1 / Math.tan(FOV / 2)
    const distance = ((height / 2) * focal) / dieRadius
    const [sin, cos] = [Math.sin(PITCH), Math.cos(PITCH)]
    this.eye = [0, distance * sin, distance * cos]
    const near = distance * 0.2
    const far = distance * 3
    const x = (focal * height) / width
    // Camera axes: right = x, up = (0, cos, -sin), back = (0, sin, cos). The last row shifts the
    // vanishing point, so the throw can be centred above the middle of the screen.
    const shift = 1 - (2 * centreY) / height
    const a = (near + far) / (near - far)
    const b = (2 * near * far) / (near - far)
    this.camera = new Float32Array([
      x, 0, 0, 0,
      0, focal * cos - shift * sin, a * sin, -sin,
      0, -focal * sin - shift * cos, a * cos, -cos,
      0, shift * distance, -a * distance + b, distance,
    ])
  }

  render(frames: readonly DieFrame[]) {
    const { gl } = this
    gl.clearColor(0, 0, 0, 0)
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT)

    gl.disable(gl.DEPTH_TEST)
    gl.disable(gl.CULL_FACE)
    this.shadow.use()
    this.shadow.matrix('uCamera', this.camera)
    frames.forEach((frame, i) => {
      this.shadow.vec3('uCentre', frame.pose.position)
      this.shadow.vec3('uTint', this.dice[i]!.tint)
      this.shadow.float('uOpacity', frame.opacity)
      this.shadow.float('uFaded', frame.faded)
      this.shadow.float('uBurst', frame.burst)
      gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)
    })

    gl.enable(gl.DEPTH_TEST)
    gl.enable(gl.CULL_FACE)
    this.die.use()
    this.die.matrix('uCamera', this.camera)
    this.die.vec3('uEye', this.eye)
    frames.forEach((frame, i) => {
      const die = this.dice[i]!
      gl.bindVertexArray(die.vao)
      gl.bindTexture(gl.TEXTURE_2D, die.numerals)
      this.die.vec3('uCentre', frame.pose.position)
      this.die.vec3('uTint', die.tint)
      gl.uniform4f(this.die.at('uRotation'), ...frame.pose.rotation)
      gl.uniform1fv(this.die.at('uLit'), die.lit)
      this.die.float('uSeed', die.seed)
      this.die.float('uOpacity', frame.opacity)
      this.die.float('uGlow', frame.glow)
      this.die.float('uFaded', frame.faded)
      gl.drawArrays(gl.TRIANGLES, 0, die.count)
    })
    gl.bindVertexArray(null)

    gl.depthMask(false)
    frames.forEach((frame) => {
      if (frame.burst < 0 || frame.burst > 1.3) return
      this.spark.use()
      this.spark.matrix('uCamera', this.camera)
      this.spark.vec3('uCentre', frame.pose.position)
      this.spark.float('uBurst', frame.burst)
      this.spark.float('uPixels', this.dieRadius)
      this.spark.float('uOpacity', frame.opacity)
      gl.drawArrays(gl.POINTS, 0, SPARKS)
    })
    gl.depthMask(true)
  }

  dispose() {
    this.gl.getExtension('WEBGL_lose_context')?.loseContext()
  }

  private upload(vertices: Float32Array): WebGLVertexArrayObject {
    const { gl } = this
    const vao = gl.createVertexArray()
    gl.bindVertexArray(vao)
    gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer())
    gl.bufferData(gl.ARRAY_BUFFER, orientOutward(vertices), gl.STATIC_DRAW)
    let offset = 0
    for (const [location, size] of [3, 3, 3, 2, 1].entries()) {
      gl.enableVertexAttribArray(location)
      gl.vertexAttribPointer(location, size, gl.FLOAT, false, FLOATS_PER_VERTEX * 4, offset * 4)
      offset += size
    }
    gl.bindVertexArray(null)
    return vao
  }

  private texture(source: HTMLCanvasElement): WebGLTexture {
    const { gl } = this
    const texture = gl.createTexture()
    gl.bindTexture(gl.TEXTURE_2D, texture)
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, source)
    gl.generateMipmap(gl.TEXTURE_2D)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE)
    const sharp = gl.getExtension('EXT_texture_filter_anisotropic')
    if (sharp) gl.texParameterf(gl.TEXTURE_2D, sharp.TEXTURE_MAX_ANISOTROPY_EXT, 8)
    return texture
  }
}

class Program {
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

/** Wind every triangle to face the way its normals point, so back faces can be culled. */
function orientOutward(vertices: Float32Array): Float32Array {
  const v = vertices.slice()
  const F = FLOATS_PER_VERTEX
  for (let i = 0; i < v.length; i += 3 * F) {
    const [a, b, c] = [i, i + F, i + 2 * F] as const
    const e = [0, 1, 2].map((k) => v[b + k]! - v[a + k]!)
    const f = [0, 1, 2].map((k) => v[c + k]! - v[a + k]!)
    const out =
      (e[1]! * f[2]! - e[2]! * f[1]!) * v[a + 3]! +
      (e[2]! * f[0]! - e[0]! * f[2]!) * v[a + 4]! +
      (e[0]! * f[1]! - e[1]! * f[0]!) * v[a + 5]!
    if (out >= 0) continue
    const swap = v.slice(b, b + F)
    v.copyWithin(b, c, c + F)
    v.set(swap, c)
  }
  return v
}

/** Where a spot on the table lies on screen, in die radii from the throw's centre (close to it). */
export const TABLE_FORESHORTENING = Math.sin(PITCH)


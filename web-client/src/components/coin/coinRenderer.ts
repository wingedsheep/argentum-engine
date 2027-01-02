import type { Vec3 } from '../dice/diceMath'
import type { Pose } from '../dice/diceThrow'
import { ENVIRONMENT, Program, SPARKS, SPARK_FRAGMENT, SPARK_VERTEX, fitTable, type Tint } from '../tabletop/tableGl'
import { buildCoin, reliefOf } from './coinArt'

export interface CoinFrame {
  /** Poses across the time the shutter was open, latest last: what blurs a spinning coin. */
  readonly poses: readonly Pose[]
  readonly opacity: number
  /** 0 to 1: how far the coin has gone dull, for a flip that was ignored. */
  readonly faded: number
  /** Where a gleam is crossing the face, in radii from its middle. */
  readonly gleam: number
  /** Seconds since the result showed, or negative. */
  readonly since: number
  /** The light it lands in; null for a flip nobody wins or loses. */
  readonly outcome: 'good' | 'bad' | null
}

const GOOD: Tint = [0.16, 0.85, 0.36]
const BAD: Tint = [0.95, 0.13, 0.09]
const PLAIN: Tint = [0.9, 0.62, 0.26]

const COIN_VERTEX = `#version 300 es
layout(location=0) in vec3 aPosition;
layout(location=1) in vec3 aNormal;
uniform mat4 uCamera;
uniform vec4 uRotation;
uniform vec3 uCentre;
out vec3 vWorld; out vec3 vObject; out vec3 vNormal;
vec3 turn(vec3 v) { vec3 t = 2.0 * cross(uRotation.xyz, v); return v + uRotation.w * t + cross(uRotation.xyz, t); }
void main() {
  vWorld = turn(aPosition) + uCentre;
  vObject = aPosition; vNormal = aNormal;
  gl_Position = uCamera * vec4(vWorld, 1.0);
}`

const COIN_FRAGMENT = `#version 300 es
precision highp float;
in vec3 vWorld; in vec3 vObject; in vec3 vNormal;
uniform vec3 uEye, uCentre, uTint;
uniform vec4 uRotation;
uniform float uOpacity, uFaded, uGleam;
uniform sampler2D uHeads, uTails;
out vec4 colour;
${ENVIRONMENT}
vec3 turn(vec3 v) { vec3 t = 2.0 * cross(uRotation.xyz, v); return v + uRotation.w * t + cross(uRotation.xyz, t); }
void main() {
  vec3 n = normalize(vNormal);
  float side = n.y < 0.0 ? -1.0 : 1.0;
  float r = length(vObject.xz);
  // Both sampled outside any branch, where the mip level is well defined.
  vec2 at = vec2(vObject.x, vObject.z * side) * 0.5 + 0.5;
  vec4 heads = texture(uHeads, at), tails = texture(uTails, at);
  vec4 struck = side > 0.0 ? heads : tails;
  float face = step(0.95, abs(n.y)) * (1.0 - smoothstep(0.885, 0.89, r));
  vec2 slope = (struck.rg * 255.0 - 128.0) / 127.0 * face;
  float enamel = struck.b * face;
  float raised = mix(0.5, struck.a, face);

  n = normalize(n + vec3(slope.x, 0.0, -slope.y * side) * 0.95 * (1.0 - enamel * 0.5));
  // The milled edge, fading out before its ridges get finer than a pixel.
  float around = atan(vObject.z, vObject.x) * 110.0;
  float milled = step(abs(vNormal.y), 0.2) * clamp(1.5 - length(vec2(dFdx(vObject.x), dFdy(vObject.x))) * 60.0, 0.0, 1.0);
  n = normalize(n + vec3(-vObject.z, 0.0, vObject.x) * cos(around) * 0.7 * milled);

  vec3 N = turn(n);
  vec3 V = normalize(uEye - vWorld);
  // The studio is near, not infinitely far, so a flat face catches a sweep of light, not one value.
  vec3 R = normalize(reflect(-V, N) + (vWorld - uCentre) * vec3(0.8, 0.15, 0.8));
  float facing = max(dot(N, V), 0.0);
  float fresnel = pow(1.0 - facing, 5.0);
  float key = max(dot(N, normalize(vec3(-0.35, 0.85, 0.3))), 0.0);

  // Struck like a proof: a mirror field behind frosted relief.
  float frost = clamp(smoothstep(0.02, 0.2, length(slope)) + smoothstep(0.56, 0.75, raised), 0.0, 1.0);
  float rough = mix(0.10, 0.34, frost);
  vec3 gold = mix(vec3(1.0, 0.56, 0.15), vec3(1.0, 0.92, 0.74), fresnel);
  vec3 metal = gold * studio(R, rough) * mix(1.15, 0.95, frost);
  metal += gold * (0.04 + mix(0.07, 0.40, frost) * key * key);
  // Hard glints where the relief turns into the key light.
  vec3 halfway = normalize(V + normalize(vec3(-0.45, 0.8, 0.15)));
  metal += vec3(1.0, 0.86, 0.6) * pow(max(dot(N, halfway), 0.0), 60.0) * 0.5;
  // Old gold: dark in the crevices, bright where thumbs have worn it.
  metal *= mix(vec3(0.34, 0.22, 0.13), vec3(1.0), smoothstep(0.22, 0.5, raised));
  metal *= 1.0 + smoothstep(0.55, 0.9, raised) * 0.3;

  // The ring is glassy enamel in its owner's colour.
  vec3 glass = uTint * (0.10 + 0.42 * key * key);
  glass = glass * (1.0 - fresnel) + studio(R, 0.05) * (0.05 + 0.8 * fresnel);
  // Shadow in the corners of the ring, where the metal stands over it.
  glass *= 0.55 + 0.45 * smoothstep(0.0, 0.03, min(r - 0.68, 0.885 - r));
  vec3 c = mix(metal, glass, enamel);

  // A single gleam, caught unevenly by the relief.
  float across = dot((vWorld - uCentre).xz, vec2(0.86, -0.5)) + dot(slope, vec2(0.3, 0.2));
  float gleam = exp(-pow((across - uGleam) * 5.0, 2.0)) + 0.5 * exp(-pow((across - uGleam + 0.34) * 11.0, 2.0));
  c += mix(vec3(1.0, 0.83, 0.52), vec3(0.6) + uTint, enamel) * gleam * mix(0.75, 0.25, enamel);

  // The table shades whatever dips close to it.
  c *= mix(0.55, 1.0, smoothstep(-0.05, 0.16, vWorld.y));
  float grey = dot(c, vec3(0.3, 0.55, 0.15));
  c = mix(c, vec3(grey) * 0.42, uFaded * 0.9);
  colour = vec4(film(c), 1.0) * uOpacity;
}`

const SHADOW_VERTEX = `#version 300 es
uniform mat4 uCamera; uniform vec3 uCentre;
out vec2 vAt;
void main() {
  vAt = (vec2(gl_VertexID & 1, gl_VertexID >> 1) * 2.0 - 1.0) * 4.0;
  gl_Position = uCamera * vec4(uCentre.x + vAt.x, 0.0, uCentre.z + vAt.y, 1.0);
}`
const SHADOW_FRAGMENT = `#version 300 es
precision highp float;
in vec2 vAt;
uniform vec3 uCentre, uFacing, uOutcome;
uniform float uOpacity, uSince, uStrength;
out vec4 colour;
void main() {
  // Follow the light from this spot on the table up to the coin's plane: inside the disc is shadow.
  vec3 light = normalize(vec3(-0.35, 1.0, 0.25));
  float lift = uCentre.y;
  vec3 gap = vec3(-vAt.x, lift, -vAt.y);
  float slant = dot(light, uFacing);
  slant = (slant < 0.0 ? -1.0 : 1.0) * max(abs(slant), 0.12);
  vec3 hit = light * (dot(gap, uFacing) / slant) - gap;
  float soft = 0.05 + lift * 0.16;
  float shade = 0.8 / (1.0 + lift * 0.3) * (1.0 - smoothstep(1.02 - soft, 1.02 + soft, length(hit)));
  float d = length(vAt);
  float contact = 0.55 * exp(-lift * 4.0) * (1.0 - smoothstep(0.85, 1.35, d));
  float dark = 1.0 - (1.0 - shade) * (1.0 - contact);
  vec3 glow = vec3(0.0);
  if (uSince >= 0.0) {
    float ring = 0.9 + (1.0 - exp(-uSince * 3.2)) * 2.3;
    glow += uOutcome * exp(-pow((d - ring) * 6.0, 2.0)) * exp(-uSince * 3.4) * 0.7;
    float bloom = smoothstep(0.0, 0.12, uSince) * (0.34 + 0.5 * exp(-uSince * 3.0));
    glow += uOutcome * exp(-pow(max(d - 0.95, 0.0) * 1.9, 1.3)) * bloom;
  }
  colour = vec4(glow * uStrength, dark) * smoothstep(4.0, 2.6, d) * uOpacity;
}`

/** Draws a handful of coins onto a transparent canvas laid over the board. */
export class CoinRenderer {
  private readonly coin: Program
  private readonly shadow: Program
  private readonly spark: Program
  private readonly mesh: WebGLVertexArrayObject
  private readonly count: number
  private camera: Float32Array = new Float32Array(16)
  private eye: Vec3 = [0, 1, 0]
  private pixelRadius = 1

  /** Null when the browser has no WebGL2 to give. */
  static create(canvas: HTMLCanvasElement, tints: readonly Tint[]): CoinRenderer | null {
    const gl = canvas.getContext('webgl2', { alpha: true, antialias: true, premultipliedAlpha: true })
    if (!gl) return null
    try {
      return new CoinRenderer(gl, tints)
    } catch (error) {
      console.warn('Coins: falling back to flat results.', error)
      return null
    }
  }

  private constructor(private readonly gl: WebGL2RenderingContext, private readonly tints: readonly Tint[]) {
    this.coin = new Program(gl, COIN_VERTEX, COIN_FRAGMENT)
    this.shadow = new Program(gl, SHADOW_VERTEX, SHADOW_FRAGMENT)
    this.spark = new Program(gl, SPARK_VERTEX, SPARK_FRAGMENT)
    const vertices = buildCoin()
    this.count = vertices.length / 6
    this.mesh = gl.createVertexArray()
    gl.bindVertexArray(this.mesh)
    gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer())
    gl.bufferData(gl.ARRAY_BUFFER, vertices, gl.STATIC_DRAW)
    for (const location of [0, 1]) {
      gl.enableVertexAttribArray(location)
      gl.vertexAttribPointer(location, 3, gl.FLOAT, false, 24, location * 12)
    }
    gl.bindVertexArray(null)
    this.coin.use()
    for (const [unit, name] of ['uHeads', 'uTails'].entries()) {
      gl.activeTexture(gl.TEXTURE0 + unit)
      this.texture(unit === 0)
      gl.uniform1i(this.coin.at(name), unit)
    }
    gl.enable(gl.BLEND)
  }

  resize(width: number, height: number, radius: number, centreY: number) {
    const view = fitTable(this.gl, { width, height, radius, centreY })
    this.camera = view.camera
    this.eye = view.eye
    this.pixelRadius = view.pixelRadius
  }

  render(frames: readonly CoinFrame[]) {
    const { gl } = this
    gl.clearColor(0, 0, 0, 0)
    gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT)

    // Each moment the shutter was open adds its share, so a spinning coin blurs and a still one doesn't.
    gl.enable(gl.DEPTH_TEST)
    gl.enable(gl.CULL_FACE)
    gl.blendFunc(gl.ONE, gl.ONE)
    gl.bindVertexArray(this.mesh)
    this.coin.use()
    this.coin.matrix('uCamera', this.camera)
    this.coin.vec3('uEye', this.eye)
    const moments = Math.max(...frames.map((f) => f.poses.length))
    for (let moment = 0; moment < moments; moment++) {
      gl.clear(gl.DEPTH_BUFFER_BIT)
      frames.forEach((frame, i) => {
        const pose = frame.poses[moment]
        if (!pose) return
        this.coin.vec3('uCentre', pose.position)
        gl.uniform4f(this.coin.at('uRotation'), ...pose.rotation)
        this.coin.vec3('uTint', this.tints[i]!)
        this.coin.float('uOpacity', frame.opacity / frame.poses.length)
        this.coin.float('uFaded', frame.faded)
        this.coin.float('uGleam', frame.gleam)
        gl.drawArrays(gl.TRIANGLES, 0, this.count)
      })
    }
    gl.bindVertexArray(null)
    gl.disable(gl.DEPTH_TEST)
    gl.disable(gl.CULL_FACE)

    // The table goes in behind what is already drawn.
    gl.blendFunc(gl.ONE_MINUS_DST_ALPHA, gl.ONE)
    this.shadow.use()
    this.shadow.matrix('uCamera', this.camera)
    for (const frame of frames) {
      const pose = frame.poses.at(-1)!
      const [x, y, z, w] = pose.rotation
      this.shadow.vec3('uCentre', pose.position)
      // The coin's axis: +y, turned by its rotation.
      this.shadow.vec3('uFacing', [2 * (x * y - w * z), 1 - 2 * (x * x + z * z), 2 * (y * z + w * x)])
      this.shadow.vec3('uOutcome', frame.outcome === 'good' ? GOOD : frame.outcome === 'bad' ? BAD : PLAIN)
      this.shadow.float('uStrength', (1 - frame.faded) * (frame.outcome ? 1 : 0.45))
      this.shadow.float('uSince', frame.since)
      this.shadow.float('uOpacity', frame.opacity)
      gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)
    }

    gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA)
    for (const frame of frames) {
      if (frame.outcome !== 'good' || frame.since < 0 || frame.since > 1.3) continue
      this.spark.use()
      this.spark.matrix('uCamera', this.camera)
      this.spark.vec3('uCentre', frame.poses.at(-1)!.position)
      this.spark.float('uBurst', frame.since)
      this.spark.float('uPixels', this.pixelRadius)
      this.spark.float('uOpacity', frame.opacity)
      gl.drawArrays(gl.POINTS, 0, SPARKS)
    }
  }

  dispose() {
    this.gl.getExtension('WEBGL_lose_context')?.loseContext()
  }

  private texture(heads: boolean) {
    const { gl } = this
    const { size, texels } = reliefOf(heads)
    gl.bindTexture(gl.TEXTURE_2D, gl.createTexture())
    gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, size, size, 0, gl.RGBA, gl.UNSIGNED_BYTE, texels)
    gl.generateMipmap(gl.TEXTURE_2D)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR_MIPMAP_LINEAR)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE)
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE)
    const sharp = gl.getExtension('EXT_texture_filter_anisotropic')
    if (sharp) gl.texParameterf(gl.TEXTURE_2D, sharp.TEXTURE_MAX_ANISOTROPY_EXT, 8)
  }
}

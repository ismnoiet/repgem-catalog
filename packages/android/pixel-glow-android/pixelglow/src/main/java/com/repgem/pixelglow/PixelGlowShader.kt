//
//  PixelGlowShader.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

/** AGSL source of the shader (Android 13+, API 33). */
internal const val PIXEL_GLOW_AGSL = """
// PixelGlow, AGSL port of the Metal shader. Android 13+ (API 33).
// Sizes are in dp: the shader divides fragCoord by uDensity.

uniform float2 uSize;       // drawing size in dp (the shape plus room for the soft edge)
uniform float uDensity;     // pixels per dp
uniform float uKind;        // 0 rounded rect, 1 ellipse, 2 no mask (Compose clips it)
uniform float uCorner;      // 0...1 of the shorter half side (1 = capsule)
uniform float uExponent;    // roundness of the rim lens (2 circle ... 6 box)
uniform float uDots;        // 0 = smooth, 1 = full dot grid
uniform float uHandoff;     // 0 = full glow, 1 = used up by the content that develops over it
uniform float uLight;       // 1 on a light surface: the glow becomes a tinted sheen
uniform float3 uTint;       // dark: colours the light. light: the sheen colour

// Per sweep: angle, log width ahead, log width behind, taper / amplitude / 7 curve points.
uniform float4 head0; uniform float amp0; uniform float4 ca0; uniform float3 cb0;
uniform float4 head1; uniform float amp1; uniform float4 ca1; uniform float3 cb1;
uniform float4 head2; uniform float amp2; uniform float4 ca2; uniform float3 cb2;

const float kGamma  = 2.1907;
const float kChroma = 0.0500;
const float kLens   = 0.1438;
const float kLensRange = 0.2631;
const float kSoft   = 0.0374;
const float3 kBase  = float3(0.0390, 0.0390, 0.0410);   // resting grey, a little lighter than black
const float3 kPeak  = float3(0.6600, 0.6550, 0.6600);   // brightest light
const float kTone   = 1.22;                             // tone curve: keeps the mid greys calm

float pgTanh(float x) {
    float e = exp(2.0 * clamp(x, -20.0, 20.0));
    return (e - 1.0) / (e + 1.0);
}

float pgCatmull(float p0, float p1, float p2, float p3, float t) {
    return 0.5 * (2.0 * p1 + (p2 - p0) * t
                  + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t * t
                  + (3.0 * p1 - p0 - 3.0 * p2 + p3) * t * t * t);
}

// The RGB dot lattice, in dp. Every cell holds a green dot with a red dot above it and a blue dot
// below it, spaced evenly in two directions.
const float2 kLatticeU = float2( 0.23900,  0.07550);   // cycles per dp
const float2 kLatticeV = float2( 0.15920, -0.16840);
const float2 kCycleX   = float2( 3.22160,  1.44440);   // dp per cycle (the inverse)
const float2 kCycleY   = float2( 3.04570, -4.57230);

// One soft round dot of a lattice cell: c is where it sits in the cell, r its radius in dp.
float pgDot(float u, float v, float2 c, float r, float amp, float base) {
    float du = fract(u - c.x + 0.5) - 0.5;
    float dv = fract(v - c.y + 0.5) - 0.5;
    float2 d = float2(dot(kCycleX, float2(du, dv)), dot(kCycleY, float2(du, dv)));
    float x = length(d) / r;
    return base + amp * exp(-x * x * x);
}

// Light multiplier for the dot grid at a point (average 1, so the glow keeps its brightness).
float3 pgDots(float2 P) {
    float u = dot(P, kLatticeU);
    float v = dot(P, kLatticeV);
    float3 d = float3(pgDot(u, v, float2(0.187, 0.832), 1.100, 0.62, 0.86),
                      pgDot(u, v, float2(0.500, 0.500), 1.150, 0.70, 0.86),
                      pgDot(u, v, float2(0.170, 0.147), 1.100, 0.55, 0.88));
    return d / float3(0.9712, 0.9971, 0.9787);
}

// Signed distance to the shape in dp (negative inside).
float pgShape(float2 pts, float2 halfSize) {
    float minHalf = min(halfSize.x, halfSize.y);
    if (uKind > 0.5) {
        return (length(pts / halfSize) - 1.0) * minHalf;
    }
    float r = clamp(uCorner, 0.0, 1.0) * minHalf;
    float2 q = abs(pts) - (halfSize - r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

// Catmull-Rom through 7 points, picked with plain ifs (AGSL has no dynamic array indexing).
float pgCurve(float u, float4 ca, float3 cb) {
    float x = (clamp(u, -1.35, 1.35) + 1.35) / 0.45;
    float c0 = ca.x; float c1 = ca.y; float c2 = ca.z; float c3 = ca.w;
    float c4 = cb.x; float c5 = cb.y; float c6 = cb.z;
    if (x < 1.0) { return pgCatmull(c0, c0, c1, c2, clamp(x, 0.0, 1.0)); }
    if (x < 2.0) { return pgCatmull(c0, c1, c2, c3, x - 1.0); }
    if (x < 3.0) { return pgCatmull(c1, c2, c3, c4, x - 2.0); }
    if (x < 4.0) { return pgCatmull(c2, c3, c4, c5, x - 3.0); }
    if (x < 5.0) { return pgCatmull(c3, c4, c5, c6, x - 4.0); }
    return pgCatmull(c4, c5, c6, c6, clamp(x - 5.0, 0.0, 1.0));
}

// What one sweep leaves of the dark base (1 = untouched).
float3 pgSweep(float2 q, float4 head, float amp, float4 ca, float3 cb) {
    if (amp <= 0.001) { return float3(1.0); }
    float2 n = float2(cos(head.x), sin(head.x));
    float u = dot(q, float2(-n.y, n.x));
    float dist = dot(q, n) - pgCurve(u, ca, cb);
    float3 d = float3(dist) + kChroma * pgTanh(n.y * 8.0) * float3(1.0, 0.0, -1.0);
    float3 ahead = step(float3(0.0), d);
    float3 width = mix(float3(exp(head.z)), float3(exp(head.y)), ahead)
                   * clamp(1.0 + head.w * u, 0.35, 2.0);
    return float3(1.0) - amp * exp(-pow(abs(d) / width + 1e-4, float3(kGamma)));
}

half4 main(float2 fragCoord) {
    float2 position = fragCoord / uDensity;
    float2 halfSize = uSize * 0.5 / 1.16;                 // room for the soft edge
    float2 pts = position - uSize * 0.5;
    float2 p = pts / halfSize;                            // sweeps live in this unit space

    float mask = 1.0;
    if (uKind < 1.5) {
        float sd = pgShape(pts, halfSize) / min(halfSize.x, halfSize.y);
        mask = 0.5 * (1.0 - pgTanh(1.2025 * clamp(sd / (kSoft * 1.414), -4.0, 4.0)));
        if (mask < 0.002) { return half4(0.0); }
    }

    // Smooth superellipse gradient: no seams along the corner diagonals.
    float2 a = max(abs(p), float2(1e-4));
    float f = pow(pow(a.x, uExponent) + pow(a.y, uExponent), 1.0 / uExponent);
    float2 normal = normalize(sign(p) * pow(a, float2(uExponent - 1.0)) + float2(1e-6));
    float2 q = p + kLens * normal * exp(min(f - 1.0, 0.0) / kLensRange);

    float3 keep = pgSweep(q, head0, amp0, ca0, cb0)
                * pgSweep(q, head1, amp1, ca1, cb1)
                * pgSweep(q, head2, amp2, ca2, cb2);

    float3 peak = mix(kPeak * uTint, kPeak, step(0.5, uLight));   // on dark the tint colours the light
    float3 rgb = mix(kBase, peak, pow(float3(1.0) - keep, float3(kTone)));
    float dotWeight = uDots * 1.3;   // a little more weight on the dots keeps the red, green and blue visible
    rgb *= mix(float3(1.0), pgDots(position), float3(dotWeight));   // fixed dot pitch in dp
    rgb = clamp(rgb, 0.0, 1.0);
    if (uLight > 0.5) {   // light surfaces: the same light and colours, drawn as ink on white
        float3 ink = clamp(rgb / 0.62, 0.0, 1.0);
        float lum = (ink.r + ink.g + ink.b) / 3.0;
        float3 hue = ink / max(max(ink.r, max(ink.g, ink.b)), 0.001);   // the colour of this spot, at full strength
        float mid = (hue.r + hue.g + hue.b) / 3.0;
        hue = clamp(float3(mid) + 1.8 * (hue - mid), 0.0, 1.0);          // a little more colour, so it reads on white
        rgb = clamp(float3(1.0) - 0.6 * lum * (float3(1.0) - hue * uTint), 0.0, 1.0);   // 0.6 keeps it light
    }

    // Hand-off: the glow is used up along the same diagonal front the content develops on,
    // a little behind it, so it is never cut off.
    float2 box = (position - (uSize - uSize / 1.16) * 0.5) / (uSize / 1.16);
    float hs = clamp((uHandoff * 1.72 - (box.x + box.y) * 0.5 - 0.22) / 0.5, 0.0, 1.0);
    mask *= 1.0 - hs * hs * (3.0 - 2.0 * hs);
    return half4(half3(clamp(rgb, 0.0, 1.0) * mask), half(mask));
}
"""


/**
 * AGSL for [pixelGlowReveal]: develops a layer along the glow's diagonal. Ahead of the front the
 * layer is hidden; at the front it is a coarse dot grid that sharpens into the real pixels; behind
 * it, the plain image. Mirrors `pixelGlowResolve` in the Metal shader.
 */
internal const val PIXEL_GLOW_RESOLVE_AGSL = """
uniform shader content;
uniform float2 uSize;
uniform float uProgress;
uniform float uMaxCell;

half4 main(float2 position) {
    const float width = 0.5;
    float d = (position.x / uSize.x + position.y / uSize.y) * 0.5;
    float s = clamp((uProgress * (1.0 + width) - d) / width, 0.0, 1.0);
    float e = s * s * (3.0 - 2.0 * s);

    float cell = mix(uMaxCell, 1.0, pow(e, 0.55));
    float2 centre = (floor(position / cell) + 0.5) * cell;
    half4 c = (cell < 1.5) ? content.eval(position) : content.eval(centre);

    float2 local = (position - centre) / cell;
    float radius = mix(0.34, 0.85, e);
    float dotMask = 1.0 - smoothstep(radius - 0.18, radius, length(local));
    float mask = (cell < 1.5) ? 1.0 : mix(dotMask, 1.0, smoothstep(0.6, 1.0, e));

    float a = smoothstep(0.0, 0.35, s) * mask;
    float bloom = 4.0 * s * (1.0 - s);
    c *= half(a);
    c.rgb += half(bloom * bloom * 0.22) * c.a;
    return c;
}
"""

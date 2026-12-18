//
//  PixelGlow.metal
//  Author: ismnoiet
//
//  One GPU pass draws the whole glow (soft sweeping light + RGB dot grid) for a rounded rect, capsule,
//  ellipse or any shape. Used through SwiftUI's `colorEffect`, so there are no blur layers.
//  `pixelGlowResolve` (layerEffect) and `pixelGlowHandoff` (colorEffect mask) drive the reveal.
//
#include <metal_stdlib>
#include <SwiftUI/SwiftUI_Metal.h>
using namespace metal;

// Look constants.
constant float  kGamma     = 2.1907;   // sweep edge falloff
constant float  kChroma    = 0.0500;   // red / blue separation at the sweep edges
constant float  kLens      = 0.1438;   // rim refraction strength
constant float  kLensRange = 0.2631;
// (corner radius now comes from the shape)
constant float  kCornerRef = 0.2352;   // corner radius, half-side units
constant float  kSoft      = 0.0374;   // outer edge softness
constant float3 kBase      = float3(0.0390, 0.0390, 0.0410);   // resting dark, almost black
constant float3 kPeak      = float3(0.6600, 0.6550, 0.6600);   // brightest light
constant float  kTone      = 1.22;     // tone curve: keeps the mid greys calm

static float pgCatmull(float p0, float p1, float p2, float p3, float t) {
    return 0.5 * (2.0 * p1 + (p2 - p0) * t
                  + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t * t
                  + (3.0 * p1 - p0 - 3.0 * p2 + p3) * t * t * t);
}

// The RGB dot lattice, in points. Every cell holds a green dot with a red dot above it and a blue dot
// below it, spaced evenly in two directions.
constant float2 kLatticeU = float2( 0.23900,  0.07550);   // cycles per point
constant float2 kLatticeV = float2( 0.15920, -0.16840);
constant float2 kCycleX   = float2( 3.22160,  1.44440);   // points per cycle (the inverse)
constant float2 kCycleY   = float2( 3.04570, -4.57230);

// One soft round dot of a lattice cell: `c` is where it sits in the cell, `r` its radius in points.
static float pgDot(float u, float v, float2 c, float r, float amp, float base) {
    float du = fract(u - c.x + 0.5) - 0.5;
    float dv = fract(v - c.y + 0.5) - 0.5;
    float2 d = float2(dot(kCycleX, float2(du, dv)), dot(kCycleY, float2(du, dv)));
    float x = length(d) / r;
    return base + amp * exp(-x * x * x);
}

// Light multiplier for the dot grid at a point (average 1, so the glow keeps its brightness).
static float3 pgDots(float2 P) {
    float u = dot(P, kLatticeU);
    float v = dot(P, kLatticeV);
    float3 d = float3(pgDot(u, v, float2(0.187, 0.832), 1.100, 0.62, 0.86),
                      pgDot(u, v, float2(0.500, 0.500), 1.150, 0.70, 0.86),
                      pgDot(u, v, float2(0.170, 0.147), 1.100, 0.55, 0.88));
    return d / float3(0.9712, 0.9971, 0.9787);
}

// Signed distance to the shape in points (negative inside).
static float pgShape(float2 pts, float2 half_, int kind, float corner) {
    float minHalf = min(half_.x, half_.y);
    if (kind == 1) {                                   // ellipse / circle
        return (length(pts / half_) - 1.0) * minHalf;
    }
    float r = clamp(corner, 0.0, 1.0) * minHalf;       // rounded rectangle, capsule, squircle
    float2 q = abs(pts) - (half_ - r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

// kind: 0 rounded rect, 1 ellipse, 2 no mask (SwiftUI masks it, for custom shapes)
// corner: 0...1 of the shorter half side (1 = capsule)
// exponent: roundness of the rim lens (2 circle ... 6 box)
// `sweeps` holds 3 x 12 values: angle, 7 curve points, 2 widths, taper, amplitude.
[[ stitchable ]] half4 pixelGlow(float2 position, half4 color,
                                  float2 size, float kind, float corner, float exponent,
                                  float dotAmount, float light,
                                  float tintR, float tintG, float tintB,
                                  device const float *sweeps, int count) {
    const float3 tint = float3(tintR, tintG, tintB);
    const float inset = 1.16;                          // room for the soft edge
    float2 half_ = size * 0.5 / inset;
    float2 pts = position - size * 0.5;
    float2 p = pts / half_;                            // sweeps live in this unit space

    float mask = 1.0;
    if (kind < 1.5) {
        float sd = pgShape(pts, half_, int(kind), corner) / min(half_.x, half_.y);
        mask = 0.5 * (1.0 - tanh(1.2025 * clamp(sd / (kSoft * 1.414), -4.0, 4.0)));
        if (mask < 0.002) { return half4(0.0); }
    }

    // Smooth superellipse gradient: no seams along the corner diagonals.
    float2 a = max(abs(p), 1e-4);
    float f = pow(pow(a.x, exponent) + pow(a.y, exponent), 1.0 / exponent);
    float2 normal = normalize(sign(p) * pow(a, exponent - 1.0) + 1e-6);
    float2 q = p + kLens * normal * exp(min(f - 1.0, 0.0) / kLensRange);

    float3 keep = 1.0;
    for (int j = 0; j < 3 && (j + 1) * 12 <= count; j++) {
        device const float *s = sweeps + j * 12;
        float amp = s[11];
        if (amp <= 0.001) { continue; }

        float2 n = float2(cos(s[0]), sin(s[0]));
        float u = dot(q, float2(-n.y, n.x));

        float x = (clamp(u, -1.35, 1.35) + 1.35) / 0.45;
        int i = clamp(int(x), 0, 5);
        float curve = pgCatmull(s[1 + max(i - 1, 0)], s[1 + i], s[2 + i], s[1 + min(i + 2, 6)],
                                clamp(x - float(i), 0.0, 1.0));

        float dist = dot(q, n) - curve;
        float3 d = dist + kChroma * tanh(n.y * 8.0) * float3(1.0, 0.0, -1.0);
        float3 width = select(float3(exp(s[9])), float3(exp(s[8])), d > 0.0)
                       * clamp(1.0 + s[10] * u, 0.35, 2.0);
        keep *= 1.0 - amp * exp(-pow(abs(d) / width + 1e-4, float3(kGamma)));
    }

    float3 peak = (light > 0.5) ? kPeak : kPeak * tint;   // on dark the tint colours the light
    float3 rgb = mix(kBase, peak, pow(1.0 - keep, float3(kTone)));
    float dots = dotAmount * 1.3;   // a little extra weight keeps the red, green and blue dots visible
    rgb *= mix(float3(1.0), pgDots(position), float3(dots));   // dots keep a fixed pitch in points
    rgb = saturate(rgb);
    if (light > 0.5) {                                 // light surfaces: the same light and colours, drawn as ink on white
        float3 ink = saturate(rgb / 0.62);
        float lum = (ink.r + ink.g + ink.b) / 3.0;
        float3 hue = ink / max(max(ink.r, max(ink.g, ink.b)), 1e-3);   // the colour of this spot, at full strength
        float mid = (hue.r + hue.g + hue.b) / 3.0;
        hue = saturate(float3(mid) + 1.8 * (hue - mid));               // a little more colour, so it reads on white
        rgb = saturate(float3(1.0) - 0.6 * lum * (float3(1.0) - hue * tint));   // 0.6 keeps it light
    }
    return half4(half3(rgb * mask), half(mask));
}


// MARK: - Resolve (reveal)

// Develops a layer along the same diagonal the glow sweeps. Ahead of the front the layer is
// hidden; at the front it appears as a coarse dot grid that sharpens into the real pixels; behind
// the front it is the plain image. `progress` runs 0...1; `maxCell` is the coarsest dot pitch.
[[ stitchable ]] half4 pixelGlowResolve(float2 position, SwiftUI::Layer layer,
                                         float2 size, float progress, float maxCell) {
    const float width = 0.5;                                    // softness of the front
    float d = (position.x / size.x + position.y / size.y) * 0.5; // 0 top-left ... 1 bottom-right
    float s = saturate((progress * (1.0 + width) - d) / width);
    float e = s * s * (3.0 - 2.0 * s);

    float cell = mix(maxCell, 1.0, pow(e, 0.55));
    float2 centre = (floor(position / cell) + 0.5) * cell;
    half4 c = (cell < 1.5) ? layer.sample(position) : layer.sample(centre);

    // round dots while coarse, solid once fine
    float2 local = (position - centre) / cell;
    float radius = mix(0.34, 0.85, e);
    float dotMask = 1.0 - smoothstep(radius - 0.18, radius, length(local));
    float mask = (cell < 1.5) ? 1.0 : mix(dotMask, 1.0, smoothstep(0.6, 1.0, e));

    float a = smoothstep(0.0, 0.35, s) * mask;
    float bloom = 4.0 * s * (1.0 - s);                          // light riding the front
    c *= half(a);
    c.rgb += half(bloom * bloom * 0.22) * c.a;
    return c;
}


// MARK: - Handoff (loading glow -> content)

// Alpha mask for the loading glow while the content develops. It follows the same diagonal front
// as `pixelGlowResolve`, a little behind it, so the light is used up by the image instead of being
// cut off. The mask view is 1.5x the content, so `size` is the content size and the content sits
// in the middle.
[[ stitchable ]] half4 pixelGlowHandoff(float2 position, half4 color, float2 size, float progress) {
    const float width = 0.5;
    const float lag = 0.22;
    float2 p = (position - size * 0.25) / size;
    float d = (p.x + p.y) * 0.5;
    float s = saturate((progress * (1.0 + width + lag) - d - lag) / width);
    float e = s * s * (3.0 - 2.0 * s);
    return color * half(1.0 - e);
}

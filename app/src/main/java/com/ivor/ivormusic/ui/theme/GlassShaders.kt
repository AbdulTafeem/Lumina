/*
 * Analytical Liquid Glass AGSL Shaders for Veyraq Music (fork, GPL-3.0).
 *
 * Ported and adapted from @samasante/liquid-glass (MIT License, Copyright (c) 2026 Sam Asante),
 * which credits Aave's "Building glass for the web" for the SDF displacement technique.
 */
package com.ivor.ivormusic.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import org.intellij.lang.annotations.Language

@Language("AGSL")
private const val LIQUID_GLASS_BLER_AGSL = """
    uniform shader content;
    uniform float2 step;

    half4 main(float2 fragCoord) {
        half4 c = content.eval(fragCoord) * 0.1857h;
        c += (content.eval(fragCoord + step) + content.eval(fragCoord - step)) * 0.1671h;
        c += (content.eval(fragCoord + 2.0 * step) + content.eval(fragCoord - 2.0 * step)) * 0.1227h;
        c += (content.eval(fragCoord + 3.0 * step) + content.eval(fragCoord - 3.0 * step)) * 0.0768h;
        c += (content.eval(fragCoord + 4.0 * step) + content.eval(fragCoord - 4.0 * step)) * 0.0414h;
        return c;
    }
"""

@Language("AGSL")
private const val LIQUID_GLASS_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float2 touchPoint;
    uniform float cornerRadius;
    uniform float4 tintColor;
    uniform float4 rimColor;
    uniform float strength;
    uniform float depth;
    uniform float curvature;
    uniform float dispersion;
    uniform float bend;
    uniform float bendWidth;
    uniform float specular;
    uniform float sheenAngleRad;
    uniform float sheen;
    uniform float sheenWidth;
    uniform float sheenFalloff;
    uniform float glow;
    uniform float glowSpread;
    uniform float glowFalloff;
    uniform float brightness;
    uniform float saturation;
    uniform float splay;

    float sdRoundRect(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
    }

    float erfApprox(float x) {
        float z = clamp(3.5449077 * x, -20.0, 20.0);
        float e = exp(z);
        return (e - 1.0) / (e + 1.0);
    }

    float domeGrad(float dist, float halfExt) {
        if (halfExt <= 0.0001) { return 0.0; }
        float cap = clamp(curvature * halfExt, 0.01, max(halfExt - 1.0, 0.02));
        float radius = (halfExt * halfExt + cap * cap) / (2.0 * cap);
        float mean = (radius - sqrt(max(radius * radius - halfExt * halfExt, 0.0))) / halfExt;
        float scale = mean > 0.0001 ? (0.5 / mean) : 1.0;
        float inside = min(abs(dist), radius * 0.999);
        float sign = dist >= 0.0 ? 1.0 : -1.0;
        return sign * (inside / sqrt(max(radius * radius - inside * inside, 0.0001))) * scale;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = max(resolution * 0.5, float2(1.0));
        float minHalf = min(halfSize.x, halfSize.y);
        float paddedRad = min(cornerRadius, minHalf);
        float2 p = fragCoord - halfSize;
        float sdf = sdRoundRect(p, halfSize, paddedRad);
        float coverage = 1.0 - smoothstep(-1.0, 1.0, sdf);
        if (coverage <= 0.0) { return content.eval(fragCoord); }

        float2 dir = curvature > 0.001 ? float2(domeGrad(p.x, halfSize.x), domeGrad(p.y, halfSize.y)) : clamp(p / halfSize, float2(-1.0), float2(1.0));
        if (splay > 0.001) {
            float splayHalf = max(0.5 * minHalf, 1.0);
            float yAtt = clamp(1.0 - (halfSize.y - abs(p.y)) / splayHalf, 0.0, 1.0) * splay;
            float xAtt = clamp(1.0 - (halfSize.x - abs(p.x)) / splayHalf, 0.0, 1.0) * splay;
            float prevLen = length(dir);
            dir = float2(dir.x * (1.0 - yAtt), dir.y * (1.0 - xAtt));
            float nextLen = length(dir);
            if (nextLen > 0.001) { dir *= prevLen / nextLen; }
        }

        float depthPx = min(depth * minHalf, max(minHalf - 1.0, 0.01));
        float2 innerHalf = max(halfSize - depthPx, float2(0.0));
        float innerRad = max(0.0, min(paddedRad, min(innerHalf.x, innerHalf.y)));
        float innerSdf = sdRoundRect(p, innerHalf, innerRad);
        float edgeOpacity = 0.5 * (1.0 + erfApprox(innerSdf * (0.70710678 / depthPx)));

        float2 disp = 0.5 * dir * edgeOpacity;
        if (bend > 0.001 && sdf < 0.0) {
            float erInv = 1.0 / max(2.0, bendWidth * minHalf);
            float s = max(0.0, 1.0 + sdf * erInv);
            float len = length(dir);
            if (s > 0.0 && len > 0.0001) {
                float m = 6.75 * s * s * (1.0 - s);
                disp += dir * (0.5 * bend * m * edgeOpacity / len);
            }
        }

        float2 shiftPx = disp * (strength * resolution);
        float2 coordR = clamp(fragCoord - shiftPx * (1.0 + dispersion * 0.22), float2(0.0), resolution);
        float2 coordG = clamp(fragCoord - shiftPx * (1.0 + dispersion * 0.11), float2(0.0), resolution);
        float2 coordB = clamp(fragCoord - shiftPx, float2(0.0), resolution);

        half4 sampleG = content.eval(coordG);
        half3 col = half3(content.eval(coordR).r, sampleG.g, content.eval(coordB).b);
        float luma = dot(col, float3(0.2126, 0.7152, 0.0722));
        col = mix(half3(luma), col, saturation);

        float2 normP = clamp(p / halfSize, float2(-1.0), float2(1.0));
        float2 lightVec = float2(cos(sheenAngleRad), sin(sheenAngleRad));
        float axisMain = min(1.0, abs(dot(normP, lightVec)) * 0.70710678);
        float spec = 0.0;
        if (sheen > 0.001 && sdf < 0.0) {
            float band = max(0.0, 1.0 + sdf / max(sheenWidth, 0.5));
            spec += sheen * pow(band, sheenFalloff) * (0.16 + 0.84 * pow(axisMain, 1.6));
        }
        if (glow > 0.001) {
            float glowReachInv = 1.0 / max(2.0, glowSpread * minHalf);
            float reach = sdf < 0.0 ? min(1.0, -sdf * glowReachInv) : 1.0;
            float t = 1.0 - reach;
            spec += glow * pow(t * t * (3.0 - 2.0 * t), glowFalloff) * edgeOpacity * (0.6 + 0.4 * axisMain);
        }
        float touchDist = distance(fragCoord, touchPoint);
        float touchGlow = 1.0 - clamp(touchDist / max(max(resolution.x, resolution.y) * 0.55, 1.0), 0.0, 1.0);
        spec = clamp((spec + 0.12 * touchGlow * (1.0 - smoothstep(-24.0, 0.0, sdf))) * specular, 0.0, 1.0);

        col = mix(col, tintColor.rgb, tintColor.a * 0.42);
        if (brightness > 0.0) { col = mix(col, half3(1.0), clamp(brightness, 0.0, 1.0)); }
        else if (brightness < 0.0) { col = mix(col, half3(0.0), clamp(-brightness, 0.0, 1.0)); }
        col += rimColor.rgb * (spec * 0.498);

        half3 backdrop = content.eval(fragCoord).rgb;
        return half4(mix(backdrop, col, coverage), sampleG.a);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassShader(): RuntimeShader = RuntimeShader(LIQUID_GLASS_AGSL)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassBlurShader(): RuntimeShader = RuntimeShader(LIQUID_GLASS_BLER_AGSL)
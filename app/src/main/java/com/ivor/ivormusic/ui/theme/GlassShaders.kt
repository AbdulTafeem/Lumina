package com.ivor.ivormusic.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import org.intellij.lang.annotations.Language

@Language("AGSL")
private const val LIQUID_GLASS_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float2 touchPoint;
    uniform float cornerRadius;
    uniform float refractionStrength;
    uniform float4 tintColor;
    uniform float4 rimColor;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = resolution * 0.5;
        float2 centerPos = fragCoord - halfSize;
        float dist = sdRoundedBox(centerPos, halfSize, cornerRadius);

        float edgeBand = smoothstep(0.0, 1.0, clamp(1.0 + dist / max(cornerRadius, 1.0), 0.0, 1.0));
        float lensBend = pow(edgeBand, 2.2) * refractionStrength;
        float2 normal = normalize(centerPos + float2(0.0001));

        // Subtle chromatic dispersion along curved glass edges
        float dispersion = edgeBand * 1.35;
        float2 coordR = clamp(fragCoord - normal * (lensBend + dispersion), float2(0.0), resolution);
        float2 coordG = clamp(fragCoord - normal * lensBend, float2(0.0), resolution);
        float2 coordB = clamp(fragCoord - normal * max(lensBend - dispersion, 0.0), float2(0.0), resolution);

        half4 sampleG = content.eval(coordG);
        half4 refracted = half4(
            content.eval(coordR).r,
            sampleG.g,
            content.eval(coordB).b,
            sampleG.a
        );

        half4 tinted = mix(refracted, half4(tintColor), tintColor.a);

        // Top-light fresnel highlight + interactive touch specular rim
        float topSheen = clamp(1.0 - (fragCoord.y / max(resolution.y, 1.0)), 0.0, 1.0) * 0.14;
        float rim = smoothstep(-2.4, 0.0, dist) * (1.0 - smoothstep(0.0, 1.0, dist));
        float touchGlow = 1.0 - clamp(distance(fragCoord, touchPoint) / (max(resolution.x, resolution.y) * 0.65), 0.0, 1.0);
        half4 specular = half4(rimColor) * (rim * (0.72 + 0.38 * touchGlow) + topSheen * edgeBand);

        return clamp(tinted + specular, 0.0, 1.0);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassShader(): RuntimeShader = RuntimeShader(LIQUID_GLASS_AGSL)
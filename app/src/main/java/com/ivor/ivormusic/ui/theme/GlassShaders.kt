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
        float r = min(cornerRadius, min(halfSize.x, halfSize.y));
        float dist = sdRoundedBox(centerPos, halfSize, r);

        // Curved glass bezel zone (outer ~18% of pill radius bends light inward like a convex lens)
        float bezelWidth = max(r * 0.55, 16.0);
        float edgeBand = smoothstep(0.0, 1.0, clamp(1.0 + dist / bezelWidth, 0.0, 1.0));
        float lensBend = pow(edgeBand, 2.6) * refractionStrength;
        float2 normal = normalize(centerPos + float2(0.0001));

        // Chromatic RGB dispersion along the curved bezel
        float dispersion = edgeBand * 1.8;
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

        // Crystal glass body tint + subtle top-to-bottom luminance gradient
        float verticalGrad = 1.0 - clamp(fragCoord.y / max(resolution.y, 1.0), 0.0, 1.0);
        half4 glassBody = mix(refracted, half4(tintColor), tintColor.a * 0.72);
        glassBody.rgb += half3(verticalGrad * 0.055);

        // Directional top-left Fresnel specular rim + interactive touch caustic glow
        float2 lightDir = normalize(float2(-0.65, -0.75));
        float fresnelDir = clamp(dot(normal, lightDir) * 0.5 + 0.5, 0.15, 1.0);
        float outerRim = smoothstep(-2.2, 0.0, dist) * (1.0 - smoothstep(0.0, 1.2, dist));
        float innerCaustic = smoothstep(-bezelWidth * 0.65, -1.5, dist) * (1.0 - smoothstep(-2.5, 0.0, dist));

        float touchDist = distance(fragCoord, touchPoint);
        float touchGlow = 1.0 - clamp(touchDist / (max(resolution.x, resolution.y) * 0.55), 0.0, 1.0);

        float specIntensity = outerRim * (0.45 + 0.55 * fresnelDir + 0.35 * touchGlow)
                            + innerCaustic * (0.14 * fresnelDir);

        half4 finalColor = glassBody + half4(rimColor.rgb * specIntensity, 0.0);
        return clamp(finalColor, 0.0, 1.0);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun createLiquidGlassShader(): RuntimeShader = RuntimeShader(LIQUID_GLASS_AGSL)
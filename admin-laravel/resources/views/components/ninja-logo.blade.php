@props(['size' => '40'])

<div {{ $attributes->merge(['class' => 'inline-flex items-center justify-center rounded-2xl bg-white shadow-sm ring-1 ring-emerald-950/10']) }}
     style="width: {{ (int) $size }}px; height: {{ (int) $size }}px;">
    <svg viewBox="0 0 108 108" width="{{ (int) $size - 6 }}" height="{{ (int) $size - 6 }}" aria-label="Mosta'jel Ninja Emblem" role="img">
        <defs>
            <linearGradient id="ninjaHoodGrad" x1="20" y1="16" x2="88" y2="92" gradientUnits="userSpaceOnUse">
                <stop offset="0%" stop-color="#0F5244"/>
                <stop offset="100%" stop-color="#062821"/>
            </linearGradient>
        </defs>
        <!-- Teal wind-swept headband ribbons -->
        <path d="M68,36 C82,28 94,30 98,35 C89,37 78,40 70,43 Z" fill="#14B8A6"/>
        <path d="M67,41 C80,38 92,41 96,47 C86,47 76,47 68,47 Z" fill="#0D9488"/>
        <!-- Sculpted Ninja hood silhouette -->
        <path d="M54,18 C36,18 24,30 24,47 C24,57 27,66 34,74 L54,88 L74,74 C81,66 84,57 84,47 C84,30 72,18 54,18 Z" fill="url(#ninjaHoodGrad)"/>
        <!-- Emerald headband band -->
        <path d="M25,40 Q54,32 83,40 L83,47 Q54,39 25,47 Z" fill="#10B981"/>
        <!-- Obsidian visor cutout -->
        <path d="M31,49 Q54,43 77,49 L73,60 Q54,56 35,60 Z" fill="#071713"/>
        <!-- Sharp amber-gold Ninja eyes -->
        <polygon points="37,52 49,54 45,58 38,57" fill="#F59E0B"/>
        <polygon points="71,52 59,54 63,58 70,57" fill="#F59E0B"/>
        <!-- Lower stealth mask fold -->
        <path d="M36,63 L54,75 L72,63 L70,71 L54,83 L38,71 Z" fill="#052E25"/>
    </svg>
</div>

package com.example.webview

/**
 * Ice Sky Blue Glass & Soft 3D ("Xanh băng 3D") CSS injected into the VTSOLAR WebView (v2.4).
 *
 * Inspired by luminous sky-blue translucent light-wave ribbons with frosted milky-white glass
 * cards (`rgba(255, 255, 255, 0.72)` + `backdrop-filter: blur(12px)`), soft ocean-blue shadows,
 * deep ocean navy typography (#0C2D48 / #3B6988), and ocean-blue/teal solar metrics (#0284C7 /
 * #0D9488). Mirrors every v2.2/v2.3 non-overlapping layout and SVG inverter icon selector.
 */
internal object SolarIceThemeCss {

    /**
     * URL-encoded SVG recreating translucent sky-blue light-wave ribbons, sweeping parallel white
     * wave contours, and delicate glowing starlight crests. Layered above the base sky gradient.
     */
    private const val ICE_LIGHT_WAVE_SVG_DATA_URI: String =
        "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 900 1600' preserveAspectRatio='xMidYMid slice'%3E" +
            "%3Cdefs%3E" +
            "%3ClinearGradient id='ribbonA' x1='0%25' y1='0%25' x2='100%25' y2='100%25'%3E" +
            "%3Cstop offset='0%25' stop-color='%23FFFFFF' stop-opacity='0.65'/%3E" +
            "%3Cstop offset='50%25' stop-color='%23BAE6FD' stop-opacity='0.34'/%3E" +
            "%3Cstop offset='100%25' stop-color='%2338BDF8' stop-opacity='0.26'/%3E" +
            "%3C/linearGradient%3E" +
            "%3ClinearGradient id='ribbonB' x1='100%25' y1='0%25' x2='0%25' y2='100%25'%3E" +
            "%3Cstop offset='0%25' stop-color='%23FFFFFF' stop-opacity='0.58'/%3E" +
            "%3Cstop offset='55%25' stop-color='%237DD3FC' stop-opacity='0.28'/%3E" +
            "%3Cstop offset='100%25' stop-color='%230EA5E9' stop-opacity='0.22'/%3E" +
            "%3C/linearGradient%3E" +
            "%3CradialGradient id='glow1' cx='50%25' cy='50%25' r='50%25'%3E" +
            "%3Cstop offset='0%25' stop-color='%23FFFFFF' stop-opacity='0.95'/%3E" +
            "%3Cstop offset='40%25' stop-color='%23E0F2FE' stop-opacity='0.45'/%3E" +
            "%3Cstop offset='100%25' stop-color='%237DD3FC' stop-opacity='0'/%3E" +
            "%3C/radialGradient%3E" +
            "%3C/defs%3E" +
            "%3Cpath d='M-80 280 C 180 180, 420 520, 680 390 C 820 320, 920 140, 980 60 L 980 620 C 780 760, 520 620, 260 760 C 90 850, -30 780, -80 720 Z' fill='url(%23ribbonA)'/%3E" +
            "%3Cpath d='M-60 980 C 180 1200, 460 880, 740 1050 C 860 1120, 940 940, 980 860 L 980 1420 C 740 1560, 440 1380, 160 1510 C 30 1570, -40 1520, -60 1480 Z' fill='url(%23ribbonB)'/%3E" +
            "%3Cpath d='M-60 1140 C 140 1340, 340 1250, 450 1020 C 550 820, 730 1120, 960 740' fill='none' stroke='%23FFFFFF' stroke-opacity='0.58' stroke-width='2.2'/%3E" +
            "%3Cpath d='M-60 1168 C 150 1364, 355 1272, 468 1042 C 566 846, 745 1142, 960 770' fill='none' stroke='%23FFFFFF' stroke-opacity='0.46' stroke-width='1.7'/%3E" +
            "%3Cpath d='M-60 1196 C 160 1388, 370 1294, 486 1064 C 582 872, 760 1164, 960 800' fill='none' stroke='%23FFFFFF' stroke-opacity='0.36' stroke-width='1.4'/%3E" +
            "%3Cpath d='M-60 1224 C 170 1412, 385 1316, 504 1086 C 598 898, 775 1186, 960 830' fill='none' stroke='%23FFFFFF' stroke-opacity='0.28' stroke-width='1.2'/%3E" +
            "%3Cpath d='M-60 1252 C 180 1436, 400 1338, 522 1108 C 614 924, 790 1208, 960 860' fill='none' stroke='%23FFFFFF' stroke-opacity='0.20' stroke-width='1.0'/%3E" +
            "%3Cpath d='M-50 420 C 210 560, 440 240, 700 360 C 820 415, 890 290, 960 180' fill='none' stroke='%23FFFFFF' stroke-opacity='0.38' stroke-width='1.6'/%3E" +
            "%3Cpath d='M-50 446 C 225 582, 456 266, 718 384 C 836 438, 902 316, 960 212' fill='none' stroke='%23FFFFFF' stroke-opacity='0.26' stroke-width='1.2'/%3E" +
            "%3Ccircle cx='445' cy='1025' r='92' fill='url(%23glow1)'/%3E" +
            "%3Ccircle cx='780' cy='960' r='115' fill='url(%23glow1)'/%3E" +
            "%3Ccircle cx='120' cy='1190' r='85' fill='url(%23glow1)'/%3E" +
            "%3C/svg%3E\")"

    val ICE_SKY_BLUE_3D_CSS: String = """
        /* 1. Root Sky-Blue Luminous Light-Wave Background — Full-Height Edge-to-Edge */
        html[data-vtsolar-theme="ice"] {
            height: 100% !important;
            min-height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            overflow-x: hidden !important;
            background-color: #D2F0FF !important;
            background-image: $ICE_LIGHT_WAVE_SVG_DATA_URI, linear-gradient(160deg, #F0FAFF 0%, #D2F0FF 45%, #A5DFFF 100%) !important;
            background-attachment: fixed !important;
            background-size: cover !important;
            background-position: center center !important;
            background-repeat: no-repeat !important;
            color: #0C2D48 !important;
            color-scheme: light !important;
        }

        html[data-vtsolar-theme="ice"] body {
            overflow-x: hidden !important;
            margin: 0 !important;
            padding: 0 !important;
            padding-bottom: 0px !important;
            background-color: transparent !important;
            background-image: $ICE_LIGHT_WAVE_SVG_DATA_URI, linear-gradient(160deg, #F0FAFF 0%, #D2F0FF 45%, #A5DFFF 100%) !important;
            background-attachment: fixed !important;
            background-size: cover !important;
            background-position: center center !important;
            background-repeat: no-repeat !important;
            color: #0C2D48 !important;
            min-height: 100% !important;
        }

        /* Keep outer page wrappers transparent so frosted glass cards genuinely blur the sky waves */
        html[data-vtsolar-theme="ice"] #root,
        html[data-vtsolar-theme="ice"] #app,
        html[data-vtsolar-theme="ice"] main,
        html[data-vtsolar-theme="ice"] [data-vtsolar-bg="1"],
        html[data-vtsolar-theme="ice"] [class*="bg-black"],
        html[data-vtsolar-theme="ice"] [class*="bg-slate-9"],
        html[data-vtsolar-theme="ice"] [class*="bg-gray-9"],
        html[data-vtsolar-theme="ice"] [class*="bg-zinc-9"],
        html[data-vtsolar-theme="ice"] [class*="bg-neutral-9"],
        html[data-vtsolar-theme="ice"] [class*="bg-stone-9"],
        html[data-vtsolar-theme="ice"] [class*="bg-blue-950"],
        html[data-vtsolar-theme="ice"] [class*="bg-emerald-950"],
        html[data-vtsolar-theme="ice"] [class*="bg-teal-950"],
        html[data-vtsolar-theme="ice"] .bg-gray-50,
        html[data-vtsolar-theme="ice"] .bg-slate-50 {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            color: #0C2D48 !important;
            border: none !important;
        }

        /* 2. Frosted Milky-White Glass + Soft 3D Cards & Dialogs */
        html[data-vtsolar-theme="ice"] [data-vtsolar-card="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-hero="1"],
        html[data-vtsolar-theme="ice"] [role="dialog"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="ice"] [aria-modal="true"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="ice"] .card,
        html[data-vtsolar-theme="ice"] .ant-card,
        html[data-vtsolar-theme="ice"] .el-card,
        html[data-vtsolar-theme="ice"] .v-card,
        html[data-vtsolar-theme="ice"] [class*="from-emerald"],
        html[data-vtsolar-theme="ice"] [class*="from-green"],
        html[data-vtsolar-theme="ice"] [class*="from-teal"],
        html[data-vtsolar-theme="ice"] [class*="bg-emerald"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ice"] [class*="bg-green"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ice"] [class*="bg-teal"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ice"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="ice"] [class*="bg-gray-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="ice"] [class*="bg-zinc-8"]:not(button):not(a):not(span) {
            background: rgba(255, 255, 255, 0.72) !important;
            background-color: rgba(255, 255, 255, 0.72) !important;
            background-image: linear-gradient(145deg, rgba(255, 255, 255, 0.78) 0%, rgba(235, 248, 255, 0.66) 100%) !important;
            -webkit-backdrop-filter: blur(12px) !important;
            backdrop-filter: blur(12px) !important;
            border: 1px solid rgba(255, 255, 255, 0.85) !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 0 8px 20px rgba(2, 132, 199, 0.12), inset 0 1px 1px rgba(255, 255, 255, 0.9) !important;
            color: #0C2D48 !important;
        }

        /* 3. Standalone Sub-Cards & Nested Inner Frosted Glass Tiles */
        html[data-vtsolar-theme="ice"] [data-vtsolar-subcard="1"] {
            background: rgba(255, 255, 255, 0.76) !important;
            background-color: rgba(255, 255, 255, 0.76) !important;
            background-image: linear-gradient(150deg, rgba(255, 255, 255, 0.84) 0%, rgba(236, 248, 255, 0.70) 100%) !important;
            -webkit-backdrop-filter: blur(12px) !important;
            backdrop-filter: blur(12px) !important;
            border: 1px solid rgba(255, 255, 255, 0.88) !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 0 8px 20px rgba(2, 132, 199, 0.12), inset 0 1px 1px rgba(255, 255, 255, 0.92) !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            color: #0C2D48 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-card="1"] [data-vtsolar-subcard="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-hero="1"] [data-vtsolar-subcard="1"] {
            background: rgba(238, 249, 255, 0.74) !important;
            background-color: rgba(238, 249, 255, 0.74) !important;
            border: 1px solid rgba(255, 255, 255, 0.88) !important;
            border-radius: 14px !important;
            box-shadow: inset 0 2px 6px rgba(2, 132, 199, 0.10), inset 0 -1px 2px rgba(255, 255, 255, 0.92), 0 4px 12px rgba(2, 132, 199, 0.08) !important;
        }

        /* Device Footer Stats ("Sản lượng hôm nay" / "0.00 kWh" & "Tiền tiết kiệm") -> Safe Padding, Zero Clip */
        html[data-vtsolar-theme="ice"] [data-vtsolar-footer-row="1"] {
            gap: 8px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-footer-stat="1"] {
            padding: 9px 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            min-width: 0 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-footer-stat="1"] * {
            box-sizing: border-box !important;
            max-width: 100% !important;
            text-indent: 0 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-footer-label="1"] {
            font-size: 10px !important;
            letter-spacing: -0.2px !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            color: #3B6988 !important;
        }

        /* Device Card Header: Ice-Glass SVG Inverter Icon + Wrapped Left Status (<=72%) + 21px Right-Aligned "CÔNG SUẤT" */
        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            align-items: flex-start !important;
            justify-content: space-between !important;
            gap: 12px !important;
            width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
            border-bottom: none !important;
            height: auto !important;
            min-height: 0 !important;
            padding-bottom: 6px !important;
            margin-bottom: 4px !important;
            position: relative !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"]::before,
        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"]::after,
        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"]::before,
        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"]::after,
        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"] *::before,
        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"] *::after {
            content: none !important;
            display: none !important;
            border: none !important;
            background: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-header-divider="1"] {
            display: none !important;
            border: none !important;
            height: 0 !important;
            margin: 0 !important;
            padding: 0 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-header-left="1"] {
            display: flex !important;
            align-items: flex-start !important;
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 72% !important;
            padding-right: 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-header-mid="1"] {
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] {
            max-width: 72% !important;
            padding-right: 12px !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-status-row="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: wrap !important;
            align-items: center !important;
            gap: 6px !important;
            row-gap: 4px !important;
            max-width: 72% !important;
            width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            white-space: normal !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-header-left="1"] [data-vtsolar-status-row="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] [data-vtsolar-status-row="1"] {
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-status-row="1"] > * {
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-device-thumb-wrap="1"] {
            width: 46px !important;
            min-width: 46px !important;
            max-width: 46px !important;
            height: 46px !important;
            min-height: 46px !important;
            max-height: 46px !important;
            margin-right: 10px !important;
            flex-shrink: 0 !important;
            display: flex !important;
            align-items: center !important;
            justify-content: center !important;
            overflow: visible !important;
            border: none !important;
            box-shadow: none !important;
            background: transparent !important;
        }

        /* Hide raw inverter photos & show Ice Sky Blue Frosted Glass Solar Inverter SVG Icon */
        html[data-vtsolar-theme="ice"] img[data-vtsolar-inverter-img="1"] {
            display: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-inverter-host="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            overflow: visible !important;
            display: inline-flex !important;
            align-items: center !important;
            justify-content: center !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-inverter-icon="1"] {
            width: 46px !important;
            height: 46px !important;
            min-width: 46px !important;
            min-height: 46px !important;
            border-radius: 12px !important;
            background: rgba(255, 255, 255, 0.85) !important;
            background-color: rgba(255, 255, 255, 0.85) !important;
            background-image: linear-gradient(145deg, rgba(255, 255, 255, 0.94) 0%, rgba(224, 244, 255, 0.80) 100%) !important;
            -webkit-backdrop-filter: blur(10px) !important;
            backdrop-filter: blur(10px) !important;
            border: 1px solid rgba(255, 255, 255, 0.95) !important;
            outline: none !important;
            box-shadow: 0 6px 14px rgba(2, 132, 199, 0.14), inset 0 1px 1px rgba(255, 255, 255, 0.96) !important;
            display: inline-flex !important;
            align-items: center !important;
            justify-content: center !important;
            flex-shrink: 0 !important;
            box-sizing: border-box !important;
            padding: 6px !important;
            --inv-stroke: #0284C7;
            --inv-screen: rgba(2, 132, 199, 0.12);
            --inv-teal: #0D9488;
            --inv-accent: #0284C7;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-device-header="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 10px !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-device-thumb-wrap="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 0 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-inverter-icon="1"][data-vtsolar-inverter-ctx="flow"] {
            width: 48px !important;
            height: 48px !important;
            min-width: 48px !important;
            min-height: 48px !important;
            margin: 2px auto 6px auto !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-inverter-icon="1"] svg {
            width: 32px !important;
            height: 32px !important;
            display: block !important;
            overflow: visible !important;
            box-shadow: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-status-pill="1"] {
            background: rgba(240, 250, 255, 0.84) !important;
            background-color: rgba(240, 250, 255, 0.84) !important;
            background-image: none !important;
            border: 1px solid rgba(255, 255, 255, 0.92) !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: 0 3px 8px rgba(2, 132, 199, 0.10), inset 0 1px 1px rgba(255, 255, 255, 0.95) !important;
            padding: 3px 8px !important;
            font-size: 10px !important;
            line-height: 1.2 !important;
            width: auto !important;
            max-width: none !important;
            overflow: visible !important;
            white-space: nowrap !important;
            display: inline-flex !important;
            align-items: center !important;
            gap: 4px !important;
            flex-shrink: 0 !important;
            box-sizing: border-box !important;
            color: #0D9488 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-status-pill="1"] * {
            font-size: 10px !important;
            line-height: 1.2 !important;
            width: auto !important;
            max-width: none !important;
            overflow: visible !important;
            white-space: nowrap !important;
            box-shadow: none !important;
            border: none !important;
            background: transparent !important;
            color: #0D9488 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"] {
            margin-left: auto !important;
            padding-left: 12px !important;
            min-width: 68px !important;
            display: flex !important;
            flex-direction: column !important;
            align-items: flex-end !important;
            justify-content: flex-start !important;
            text-align: right !important;
            flex-shrink: 0 !important;
            position: relative !important;
            z-index: 3 !important;
            overflow: visible !important;
            background: transparent !important;
            background-image: none !important;
            border: none !important;
            border-top: none !important;
            border-bottom: none !important;
            box-shadow: none !important;
            text-decoration: none !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-power-col="1"] * {
            border: none !important;
            border-top: none !important;
            border-bottom: none !important;
            background: transparent !important;
            background-image: none !important;
            box-shadow: none !important;
            text-decoration: none !important;
            white-space: nowrap !important;
            text-align: right !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-power-row="1"] {
            display: inline-flex !important;
            align-items: baseline !important;
            justify-content: flex-end !important;
            gap: 2px !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-power-val="1"] {
            font-size: 21px !important;
            line-height: 1.15 !important;
            font-weight: 800 !important;
            text-align: right !important;
            white-space: nowrap !important;
            color: #0284C7 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-power-unit="1"] {
            font-size: 13px !important;
            line-height: 1.15 !important;
            font-weight: 700 !important;
            margin-left: 2px !important;
            white-space: nowrap !important;
            color: #0369A1 !important;
        }

        /* 4. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Frosted Glass Tiles, Zero Clipping */
        html[data-vtsolar-theme="ice"] [data-vtsolar-top-stat="1"] {
            background: rgba(255, 255, 255, 0.76) !important;
            background-color: rgba(255, 255, 255, 0.76) !important;
            background-image: linear-gradient(150deg, rgba(255, 255, 255, 0.86) 0%, rgba(235, 248, 255, 0.70) 100%) !important;
            -webkit-backdrop-filter: blur(12px) !important;
            backdrop-filter: blur(12px) !important;
            border: 1px solid rgba(255, 255, 255, 0.88) !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 0 8px 20px rgba(2, 132, 199, 0.12), inset 0 1px 1px rgba(255, 255, 255, 0.92) !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            max-width: 100% !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-top-stat-grid="1"] {
            gap: 6px !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-top-stat="1"] * {
            min-width: 0 !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            line-height: 1.24 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-stat-label="1"] {
            font-size: 9.5px !important;
            letter-spacing: -0.35px !important;
            color: #3B6988 !important;
            font-weight: 700 !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            display: block !important;
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(11px, 3vw, 14px) !important;
            font-weight: 800 !important;
            color: #0C2D48 !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: clip !important;
            max-width: 100% !important;
        }

        /* 5. Volt / Amp Label & Reading Alignment (ĐẦU VÀO PV, PIN LƯU TRỮ, ĐẦU VÀO DC, LƯỚI ĐIỆN) */
        html[data-vtsolar-theme="ice"] [data-vtsolar-va-card="1"] {
            padding: 10px 10px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-volt-amp-labels="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: center !important;
            width: 100% !important;
            gap: 6px !important;
            margin-bottom: 2px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-va-columns="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: flex-start !important;
            width: 100% !important;
            gap: 6px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-volt-amp-leaf="1"] {
            display: inline-block !important;
            white-space: nowrap !important;
            margin: 0 !important;
            line-height: 1.25 !important;
            flex-shrink: 0 !important;
            color: #3B6988 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-va-row="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: baseline !important;
            width: 100% !important;
            gap: 4px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-va-volt="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-va-amp="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-va-value="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-va-combined="1"] {
            font-size: 14.5px !important;
            line-height: 1.25 !important;
            letter-spacing: -0.35px !important;
            white-space: nowrap !important;
            flex-shrink: 0 !important;
            color: #0C2D48 !important;
            font-weight: 800 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-va-volt="1"] {
            margin-right: 4px !important;
        }

        /* 6. Bottom Navigation Bar -> Frosted Ice Glass Panel, Flush to Viewport Bottom */
        html[data-vtsolar-theme="ice"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-theme="ice"] nav[class*="bottom"],
        html[data-vtsolar-theme="ice"] footer[class*="bottom"],
        html[data-vtsolar-theme="ice"] [class*="bottom-nav"],
        html[data-vtsolar-theme="ice"] [class*="bottomNav"],
        html[data-vtsolar-theme="ice"] [class*="tabbar"],
        html[data-vtsolar-theme="ice"] [class*="tab-bar"] {
            position: fixed !important;
            left: 0 !important;
            right: 0 !important;
            top: auto !important;
            bottom: 0px !important;
            width: 100% !important;
            max-width: 100% !important;
            padding-bottom: 6px !important;
            margin-bottom: 0px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: rgba(240, 250, 255, 0.84) !important;
            background-color: rgba(240, 250, 255, 0.84) !important;
            background-image: linear-gradient(180deg, rgba(255, 255, 255, 0.86) 0%, rgba(224, 244, 255, 0.80) 100%) !important;
            -webkit-backdrop-filter: blur(14px) !important;
            backdrop-filter: blur(14px) !important;
            border: none !important;
            border-top: 1px solid rgba(255, 255, 255, 0.92) !important;
            box-shadow: 0 -6px 20px rgba(2, 132, 199, 0.14), inset 0 1px 1px rgba(255, 255, 255, 0.95) !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-fab-wrapper="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            outline: none !important;
        }

        /* 7. Center Circular "+" Button -> Soft 3D Ice Glass Sphere */
        html[data-vtsolar-theme="ice"] [data-vtsolar-fab-plus="1"] {
            background: rgba(255, 255, 255, 0.88) !important;
            background-color: rgba(255, 255, 255, 0.88) !important;
            background-image: linear-gradient(145deg, rgba(255, 255, 255, 0.96) 0%, rgba(224, 244, 255, 0.84) 100%) !important;
            -webkit-backdrop-filter: blur(12px) !important;
            backdrop-filter: blur(12px) !important;
            border: 1.5px solid rgba(255, 255, 255, 0.96) !important;
            border-radius: 9999px !important;
            box-shadow: 0 8px 20px rgba(2, 132, 199, 0.20), inset 0 1px 2px rgba(255, 255, 255, 0.96) !important;
            color: #0284C7 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-fab-plus="1"]:active {
            box-shadow: inset 0 3px 8px rgba(2, 132, 199, 0.18), inset 0 -1px 2px rgba(255, 255, 255, 0.92) !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-fab-plus="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #0284C7 !important;
            stroke: #0284C7 !important;
        }

        /* 8. Action Buttons & Top-Right "VT" Badge -> Frosted Glass + Ocean Blue Accent */
        html[data-vtsolar-theme="ice"] [data-vtsolar-orange-btn="1"] {
            background: rgba(255, 255, 255, 0.82) !important;
            background-color: rgba(255, 255, 255, 0.82) !important;
            background-image: linear-gradient(145deg, rgba(255, 255, 255, 0.90) 0%, rgba(226, 245, 255, 0.78) 100%) !important;
            -webkit-backdrop-filter: blur(10px) !important;
            backdrop-filter: blur(10px) !important;
            border: 1px solid rgba(255, 255, 255, 0.92) !important;
            border-radius: 16px !important;
            box-shadow: 0 8px 18px rgba(2, 132, 199, 0.14), inset 0 1px 1px rgba(255, 255, 255, 0.94) !important;
            color: #0284C7 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-orange-btn="1"]:active {
            box-shadow: inset 0 3px 8px rgba(2, 132, 199, 0.16), inset 0 -1px 2px rgba(255, 255, 255, 0.90) !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-orange-btn="1"] *,
        html[data-vtsolar-theme="ice"] [data-vtsolar-orange-btn="1"] svg {
            color: #0284C7 !important;
            stroke: #0284C7 !important;
        }

        /* Top-right "VT" Avatar Badge — Frosted Glass Circle with Deep Ocean Blue Bold Text (#0369A1) */
        html[data-vtsolar-theme="ice"] [data-vtsolar-mq-badge="1"] {
            background: rgba(255, 255, 255, 0.84) !important;
            background-color: rgba(255, 255, 255, 0.84) !important;
            background-image: linear-gradient(145deg, rgba(255, 255, 255, 0.94) 0%, rgba(224, 244, 255, 0.78) 100%) !important;
            -webkit-backdrop-filter: blur(10px) !important;
            backdrop-filter: blur(10px) !important;
            border: 1px solid rgba(255, 255, 255, 0.95) !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: 0 6px 16px rgba(2, 132, 199, 0.16), inset 0 1px 2px rgba(255, 255, 255, 0.98) !important;
            color: #0369A1 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-mq-badge="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #0369A1 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
        }

        /* 9. Active Tabs & Selected Controls -> Ocean Blue Highlight on Frosted Glass */
        html[data-vtsolar-theme="ice"] [data-vtsolar-active="1"],
        html[data-vtsolar-theme="ice"] [aria-selected="true"],
        html[data-vtsolar-theme="ice"] [aria-current="page"],
        html[data-vtsolar-theme="ice"] [data-state="active"],
        html[data-vtsolar-theme="ice"] [role="tab"][aria-selected="true"] {
            background: rgba(224, 244, 255, 0.88) !important;
            background-color: rgba(224, 244, 255, 0.88) !important;
            background-image: none !important;
            border: 1px solid rgba(2, 132, 199, 0.36) !important;
            border-radius: 14px !important;
            box-shadow: inset 0 2px 6px rgba(2, 132, 199, 0.12), inset 0 -1px 1px rgba(255, 255, 255, 0.92) !important;
            color: #0284C7 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-active="1"] *,
        html[data-vtsolar-theme="ice"] [data-vtsolar-green-accent="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-green-accent="1"] * {
            color: #0284C7 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-active="1"] svg,
        html[data-vtsolar-theme="ice"] [data-vtsolar-green-accent="1"] svg {
            color: #0284C7 !important;
            stroke: #0284C7 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-orange-dot="1"] {
            background: #0D9488 !important;
            background-color: #0D9488 !important;
            border: none !important;
            box-shadow: 0 0 6px rgba(13, 148, 136, 0.45) !important;
        }

        /* 10. Inputs & Selects -> Frosted Recessed Glass, Deep Ocean Navy Text */
        html[data-vtsolar-theme="ice"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-theme="ice"] select,
        html[data-vtsolar-theme="ice"] textarea {
            background: rgba(238, 249, 255, 0.82) !important;
            background-color: rgba(238, 249, 255, 0.82) !important;
            border: 1px solid rgba(255, 255, 255, 0.90) !important;
            outline: none !important;
            border-radius: 14px !important;
            box-shadow: inset 0 2px 6px rgba(2, 132, 199, 0.12), inset 0 -1px 2px rgba(255, 255, 255, 0.92) !important;
            color: #0C2D48 !important;
        }

        html[data-vtsolar-theme="ice"] input:focus,
        html[data-vtsolar-theme="ice"] select:focus,
        html[data-vtsolar-theme="ice"] textarea:focus {
            border-color: rgba(2, 132, 199, 0.55) !important;
            box-shadow: inset 0 2px 6px rgba(2, 132, 199, 0.14), 0 0 0 2px rgba(2, 132, 199, 0.18) !important;
        }

        html[data-vtsolar-theme="ice"] input::placeholder,
        html[data-vtsolar-theme="ice"] textarea::placeholder {
            color: #3B6988 !important;
            opacity: 0.82 !important;
        }

        /* 11. Subtle Ice-Glass Borders Across Containers */
        html[data-vtsolar-theme="ice"] [class*="border-slate"],
        html[data-vtsolar-theme="ice"] [class*="border-gray"],
        html[data-vtsolar-theme="ice"] [class*="border-zinc"],
        html[data-vtsolar-theme="ice"] [class*="border-emerald"],
        html[data-vtsolar-theme="ice"] [class*="border-green"],
        html[data-vtsolar-theme="ice"] [class*="border-teal"] {
            border-color: rgba(255, 255, 255, 0.72) !important;
        }

        /* 12. High-Contrast Deep Ocean Navy & Vibrant Solar Metrics */
        html[data-vtsolar-theme="ice"] [class*="text-white"],
        html[data-vtsolar-theme="ice"] [class*="text-slate-50"],
        html[data-vtsolar-theme="ice"] [class*="text-slate-100"],
        html[data-vtsolar-theme="ice"] [class*="text-slate-200"],
        html[data-vtsolar-theme="ice"] [class*="text-gray-50"],
        html[data-vtsolar-theme="ice"] [class*="text-gray-100"],
        html[data-vtsolar-theme="ice"] [class*="text-gray-200"],
        html[data-vtsolar-theme="ice"] [class*="text-zinc-50"],
        html[data-vtsolar-theme="ice"] [class*="text-zinc-100"],
        html[data-vtsolar-theme="ice"] [class*="text-zinc-200"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-text="primary"] {
            color: #0C2D48 !important;
        }

        html[data-vtsolar-theme="ice"] [class*="text-slate-300"],
        html[data-vtsolar-theme="ice"] [class*="text-slate-400"],
        html[data-vtsolar-theme="ice"] [class*="text-gray-300"],
        html[data-vtsolar-theme="ice"] [class*="text-gray-400"],
        html[data-vtsolar-theme="ice"] [class*="text-zinc-300"],
        html[data-vtsolar-theme="ice"] [class*="text-zinc-400"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-text="secondary"] {
            color: #3B6988 !important;
        }

        html[data-vtsolar-theme="ice"] [class*="text-amber"],
        html[data-vtsolar-theme="ice"] [class*="text-yellow"],
        html[data-vtsolar-theme="ice"] [class*="text-orange"],
        html[data-vtsolar-theme="ice"] [class*="text-blue"],
        html[data-vtsolar-theme="ice"] [class*="text-sky"],
        html[data-vtsolar-theme="ice"] [class*="text-cyan"],
        html[data-vtsolar-theme="ice"] [class*="text-indigo"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-text="ocean"] {
            color: #0284C7 !important;
        }

        html[data-vtsolar-theme="ice"] [class*="text-emerald"],
        html[data-vtsolar-theme="ice"] [class*="text-green"],
        html[data-vtsolar-theme="ice"] [class*="text-teal"],
        html[data-vtsolar-theme="ice"] [class*="text-lime"],
        html[data-vtsolar-theme="ice"] [class*="text-mint"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-text="teal"] {
            color: #0D9488 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="ice"] [class*="text-red"],
        html[data-vtsolar-theme="ice"] [class*="text-rose"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-text="red"] {
            color: #DC2626 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-icon="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-ice-icon="1"] path {
            color: #0C2D48 !important;
            stroke: #0C2D48 !important;
        }

        /* Crisp Chart Axis Text & Grid Lines on Sky Glass */
        html[data-vtsolar-theme="ice"] svg text,
        html[data-vtsolar-theme="ice"] svg tspan {
            fill: #3B6988 !important;
        }

        html[data-vtsolar-theme="ice"] .recharts-cartesian-grid line {
            stroke: rgba(2, 132, 199, 0.18) !important;
        }

        html[data-vtsolar-theme="ice"] canvas,
        html[data-vtsolar-theme="ice"] svg,
        html[data-vtsolar-theme="ice"] svg * {
            box-shadow: none !important;
        }

        /* High-Contrast Savings ("Tiền tiết kiệm" & currency values) in Deep Teal */
        html[data-vtsolar-theme="ice"] [data-vtsolar-savings-label="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-savings-label="1"] * {
            color: #0D9488 !important;
            font-weight: 700 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="ice"] [data-vtsolar-savings-value="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-savings-value="1"] * {
            color: #0D9488 !important;
            font-weight: 800 !important;
            opacity: 1 !important;
        }

        /* Reinforce VT badge Deep Ocean Blue (#0369A1) over generic contrast rules */
        html[data-vtsolar-theme="ice"] [data-vtsolar-mq-badge="1"],
        html[data-vtsolar-theme="ice"] [data-vtsolar-mq-badge="1"] * {
            color: #0369A1 !important;
            font-weight: 800 !important;
        }

        /* 13. Ultra-Slim Ocean Blue Scrollbars */
        html[data-vtsolar-theme="ice"] ::-webkit-scrollbar,
        html[data-vtsolar-theme="ice"] *::-webkit-scrollbar {
            width: 2px !important;
            height: 2px !important;
        }
        html[data-vtsolar-theme="ice"] ::-webkit-scrollbar-track,
        html[data-vtsolar-theme="ice"] *::-webkit-scrollbar-track {
            background: transparent !important;
        }
        html[data-vtsolar-theme="ice"] ::-webkit-scrollbar-thumb,
        html[data-vtsolar-theme="ice"] *::-webkit-scrollbar-thumb {
            background: rgba(2, 132, 199, 0.45) !important;
            border-radius: 2px !important;
        }
        html[data-vtsolar-theme="ice"] * {
            scrollbar-width: thin;
            scrollbar-color: rgba(2, 132, 199, 0.45) transparent;
        }
    """.trimIndent()
}

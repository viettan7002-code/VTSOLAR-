package com.example.webview

/**
 * Injected CSS stylesheets for https://manhquansolar.io.vn/ (v2.3) supporting:
 * 1. Borderless Light Gray High-Elevation 3D Neumorphism ("Xám sáng nổi" - #E0E5EC)
 * 2. Borderless Ash Gray Deep 3D Neumorphism ("Xám tro 3D" - #32363D)
 * 3. Synchronized Modern Solar Inverter SVG Icon containers for both themes
 */
internal object SolarThemeCss {

    val ASH_GRAY_3D_CSS: String = """
        /* 1. Main Page & Outer Containers -> Modern Ash Gray #32363D, Full-Height Edge-to-Edge */
        html[data-vtsolar-theme="ash"] {
            height: 100% !important;
            min-height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            overflow-x: hidden !important;
        }

        html[data-vtsolar-theme="ash"],
        html[data-vtsolar-theme="ash"] body,
        html[data-vtsolar-theme="ash"] #root,
        html[data-vtsolar-theme="ash"] #app,
        html[data-vtsolar-theme="ash"] main,
        html[data-vtsolar-theme="ash"] [data-vtsolar-bg="1"],
        html[data-vtsolar-theme="ash"] [class*="bg-black"],
        html[data-vtsolar-theme="ash"] [class*="bg-slate-9"],
        html[data-vtsolar-theme="ash"] [class*="bg-gray-9"],
        html[data-vtsolar-theme="ash"] [class*="bg-zinc-9"],
        html[data-vtsolar-theme="ash"] [class*="bg-neutral-9"],
        html[data-vtsolar-theme="ash"] [class*="bg-stone-9"],
        html[data-vtsolar-theme="ash"] [class*="bg-blue-950"],
        html[data-vtsolar-theme="ash"] [class*="bg-emerald-950"],
        html[data-vtsolar-theme="ash"] [class*="bg-teal-950"],
        html[data-vtsolar-theme="ash"] [class*="bg-white"],
        html[data-vtsolar-theme="ash"] [class*="bg-slate-50"],
        html[data-vtsolar-theme="ash"] [class*="bg-gray-50"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            color: #F1F5F9 !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ash"] body {
            min-height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            padding-bottom: 0px !important;
            overflow-x: hidden !important;
        }

        /* 2. Convex Deep 3D Extruded Cards & Dialogs -> Monolithic #32363D, Borderless, Deep Dual Shadows */
        html[data-vtsolar-theme="ash"] [data-vtsolar-card="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-hero="1"],
        html[data-vtsolar-theme="ash"] [role="dialog"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="ash"] [aria-modal="true"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="ash"] .card,
        html[data-vtsolar-theme="ash"] .ant-card,
        html[data-vtsolar-theme="ash"] .el-card,
        html[data-vtsolar-theme="ash"] .v-card,
        html[data-vtsolar-theme="ash"] [class*="from-emerald"],
        html[data-vtsolar-theme="ash"] [class*="from-green"],
        html[data-vtsolar-theme="ash"] [class*="from-teal"],
        html[data-vtsolar-theme="ash"] [class*="bg-emerald"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ash"] [class*="bg-green"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ash"] [class*="bg-teal"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="ash"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="ash"] [class*="bg-gray-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="ash"] [class*="bg-zinc-8"]:not(button):not(a):not(span) {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 7px 7px 14px #22252A, -7px -7px 14px #424750 !important;
            color: #F1F5F9 !important;
        }

        /* 3. Standalone Sub-Cards (Convex) & Nested Inner Metric Tiles (Concave / Recessed 3D Inset) */
        html[data-vtsolar-theme="ash"] [data-vtsolar-subcard="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 7px 7px 14px #22252A, -7px -7px 14px #424750 !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            color: #F1F5F9 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-card="1"] [data-vtsolar-subcard="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-hero="1"] [data-vtsolar-subcard="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            border: none !important;
            border-radius: 14px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
        }

        /* Device Footer Stats ("Sản lượng hôm nay" & "Tiền tiết kiệm") -> Recessed 3D Inset, Zero Clip */
        html[data-vtsolar-theme="ash"] [data-vtsolar-footer-row="1"] {
            gap: 8px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-footer-stat="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            border: none !important;
            border-radius: 14px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
            padding: 9px 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            min-width: 0 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-footer-stat="1"] * {
            box-sizing: border-box !important;
            max-width: 100% !important;
            text-indent: 0 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-footer-label="1"] {
            font-size: 10px !important;
            letter-spacing: -0.2px !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            color: #94A3B8 !important;
        }

        /* Device Card Header: Modern SVG Inverter Icon + Wrapped Left Status (<=72%) + 21px Right-Aligned "CÔNG SUẤT" */
        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"]::before,
        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"]::after,
        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"]::before,
        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"]::after,
        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"] *::before,
        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"] *::after {
            content: none !important;
            display: none !important;
            border: none !important;
            background: none !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-header-divider="1"] {
            display: none !important;
            border: none !important;
            height: 0 !important;
            margin: 0 !important;
            padding: 0 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-header-left="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-header-mid="1"] {
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] {
            max-width: 72% !important;
            padding-right: 12px !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-status-row="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-header-left="1"] [data-vtsolar-status-row="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] [data-vtsolar-status-row="1"] {
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-status-row="1"] > * {
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-device-thumb-wrap="1"] {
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
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
        }

        /* Hide raw inverter photos & show Ash Gray 3D Neumorphic Solar Inverter SVG Icon */
        html[data-vtsolar-theme="ash"] img[data-vtsolar-inverter-img="1"] {
            display: none !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-inverter-host="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-inverter-icon="1"] {
            width: 46px !important;
            height: 46px !important;
            min-width: 46px !important;
            min-height: 46px !important;
            border-radius: 12px !important;
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            box-shadow: 4px 4px 8px #22252A, -4px -4px 8px #424750 !important;
            display: inline-flex !important;
            align-items: center !important;
            justify-content: center !important;
            flex-shrink: 0 !important;
            box-sizing: border-box !important;
            padding: 6px !important;
            --inv-stroke: #F1F5F9;
            --inv-screen: rgba(52, 211, 153, 0.16);
            --inv-teal: #34D399;
            --inv-accent: #FBBF24;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-device-header="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 10px !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-device-thumb-wrap="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 0 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-inverter-icon="1"][data-vtsolar-inverter-ctx="flow"] {
            width: 48px !important;
            height: 48px !important;
            min-width: 48px !important;
            min-height: 48px !important;
            margin: 2px auto 6px auto !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-inverter-icon="1"] svg {
            width: 32px !important;
            height: 32px !important;
            display: block !important;
            overflow: visible !important;
            box-shadow: none !important;
        }

        /* Recessed Status Pills ("ĐANG HOẠT ĐỘNG", "TRỰC TUYẾN") -> Concave Inset + Emerald #34D399 */
        html[data-vtsolar-theme="ash"] [data-vtsolar-status-pill="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
            padding: 3px 9px !important;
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
            color: #34D399 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-status-pill="1"] * {
            font-size: 10px !important;
            line-height: 1.2 !important;
            width: auto !important;
            max-width: none !important;
            overflow: visible !important;
            white-space: nowrap !important;
            box-shadow: none !important;
            border: none !important;
            background: transparent !important;
            color: #34D399 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-power-col="1"] * {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-power-row="1"] {
            display: inline-flex !important;
            align-items: baseline !important;
            justify-content: flex-end !important;
            gap: 2px !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-power-val="1"] {
            font-size: 21px !important;
            line-height: 1.15 !important;
            font-weight: 800 !important;
            text-align: right !important;
            white-space: nowrap !important;
            color: #34D399 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-power-unit="1"] {
            font-size: 13px !important;
            line-height: 1.15 !important;
            font-weight: 700 !important;
            margin-left: 2px !important;
            white-space: nowrap !important;
            color: #94A3B8 !important;
        }

        /* 4. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Concave Recessed, Zero Clipping */
        html[data-vtsolar-theme="ash"] [data-vtsolar-top-stat="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            max-width: 100% !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-top-stat-grid="1"] {
            gap: 6px !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-top-stat="1"] * {
            min-width: 0 !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            line-height: 1.24 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-stat-label="1"] {
            font-size: 9.5px !important;
            letter-spacing: -0.35px !important;
            color: #94A3B8 !important;
            font-weight: 600 !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            display: block !important;
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(11px, 3vw, 14px) !important;
            font-weight: 800 !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: clip !important;
            max-width: 100% !important;
            color: #F1F5F9 !important;
        }

        /* 5. Volt / Amp Label & Reading Alignment (ĐẦU VÀO PV, PIN LƯU TRỮ, ĐẦU VÀO DC, LƯỚI ĐIỆN) */
        html[data-vtsolar-theme="ash"] [data-vtsolar-va-card="1"] {
            padding: 10px 10px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-volt-amp-labels="1"] {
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

        html[data-vtsolar-theme="ash"] [data-vtsolar-va-columns="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: flex-start !important;
            width: 100% !important;
            gap: 6px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-volt-amp-leaf="1"] {
            display: inline-block !important;
            white-space: nowrap !important;
            margin: 0 !important;
            line-height: 1.25 !important;
            flex-shrink: 0 !important;
            color: #94A3B8 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-va-row="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: baseline !important;
            width: 100% !important;
            gap: 4px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-va-volt="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-va-amp="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-va-value="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-va-combined="1"] {
            font-size: 14.5px !important;
            line-height: 1.25 !important;
            letter-spacing: -0.35px !important;
            white-space: nowrap !important;
            flex-shrink: 0 !important;
            color: #F1F5F9 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-va-volt="1"] {
            margin-right: 4px !important;
        }

        /* 6. Bottom Navigation Bar -> Borderless Elevated #32363D, Flush to Viewport Bottom */
        html[data-vtsolar-theme="ash"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-theme="ash"] nav[class*="bottom"],
        html[data-vtsolar-theme="ash"] footer[class*="bottom"],
        html[data-vtsolar-theme="ash"] [class*="bottom-nav"],
        html[data-vtsolar-theme="ash"] [class*="bottomNav"],
        html[data-vtsolar-theme="ash"] [class*="tabbar"],
        html[data-vtsolar-theme="ash"] [class*="tab-bar"] {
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
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            border-top: none !important;
            box-shadow: 0 -7px 14px #22252A, 0 -2px 6px rgba(66, 71, 80, 0.55) !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-fab-wrapper="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            outline: none !important;
        }

        /* 7. Center Circular "+" Button -> Extruded 3D Borderless Ash Sphere + Amber Accent */
        html[data-vtsolar-theme="ash"] [data-vtsolar-fab-plus="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            border-radius: 9999px !important;
            box-shadow: 7px 7px 14px #22252A, -7px -7px 14px #424750 !important;
            color: #FBBF24 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-fab-plus="1"]:active {
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-fab-plus="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #FBBF24 !important;
            stroke: #FBBF24 !important;
        }

        /* 8. Action Buttons ("+ Thêm thiết bị") & MQ -> VT Badge -> Convex Borderless 3D */
        html[data-vtsolar-theme="ash"] [data-vtsolar-orange-btn="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            border-radius: 16px !important;
            box-shadow: 7px 7px 14px #22252A, -7px -7px 14px #424750 !important;
            color: #34D399 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-orange-btn="1"]:active {
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-orange-btn="1"] *,
        html[data-vtsolar-theme="ash"] [data-vtsolar-orange-btn="1"] svg {
            color: #34D399 !important;
            stroke: #34D399 !important;
        }

        /* MQ -> VT Badge / Circular Avatar Button (Xám tro 3D) */
        html[data-vtsolar-theme="ash"] [data-vtsolar-mq-badge="1"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: 5px 5px 10px #22252A, -5px -5px 10px #424750 !important;
            color: #FBBF24 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-mq-badge="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #FBBF24 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
        }

        /* 9. Active Tabs & Selected Controls -> Concave Pressed Inset #32363D, Zero Border */
        html[data-vtsolar-theme="ash"] [data-vtsolar-active="1"],
        html[data-vtsolar-theme="ash"] [aria-selected="true"],
        html[data-vtsolar-theme="ash"] [aria-current="page"],
        html[data-vtsolar-theme="ash"] [data-state="active"],
        html[data-vtsolar-theme="ash"] [role="tab"][aria-selected="true"] {
            background: #32363D !important;
            background-color: #32363D !important;
            background-image: none !important;
            border: none !important;
            border-radius: 14px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
            color: #34D399 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-active="1"] *,
        html[data-vtsolar-theme="ash"] [data-vtsolar-green-accent="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-green-accent="1"] * {
            color: #34D399 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-active="1"] svg,
        html[data-vtsolar-theme="ash"] [data-vtsolar-green-accent="1"] svg {
            color: #34D399 !important;
            stroke: #34D399 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-orange-dot="1"] {
            background: #34D399 !important;
            background-color: #34D399 !important;
            border: none !important;
            box-shadow: 0 0 8px rgba(52, 211, 153, 0.55) !important;
        }

        /* 10. Inputs & Selects -> Recessed Concave Inset, Borderless, Silver White Text */
        html[data-vtsolar-theme="ash"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-theme="ash"] select,
        html[data-vtsolar-theme="ash"] textarea {
            background: #32363D !important;
            background-color: #32363D !important;
            border: none !important;
            outline: none !important;
            border-radius: 14px !important;
            box-shadow: inset 4px 4px 8px #22252A, inset -4px -4px 8px #424750 !important;
            color: #F1F5F9 !important;
        }

        html[data-vtsolar-theme="ash"] input::placeholder,
        html[data-vtsolar-theme="ash"] textarea::placeholder {
            color: #94A3B8 !important;
            opacity: 0.85 !important;
        }

        /* 11. Strip Residual Borders Across UI Containers */
        html[data-vtsolar-theme="ash"] [class*="border-slate"],
        html[data-vtsolar-theme="ash"] [class*="border-gray"],
        html[data-vtsolar-theme="ash"] [class*="border-zinc"],
        html[data-vtsolar-theme="ash"] [class*="border-white"],
        html[data-vtsolar-theme="ash"] [class*="border-emerald"],
        html[data-vtsolar-theme="ash"] [class*="border-green"],
        html[data-vtsolar-theme="ash"] [class*="border-teal"] {
            border-color: transparent !important;
        }

        /* 12. Crisp Ash Gray 3D Typography & Luminous Solar Accents (#F1F5F9, #94A3B8, #34D399, #FBBF24) */
        html[data-vtsolar-theme="ash"] [class*="text-slate-9"],
        html[data-vtsolar-theme="ash"] [class*="text-slate-8"],
        html[data-vtsolar-theme="ash"] [class*="text-gray-9"],
        html[data-vtsolar-theme="ash"] [class*="text-gray-8"],
        html[data-vtsolar-theme="ash"] [class*="text-zinc-9"],
        html[data-vtsolar-theme="ash"] [class*="text-zinc-8"],
        html[data-vtsolar-theme="ash"] [class*="text-black"],
        html[data-vtsolar-theme="ash"] [class*="text-white"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="primary"] {
            color: #F1F5F9 !important;
        }

        html[data-vtsolar-theme="ash"] [class*="text-slate-4"],
        html[data-vtsolar-theme="ash"] [class*="text-slate-5"],
        html[data-vtsolar-theme="ash"] [class*="text-slate-6"],
        html[data-vtsolar-theme="ash"] [class*="text-gray-4"],
        html[data-vtsolar-theme="ash"] [class*="text-gray-5"],
        html[data-vtsolar-theme="ash"] [class*="text-gray-6"],
        html[data-vtsolar-theme="ash"] [class*="text-zinc-4"],
        html[data-vtsolar-theme="ash"] [class*="text-zinc-5"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="secondary"] {
            color: #94A3B8 !important;
        }

        html[data-vtsolar-theme="ash"] [class*="text-amber"],
        html[data-vtsolar-theme="ash"] [class*="text-yellow"],
        html[data-vtsolar-theme="ash"] [class*="text-orange"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="amber"] {
            color: #FBBF24 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="ash"] [class*="text-emerald"],
        html[data-vtsolar-theme="ash"] [class*="text-green"],
        html[data-vtsolar-theme="ash"] [class*="text-teal"],
        html[data-vtsolar-theme="ash"] [class*="text-lime"],
        html[data-vtsolar-theme="ash"] [class*="text-mint"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="emerald"] {
            color: #34D399 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="ash"] [class*="text-blue"],
        html[data-vtsolar-theme="ash"] [class*="text-sky"],
        html[data-vtsolar-theme="ash"] [class*="text-cyan"],
        html[data-vtsolar-theme="ash"] [class*="text-indigo"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="blue"] {
            color: #60A5FA !important;
        }

        html[data-vtsolar-theme="ash"] [class*="text-red"],
        html[data-vtsolar-theme="ash"] [class*="text-rose"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-text="red"] {
            color: #F87171 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-icon="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-ash-icon="1"] path {
            color: #F1F5F9 !important;
            stroke: #F1F5F9 !important;
        }

        /* Savings ("Tiền tiết kiệm" & currency values) -> Crisp Luminous Emerald #34D399 */
        html[data-vtsolar-theme="ash"] [data-vtsolar-savings-label="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-savings-label="1"] * {
            color: #94A3B8 !important;
            font-weight: 600 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="ash"] [data-vtsolar-savings-value="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-savings-value="1"] * {
            color: #34D399 !important;
            font-weight: 800 !important;
            opacity: 1 !important;
        }

        /* Crisp Chart Axis Text & Grid Lines on #32363D */
        html[data-vtsolar-theme="ash"] svg text,
        html[data-vtsolar-theme="ash"] svg tspan {
            fill: #94A3B8 !important;
        }

        html[data-vtsolar-theme="ash"] .recharts-cartesian-grid line {
            stroke: #424750 !important;
        }

        html[data-vtsolar-theme="ash"] canvas,
        html[data-vtsolar-theme="ash"] svg,
        html[data-vtsolar-theme="ash"] svg * {
            box-shadow: none !important;
        }

        /* Reinforce VT badge warm amber accent */
        html[data-vtsolar-theme="ash"] [data-vtsolar-mq-badge="1"],
        html[data-vtsolar-theme="ash"] [data-vtsolar-mq-badge="1"] * {
            color: #FBBF24 !important;
            font-weight: 800 !important;
        }

        /* 13. Ultra-Slim Scrollbars Matching Ash Gray 3D */
        html[data-vtsolar-theme="ash"] ::-webkit-scrollbar,
        html[data-vtsolar-theme="ash"] *::-webkit-scrollbar {
            width: 2px !important;
            height: 2px !important;
        }
        html[data-vtsolar-theme="ash"] ::-webkit-scrollbar-track,
        html[data-vtsolar-theme="ash"] *::-webkit-scrollbar-track {
            background: transparent !important;
        }
        html[data-vtsolar-theme="ash"] ::-webkit-scrollbar-thumb,
        html[data-vtsolar-theme="ash"] *::-webkit-scrollbar-thumb {
            background: rgba(52, 211, 153, 0.45) !important;
            border-radius: 2px !important;
        }
        html[data-vtsolar-theme="ash"] * {
            scrollbar-width: thin;
            scrollbar-color: rgba(52, 211, 153, 0.45) transparent;
        }
    """.trimIndent()

    val LIGHT_NEUMORPHISM_CSS: String = """
        /* 1. Main Page & Outer Containers -> Modern Light Gray #E0E5EC, Full-Height Edge-to-Edge */
        html[data-vtsolar-theme="light"] {
            height: 100% !important;
            min-height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            overflow-x: hidden !important;
        }

        html[data-vtsolar-theme="light"],
        html[data-vtsolar-theme="light"] body,
        html[data-vtsolar-theme="light"] #root,
        html[data-vtsolar-theme="light"] #app,
        html[data-vtsolar-theme="light"] main,
        html[data-vtsolar-theme="light"] [data-vtsolar-bg="1"],
        html[data-vtsolar-theme="light"] [class*="bg-black"],
        html[data-vtsolar-theme="light"] [class*="bg-slate-9"],
        html[data-vtsolar-theme="light"] [class*="bg-gray-9"],
        html[data-vtsolar-theme="light"] [class*="bg-zinc-9"],
        html[data-vtsolar-theme="light"] [class*="bg-neutral-9"],
        html[data-vtsolar-theme="light"] [class*="bg-stone-9"],
        html[data-vtsolar-theme="light"] [class*="bg-blue-950"],
        html[data-vtsolar-theme="light"] [class*="bg-emerald-950"],
        html[data-vtsolar-theme="light"] [class*="bg-teal-950"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            color: #1E242B !important;
            border: none !important;
        }

        html[data-vtsolar-theme="light"] body {
            min-height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            padding-bottom: 0px !important;
            overflow-x: hidden !important;
        }

        /* 2. Convex High-Elevation Cards & Dialogs -> Monolithic #E0E5EC, Borderless, Deep 3D Dual Shadows */
        html[data-vtsolar-theme="light"] [data-vtsolar-card="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-hero="1"],
        html[data-vtsolar-theme="light"] [role="dialog"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="light"] [aria-modal="true"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="light"] .card,
        html[data-vtsolar-theme="light"] .ant-card,
        html[data-vtsolar-theme="light"] .el-card,
        html[data-vtsolar-theme="light"] .v-card,
        html[data-vtsolar-theme="light"] [class*="from-emerald"],
        html[data-vtsolar-theme="light"] [class*="from-green"],
        html[data-vtsolar-theme="light"] [class*="from-teal"],
        html[data-vtsolar-theme="light"] [class*="bg-emerald"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="light"] [class*="bg-green"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="light"] [class*="bg-teal"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="light"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="light"] [class*="bg-gray-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="light"] [class*="bg-zinc-8"]:not(button):not(a):not(span) {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 18px !important;
            box-shadow: 8px 8px 16px #B8BFC9, -8px -8px 16px #FFFFFF !important;
            color: #1E242B !important;
        }

        /* 3. Standalone Sub-Cards (Convex) & Nested Inner Metric Tiles (Concave / Recessed) */
        html[data-vtsolar-theme="light"] [data-vtsolar-subcard="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: 8px 8px 16px #B8BFC9, -8px -8px 16px #FFFFFF !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            color: #1E242B !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-card="1"] [data-vtsolar-subcard="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-hero="1"] [data-vtsolar-subcard="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            border: none !important;
            border-radius: 16px !important;
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
        }

        /* Device Footer Stats ("Sản lượng hôm nay" / "0.00 kWh" & "Tiền tiết kiệm") -> Safe Padding, Zero Clip */
        html[data-vtsolar-theme="light"] [data-vtsolar-footer-row="1"] {
            gap: 8px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-footer-stat="1"] {
            padding: 9px 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            min-width: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-footer-stat="1"] * {
            box-sizing: border-box !important;
            max-width: 100% !important;
            text-indent: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-footer-label="1"] {
            font-size: 10px !important;
            letter-spacing: -0.2px !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
        }

        /* Device Card Header: Modern SVG Inverter Icon + Wrapped Left Status (<=72%) + 21px Right-Aligned "CÔNG SUẤT" */
        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"]::before,
        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"]::after,
        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"]::before,
        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"]::after,
        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"] *::before,
        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"] *::after {
            content: none !important;
            display: none !important;
            border: none !important;
            background: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-header-divider="1"] {
            display: none !important;
            border: none !important;
            height: 0 !important;
            margin: 0 !important;
            padding: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-header-left="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-header-mid="1"] {
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            background: transparent !important;
            box-shadow: none !important;
            border: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] {
            max-width: 72% !important;
            padding-right: 12px !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-status-row="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-header-left="1"] [data-vtsolar-status-row="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] [data-vtsolar-status-row="1"] {
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-status-row="1"] > * {
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-thumb-wrap="1"] {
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

        /* Hide raw inverter photos & show Light Gray 3D Neumorphic Solar Inverter SVG Icon */
        html[data-vtsolar-theme="light"] img[data-vtsolar-inverter-img="1"] {
            display: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-inverter-host="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-inverter-icon="1"] {
            width: 46px !important;
            height: 46px !important;
            min-width: 46px !important;
            min-height: 46px !important;
            border-radius: 12px !important;
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            box-shadow: 4px 4px 8px #B8BFC9, -4px -4px 8px #FFFFFF !important;
            display: inline-flex !important;
            align-items: center !important;
            justify-content: center !important;
            flex-shrink: 0 !important;
            box-sizing: border-box !important;
            padding: 6px !important;
            --inv-stroke: #1E242B;
            --inv-screen: rgba(0, 121, 107, 0.14);
            --inv-teal: #00796B;
            --inv-accent: #E65100;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-header="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 10px !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-thumb-wrap="1"] [data-vtsolar-inverter-icon="1"] {
            margin-right: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-inverter-icon="1"][data-vtsolar-inverter-ctx="flow"] {
            width: 48px !important;
            height: 48px !important;
            min-width: 48px !important;
            min-height: 48px !important;
            margin: 2px auto 6px auto !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-inverter-icon="1"] svg {
            width: 32px !important;
            height: 32px !important;
            display: block !important;
            overflow: visible !important;
            box-shadow: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-status-pill="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: inset 2px 2px 4px #B8BFC9, inset -2px -2px 4px #FFFFFF !important;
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
            color: #00695C !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-status-pill="1"] * {
            font-size: 10px !important;
            line-height: 1.2 !important;
            width: auto !important;
            max-width: none !important;
            overflow: visible !important;
            white-space: nowrap !important;
            box-shadow: none !important;
            border: none !important;
            background: transparent !important;
            color: #00695C !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-power-col="1"] * {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-power-row="1"] {
            display: inline-flex !important;
            align-items: baseline !important;
            justify-content: flex-end !important;
            gap: 2px !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-power-val="1"] {
            font-size: 21px !important;
            line-height: 1.15 !important;
            font-weight: 800 !important;
            text-align: right !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-power-unit="1"] {
            font-size: 13px !important;
            line-height: 1.15 !important;
            font-weight: 700 !important;
            margin-left: 2px !important;
            white-space: nowrap !important;
        }

        /* 4. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Recessed Concave, Full Unclipped Titles */
        html[data-vtsolar-theme="light"] [data-vtsolar-top-stat="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 16px !important;
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            max-width: 100% !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-top-stat-grid="1"] {
            gap: 6px !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-top-stat="1"] * {
            min-width: 0 !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            line-height: 1.24 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-stat-label="1"] {
            font-size: 9.5px !important;
            letter-spacing: -0.35px !important;
            color: #4A5568 !important;
            font-weight: 600 !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            display: block !important;
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(11px, 3vw, 14px) !important;
            font-weight: 800 !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: clip !important;
            max-width: 100% !important;
        }

        /* 5. Volt / Amp Label & Reading Alignment (ĐẦU VÀO PV, PIN LƯU TRỮ, ĐẦU VÀO DC, LƯỚI ĐIỆN) */
        html[data-vtsolar-theme="light"] [data-vtsolar-va-card="1"] {
            padding: 10px 10px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-volt-amp-labels="1"] {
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

        html[data-vtsolar-theme="light"] [data-vtsolar-va-columns="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: flex-start !important;
            width: 100% !important;
            gap: 6px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-volt-amp-leaf="1"] {
            display: inline-block !important;
            white-space: nowrap !important;
            margin: 0 !important;
            line-height: 1.25 !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-va-row="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: baseline !important;
            width: 100% !important;
            gap: 4px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-va-volt="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-va-amp="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-va-value="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-va-combined="1"] {
            font-size: 14.5px !important;
            line-height: 1.25 !important;
            letter-spacing: -0.35px !important;
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-va-volt="1"] {
            margin-right: 4px !important;
        }

        /* 6. Bottom Navigation Bar -> Borderless Elevated #E0E5EC, Flush to Viewport Bottom */
        html[data-vtsolar-theme="light"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-theme="light"] nav[class*="bottom"],
        html[data-vtsolar-theme="light"] footer[class*="bottom"],
        html[data-vtsolar-theme="light"] [class*="bottom-nav"],
        html[data-vtsolar-theme="light"] [class*="bottomNav"],
        html[data-vtsolar-theme="light"] [class*="tabbar"],
        html[data-vtsolar-theme="light"] [class*="tab-bar"] {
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
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            border-top: none !important;
            box-shadow: 0 -8px 18px #B8BFC9, 0 -2px 6px rgba(255, 255, 255, 0.85) !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-fab-wrapper="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            outline: none !important;
        }

        /* 7. Center Circular "+" Button -> Extruded High-Elevation Borderless Sphere */
        html[data-vtsolar-theme="light"] [data-vtsolar-fab-plus="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            border-radius: 9999px !important;
            box-shadow: 8px 8px 16px #B8BFC9, -8px -8px 16px #FFFFFF !important;
            color: #E65100 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-fab-plus="1"]:active {
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-fab-plus="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #E65100 !important;
            stroke: #E65100 !important;
        }

        /* 8. Action Buttons & MQ Badge -> Convex Extruded, Borderless, Pressed Concave on Active */
        html[data-vtsolar-theme="light"] [data-vtsolar-orange-btn="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            border-radius: 16px !important;
            box-shadow: 8px 8px 16px #B8BFC9, -8px -8px 16px #FFFFFF !important;
            color: #E65100 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-orange-btn="1"]:active {
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-orange-btn="1"] *,
        html[data-vtsolar-theme="light"] [data-vtsolar-orange-btn="1"] svg {
            color: #E65100 !important;
            stroke: #E65100 !important;
        }

        /* MQ -> VT Badge / Circular Avatar Button (Xám sáng nổi không viền) */
        html[data-vtsolar-theme="light"] [data-vtsolar-mq-badge="1"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            outline: none !important;
            border-radius: 9999px !important;
            box-shadow: 5px 5px 10px #B8BFC9, -5px -5px 10px #FFFFFF !important;
            color: #E65100 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-mq-badge="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #E65100 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
        }

        /* 9. Active Tabs & Selected Controls -> Concave Pressed Inset #E0E5EC, Zero Border */
        html[data-vtsolar-theme="light"] [data-vtsolar-active="1"],
        html[data-vtsolar-theme="light"] [aria-selected="true"],
        html[data-vtsolar-theme="light"] [aria-current="page"],
        html[data-vtsolar-theme="light"] [data-state="active"],
        html[data-vtsolar-theme="light"] [role="tab"][aria-selected="true"] {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            background-image: none !important;
            border: none !important;
            border-radius: 14px !important;
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
            color: #E65100 !important;
            font-weight: 700 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-active="1"] *,
        html[data-vtsolar-theme="light"] [data-vtsolar-green-accent="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-green-accent="1"] * {
            color: #E65100 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-active="1"] svg,
        html[data-vtsolar-theme="light"] [data-vtsolar-green-accent="1"] svg {
            color: #E65100 !important;
            stroke: #E65100 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-orange-dot="1"] {
            background: #00695C !important;
            background-color: #00695C !important;
            border: none !important;
            box-shadow: 0 0 6px rgba(0, 105, 92, 0.45) !important;
        }

        /* 10. Inputs & Selects -> Deep Concave Inset, Borderless, Dark Charcoal Text */
        html[data-vtsolar-theme="light"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-theme="light"] select,
        html[data-vtsolar-theme="light"] textarea {
            background: #E0E5EC !important;
            background-color: #E0E5EC !important;
            border: none !important;
            outline: none !important;
            border-radius: 14px !important;
            box-shadow: inset 5px 5px 10px #B8BFC9, inset -5px -5px 10px #FFFFFF !important;
            color: #1E242B !important;
        }

        html[data-vtsolar-theme="light"] input::placeholder,
        html[data-vtsolar-theme="light"] textarea::placeholder {
            color: #4A5568 !important;
            opacity: 0.85 !important;
        }

        /* 11. Strip Residual Borders Across UI Containers */
        html[data-vtsolar-theme="light"] [class*="border-slate"],
        html[data-vtsolar-theme="light"] [class*="border-gray"],
        html[data-vtsolar-theme="light"] [class*="border-zinc"],
        html[data-vtsolar-theme="light"] [class*="border-white"],
        html[data-vtsolar-theme="light"] [class*="border-emerald"],
        html[data-vtsolar-theme="light"] [class*="border-green"],
        html[data-vtsolar-theme="light"] [class*="border-teal"] {
            border-color: transparent !important;
        }

        /* 12. High-Contrast Text & Vibrant Electrical Metrics on #E0E5EC */
        html[data-vtsolar-theme="light"] [class*="text-white"],
        html[data-vtsolar-theme="light"] [class*="text-slate-50"],
        html[data-vtsolar-theme="light"] [class*="text-slate-100"],
        html[data-vtsolar-theme="light"] [class*="text-slate-200"],
        html[data-vtsolar-theme="light"] [class*="text-gray-50"],
        html[data-vtsolar-theme="light"] [class*="text-gray-100"],
        html[data-vtsolar-theme="light"] [class*="text-gray-200"],
        html[data-vtsolar-theme="light"] [class*="text-zinc-50"],
        html[data-vtsolar-theme="light"] [class*="text-zinc-100"],
        html[data-vtsolar-theme="light"] [class*="text-zinc-200"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="primary"] {
            color: #1E242B !important;
        }

        html[data-vtsolar-theme="light"] [class*="text-slate-300"],
        html[data-vtsolar-theme="light"] [class*="text-slate-400"],
        html[data-vtsolar-theme="light"] [class*="text-gray-300"],
        html[data-vtsolar-theme="light"] [class*="text-gray-400"],
        html[data-vtsolar-theme="light"] [class*="text-zinc-300"],
        html[data-vtsolar-theme="light"] [class*="text-zinc-400"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="secondary"] {
            color: #4A5568 !important;
        }

        html[data-vtsolar-theme="light"] [class*="text-amber"],
        html[data-vtsolar-theme="light"] [class*="text-yellow"],
        html[data-vtsolar-theme="light"] [class*="text-orange"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="orange"] {
            color: #E65100 !important;
        }

        html[data-vtsolar-theme="light"] [class*="text-emerald"],
        html[data-vtsolar-theme="light"] [class*="text-green"],
        html[data-vtsolar-theme="light"] [class*="text-teal"],
        html[data-vtsolar-theme="light"] [class*="text-lime"],
        html[data-vtsolar-theme="light"] [class*="text-mint"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="teal"] {
            color: #00695C !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="light"] [class*="text-blue"],
        html[data-vtsolar-theme="light"] [class*="text-sky"],
        html[data-vtsolar-theme="light"] [class*="text-cyan"],
        html[data-vtsolar-theme="light"] [class*="text-indigo"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="blue"] {
            color: #1565C0 !important;
        }

        html[data-vtsolar-theme="light"] [class*="text-red"],
        html[data-vtsolar-theme="light"] [class*="text-rose"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-text="red"] {
            color: #C62828 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-light-icon="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-light-icon="1"] path {
            color: #1E242B !important;
            stroke: #1E242B !important;
        }

        /* Crisp Chart Axis Text & Grid Lines on #E0E5EC */
        html[data-vtsolar-theme="light"] svg text,
        html[data-vtsolar-theme="light"] svg tspan {
            fill: #4A5568 !important;
        }

        html[data-vtsolar-theme="light"] .recharts-cartesian-grid line {
            stroke: #C6CED8 !important;
        }

        html[data-vtsolar-theme="light"] canvas,
        html[data-vtsolar-theme="light"] svg,
        html[data-vtsolar-theme="light"] svg * {
            box-shadow: none !important;
        }

        /* High-Contrast Savings ("Tiền tiết kiệm" & "144 đ") on Light Gray #E0E5EC */
        html[data-vtsolar-theme="light"] [data-vtsolar-savings-label="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-savings-label="1"] * {
            color: #00695C !important;
            font-weight: 700 !important;
            opacity: 1 !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-savings-value="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-savings-value="1"] * {
            color: #00695C !important;
            font-weight: 800 !important;
            opacity: 1 !important;
        }

        /* Reinforce VT badge accent color over generic light-text contrast rules */
        html[data-vtsolar-theme="light"] [data-vtsolar-mq-badge="1"],
        html[data-vtsolar-theme="light"] [data-vtsolar-mq-badge="1"] * {
            color: #E65100 !important;
            font-weight: 800 !important;
        }

        /* 13. Ultra-Slim Scrollbars Matching Light Neumorphism */
        html[data-vtsolar-theme="light"] ::-webkit-scrollbar,
        html[data-vtsolar-theme="light"] *::-webkit-scrollbar {
            width: 2px !important;
            height: 2px !important;
        }
        html[data-vtsolar-theme="light"] ::-webkit-scrollbar-track,
        html[data-vtsolar-theme="light"] *::-webkit-scrollbar-track {
            background: transparent !important;
        }
        html[data-vtsolar-theme="light"] ::-webkit-scrollbar-thumb,
        html[data-vtsolar-theme="light"] *::-webkit-scrollbar-thumb {
            background: rgba(230, 81, 0, 0.45) !important;
            border-radius: 2px !important;
        }
        html[data-vtsolar-theme="light"] * {
            scrollbar-width: thin;
            scrollbar-color: rgba(230, 81, 0, 0.45) transparent;
        }
    """.trimIndent()

    /**
     * Lightweight style kept active across ALL 4 modes (including "Web gốc") so:
     * 1. Replaced "VT" badge text stays crisp and bold.
     * 2. The web bottom navigation bar ("Home / Plants / + / Support / Profile") always stays
     *    pinned flush to the bottom edge (bottom: 0px; padding-bottom: 6px; margin-bottom: 0px)
     *    with compact 72px scroll-container bottom clearance on tall 20:9 displays.
     */
    val VT_BRAND_BADGE_CSS: String = """
        [data-vtsolar-vt-brand="1"],
        [data-vtsolar-vt-brand="1"] * {
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }

        [data-vtsolar-bottom-nav-host="1"] {
            position: fixed !important;
            left: 0 !important;
            right: 0 !important;
            top: auto !important;
            bottom: 0px !important;
            width: 100% !important;
            max-width: 100% !important;
            padding-bottom: 0px !important;
            margin-bottom: 0px !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        [data-vtsolar-bottom-nav="1"] {
            position: fixed !important;
            left: 0 !important;
            right: 0 !important;
            top: auto !important;
            bottom: 0px !important;
            width: 100% !important;
            max-width: 100% !important;
            padding-bottom: 6px !important;
            margin-bottom: 0px !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        [data-vtsolar-compact-bottom="1"] {
            padding-bottom: 72px !important;
            margin-bottom: 0px !important;
        }
    """.trimIndent()
}

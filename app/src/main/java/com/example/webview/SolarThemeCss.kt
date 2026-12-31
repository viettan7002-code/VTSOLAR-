package com.example.webview

/**
 * Injected CSS stylesheets for https://manhquansolar.io.vn/ supporting:
 * 1. Dark Cement Gray Neumorphism + 1px Energy Orange border ("Cam-Xám tối")
 * 2. Borderless Light Gray High-Elevation 3D Neumorphism ("Xám sáng nổi")
 */
internal object SolarThemeCss {

    val DARK_ORANGE_GRAY_CSS: String = """
        /* 1. Force Entire Page & Outer Dark/Black Containers -> Cement Gray #2A2D32 */
        html[data-vtsolar-theme="dark"],
        html[data-vtsolar-theme="dark"] body,
        html[data-vtsolar-theme="dark"] #root,
        html[data-vtsolar-theme="dark"] #app,
        html[data-vtsolar-theme="dark"] main,
        html[data-vtsolar-theme="dark"] [data-vtsolar-bg="1"],
        html[data-vtsolar-theme="dark"] [class*="bg-black"],
        html[data-vtsolar-theme="dark"] [class*="bg-slate-9"],
        html[data-vtsolar-theme="dark"] [class*="bg-gray-9"],
        html[data-vtsolar-theme="dark"] [class*="bg-zinc-9"],
        html[data-vtsolar-theme="dark"] [class*="bg-neutral-9"],
        html[data-vtsolar-theme="dark"] [class*="bg-stone-9"],
        html[data-vtsolar-theme="dark"] [class*="bg-blue-950"],
        html[data-vtsolar-theme="dark"] [class*="bg-emerald-950"],
        html[data-vtsolar-theme="dark"] [class*="bg-teal-950"] {
            background-color: #2A2D32 !important;
            background-image: none !important;
        }

        html[data-vtsolar-theme="dark"] {
            zoom: 0.92 !important;
            overflow-x: hidden !important;
        }

        html[data-vtsolar-theme="dark"],
        html[data-vtsolar-theme="dark"] body {
            background: #2A2D32 !important;
            overflow-x: hidden !important;
        }

        /* 2. Hero Header, Solar Cards, Web Dialogs & Detail Cards -> #2E3238 + 1px #FF6B00 */
        html[data-vtsolar-theme="dark"] [data-vtsolar-card="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-hero="1"],
        html[data-vtsolar-theme="dark"] [role="dialog"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="dark"] [aria-modal="true"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-theme="dark"] .card,
        html[data-vtsolar-theme="dark"] .ant-card,
        html[data-vtsolar-theme="dark"] .el-card,
        html[data-vtsolar-theme="dark"] .v-card,
        html[data-vtsolar-theme="dark"] [class*="from-emerald"],
        html[data-vtsolar-theme="dark"] [class*="from-green"],
        html[data-vtsolar-theme="dark"] [class*="from-teal"],
        html[data-vtsolar-theme="dark"] [class*="bg-emerald"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="dark"] [class*="bg-green"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="dark"] [class*="bg-teal"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-theme="dark"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-theme="dark"] [class*="bg-gray-8"]:not(button):not(a):not(span) {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 16px !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048 !important;
        }

        /* Inverter Detail Sub-Cards (Bù lưới, Tiêu thụ, Hòa lưới, Solar, Lấy lưới, Sản lượng, Tiền tiết kiệm) */
        html[data-vtsolar-theme="dark"] [data-vtsolar-subcard="1"] {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        /* Device Footer Stats ("Sản lượng hôm nay" / "0.00 kWh" & "Tiền tiết kiệm") -> Safe Padding, Zero Clip */
        html[data-vtsolar-theme="dark"] [data-vtsolar-footer-row="1"] {
            gap: 8px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-footer-stat="1"] {
            padding: 9px 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            min-width: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-footer-stat="1"] * {
            box-sizing: border-box !important;
            max-width: 100% !important;
            text-indent: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-footer-label="1"] {
            font-size: 10px !important;
            letter-spacing: -0.2px !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
        }

        /* Device Card Header: Compact Thumbnail + Wrapped Left Status (<=72%) + 21px Right-Aligned "CÔNG SUẤT" */
        html[data-vtsolar-theme="dark"] [data-vtsolar-device-header="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            align-items: flex-start !important;
            justify-content: space-between !important;
            gap: 12px !important;
            width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            border: none !important;
            border-bottom: none !important;
            height: auto !important;
            min-height: 0 !important;
            padding-bottom: 6px !important;
            margin-bottom: 4px !important;
            position: relative !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-device-header="1"]::before,
        html[data-vtsolar-theme="dark"] [data-vtsolar-device-header="1"]::after,
        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"]::before,
        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"]::after,
        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"] *::before,
        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"] *::after {
            content: none !important;
            display: none !important;
            border: none !important;
            background: none !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-header-divider="1"] {
            display: none !important;
            border: none !important;
            height: 0 !important;
            margin: 0 !important;
            padding: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-header-left="1"] {
            display: flex !important;
            align-items: flex-start !important;
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 72% !important;
            padding-right: 12px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            border-bottom: none !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-header-mid="1"] {
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            border-bottom: none !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] {
            max-width: 72% !important;
            padding-right: 12px !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-status-row="1"] {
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
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-header-left="1"] [data-vtsolar-status-row="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-device-header="1"] > [data-vtsolar-header-mid="1"] [data-vtsolar-status-row="1"] {
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-status-row="1"] > * {
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-device-thumb-wrap="1"] {
            width: 36px !important;
            min-width: 36px !important;
            max-width: 36px !important;
            height: 48px !important;
            min-height: 48px !important;
            max-height: 48px !important;
            margin-right: 8px !important;
            flex-shrink: 0 !important;
            display: flex !important;
            align-items: center !important;
            justify-content: center !important;
            overflow: hidden !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-device-thumb="1"] {
            width: 36px !important;
            min-width: 36px !important;
            max-width: 36px !important;
            height: 48px !important;
            min-height: 48px !important;
            max-height: 48px !important;
            margin-right: 8px !important;
            object-fit: contain !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-device-thumb-wrap="1"] [data-vtsolar-device-thumb="1"] {
            margin-right: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-status-pill="1"] {
            background: #25282D !important;
            background-color: #25282D !important;
            background-image: none !important;
            border: 1px solid rgba(255, 107, 0, 0.72) !important;
            border-radius: 9999px !important;
            box-shadow: none !important;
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
            color: #FFB066 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-status-pill="1"] * {
            font-size: 10px !important;
            line-height: 1.2 !important;
            width: auto !important;
            max-width: none !important;
            overflow: visible !important;
            white-space: nowrap !important;
            box-shadow: none !important;
            border: none !important;
            background: transparent !important;
            color: #FFB066 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"] {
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

        html[data-vtsolar-theme="dark"] [data-vtsolar-power-col="1"] * {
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

        html[data-vtsolar-theme="dark"] [data-vtsolar-power-row="1"] {
            display: inline-flex !important;
            align-items: baseline !important;
            justify-content: flex-end !important;
            gap: 2px !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-power-val="1"] {
            font-size: 21px !important;
            line-height: 1.15 !important;
            font-weight: 800 !important;
            text-align: right !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-power-unit="1"] {
            font-size: 13px !important;
            line-height: 1.15 !important;
            font-weight: 700 !important;
            margin-left: 2px !important;
            white-space: nowrap !important;
        }

        /* 3. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Full Unclipped Titles */
        html[data-vtsolar-theme="dark"] [data-vtsolar-top-stat="1"] {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            max-width: 100% !important;
            overflow: visible !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-top-stat-grid="1"] {
            gap: 6px !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-top-stat="1"] * {
            min-width: 0 !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            line-height: 1.24 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-stat-label="1"] {
            font-size: 9.5px !important;
            letter-spacing: -0.35px !important;
            color: #CBD2DC !important;
            white-space: nowrap !important;
            overflow: visible !important;
            text-overflow: clip !important;
            display: block !important;
            max-width: 100% !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(11px, 3vw, 14px) !important;
            font-weight: 700 !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: clip !important;
            max-width: 100% !important;
        }

        /* 4. Volt / Amp Label & Reading Alignment (ĐẦU VÀO PV, PIN LƯU TRỮ, ĐẦU VÀO DC, LƯỚI ĐIỆN) */
        html[data-vtsolar-theme="dark"] [data-vtsolar-va-card="1"] {
            padding: 10px 10px !important;
            box-sizing: border-box !important;
            overflow: visible !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-volt-amp-labels="1"] {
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

        html[data-vtsolar-theme="dark"] [data-vtsolar-va-columns="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: flex-start !important;
            width: 100% !important;
            gap: 6px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-volt-amp-leaf="1"] {
            display: inline-block !important;
            white-space: nowrap !important;
            margin: 0 !important;
            line-height: 1.25 !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-va-row="1"] {
            display: flex !important;
            flex-direction: row !important;
            flex-wrap: nowrap !important;
            justify-content: space-between !important;
            align-items: baseline !important;
            width: 100% !important;
            gap: 4px !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-va-volt="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-va-amp="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-va-value="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-va-combined="1"] {
            font-size: 14.5px !important;
            line-height: 1.25 !important;
            letter-spacing: -0.35px !important;
            white-space: nowrap !important;
            flex-shrink: 0 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-va-volt="1"] {
            margin-right: 4px !important;
        }

        /* 5. Bottom Navigation Bar -> Cement Gray + Energy Orange Top Border */
        html[data-vtsolar-theme="dark"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-theme="dark"] nav[class*="bottom"],
        html[data-vtsolar-theme="dark"] [class*="bottom-nav"],
        html[data-vtsolar-theme="dark"] [class*="bottomNav"],
        html[data-vtsolar-theme="dark"] [class*="tabbar"],
        html[data-vtsolar-theme="dark"] [class*="tab-bar"] {
            background: #2A2D32 !important;
            background-color: #2A2D32 !important;
            background-image: none !important;
            border-top: 1px solid #FF6B00 !important;
            box-shadow: 0 -4px 12px #1a1c20 !important;
        }

        /* Remove redundant square wrapper around center circular "+" button */
        html[data-vtsolar-theme="dark"] [data-vtsolar-fab-wrapper="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            outline: none !important;
        }

        /* 6. Center Circular "+" Button on Bottom Bar */
        html[data-vtsolar-theme="dark"] [data-vtsolar-fab-plus="1"] {
            background: linear-gradient(135deg, #32363D 0%, #26292E 100%) !important;
            background-color: #2E3238 !important;
            border: 1.5px solid #FF6B00 !important;
            border-radius: 9999px !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048, 0 0 12px rgba(255, 107, 0, 0.42) !important;
            color: #FF6B00 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-fab-plus="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #FF7A1A !important;
            stroke: #FF7A1A !important;
        }

        /* 7. Action Buttons ("+ Thêm thiết bị", Green Buttons) */
        html[data-vtsolar-theme="dark"] [data-vtsolar-orange-btn="1"] {
            background: linear-gradient(135deg, rgba(255, 107, 0, 0.22) 0%, #2E3238 100%) !important;
            background-color: #2E3238 !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 7px #1a1c20, -3px -3px 7px #3c4048 !important;
            color: #FFB066 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-orange-btn="1"] svg {
            color: #FF6B00 !important;
            stroke: #FF6B00 !important;
        }

        /* MQ -> VT Badge / Circular Avatar Button (Cam-Xám tối) */
        html[data-vtsolar-theme="dark"] [data-vtsolar-mq-badge="1"] {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 9999px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            color: #FF6B00 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-mq-badge="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #FF6B00 !important;
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
        }

        /* 8. Active Tabs, Selected Icons & Replaced Green Nav Text -> Energy Orange #FF6B00 */
        html[data-vtsolar-theme="dark"] [data-vtsolar-active="1"],
        html[data-vtsolar-theme="dark"] [aria-selected="true"],
        html[data-vtsolar-theme="dark"] [aria-current="page"],
        html[data-vtsolar-theme="dark"] [data-state="active"],
        html[data-vtsolar-theme="dark"] [role="tab"][aria-selected="true"] {
            background: rgba(255, 107, 0, 0.18) !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 12px !important;
            color: #FF8C24 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-active="1"] *,
        html[data-vtsolar-theme="dark"] [data-vtsolar-green-accent="1"],
        html[data-vtsolar-theme="dark"] [data-vtsolar-green-accent="1"] * {
            color: #FF6B00 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-active="1"] svg,
        html[data-vtsolar-theme="dark"] [data-vtsolar-green-accent="1"] svg {
            color: #FF6B00 !important;
            stroke: #FF6B00 !important;
        }

        html[data-vtsolar-theme="dark"] [data-vtsolar-orange-dot="1"] {
            background: #FF6B00 !important;
            background-color: #FF6B00 !important;
            box-shadow: 0 0 6px rgba(255, 107, 0, 0.7) !important;
        }

        /* 9. Inputs & Selects */
        html[data-vtsolar-theme="dark"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-theme="dark"] select,
        html[data-vtsolar-theme="dark"] textarea {
            background-color: #25282D !important;
            border: 1px solid rgba(255, 107, 0, 0.75) !important;
            border-radius: 12px !important;
            box-shadow: inset 2px 2px 5px #18191C, inset -2px -2px 5px #3A3D42 !important;
        }

        /* Preserve Canvas / Chart visuals cleanly */
        html[data-vtsolar-theme="dark"] canvas,
        html[data-vtsolar-theme="dark"] svg,
        html[data-vtsolar-theme="dark"] svg * {
            box-shadow: none !important;
        }

        /* 10. Ultra-Slim Semi-Transparent Orange Scrollbars */
        html[data-vtsolar-theme="dark"] ::-webkit-scrollbar,
        html[data-vtsolar-theme="dark"] *::-webkit-scrollbar {
            width: 2px !important;
            height: 2px !important;
        }
        html[data-vtsolar-theme="dark"] ::-webkit-scrollbar-track,
        html[data-vtsolar-theme="dark"] *::-webkit-scrollbar-track {
            background: transparent !important;
        }
        html[data-vtsolar-theme="dark"] ::-webkit-scrollbar-thumb,
        html[data-vtsolar-theme="dark"] *::-webkit-scrollbar-thumb {
            background: rgba(255, 107, 0, 0.5) !important;
            border-radius: 2px !important;
        }
        html[data-vtsolar-theme="dark"] * {
            scrollbar-width: thin;
            scrollbar-color: rgba(255, 107, 0, 0.5) transparent;
        }
    """.trimIndent()

    val LIGHT_NEUMORPHISM_CSS: String = """
        /* 1. Main Page & Outer Containers -> Modern Light Gray #E0E5EC, High-Contrast Charcoal Text */
        html[data-vtsolar-theme="light"] {
            zoom: 0.92 !important;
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

        /* Device Card Header: Compact Thumbnail + Wrapped Left Status (<=72%) + 21px Right-Aligned "CÔNG SUẤT" */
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
            border-bottom: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-header-mid="1"] {
            min-width: 0 !important;
            flex: 1 1 0% !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            overflow: visible !important;
            border-bottom: none !important;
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
            width: 36px !important;
            min-width: 36px !important;
            max-width: 36px !important;
            height: 48px !important;
            min-height: 48px !important;
            max-height: 48px !important;
            margin-right: 8px !important;
            flex-shrink: 0 !important;
            display: flex !important;
            align-items: center !important;
            justify-content: center !important;
            overflow: hidden !important;
            border: none !important;
            box-shadow: none !important;
            background: transparent !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-thumb="1"] {
            width: 36px !important;
            min-width: 36px !important;
            max-width: 36px !important;
            height: 48px !important;
            min-height: 48px !important;
            max-height: 48px !important;
            margin-right: 8px !important;
            object-fit: contain !important;
            flex-shrink: 0 !important;
            box-shadow: none !important;
        }

        html[data-vtsolar-theme="light"] [data-vtsolar-device-thumb-wrap="1"] [data-vtsolar-device-thumb="1"] {
            margin-right: 0 !important;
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

        /* 6. Bottom Navigation Bar -> Borderless Elevated #E0E5EC */
        html[data-vtsolar-theme="light"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-theme="light"] nav[class*="bottom"],
        html[data-vtsolar-theme="light"] [class*="bottom-nav"],
        html[data-vtsolar-theme="light"] [class*="bottomNav"],
        html[data-vtsolar-theme="light"] [class*="tabbar"],
        html[data-vtsolar-theme="light"] [class*="tab-bar"] {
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
     * Lightweight style kept active across all modes (including "Web gốc") so the replaced "VT"
     * badge text stays crisp and bold without modifying the original button background or colors.
     */
    val VT_BRAND_BADGE_CSS: String = """
        [data-vtsolar-vt-brand="1"],
        [data-vtsolar-vt-brand="1"] * {
            font-weight: 800 !important;
            letter-spacing: 0.4px !important;
            -webkit-font-smoothing: antialiased !important;
        }
    """.trimIndent()
}

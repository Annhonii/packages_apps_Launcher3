#!/usr/bin/env python3
"""
Generates com.android.launcher3.Flags (and FeatureFlags) from aconfig/*.aconfig files,
plus ensures every Flags.<method>() referenced in Java/Kotlin source files exists.
"""
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "standalone" / "generated-flags" / "com" / "android" / "launcher3"
OUT_DIR.mkdir(parents=True, exist_ok=True)


def snake_to_camel(name: str) -> str:
    parts = name.split("_")
    return parts[0] + "".join(p.capitalize() for p in parts[1:])


# Flags that should default to true for standalone launcher features/polish
DEFAULT_TRUE_FLAGS = {
    "enable_responsive_workspace",
    "enable_twoline_allapps",
    "enable_twoline_toggle",
    "enable_grid_migration_fix",
    "enable_home_transition_listener",
    "enable_launcher_icon_shapes",
    "enable_launcher_br_metrics_fixed",
    "enable_widget_picker_refactoring",
    "enable_categorized_widget_suggestions",
    "enable_add_app_widget_via_config_activity_v2",
    "enable_focus_outline",
    "enable_smartspace_removal_toggle",
    "enable_workspace_inflation",
    "enable_fallback_overview_in_window",
    "enable_icon_cache_refactor",
    "use_new_icon_for_archived_apps",
    "enable_tier_specific_deep_shortcuts",
}

# Flags that must stay false on standalone non-system installs
DEFAULT_FALSE_FLAGS = {
    "condo_planner",
    "msdl_feedback",
    "enable_private_space",
    "enable_private_space_install_shortcut",
    "enable_support_for_archiving",
    "enable_launcher_visual_refresh",
    "enable_taskbar_pinning",
    "enable_taskbar_no_recreate",
    "enable_transient_taskbar",
    "enable_desktop_windowing_mode",
    "enable_homescreen_files",
    "enable_generated_previews",
    "enable_predictive_back_gesture",
    "enable_all_apps_button_in_hotseat",
    "enable_overview_icon_menu",
    "enable_overview_command_helper_timeout",
    "enable_refactor_task_thumbnail",
    "enable_refactor_task_content_view",
    "enable_refactor_digital_wellbeing_toast",
    "enable_compose_for_options_popup_menu_dialog",
}


def parse_aconfig_files():
    flags = set()
    aconfig_dir = ROOT / "aconfig"
    if not aconfig_dir.exists():
        return flags
    for path in sorted(aconfig_dir.glob("**/*.aconfig")):
        text = path.read_text(encoding="utf-8")
        # Extract flag blocks
        for m in re.finditer(r'flag\s*\{([^}]*)\}', text, re.DOTALL):
            block = m.group(1)
            nm = re.search(r'name:\s*"([^"]+)"', block)
            if nm:
                flags.add(nm.group(1))
    return flags


def scan_source_references():
    refs = set()
    scan_dirs = [
        ROOT / "src",
        ROOT / "src_no_quickstep",
        ROOT / "src_plugins",
        ROOT / "shared",
        ROOT / "modules" / "concurrent" / "src",
        ROOT / "modules" / "widgetpicker" / "src",
        ROOT / "standalone" / "sysui-libs",
    ]
    pat = re.compile(r'\bFlags\.([a-zA-Z0-9_]+)\s*\(\s*\)')
    pat_static = re.compile(r'import\s+static\s+com\.android\.launcher3\.Flags\.([a-zA-Z0-9_]+)\s*;')
    for d in scan_dirs:
        if not d.exists():
            continue
        for ext in ("*.java", "*.kt"):
            for p in d.rglob(ext):
                try:
                    content = p.read_text(encoding="utf-8", errors="ignore")
                except Exception:
                    continue
                for m in pat.finditer(content):
                    refs.add(m.group(1))
                for m in pat_static.finditer(content):
                    refs.add(m.group(1))
    return refs


def main():
    aconfig_flags = parse_aconfig_files()
    method_map = {}  # camelName -> (snakeName, defaultValue)

    for snake in sorted(aconfig_flags):
        camel = snake_to_camel(snake)
        if snake in DEFAULT_TRUE_FLAGS:
            val = True
        elif snake in DEFAULT_FALSE_FLAGS:
            val = False
        else:
            val = False
        method_map[camel] = (snake, val)

    # Ensure every referenced method exists in Flags.java (skip methods only belonging to other Flags classes)
    other_flags = {
        "workspaceItemsLabelHidden",
        "enableRecentsInTaskbar",
        "enableBubbleBar",
        "enableBubbleBarOnPhones",
        "enable2x1Split",
        "enableNonDefaultDisplaySplitBugfix",
        "enableMovingContentIntoPrivateSpace",
        "enableTrashAndRestoreByFilePathApi",
        "enableCreateAnyBubble",
    }
    refs = scan_source_references()
    for ref in sorted(refs):
        if ref in other_flags:
            continue
        if ref not in method_map:
            method_map[ref] = (ref, False)

    lines = [
        "package com.android.launcher3;",
        "",
        "/**",
        " * Generated standalone compatibility Flags class for Launcher3.",
        " * Generated from aconfig/*.aconfig by standalone/generate_flags.py.",
        " */",
        "public final class Flags {",
        "    private Flags() {}",
        "",
    ]

    for camel in sorted(method_map.keys()):
        snake, val = method_map[camel]
        lines.append(f"    public static final String FLAG_{snake.upper()} = \"com.android.launcher3.{snake}\";")
    lines.append("")
    for camel in sorted(method_map.keys()):
        _, val = method_map[camel]
        v = "true" if val else "false"
        lines.append(f"    public static boolean {camel}() {{ return {v}; }}")
    lines.append("}")
    lines.append("")

    flags_file = OUT_DIR / "Flags.java"
    flags_file.write_text("\n".join(lines), encoding="utf-8")
    print(f"Generated {flags_file} with {len(method_map)} flags.")


if __name__ == "__main__":
    main()

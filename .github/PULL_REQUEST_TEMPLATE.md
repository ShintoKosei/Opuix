## Summary / 变更摘要

<!-- Describe what this PR changes and why. / 请简述本次变更的内容与背景。 -->

## Affected Areas / 涉及模块

- [ ] Library (`opuix/**`)
- [ ] Gallery (`gallery/**`)
- [ ] Docs (`docs/**`, `*.md`)
- [ ] Tooling (`tools/**`)
- [ ] CI / Gradle (`.github/**`, `gradle/**`)

## Targets Verified / 已验证目标

- [ ] Android (`:gallery:assembleDebug`)
- [ ] Desktop JVM (`:opuix:desktopTest`, `:gallery:compileKotlinDesktop`)
- [ ] WebAssembly (`:gallery:wasmJsBrowserDistribution`)

## Self-Check / 自检清单

- [ ] Zero `androidx.compose.material` / `material3` imports
- [ ] `python tools/build_fonts.py --verify-only` passes (`<= 1,100 KB`, `100%` `.kt` CJK coverage)
- [ ] `docs` builds cleanly (`bun run docs:build`) if touched

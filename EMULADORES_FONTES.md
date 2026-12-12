# Codigos fontes dos emuladores — Revolution Arcade

## Onde mora o codigo fonte de cada emulador

| Emulador | Console | Repositorio oficial | Licenca | Papel no Revolution Arcade |
|---|---|---|---|---|
| PPSSPP | PSP | github.com/hrydgard/ppsspp | GPL-2.0 | Emulador PSP (versao 2.0 ou superior; forks aceitos pela deteccao) |
| Drivers GPU | - | releases do WinlatorMali (Turnip p/ Adreno, stack Mali p/ MediaTek) | GPL | Empacotados no auto-download do motor embutido |
| Vita3K | PS Vita | github.com/Vita3K/Vita3K | GPL-2.0 | Emulador Vita (avulso pre-configurado) |
| Fractal | Wii U | fork Android do Cemu (link a confirmar na proxima sessao) | GPL-2.0 | Emulador Wii U priorizado |
| Eden | Switch | git.eden-emu.dev | GPL-3.0 | Emulador Switch padrao (Sudachi/Citron/Yuzu forks no radar) |
| Xenolith | Xbox 360 | (novo; acompanhar release) | - | Prioridade Xbox 360 |
| XenDroid Plus | Xbox 360 | fork Xenia Android | GPL | Fallback Xbox 360 |
| AetherSX2 | PS2 | fork NetherSX2 | GPL | PS2 |
| RPCS3 | PS3 | github.com/RPCS3/rpcs3 | GPL-2.0 | PS3 |
| GameHub Lite | Windows | github.com/Producdevity/gamehub-lite | (GPL) | Motor Windows (futuro embutido) |
| WinlatorMali Bionic | Windows | github.com/GunaCharanTeja/WinlatorMali | GPL | Referencia de renderizacao EGL/DXML para Mali |
| tkashkin GameHub | PC/Linux | github.com/tkashkin/gamehub | GPL-3.0 | Base da versao PC (Steam Deck) |

## O que e "ajustar para funcionar no Revolution Arcade" (por camada)

### Camada 1 — pre-configuracao (sem alterar o codigo do emulador)
- APK pronto + rotas de deteccao automatica no FrontendActivity (ja feito)
- Configs de fabrica por emulador: fullscreen, controles, shaders, auto-load
  state (Press Start), desempenho por GPU (Mali/Adreno)
- Isso ja da o funcionamento completo: ROMS/<sistema>/ -> roda -> abre direto

### Camada 2 — patches proprios (fork leve de cada emulador)
- Branding REVOLUTION ARCADE, defaults pre-trocados no codigo fonte,
  protocolo de shortcut/abertura direta igual ao do GameHub
- Cada emulador = um fork proprio + patch de config. CI separado por emulador.

### Camada 3 — embutir no APK (motor unico)
- Somente para o motor Windows (GameHub Lite) na Etapa 2 (modulo
  gamehub-embedded/ARCHITECTURE.md). Os consoles ficam como emuladores
  avulso pre-configurados (padrao RetroArch/avulso, instalacao guiada).

## Ordem de trabalho
1. PPSSPP e Vita3K: pre-configs + auto-load state (Press Start)
2. Fractal (Wii U): confirmar repo + pre-config
3. Eden/Switch: pre-config
4. Patches proprios (camada 2) por emulador
5. Motor Windows embutido (Etapa 2)

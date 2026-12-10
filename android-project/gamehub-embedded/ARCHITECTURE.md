# GameHub Embutido — Revolution Arcade Windows Engine

## Objetivo
Motor Windows unico dentro do APK do Revolution Arcade, baseado no
GameHub Lite (open-source, Producdevity). Sem apps avulsos: o usuario
coloca TeknoParrot/MUGEN/jogo de PC em ROMS/<sistema>/ e abre direto.

## Arquitetura de port (GameHub Lite -> modulo interno)

1. **Modulo nativo (NDK)**
   - \`app/src/main/cpp/gamehub/\`: Wine + Box64 + containers
     (port de \`gamehub-lite/extension\` e \`patches\`)
   - Renderizacao: Vulkan/EGL nativo (mesma base do WinlatorMali Bionic
     EGL.cpp, licenca GPL compativel)
   - Detecao de GPU: Mali -> EGL/DXML; Adreno -> Vulkan/Turnip

2. **Servico Android**
   - \`GameHubEngineService\`: gerencia containers, shortcuts e ciclo de vida
   - Container FS: imagem base Windows em
     \`Android/data/com.edsonmfernando.advancemame/files/gamehub/\`

3. **Integracao com o front-end (ja pronta)**
   - \`gamehubPackage()\` prioriza o motor embutido (pacote proprio),
     depois forks instalados
   - \`launchWinlatorCombo()\` abre o jogo pelo shortcut do motor interno
   - Rotas: pc, windows, winlator(pasta), mugen, teknoparrot, taitotypex,
     lindbergh, nesica, coinops, dos, pcdos, model3, pinball, xbox, xbla, xbox360

4. **TeknoParrot embutido**
   - Perfis da biblioteca completa em assets/teknoparrot/profiles
   - Jogo em ROMS/teknoparrot/ -> perfil correto aplicado automaticamente

## Etapas
- [x] Rotas e deteccao apontando para GameHub (build #147)
- [ ] Clonar gamehub-lite como submodulos/patch
- [ ] Port do container manager para o pacote do Revolution Arcade
- [ ] Build nativo no CI (gradle + NDK, ~30-60 min)
- [ ] Perfis TeknoParrot em assets
- [ ] Testes por GPU (Mali, Adreno, PowerVR)

## Licencas
- GameHub Lite: verificar licenca no repo (base Xiaoji fechada; usar
  apenas as partes open-source do fork Producdevity)
- Wine: LGPL | Box64: MIT | WinlatorMali: GPL

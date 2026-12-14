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

## Auto-download de drivers e container (primeira execucao)
O motor embutido baixa sozinho o que precisa para funcionar, do site oficial:
- **Drivers de GPU** (Turnip/Adreno, Mali/DXML): baixados do repositorio
  oficial do GameHub (gamehub.xiaoji.com) conforme a GPU detectada
- **Container base (imagem Windows/Wine + Box64)**: baixado do site oficial
  na primeira execucao, salvo em
  Android/data/com.edsonmfernando.advancemame/files/gamehub/
- **Perfis TeknoParrot**: atualizacoes de perfil baixadas do repositorio
  oficial do TeknoParrot
- Fluxo: detecta GPU -> escolhe driver -> baixa -> instala -> pronto
  (sem o usuario escolher nada; so uma barra de progresso)
- Cache/offline: se o aparelho ja baixou, nao baixa de novo
- Fallback: se o download falhar, o app orienta (e aceita APK/zip colocado
  manualmente em EMULADORES/gamehub/)

## Visual e temas: 100% Revolution Arcade
O motor embutido NAO usa a interface/temas do GameHub oficial:
- **Interface**: inexistente — o motor roda por tras; o usuario so ve o
  Revolution Arcade (roda, MULTIJOGOS, temas)
- **Temas**: os temas sao os da galeria do Revolution Arcade (fontes
  enviadas pelo usuario, previa + troca em tempo real) e valem para tudo,
  incluindo a tela de carregamento dos jogos de Windows
- **Auto-download**: apenas drivers, container (Wine/Box64) e perfis
  TeknoParrot; nada de interface/tema de terceiros
- **Identidade**: marca REVOLUTION ARCADE em tudo (splash, loading, menus)

## Mesclagem WinlatorMali -> motor GameHub (decisao do projeto)
O Winlator NAO e um produto do Revolution Arcade (foi removido como app/motor),
mas seus modulos de RENDERIZACAO de codigo aberto sao mesclados no motor
GameHub embutido, para cobrir Mali/MediaTek e processadores fracos e potentes:
- **Módulos mesclados do WinlatorMali Bionic (GunaCharanTeja, GPL)**:
  renderizador EGL nativo (renderer/egl.cpp), DXML (traducao grafica acelerada
  para Mali), camadas BCn e sincronizacao por fences
- **Módulos mesclados do Winlator padrao (GPL)**: Box64 e tuning de Wine
  (os mesmos componentes que o GameHub Lite usa; aproveitamos patches de
  performance por processador)
- **Resultado**: um motor Windows unico (base GameHub Lite + renderizacao
  WinlatorMali) que cobre Mali, Adreno, PowerVR, Exynos, fracos e potentes
- **Licenca**: GPL -> o Revolution Arcade distribuido segue open-source,
  com creditos a GunaCharanTeja/WinlatorMali, Producdevity/GameHub Lite,
  Wine e Box64 no ABOUT

## DECISAO 2026-12: GameNative e o motor PC principal
- Base do motor embutido: **GameNative** (github.com/utkarshdalal/GameNative,
  open-source, 12.4k stars, v1.4.2+; Steam/Epic/GOG/Amazon integrados;
  leve e performatico ate em GPU Mali)
- **GameHub e Winlator deixam de ser motores** do Revolution Arcade
- **Mesclagem no GameNative** (todos open-source/GPL):
  * Drivers de GPU do GameHub/Winlator: Turnip (Adreno) e stack Mali/DXML
    (WinlatorMali Bionic) -> entram no auto-download do motor
  * Componentes uteis do Winlator: Box64/tuning, renderizador EGL nativo
    (para Mali e chips fracos)
  * Componentes uteis do GameHub: containers e perfis TecnoParrot
- **Deteccao**: PC/Windows -> GameNative (1), GameHub (2, fallback),
  Peanut (nativo, jogos cobertos), motor embutido (Etapa 2)
- **Vision norte (video "roda de tudo")**: Revolution Arcade = um app so,
  roda de tudo, mais evoluido: arcade completo (MAME/HBMAME/TecnoParrot),
  Xbox/Xbox360, temas em tempo real, snapshots em video, ON/OFF de pastas,
  abertura direta, fontes abertos.

## ATUALIZACAO 2026-12 (decisao final do dono): GameHub e o motor PC
Teste pratico do dono: GameNative e Winlator sao muito dificeis de
configurar ("da muita dor de cabeca"); GameHub e muito mais facil.
- **Motor PC principal: GameHub** (facil de configurar, funciona de verdade)
- **GameNative**: fallback/opcao (se instalado, o front-end detecta)
- **Winlator**: FORA (nem produto nem base)
- **Motor embutido (Etapa 2)**: base **GameHub Lite**, com a facilidade de
  configuracao que o dono aprovou (configuracao rapida em jogo, controle
  virtual editavel) + drivers Mali/Turnip do WinlatorMali no auto-download
- Regra de projeto: facilidade de configuracao vence performance bruta —
  o emulador que o dono consegue configurar sozinho e o emulador certo

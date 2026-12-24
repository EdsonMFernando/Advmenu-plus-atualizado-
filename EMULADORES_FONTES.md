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

## Cenario 2026 — emuladores consolidados (integrados a deteccao automatica)

| Emulador | Console | Papel | Prioridade na deteccao |
|---|---|---|---|
| ARMSX2 | PS2 | Sucessor do AetherSX2 (parado 2023) | 1 (AetherSX2/NetherSX2 fallback) |
| ARMSX3 | PS3 | Base RPCS3 nativo Android, updates semanais, multiplayer online e menu nativo | 1 (RPCS3 fallback) |
| Xenolith / XenDroid | Xbox 360 | Base Xenia Edge; principal opcao ativa | 1 / 2 |
| hakuX | Xbox classico | Sucessor do X1 BOX, sem BIOS externa na 1.0 | 1 (motor Windows fallback) |
| GameNative | PC/Windows | Alternativa open-source leve consolidada | detectado junto do GameHub |
| Strato Mali | Switch | Variante para GPUs Mali (driver PanVK) | 2 (Eden 1) |
| Azahar | 3DS | Unifica os forks do Citra | 1 (Lime3DS/Mandarine fallback) |
| Eden | Switch | Sucessor do Yuzu, grandes otimizacoes 2026 | 1 |
| PPSSPP 2.0+ | PSP | Versao de referencia | 1 |

## Compatibilidade por processador (2026)
- Snapdragon/Adreno: Turnip; roda tudo (8 Gen 2+ para os pesados)
- MediaTek/Exynos/Tensor (Mali/Immortalis): MaliSX2 (corrige falhas graficas
  historicas); ARMSX2, ARMSX3, Dolphin, hakuX, Strato Mali (PanVK), GameHub
- Chips antigos/entrada: RetroArch (8/16-bit), DuckStation (PS1),
  PPSSPP (PSP), M64Plus FZ (N64)
- Drivers Turnip + Mali (do WinlatorMali) entram no auto-download do motor

## Stack de preferencia do dono do projeto (por console)
Usado para definir as prioridades de deteccao automatica e as pre-configs:
- SNES: Snes9x Plus (explusalpha) | DS: MelonDS Android 2.0.1+
- 3DS: Citra MMJ (weihuoya) primeiro, Azahar depois
- N64: M64Plus FZ Pro | GameCube/Wii: Dolphin (2606a+)
- Wii U: Cemu custom (SapphireRhodonite 0.0.3+) primeiro, Fractal depois
- Switch: Eden 0.2.1+ estavel primeiro, Citron custom para jogos antigos
- PS1: DuckStation | PS2: NetherSX2 2.1 primeiro, ARMSX2 logo depois
- Dreamcast: Flycast 2.7 e/ou Redream | Saturn: Yabasanshiro 2 Pro
- Sega System 3: Super3 | PSP: PPSSPP Gold 2.0+
- PS Vita: Vita3K (forks Plus aceitos) | Xbox OG: hakuX
- Xbox 360: Xenolith / XenDroid / XenDroid Plus (aX360e descontinuado)
- Pre-configs de fabrica vao seguir este stack (shaders, fullscreen,
  auto-load state) por emulador.

## Requisito: controle virtual editavel (o unico recurso herdado do GameHub)
O dono do projeto conseguiu criar/editar controle virtual no GameHub, mas NAO
no GameNative. Decisao: o Revolution Arcade entrega o proprio controle
virtual editavel, como overlay do front-end (nao depende do emulador):
- **Editor estilo GameHub**: arrastar, redimensionar e editar cada botao/
  analgico/D-pad em tempo real, salvar varios layouts
- **Overlay do Revolution Arcade**: aparece por cima de qualquer emulador
  (GameNative, GameHub, RetroArch, avulso) — um editor so para tudo
- Layouts salvos por sistema (e global), na pasta layout/ (ja criada)
- Semi-transparente, multitouch, com opcoes de tamanho/opacidade
- Prioridade nas pre-configs da Etapa 1 (junto do RetroArch)

## Layout padrao de fliperama arcade (criado pelo dono no GameHub)
O controle virtual padrao do Revolution Arcade nasce com este layout
(estilo arcade/luta, criado e testado pelo dono no GameHub):
- **Lado esquerdo**: analógico 1 (manche) + D-pad
- **Lado direito, 6 botoes estilo arcade (2x3)**:
  soco fraco / soco medio / soco forte
  chute fraco / chute medio / chute forte
- **Ombros**: LB e LT (e RB/RT espelhados), incluindo analógico 2 (manche 2)
- **Centro**: START e SELECT (posicao de fliperama arcade)
- Multitouch (permite combinacoes de soco+chute), semi-transparente
- Editor: arrastar/redimensionar/editar em tempo real (estilo GameHub),
  layouts salvos por sistema na pasta layout/
- Este layout sai de fabrica para sistemas de luta/arcade (MAME, HBMAME,
  CPS-1/2/3, Neo Geo, Type X, Nesica); consoles recebem layout de gamepad
  classico (A/B/X/Y) editavel pelo mesmo editor

## Controle fisico de referencia: Arcade Fighter Stick (DIY/joystick arcade)
Imagem enviada pelo dono: stick com bola (bat top), 6 botoes de frente
2x3 (X/A verdes+vermelhos, Y/B azul+amarelo, Z-L1/C-R1 pretos) e
SELECT + START no topo.
- **Mapeamento fisico de fabrica** (joystick USB Zero Delay/JAMMA e
  Bluetooth): stick -> direcionais; 6 botoes -> MAME layout padrao
  (luzes de teste: A/B/C = socos, X/Y/Z = chutes, equivalente ao
  layout virtual de fliperama ja definido)
- START/SELECT fisicos -> Start/Select/Insert Coin do MAME
- Suporte simultaneo: joystick fisico + controle virtual (overlay)
  + gamepad Bluetooth, tudo mapeado na mesma camada de input
- O layout virtual de fliperama (soco/chute fraco-medio-forte) espelha
  exatamente a disposicao fisica desse stick — quem aprende em um,
  joga no outro

## Mapeamento fisico de referencia (arcade fighter stick — foto do dono)
Referencia de mapeamento para TODOS os jogos e emuladores (controle fisico
e controle virtual):
- **Joystick** (manche) -> direcionais (MAME/arcade usa so o stick)
- **6 botoes estilo arcade em 2 fileiras**:
  fileira de baixo: A (vermelho), B (amarelo), C/R1 (preto)
  fileira de cima: X (verde), Y (azul), Z/L1 (preto)
- **SELECT e START no topo centro**
- Mapeamento em emuladores:
  * Arcade (MAME/HBMAME): joystick + 6 botoes (soco/chute fraco-medio-forte
    nos 6 botoes; Start/Select = coin/start)
  * Mega Drive: A/B/C + X/Y/Z (mapeamento identico, 1:1)
  * Neo Geo: A/B/C/D nos 6 botoes arcade
  * CPS-1/2/3 (Street Fighter etc.): 6 botoes de luta 1:1
  * SNES/PSX/gamepads: A/B/X/Y e quadrado/triangulo/circulo/cruz seguindo
    a mesma disposicao fisica
- O layout virtual de fabrica (soco/chute fraco-medio-forte, manche 2,
  start/select) segue esta mesma fisica, para transicao sem re-aprender

## Regra universal de controle (RetroArch + emuladores avulso)
Em TODOS os jogos dos emuladores (RetroArch e avulso), o controle segue o
padrao arcade de 6 + 2:
- **6 botoes estilo arcade** (2 fileiras): A/B/C + X/Y/Z — no mapeamento
  fisico do fighter stick; no virtual, soco/chute fraco-medio-forte
- **+ 2 botoes dedicados**: 1 START e 1 SELECT (SELECT funciona como COIN
  nos jogos de arcade MAME/HBMAME/FBNeo)
- Aplicado de fabrica nas pre-configs: RetroArch (cores RetroPad B/A/Y/X
  mapeados para o padrao arcade + L1/R1) e cada emulador avulso
- Gamepads fisicos (USB/Bluetooth/Zero Delay) sao mapeados 1:1 nessa
  disposicao; controle virtual do front-end usa a mesma fisica
- Console de menos botoes (SNES, NES, Mega Drive): os 6 fisicos existem,
  o jogo usa quantos precisar; nada fica sem botao

## Configuracao rapida estilo GameHub (durante o jogo)
O dono confirmou: chamar a funcao de CONFIGURACAO RAPIDA do jeito facil
estilo GameHub funciona maravilhosamente bem dentro do GameNative.
- A configuracao rapida fica DISPONIVEL EM JOGO (menu de bolso), com o
  visual/facilidade do GameHub:
  * ajustes de video (fullscreen, filtro, resolucao)
  * ajustes de controle (layout do controle virtual, opacidade)
  * audio, desempenho e velocidade
- Chamada por botao dedicado no overlay do Revolution Arcade (ou gesto),
  valida para GameNative, GameHub e emuladores compativeis
- Entra junto do editor de controle virtual (etapa RetroArch pre-config)

## ALVO FINAL (decisao do dono, 14/12/2026)
- **Prazo total: 2 meses** para o Revolution Arcade completo
- **Padrao de qualidade: sem bugs, sem travamentos, sem lag, sem gambiarra**
- **Referencia visual/comportamental**: sistema "roda de tudo" do video
  (ADEUS VARIOS EMULADORES) — copia fiel na fluidez e facilidade, porem
  MAIS COMPLETO: arcade fisico (MAME/HBMAME/TecnoParrot), Xbox/Xbox360,
  roda de wheels estilo fliperama com MULTIJOGOS, temas em tempo real,
  snapshots em video, motor Windows embutido, fontes abertos
- Cada etapa entra SO quando estiver estavel (sem "provisorio" acumulado):
  antes de marcar como pronto, testar abertura direta, snapshot, controle
  e volta ao front-end
- Entregas parciais continuam (APK estavel a cada build), mas a etiqueta
  de "pronto" so vale com o padrao acima

## PS3 e PS4 em Mali — confirmado (varredura 14/12/2026)
- **ARMSX3 1.8/1.8.2** (11/12/2026): suporte oficial ao **driver MaliSX2**
  (Vulkan da bmdhacks para GPUs Arm Mali). MaliSX2 0.7.0 sai junto, com
  compatibilidade ARMSX3, LSFG e correcao de vazamento de memoria (tela
  preta em sessoes longas de PS3). Cobre Mali-G31 a G720 (inclui G57/G68/
  G610/G615/G715 — o Dimensity do Edge 40 Neo tem G615!)
  * O driver aparece em primeiro na lista de drivers e instala pelo proprio
    app; shaders nativos 16-bit e blending no tile
  * ARMSX3 1.8.2 ainda roda **Namco System 357/369** (Tekken 6, Tekken Tag 2,
    Gundam Extreme Vs, Taiko no Tatsujin) de romsets cAm — arcade PS3-based!
- **PS4**: ShadPS4 portado para Android (APK; Bloodborne rodando) e fork
  **BachataS4 0.2.2** ativo — o Revolution Arcade ja detecta ambos
- **Acao no projeto**:
  * Auto-download de drivers: MaliSX2 0.7.0+ entra para GPUs Mali
    (junto de Turnip p/ Adreno e stack Mali do WinlatorMali)
  * PS3: ARMSX3 continua o principal (1.8.2+); arcade Namco 357/369 entra
    no catalogo arcade
  * PS4: BachataS4/ShadPS4 seguem detectados; pre-config na etapa 1

## Referencia de front-end: ES-DE (EmulationStation Desktop Edition)
Ultima versao estavel: **3.5.0** (30/09/2026); 3.5.1 em desenvolvimento.
O ES-DE e outro front-end multi-emulador (desktop/Android) — o Revolution
Arcade NAO o substitui, mas serve de referencia de UX:
- **Tela dupla no Android**: escolher em qual tela abrir cada jogo/sistema
  (por sistema e por jogo) — util para aparelhos com segunda tela
- **Navegacao sem travadas**: eventos de navegacao non-blocking (menos
  stutter ao navegar sistemas e listas) — principio que o zero-loading do
  Revolution Arcade ja segue
- Suporte amplo a emuladores standalone (mesma filosofia de deteccao do
  nosso front-end)
- Aplicavel: preferencia de tela por sistema/jogo entra como opcao no
  ON/OFF se o aparelho for dual-screen

## Varredura Mali/ecossistema (14/12/2026 — sites BR e internacionais)
- **MaliSX2 0.7.1** (14/12/2026, bmdhacks): driver Vulkan para Mali em
  Android/Linux, carregado por emuladores que aceitam drivers custom:
  **ARMSX2 (PS2), ARMSX3 (PS3), Dolphin (GC/Wii), Eden (Switch), hakuX
  (Xbox) e Vita3K-Plus (Vita)** — roda em mais kernels Android, indexa
  draws do ARMSX2 em uma chamada e vem com profile de velocidade novo
  * Cobertura: Mali-G31, G51, G52, G57, G610, G615/G68, G715, G720
- **Revolution Arcade acompanha**: MaliSX2 no auto-download para TODAS
  as GPUs Mali (G31+); emuladores acima aceitam o driver no proprio app
- **Contexto 2026 (Android Authority, 29/11/2026)**: 2026 foi o ano mais
  movimentado da emulacao Android (original Xbox, PS2, PS3 e PC);
  IA acelerou projetos bons, mas tambem gerou apps apressados — o
  Revolution Arcade so adota emuladores com comunidade e releases ativas
- Fontes de acompanhamento continuo: EmuTalk (releases semanais),
  Android Authority, TudoCelular, Mobile Gamer, Autoridade Tech,
  VideoCardz, GitHub/gitlab dos projetos
- Regra: toda varredura futura (a cada status) confere versoes novas dos
  emuladores do stack e novos drivers Mali antes das etapas seguintes

## Suporte multi-GPU (regra do dono: nao so Mali)
O Revolution Arcade tem que funcionar em TODOS os processadores Android:
- **MediaTek Dimensity/Helio (GPU Mali)**: MaliSX2 0.7.1+ (auto-download,
  G31 a G720), stack Mali/DXML do WinlatorMali para o motor PC
- **Snapdragon (GPU Adreno)**: driver Turnip (auto-download) + perfil
  de desempenho Adreno por emulador
- **Samsung Exynos (GPU Xclipse/AMD RDNA2 ou Mali)**: perfil Xclipse
  (driver Turnip funciona em Xclipse em varios casos) + MaliSX2 quando Mali
- **Google Tensor (GPU Mali)**: MaliSX2 (G715/G720)
- **PowerVR (MediaTek antigos)**: perfil de compatibilidade (GameNative
  esta preparando fixes para PowerVR/Xclipse)
- **Kirin (Huawei, Mali)**: MaliSX2 quando o Android permitir
- Regra de projeto: cada pre-config de emulador escolhe automaticamente o
  driver/perfil pela GPU detectada (Mali -> MaliSX2, Adreno -> Turnip,
  Xclipse -> Turnip quando aplicavel), sem configuracao manual
- Testes de desempenho (etapa 7 e release): validar em Mali G615 e em
  Adreno antes de marcar "pronto"

## Consoles portateis / handhelds (decisao do dono)
O Revolution Arcade roda em portateis Android e considera-os publico-alvo
de primeira classe (nao so celulares):
- **Android handhelds**: AYN Odin 2/Portal, Anbernic RG556/RG55X/RG Cube/
  RG406, Retroid Pocket 4/5, AYANEO Pocket (Air/Air Pro/S2), Miyoo, TrimUI,
  Legion Go (modo Android quando aplicavel) e similares
  * Perfis padrao: controle fisico integrado mapeado 1:1 (padrao arcade
    6+2), orientacao horizontal, o controle virtual fica OCULTO quando o
    aparelho tem gamepad fisico (opcional ligar no editor)
  * Ajuste automatico de resolucao/DPI da roda para telas 16:9/4:3/1:1
- **PC handhelds** (Steam Deck, ROG Ally, Legion Go, MSI Claw):
  o Revolution Arcade roda em modo desktop/PC (front-end roda em Linux/
  Windows via emulacao de ambiente), com as mesmas rodas de arcade;
  no Steam Deck o caminho natural e a build Linux do front-end
- Deteccao automatica: gamepad fisico presente -> overlay de controle
  virtual desligado por padrao; sem gamepad -> overlay ligado

## UNIVERSALIDADE (regra do dono): todo aparelho Android
O Revolution Arcade tem que funcionar em TODOS os dispositivos Android,
nao apenas nos fortes:
- Celulares (Samsung, Motorola, Xiaomi, etc.) — topo e intermediarios
- Handhelds Android (Odin, Anbernic, Retroid, TrimUI, AYANEO, Miyoo...)
- TVs e TV Box (Fire TV Stick, Mi Box, Box Android TV) — perfil 10 pes,
  navegacao 100% por controle/controle remoto, sem toque necessario
- Projetores Android
- Tablets
- Automotivos Android (multimedia)
- Requisitos minimos alvo: Android 7+ , 2 GB RAM (modo leve desliga
  snapshots em video e efeitos), Android 10+ para experiencias completas
- Perfis automaticos por aparelho: GPU (MaliSX2/Turnip/compat), tela
  (proporcao/resolucao), entrada (toque, gamepad fisico, controle remoto),
  desempenho (modo leve para aparelhos fracos)
- Nenhum aparelho fica fora: no minimo, o front-end roda e abre jogos
  dos emuladores compativeis com o aparelho

## Controles: reconhecimento universal (USB, JAMMA, Bluetooth, Wi-Fi)
O Revolution Arcade reconhece TODOS os tipos de controle, em TODOS os
dispositivos Android:
- **USB com fio**: gamepads (Zero Delay/PS3/PS4/Xbox/Switch Pro genericos),
  fliperama USB, adaptadores JAMMA-USB, teclado/mouse
  * **JAMMA/arcade USB**: mapeamento de fabrica no padrao arcade 6+2
    (A/B/C + X/Y/Z + START/SELECT-COIN), joystick = direcionais
- **Bluetooth**: gamepads (Xbox Series/Switch Pro/8BitDo/Backbone/Razer
  Kishi BT etc.), tablet/celular/handheld/TV Box
- **Wi-Fi**: controles que usam rede (Steam Link, Moonlight, protocolos de
  controle por Wi-Fi) quando o aparelho suportar
- Deteccao automatica na entrada: o front-end identifica o controle, aplica
  o mapeamento 1:1 do padrao arcade (sem config manual) e mostra um aviso
  de controle conectado; com gamepad fisico presente, o controle virtual
  fica oculto por padrao
- Multijogador: ate 4+ controles simultaneos (arcade 2P, consoles 4P)
- Aparelhos: celular, tablet, handheld, TV/Box, projetor, automotivo — o
  mesmo reconhecimento universal em todos

## Telas e exibicao: universalidade visual (decisao do dono)
O Revolution Arcade se adapta a TODAS as telas e modos de exibicao:
- **Tipos**: LED, LCD, Plasma, OLED, projetores (com correcao de escala)
- **Resolucoes**: SD/HD pronto, Full HD, 2K, 4K e 8K — assets da roda
  (wheels, temas, snapshots) em vetor/escala automatica, sem pixelar
  em 4K/8K e sem pesar em aparelhos fracos (modo leve usa SD/HD)
- **Proporcoes**: 16:9, 4:3, 21:9, 1:1, rotacao automatica para fliperama
  vertical (CRT rotativo) e telas verticais
- **Oculos de realidade virtual**: os aparelhos VR Android (ex: Oculus/
  Quest via streaming, Gear VR, Cardboard) exibem o front-end em tela
  virtual gigante — jogo e roda em ambiente de cinema/cabine de fliperama
  (suporte via apps de streaming VR; etapa posterior a release final)
- **Holografia/projecao especial**: a arquitetura de escala automatica e
  proporcao variavel ja atende exibicoes nao convencionais; VR/hologramas
  entram como experimental pos-release
- Prioridade: 1) celulares/handhelds/TV, 2) 4K/8K (escala vetorial),
  3) VR (pos-release)

## FUTURE-PROOF (regra do dono): toda tecnologia de hoje e do futuro
O Revolution Arcade deve funcionar nas tecnologias de hoje E nas que
forem criadas daqui pra frente:
- **Arquitetura preparada**: perfis automaticos por dispositivo (GPU,
  tela, entrada, desempenho) em vez de listas fixas — aparelho novo entra
  sem codigo novo, o front-end detecta e escolhe o perfil
- **Assets vetoriais + escalaveis**: temas/wheels/snapshots nao envelhecem
  com novas resolucoes (8K, tela dobravel, rollable, holografica)
- **Drivers por auto-download**: quando sair driver novo (MaliSX2, Turnip,
  proximos), o front-end atualiza sem nova versao do app
- **Novos emuladores**: a deteccao por prefixo + registro em EMULADORES_
  FONTES.md permite adicionar qualquer emulador novo (2027, 2028...) com
  varredura periodica de releases
- **Novos tipos de entrada**: qualquer gamepad/dispositivo HID reconhecido;
  padrao arcade 6+2 como base de mapeamento
- **Novas GPUs/SoCs**: perfis por caracteristica (Vulkan, APIs, RAM),
  nao por modelo — SoC novo funciona de primeira ou via perfil compat
- **Varredura periodica**: a cada status do dono, conferir novidades
  (emuladores, drivers, dispositivos) e atualizar o stack
- Compromisso: o Revolution Arcade nao fica preso a 2026 — acompanha o
  ecossistema Android/de emulacao continuamente

## Canal de referencia: Autoridade Tech (@autoridadetech, BR)
O dono indicou como fonte permanente de novidades Android. Varredura
inicial (15/12/2026) e o que ja confirma:
- **PS4 — BachataS4/BachataS4+**: rodando em GPU MALI (06/08), Bloodborne
  nos celulares (04/08), instalacao de PKG e mais jogos (07/09); The Last
  of Us e Elden Ring no PS4 Android (video do canal); portal/community em
  github.com/JICA98/Bachata-S4
- **Switch — Peanuts Native**: porta nativa (nao emulador classico) que
  roda jogos de Switch em CELULARES FRACOS (02/12) — candidato forte ao
  stack do Revolution Arcade para Switch low-end, ao lado de Eden/Strato
- **Fontes de varredura permanente (a cada status do dono)**:
  * youtube.com/@autoridadetech (videos e autoridadetech.com.br)
  * EmuTalk, GitHub releases dos projetos, TudoCelular, Mobile Gamer,
    VideoCardz, Android Authority
- Acao: BachataS4+ confirmado para PS4 (detectado); avaliar Peanuts
  Native como emulador de Switch para aparelhos fracos na pre-config

## Varredura profunda do canal (15/12/2026) — descobertas adicionais
- **GameNative 1.1.1+ (28/07/2026): DirectX 12 em GPU MALI**, suporte a
  MODS e mais desempenho; tambem fixes graficos para Mali/PowerVR/Xclipse
  (VideoCardz) — reforca o GameNative como fallback PC em aparelhos Mali
- **Eden (Switch): Frame Generation** chegou ao emulador (18/08) —
  dobra fluidez percebida em aparelhos Mali/Adreno; considerar como
  opcao ON/OFF no perfil de desempenho do Switch
- **ARMSX2 3.0.3 (PS2)**: ajusta threads sozinho (auto-tuning) —
  melhora PS2 em aparelhos variaveis sem configuracao
- GTA 5 port Android 31 GB rodando liso (23/11) — sinal do nivel do PC
  mobile em 2026
- **Metodo de varredura ampliado** (dica do dono): nao confiar so no
  feed inicial — varrer o site do canal (autoridadetech.com.br por ano/
  mes), os canais/sites parceiros que ele indica (Canaltech, gfbox,
  VideoCardz, TugaTech, DLuz, VMGameDroid, DroidPorts, EmuHub) e os
  GitHub releases dos projetos citados
- Acoes aplicadas: GameNative segue no stack (fallback PC, agora com DX12
  em Mali documentado); Frame Generation do Eden e auto-threads do ARMSX2
  entram nos perfis de desempenho (opcoes ON/OFF, padrao automatico)

## Varredura nos parceiros do canal (15/12/2026)
- **ARMSX2 3.0.3** (10/12/2026, gfbox): estavel recomendada; distribui
  tarefas pelos nucleos rapidos e GUARDA o melhor ajuste por jogo;
  **EyeToy usando a camera do aparelho**; overlays no menu rapido;
  jogos mais rapidos em GPUs Mali
- **GameNative 1.1.1** (Autoridade Tech, 28/07): DX12 em Mali, MODS,
  STEAM e EPIC GAMES no celular (login via streaming/box64)
- Perceber: parceiros de nivel do canal — gfbox, Canaltech, VideoCardz,
  TugaTech, DLuz Games, VMGameDroid, DroidPorts, EmuHub — entram na
  rotina de varredura de duas camadas
- Acoes: perfil PS2 do Revolution Arcade usa ARMSX2 3.0.3+ (auto-threads
  + ajuste por jogo ja sao o comportamento); EyeToy/camera fica como
  recurso ON/OFF experimental; GameNative DX12/Mali documentado no stack
  (fallback PC forte em aparelhos Mali)

## Fontes novas do dono (16/12/2026) — varredura completa
1. **EmuCR (emucr.com)**: pulsos diarios de releases de TODOS os emuladores
   (VBA-M, Vita3K, ShadPS4, Stella, PCSX2 2.9.237, RPCS3, PCSX-Redux,
   NxEmu experimental de Switch, OpenMSX...) — FONTE PRIMARIA para a
   varredura diaria do Revolution Arcade
2. **RetroHandhelds (retrohandhelds.gg)**: noticia de handhelds —
   GammaOS 1.5.1 para Retroid Pocket Duo Lite, Anbernic RG DDS,
   MANGMI Air X Pro, Legion Go 2 no CES 2027, AYANEO microSD —
   FONTE para novos handhelds Android e perfis de aparelho
3. **Obtainium (F-Droid)**: instala/atualiza apps direto das paginas de
   releases (GitHub/GitLab/APKPure/Telegram/Direct APK...) com
   notificacao de versao nova — **IDEAL PARA O AUTO-UPDATE**: os
   emuladores do Revolution Arcade podem ser instalados e atualizados
   via Obtainium, e o front-end indica quando emulador novo saiu
4. Reddit r/EmulationOnAndroid e MobileGamer tag emuladores: bloqueiam
   acesso automatizado — cobertos por varredura por termos (ja funciona)
- **Integracao no Revolution Arcade**: Obtainium entra no guia de
  instalacao (o usuario atualiza emuladores com 1 toque); EmuCR e
  RetroHandhelds entram na rotina de varredura de 2 camadas

## Varredura GitHub (16/12/2026) — releases ativas do stack
- **ARMSX2 (PS2)**: nightlies DIARIOS ativos (ultimo: nightly-20261214,
  14/12) — projeto vivo e saudavel
- **ARMSX2 v3.0.0: "PS2 Mode"** (Android Authority, 01/12): UI alternativa
  que COPIA o menu do BIOS do PS2 (aquele navegador classico de memoria)
  * Aplicacao no Revolution Arcade: o "PS2 Mode" entra na GALERIA DE
    TEMAS como pre-config opcional — nostalgic ON/OFF; e o caminho das
    rodas estilo fliperama tem aqui mais um modelo comprovado
- Metodo GitHub: releases/latest da API nao retorna pre-releases/nightly;
  varredura correta abre a pagina de releases e le tags + datas
- Stack vivo: ARMSX2 (diario), ARMSX3 (1.8.2, 11/12), malisx2 (0.7.1,
  14/12), Bachata-S4, Peanuts Native, GameNative — todos com atividade
  recente; nenhum abandonado

## Varredura GitHub de frontends arcade/emuladores (16/12/2026)
- **RetroArch 1.22.2** (20/11/2026): versao atual do core multi-emulador
  — base da etapa RetroArch pre-config do Revolution Arcade
- **Flycast 2.7** (Dreamcast): localizacao + **Naomi multiscreen** —
  multijogador em cabines de 2/4 telas (interessante para o arcade fisico)
- **Provenance**: builds alfa automaticas diarias (16/12) — projeto vivo
- **ES-DE Android fork (theofficialgman)**: build Android da comunidade
- **Daijisho**: frontend Android popular com widgets/temas — referencia
  de UX para temas e roda
- **EmulatorJS Arcade 1.1.0** (GBAtemp): jogos retro online com amigos
  (multiplayer online) — recurso futuro interessante, nao prioritario
- **LCOM Arcade (rodrgds/lcom-ng)**: front-end arcade Android com
  mosaic de icones, downloads on-demand e APK nativo (out/2026) —
  referencia para o catalogo on-demand do Revolution Arcade
- **Arena Arcade (AdrianP2001)**: APK publico arcade 64-bit — referencia
- **tvbox-arcade-skill (Andersonkesto)**: converte TV Box Rockchip RK322x
  em arcade dedicado via ADB/RetroArch/Pegasus — valida o perfil TV Box
- **Conclusao**: nenhuma novidade exige mudanca imediata; RetroArch 1.22.2
  e Flycast 2.7 (Naomi multiscreen) entram na pre-config; LCOM/EmulatorJS
  Arcade ficam como referencias de UX/recurso futuro

## Varredura: sites e canais YouTube de frontends (16/12/2026)
- **Cartridge**: novo front-end de emulacao Android (video xWw5Inrkb3g) —
  monitorar; checar GitHub/temas/tema motor
- **Jump 1.8**: front-end Android de um dev solo melhorando rapido
  (video DxTfYL6J73s) — monitorar
- **RomFlix (ArcadePunks)**: front-end Android retro com catalogo de
  roms — referencia de catalogo/download
- **Socket Frontend**: front-end nostalgico (cabine estilo 90s) —
  referencia estetica para temas de cabine
- **ES-DE 3.5.0 em handhelds** (AndroGaming, 02/10): os pontos elogiados
  sao exatamente os nossos — tela dupla por jogo/sistema, integracao com
  mais emuladores, melhorias no launch do RetroArch; confirma prioridades
- **Rapster's Guides**: guias de frontends Android — fonte de comparacao
- **Conclusao**: Cartridge e Jump sao os novos rivais diretos — entrar na
  rotina de monitoramento; Socket/RomFlix como referencias esteticas e
  de catalogo; nenhuma novidade exige mudanca imediata no codigo

## Varredura internacional de frontends (16/12/2026)
- **ES-DE (update abr/2026, Android Authority)**: adicionou suporte a
  emuladores de **Xbox, Xbox 360 e Triforce (arcade Namco)** + Linux ARM.
  Confirma que Xbox/X360/Triforce sao o caminho do mercado — o Revolution
  Arcade ja tem hakuX/Xenolith/XenDroid/Triforce no stack e foi ALEM
  (arcade fisico, MULTIJOGOS, motor PC embutido)
- **RetroHrai!** (v0.5.1, jun/2026): launcher Android "bonito e simples"
  (solo dev) — rival direto na simplicidade; monitorar GitHub Releases
- **iiSU**: citado como top-3 frontend 2026 (HeldGames) — investigar
- **Sites de comparacao 2026**: HeldGames, RetroBezel, EverythingXiaomi,
  XDA, RetroSensei, MEFMobile, Emulation General Wiki — entram na rotina
  de varredura (comparecem rankings; ver se o Revolution Arcade aparece)
- **Canais YouTube internacionais**: RESET Collection, RetroHrai,
  RetroDroid, GoldenAge Retro, RetroX — monitorar novidades
- **Conclusao**: ES-DE confirmou a rota Xbox/X360/Triforce que ja
  praticavamos; nenhum rival cobre arcade fisico/MULTIJOGOS/motor PC;
  RetroHrai e o mais forte na estetica minimalista — referencia para a
  galeria de temas (etapa 6)

## AGENDA 2027 (varredura 16/12/2026) — o que agregar ao Revolution Arcade
1. **Verificacao de desenvolvedores Google (global a partir de 19/11/2027,
   anunciada nov/2026)**: APKs de fora vao exigir verificacao do dev —
   ameaca ao sideload de emuladores
   * AGIR: o Revolution Arcade deve oferecer guia oficial de instalacao
     avancada (ADB / sideload verificado) e acompanhar o impacto no
     Obtainium; considerar distribuicao por canal verificado (Play Store)
     com fonte aberta no GitHub —varredura trimestral da politica
2. **Android 17: "quase console"** (Google, jogos): melhorias de desempenho
   para jogos mobile (vazamento NotebookCheck; celular como console)
   * AGIR: testar perfis no Android 17 quando disponivel no Edge 40 Neo;
     recursos de jogo do Android 17 podem melhorar o front-end sem custo
3. **Android 18 em desenvolvimento** (beta antecipado): acompanhar recursos
   de gaming; manter APK compativel com minimo Android 7 e APIs novas
4. **Legion Go 2 (CES 2027, Intel Arc G3 Extreme + TMR joysticks)** e
   novos handhelds: perfis de aparelho novos (RetroHandhelds monitora)
5. **NxEmu (Switch experimental)** e proximos emuladores: agregar pela
   deteccao por prefixo quando ficarem usaveis
- Prioridade: item 1 e o unico com risco real ao modelo do Revolution
  Arcade (sideload); itens 2-5 sao ganhos naturais da arquitetura
  future-proof (perfis + varredura)

## Instalacao na era da verificacao de dev (plano, 17/12/2026)
Contexto: verificacao global em janeiro 2027 (7 lojas primeiro, demais
ate marco 2027; no Brasil JA VALE desde 30/09/2026). Aparelhos
Google-certificados (Android 8+): apps de dev nao-registrado nao
instalam por padrao; "advanced flow" permite 1x com espera de 1 dia;
ADB no PC tambem vale; handhelds sem certificacao Google nem sentem.
**Plano do Revolution Arcade (caminho principal = Play Store)**:
1. O Revolution Arcade sera distribuido NA PLAY STORE (dev registrado,
   taxa unica $25, fonte aberta mantida no GitHub) — instalacao normal,
   sem espera, sem aviso de seguranca, automatico em todos os aparelhos
2. Emuladores de terceiros: o front-end detecta os instalados e orienta
   a instalacao dos que faltam via Obtainium/Play quando disponivel;
   no Android pos-2027, guia claro do "advanced flow" quando necessario
3. GitHub/APK direto segue como alternativa para quem prefere (com aviso
   de que exige advanced flow/ADB no Android novo)
4. Beneficio extra da Play Store: atualizacao automatica do Revolution
   Arcade, confianca do usuario e visibilidade (catalogo de arcade)
- Custo: $25 uma unica vez + documento de identidade do dono (Edson)
- Cronograma: Play Store entra na etapa 9 (release final), ainda no
  prazo dos 2 meses; antes disso, sideload normal

## MESCLADO HBMAME + emuladores: PRONTO E FUNCIONANDO (confirmacao do dono, 19/12/2026)
O dono confirmou que a mesclagem do HBMAME com os emuladores esta feita
e funcionando. Estado verificado no codigo (FrontendActivity.java):
- Pasta "Arcade HBMAME (homebrew/hacks)" integrada aos sistemas
  (SYSTEM_FOLDERS), ao lado de Arcade MAME, Type X, FinalBurn Neo, PGM
- Lancamento: emulador hbmame com prioridade; fallback RetroArch
  (cores arcade) — mesmo padrao dos outros sistemas
- Port nativo HBMAME 0.289 Fase 2.5 concluida (libhbmemu.a, 116/116
  arquivos, CI verde na build #143)
- Ordem do trabalho atualizada: a etapa 3 (HBMAME standalone) fica
  marcada como MESCLADO PRONTO — restam apenas os toques de integracao
  final (tema/visual do HBMAME e catalogo homebrew/hacked) que entram
  junto das etapas 6-8
- Fila efetiva agora: 1. Release do APK (fix download + validar build
  161) -> 2. RetroArch + editor de controle + config rapida -> 3.
  Etapa 1 Windows -> 4. OpenBOR -> 5. Temas -> 6. Motor embutido ->
  7. Zero-loading -> 8. Release final + fontes

## BannerHub 7.0 (video BrunoAndroid, 20/12/2026)
- BannerHub = GameHub ReVanced do The412Banner: GameHub estendido com
  bibliotecas GOG/Epic/Amazon, Component Manager, HUD Winlator, controles
  e configs por jogo, sem conta e com privacidade reforçada
- Versao nova (video): **Frame Generation** (dobro de FPS percebido) e
  **SteamOS/120 FPS** no Android; v3.8.1 recente no GitHub (voice chat e
  audio PC por jogo na 3.8.0)
- **Integracao no Revolution Arcade**: BannerHub entra como opcao do
  motor PC (mesma familia GameHub), na ordem: GameHub -> BannerHub ->
  GameNative -> Peanut. Frame Generation como ON/OFF (perfil de
  desempenho, padrao automatico quando estavel)
- Fonte do video: canal BrunoAndroid (@BrunoAndroid) — entra na rotina
  de varredura junto de Autoridade Tech

## Varredura 21/12/2026 (BR e mundo)
- **PS3 (ARMSX3/RPCS3 Android): Ridge Racer 7 e Black Ops II corrigidos**
  (NotebookCheck, dez/2026) — compatibilidade PS3 em Android subindo;
  atualizar ARMSX3 via Obtainium quando a versao com fixes sair estavel
- **Switch 2 — REALIDADE CONFIRMADA (HeldGames, corrigido 01/10)**:
  NENHUM jogo comercial de Switch 2 roda em emulador publico; o projeto
  com builds disponiveis declara nao rodar jogos comerciais nem firmware.
  **Regra**: Revolution Arcade NAO promete Switch 2 ainda; sistema switch2
  fica oculto ate existir emulador funcional (varredura trimestral)
- NxEmu: progress report dez/2026 no r/emulation — experimental, monitorar
- CodexRetro (BR): guia "emulador por console 2026" — conferir stack
  contra o guia; ate agora alinhado
- Builds: #160 segue como ultima run (falha; rebuild pendente) — fix no
  proximo bloco junto da Release do APK

## Atualizacao de versoes dos emuladores do stack (21/12/2026)
- **ARMSX3 1.9.6** (21/12, hoje): PS3 — Ratchet & Clank: Full Frontal
  Assault avanca (Acid Refinery), pathfinding de inimigos suave; projeto
  com releases semanais ativas (jpolo1224)
- **ARMSX2 nightly-20261220**: PS2 — builds noturnas automatizadas para
  a comunidade (unsigned); versao estavel continua 3.0.3 (perfil do
  Revolution Arcade usa 3.0.3+, nightly so para testes)
- shadPS4 (PS4): pre-release 17/12 — projeto vivo
- RetroArch 1.22.2 (20/11) e melonDS 1.1 (18/11): sem mudanca
- Acao: pre-config PS3 passa a aceitar ARMSX3 1.9.6+; restante sem
  mudanca necessaria na deteccao (prefixos cobrem)
- Nota: os updates sao absorvidos via Obtainium/Play pelo usuario; o
  front-end nao precisa de nova versao para cada release de emulador
  (arquitetura de deteccao por prefixo + varredura)

## Status 24/12/2026
- **Build APK #161 VERDE (22/12, 13m29s)**: patch Peanuts Native validado;
  APK estavel de volta (sequencia: #143 ok, #160 falhou sem log, #161 ok)
- **GameNative usa IA do Snapdragon (NPU)** ao rodar jogos de PC no
  Android (TudoCelular) — desempenho extra em aparelhos Qualcomm; entra
  no perfil PC como ganho automatico quando presente; BannerHub/GameHub
  nao mudam de ordem (GameHub -> BannerHub -> GameNative)

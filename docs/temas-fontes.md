# Fontes de temas para a galeria do REVOLUTION ARCADE

Lista fornecida pelo usuario. A galeria de temas (item da fila) baixa destas
fontes e instala em layout/ na raiz de cada armazenamento. Formato alvo:
temas do EmulationStation (theme.xml) e do HyperSpin (adaptador proprio).

## EmulationStation (theme.xml)
- RetroBat - forum de temas: https://retrobat.forumgaming.fr/f4-themes
- es-theme-DarkGames (GitHub): https://github.com/GoldenGames320/es-theme-DarkGames
- Batocera - pagina oficial de temas: https://batocera.org/theme
- Arcade Punks - Hursty Theme Downloader (colecao de temas Retropie): https://www.arcadepunks.com/hursty-breaks-retropie-new-hursty-theme-downloader/
- ES-TLT (vilus) no forum RetroBat: https://retrobat.forumgaming.fr/t1622-theme-es-theme-tltlvilus
- es-theme-next-pixel (EmuELEC/OGA, GitHub): https://github.com/nicosensei/es-theme-next-pixel-EmueELEC-OGA
- Archive.org - colecao completa ES/EmueLEC/Batocera/RetroBat: https://archive.org/details/emulationstation-emuelec-batocera-retrobat-themes
- Video tutorial de temas ES: https://youtu.be/E2-jC2NKy0Y
- one4all4one NESiCAxLive (BobMoraneRetro, GitHub) - tema inspirado no front-end arcade Taito NESiCAxLive: https://github.com/BobMoraneRetro/one4all4one-NESiCAxLive-bobmorane

## HyperSpin (adaptador: theme.xml + media)
- HyperSpin Green Arcade Classics (fortplay): https://hyperspin-fe.com/files/file/19181-hyperspin-theme-plc-green-arcade-classics-by-fortplay/
- HyperSpin Redesign HyperFlash 4.3 (global): https://hyperspin-fe.com/files/file/11330-global-theme-hyperspin-redesign-hyperflash-43/

## Regras de implementacao da galeria
1. Baixar .zip do tema, extrair para layout/<nome-do-tema>/
2. Temas ES: ler theme.xml (views system/basic/detailed, video de fundo, musica)
3. Temas HyperSpin: ler Main Menu.xml + Midia/<sistema>/ e mapear para o
   formato interno (capas grandes, logos, fundos)
4. Seletor de temas ja existente no menu (TEMA (REVOLUTION ARCADE)...) passa
   a listar todos os temas de layout/ + os baixados da galeria
5. Instalacao avulsa: qualquer pasta copiada em layout/ aparece no seletor

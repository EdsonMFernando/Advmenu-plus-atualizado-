package com.edsonmfernando.advancemame;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.SystemClock;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.FileProvider;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * Front-end REVOLUTION ARCADE: carrossel de jogos, barra superior com relogio
 * e nome do sistema, contador no rodape. O snapshot do jogo selecionado aparece
 * como fundo: VIDEO em MP4/WebM/MKV (e AVI se o aparelho tiver decodificador —
 * se falhar, cai na imagem) com looping mutado, ou IMAGEM em JPG/PNG/WebP.
 *
 * Midias (estilo "media"/snaps de front-end), por jogo <rom>:
 *   Android/data/com.edsonmfernando.advancemame/files/media/&lt;rom&gt;.mp4|.webm|.mkv|.avi
 *   Android/data/com.edsonmfernando.advancemame/files/media/&lt;rom&gt;.jpg|.jpeg|.png|.webp|.gif
 *
 * Tambem aceita pastas na memoria interna ou no CARTAO DE MEMORIA (estilo
 * REVOLUTION ARCADE). Em cada raiz de armazenamento (/storage/emulated/0, /storage/XXXX-XXXX),
 * o app cria e usa (nomes em maiusculas ou minusculas, tanto faz):
 *   ROMS/                     subpastas com o nome de cada emulador/sistema,
 *                             com os jogos em .zip/.7z (subpastas ate 2 niveis)
 *   snap/  (ou snapshot)      snapshot avulso: &lt;rom&gt;.mp4|.avi|.mkv|.webm|.jpg|.png ...
 *   EMULADORES/               APKs avulsos (standalone) na raiz e em subpastas
 *                             com o nome de cada emulador; subpasta bios/ para
 *                             as BIOS dos emuladores (ignorada na varredura)
 *   layout/  (ou layouts)     background.(jpg|png|...) usado como fundo do menu
 *                         e qualquer imagem solta na pasta
 * As pastas fora do app precisam da permissao "Acesso a todos os arquivos"
 * (pedida automaticamente na primeira abertura).
 */
public class FrontendActivity extends Activity {

    private static int COR_FUNDO = Color.rgb(16, 24, 32);
    private static int COR_TEXTO = Color.rgb(255, 255, 255);
    private static int COR_NEIGHBOR = Color.rgb(120, 144, 156);
    private static int COR_DETALHE = Color.rgb(138, 180, 200);

    private static final int COR_FUNDO_PADRAO = Color.rgb(16, 24, 32);
    private static final int COR_TEXTO_PADRAO = Color.rgb(255, 255, 255);
    private static final int COR_NEIGHBOR_PADRAO = Color.rgb(120, 144, 156);
    private static final int COR_DETALHE_PADRAO = Color.rgb(138, 180, 200);

    private static final String[] VIDEO_EXTS = {".mp4", ".webm", ".mkv", ".avi"};
    private static final String[] IMAGE_EXTS = {".jpg", ".jpeg", ".png", ".webp", ".gif"};
    private static final String[] ROM_DIR_NAMES = {"roms", "rom"};
    private static final String[] SNAP_DIR_NAMES = {"snapshot", "snap", "snaps"};
    private static final String[] LAYOUT_DIR_NAMES = {"layout", "layouts"};
    private static final String[] EMU_DIR_NAMES = {"emuladores", "emulators"};
    private static final String[][] EMU_ALIASES = {
            {"gamenative", "GameNative — jogos de PC (Windows)"},
            {"com.xiaoji.gamehub", "GameHub — jogos de PC (Windows)"},
            {"gamehub", "GameHub — jogos de PC (Windows)"},
            {"com.gamesir.gamehub", "GameHub — jogos de PC"},
            {"com.retroarch", "RetroArch — todos os sistemas"},
            {"org.vpinball.VPinballX", "Visual Pinball X — pinball"},
            {"org.vpinball.app.gl", "Visual Pinball X Android — pinball"},
            {"com.retroeki.pinball", "Pocket Pinball (VPX Standalone) — pinball"},
            {"com.zenstudios.PinballFx", "Pinball FX (Zen) — pinball"},
            {"com.zenstudios.ZenPinballWorld", "Pinball FX Android (Zen) — pinball"},
            {"com.farsight.PinballArcade", "Pinball Arcade (Farsight)"},
            {"com.fexed.spacecadetpinball", "Space Cadet Pinball 3D — pinball"},
            {"hu.magicpixel.Zaccaria", "Zaccaria Pinball (Magic Pixel) — pinball"},
            {"dev.eden.eden_emulator", "Eden — Nintendo Switch"},
            {"net.rpcs3.rpcs3", "RPCS3 — PlayStation 3"},
            {"rpcsx", "RPCSX — PlayStation 3 (Android, experimental)"},
            {"aps3e", "APS3E — PlayStation 3 (Android)"},
            {"armsx3", "ARMSX3 — PlayStation 2 (Android)"},
            {"ps3native", "PS3 Native — PlayStation 3 (Android, experimental)"},
            {"rpcs3", "RPCS3 Android (fork comunidade) — PlayStation 3"},
            {"org.vita3k.emulator", "Vita3K — PS Vita"},
            {"org.openbor.engine", "OpenBOR — beat'em ups"},
            {"xyz.aethersx2.android", "AetherSX2 — PlayStation 2"},
            {"org.ppsspp.ppsspp", "PPSSPP — PSP"},
            {"org.dolphinemu.dolphinemu", "Dolphin — GameCube/Wii"},
            {"org.duckstation.duckstation", "DuckStation — PlayStation 1"},
            {"me.magnum.melonds", "melonDS — Nintendo DS"},
            {"com.dsemu.drastic", "DraStic — Nintendo DS"},
            {"org.citra.citra_emu", "Citra — Nintendo 3DS"},
            {"com.fastemulator.gba", "My Boy! — Game Boy Advance"},
            {"com.flycast.emulator", "Flycast — Sega Dreamcast/NAOMI"},
            {"org.flycast.emulator", "Flycast — Sega Dreamcast/NAOMI"},
            {"org.devmia.yabasanshiro", "Yaba Sanshiro — Sega Saturn"},
            {"com.explusalpha.MdEmu", "MD.emu — Mega Drive/Master System/Game Gear"},
            {"xendroid.compose", "XenDroid — Xbox 360"},
            {"org.xeniaae", "Xenia-AE — Xbox 360"},
            {"x360mobile", "X360 Mobile — Xbox 360"},
            {"xendroid", "XenDroid Plus — Xbox 360 (nativo Android)"},
            {"com.xendroid", "XenDroid Plus — Xbox 360 (nativo Android)"},
            // PlayStation 2 (familia expandida)
            {"nethersx2", "NetherSX2 — PlayStation 2"},
            {"purei", "Play! — PlayStation 2"},
            {"damonps2", "DamonPS2 — PlayStation 2"},
            {"armsx2", "ARMSX2 — PlayStation 2"},
            {"armsx1", "ARMSX1 — PlayStation 2"},
            // PlayStation 1
            {"epsxe", "ePSXe — PlayStation 1"},
            {"fpse", "FPse — PlayStation 1"},
            {"lemuroid", "Lemuroid — multi-sistemas"},
            // Nintendo Switch (familia expandida)
            {"yuzu", "Yuzu — Nintendo Switch"},
            {"ryujinx", "Ryujinx — Nintendo Switch"},
            {"sudachi", "Sudachi — Nintendo Switch"},
            {"citron", "Citron — Nintendo Switch"},
            {"kenji", "Kenji-NX — Nintendo Switch"},
            {"nxemu", "NxEmu — Nintendo Switch"},
            {"nyushu", "Nyushu — Nintendo Switch"},
            {"lemon", "Lemon — Nintendo Switch"},
            // ===== N64 (todos os conhecidos) =====
            {"org.mupen64plusae.v3.fzurita", "Mupen64Plus FZ — Nintendo 64"},
            {"mupen64", "Mupen64Plus — Nintendo 64"},
            {"megan64", "MegaN64 — Nintendo 64"},
            {"com.nintendo.project64", "Project64 — Nintendo 64"},
            {"simple64", "simple64 — Nintendo 64"},
            {"rosalie", "Rosalie's Mupen GUI — Nintendo 64"},
            {"supra64", "Supra64 — Nintendo 64"},
            {"dev.qwertycube.rosalie", "Rosalie's Mupen GUI — Nintendo 64"},
            // ===== Dreamcast / NAOMI =====
            {"com.reicast.emulator", "reicast — Sega Dreamcast"},
            {"com.redream", "Redream — Sega Dreamcast"},
            {"redream", "Redream — Sega Dreamcast"},
            {"flycast", "Flycast — Dreamcast/NAOMI"},
            {"demul", "DEMUL — Dreamcast (via front-end)"},
            // ===== GameCube / Wii =====
            {"org.dolphinemu", "Dolphin — GameCube/Wii"},
            {"dolphin", "Dolphin — GameCube/Wii"},
            {"org.dolphinemu.mmj", "Dolphin MMJ — GameCube/Wii"},
            {"emu.tash.Siril", "Siril/Dolphin fork — GameCube/Wii"},
            // ===== PSP =====
            {"ppsspp", "PPSSPP — PSP"},
            {"org.ppsspp.ppssppgold", "PPSSPP Gold — PSP"},
            // ===== PS1 =====
            {"com.epsxe.ePSXe", "ePSXe — PlayStation 1"},
            {"com.epsxe", "ePSXe — PlayStation 1"},
            {"fpse", "FPse — PlayStation 1"},
            {"org.emulator.fpse64", "FPse64 — PlayStation 1"},
            {"com.rock ROM", "Matsu PSX — PlayStation 1"},
            {"com.generic.emu.ps", "Matsu PSX — PlayStation 1"},
            {"psx", "Emulador PS1 (varredura por nome)"},
            // ===== 3DS =====
            {"org.citra", "Citra/Lime3DS — Nintendo 3DS"},
            {"lime3ds", "Lime3DS — Nintendo 3DS"},
            {"pablomk7.citra", "Citra (PabloMK7) — Nintendo 3DS"},
            {"com.opengcitra", "OpenGCitra — Nintendo 3DS"},
            {"mandarine", "Mandarine — Nintendo 3DS"},
            // ===== DS =====
            {"me.magnum.melonds", "melonDS — Nintendo DS"},
            {"com.dsemu.drastic", "DraStic — Nintendo DS"},
            {"com.ds.eclypsia", "DS emuladores (varredura)"},
            // ===== GBA / GBC / GB =====
            {"com.fastemulator", "Fast Emulator — GBA/GB"},
            {"com.emulator.gbc", "GBC.emu — Game Boy"},
            {"pizzaboy", "Pizza Boy — GBA/GBC"},
            {"com.ultimategb", "Ultimate x3DSx — multi"},
            {"vba", "VBA/mGBA — Game Boy family"},
            {"mgba", "mGBA — GBA/GBC/GB"},
            // ===== SNES =====
            {"com.explusalpha.Snes9x", "Snes9x EX+ — Super Nintendo"},
            {"snes9x", "Snes9x — Super Nintendo"},
            {"snes", "Emulador SNES (varredura por nome)"},
            // ===== Mega Drive / Sega =====
            {"com.explusalpha.MdEmu", "MD.emu — Mega Drive/Master System"},
            {"genesis", "Genesis/Gens — Mega Drive"},
            {"gens", "Gens — Mega Drive"},
            // ===== Saturn =====
            {"org.devmia", "Yaba Sanshiro — Sega Saturn"},
            {"yabause", "Yabause — Sega Saturn"},
            {"saturn", "Emulador Saturn (varredura por nome)"},
            // ===== Atari / outros =====
            {"stella", "Stella — Atari 2600"},
            {"atari", "Emuladores Atari (varredura por nome)"},
            {"com.msx", "MSX emuladores (varredura)"},
            {"openmsx", "openMSX — MSX"},
            // ===== Xbox =====
            {"org.xenia", "Xenia — Xbox 360"},
            {"xenia", "Xenia — Xbox 360"},
            {"x360", "Xbox 360 (varredura por nome)"},
            {"xbox", "Xbox (varredura por nome)"},
            // ===== PS2 adicionais =====
            {"play!", "Play! — PlayStation 2"},
            {"com.ps2", "PS2 (varredura por nome)"},
            // ===== PSP/varios extras =====
            {"com.vita", "Vita3K forks — PS Vita"},
            {"vita3k", "Vita3K — PS Vita"},
    };

    /** Pastas de sistema no armazenamento (nome da pasta, no cartao) -> nome bonito. */
    private static final LinkedHashMap<String, String> SYSTEM_FOLDERS = new LinkedHashMap<>();
    static {
        SYSTEM_FOLDERS.put("atari2600", "Atari 2600");
        SYSTEM_FOLDERS.put("a2600", "Atari 2600");
        SYSTEM_FOLDERS.put("atari5200", "Atari 5200");
        SYSTEM_FOLDERS.put("atari7800", "Atari 7800");
        SYSTEM_FOLDERS.put("atari8bit", "Atari 8-bit");
        SYSTEM_FOLDERS.put("atarilynx", "Atari Lynx");
        SYSTEM_FOLDERS.put("atarijaguar", "Atari Jaguar");
        SYSTEM_FOLDERS.put("colecovision", "ColecoVision");
        SYSTEM_FOLDERS.put("intellivision", "Intellivision");
        SYSTEM_FOLDERS.put("vectrex", "Vectrex");
        SYSTEM_FOLDERS.put("mastersystem", "Master System");
        SYSTEM_FOLDERS.put("sms", "Master System");
        SYSTEM_FOLDERS.put("megadrive", "Mega Drive");
        SYSTEM_FOLDERS.put("genesis", "Mega Drive (Genesis)");
        SYSTEM_FOLDERS.put("sega32x", "Mega Drive 32X");
        SYSTEM_FOLDERS.put("segacd", "Sega CD");
        SYSTEM_FOLDERS.put("gamegear", "Game Gear");
        SYSTEM_FOLDERS.put("nes", "Nintendo NES");
        SYSTEM_FOLDERS.put("famicom", "Nintendo Famicom");
        SYSTEM_FOLDERS.put("snes", "Super Nintendo");
        SYSTEM_FOLDERS.put("n64", "Nintendo 64");
        SYSTEM_FOLDERS.put("gameboy", "Game Boy");
        SYSTEM_FOLDERS.put("gb", "Game Boy");
        SYSTEM_FOLDERS.put("gbc", "Game Boy Color");
        SYSTEM_FOLDERS.put("gba", "Game Boy Advance");
        SYSTEM_FOLDERS.put("nds", "Nintendo DS");
        SYSTEM_FOLDERS.put("3ds", "Nintendo 3DS");
        SYSTEM_FOLDERS.put("psx", "PlayStation 1");
        SYSTEM_FOLDERS.put("ps1", "PlayStation 1");
        SYSTEM_FOLDERS.put("ps2", "PlayStation 2");
        SYSTEM_FOLDERS.put("psp", "PSP");
        SYSTEM_FOLDERS.put("psvita", "PS Vita");
        SYSTEM_FOLDERS.put("vita", "PS Vita");
        SYSTEM_FOLDERS.put("dreamcast", "Dreamcast");
        SYSTEM_FOLDERS.put("saturn", "Sega Saturn");
        SYSTEM_FOLDERS.put("neogeo", "Neo Geo");
        SYSTEM_FOLDERS.put("neogeopocket", "Neo Geo Pocket");
        SYSTEM_FOLDERS.put("wonderswan", "WonderSwan");
        SYSTEM_FOLDERS.put("wonderswancolor", "WonderSwan Color");
        SYSTEM_FOLDERS.put("switch", "Nintendo Switch");
        SYSTEM_FOLDERS.put("switch2", "Nintendo Switch 2");
        SYSTEM_FOLDERS.put("gamecube", "Nintendo GameCube");
        SYSTEM_FOLDERS.put("gc", "Nintendo GameCube");
        SYSTEM_FOLDERS.put("wii", "Nintendo Wii");
        SYSTEM_FOLDERS.put("wiiu", "Nintendo Wii U");
        SYSTEM_FOLDERS.put("virtualboy", "Virtual Boy");
        SYSTEM_FOLDERS.put("fds", "Famicom Disk System");
        SYSTEM_FOLDERS.put("ps3", "PlayStation 3");
        SYSTEM_FOLDERS.put("ps4", "PlayStation 4");
        SYSTEM_FOLDERS.put("ps5", "PlayStation 5");
        SYSTEM_FOLDERS.put("xbox", "Xbox");
        SYSTEM_FOLDERS.put("xbox360", "Xbox 360");
        SYSTEM_FOLDERS.put("xbla", "Xbox Live Arcade");
        SYSTEM_FOLDERS.put("dreamcast", "Dreamcast");
        SYSTEM_FOLDERS.put("saturn", "Sega Saturn");
        SYSTEM_FOLDERS.put("sg1000", "SG-1000");
        SYSTEM_FOLDERS.put("pcengine", "PC Engine (TurboGrafx-16)");
        SYSTEM_FOLDERS.put("turbografx", "TurboGrafx-16");
        SYSTEM_FOLDERS.put("turbografx16", "TurboGrafx-16");
        SYSTEM_FOLDERS.put("supergrafx", "PC Engine SuperGrafx");
        SYSTEM_FOLDERS.put("pcfx", "PC-FX");
        SYSTEM_FOLDERS.put("neogeocd", "Neo Geo CD");
        SYSTEM_FOLDERS.put("neogeopocketcolor", "Neo Geo Pocket Color");
        SYSTEM_FOLDERS.put("ngpc", "Neo Geo Pocket Color");
        SYSTEM_FOLDERS.put("3do", "3DO");
        SYSTEM_FOLDERS.put("megaduck", "Mega Duck");
        SYSTEM_FOLDERS.put("supervision", "Watara Supervision");
        SYSTEM_FOLDERS.put("gamate", "Gamate");
        SYSTEM_FOLDERS.put("pv1000", "Casio PV-1000");
        SYSTEM_FOLDERS.put("astrocade", "Bally Astrocade");
        SYSTEM_FOLDERS.put("openbor", "OpenBOR");
        SYSTEM_FOLDERS.put("mugen", "MUGEN");
        SYSTEM_FOLDERS.put("teknoparrot", "TEKNOPARROT");
        SYSTEM_FOLDERS.put("taitotypex", "Arcade Taito Type X");
        SYSTEM_FOLDERS.put("typex", "Arcade Taito Type X");
        SYSTEM_FOLDERS.put("hbmame", "Arcade HBMAME (homebrew/hacks)");
        SYSTEM_FOLDERS.put("fba", "Arcade FinalBurn Neo");
        SYSTEM_FOLDERS.put("fbneo", "Arcade FinalBurn Neo");
        SYSTEM_FOLDERS.put("finalburn", "Arcade FinalBurn Neo");
        SYSTEM_FOLDERS.put("mame", "Arcade MAME");
        SYSTEM_FOLDERS.put("cps1", "Arcade Capcom CPS-1");
        SYSTEM_FOLDERS.put("cps2", "Arcade Capcom CPS-2");
        SYSTEM_FOLDERS.put("cps3", "Arcade Capcom CPS-3");
        SYSTEM_FOLDERS.put("zinc", "Arcade Zinc (ZN1/ZN2)");
        SYSTEM_FOLDERS.put("model1", "Arcade Sega Model 1");
        SYSTEM_FOLDERS.put("model2", "Arcade Sega Model 2");
        SYSTEM_FOLDERS.put("model3", "Arcade Sega Model 3");
        SYSTEM_FOLDERS.put("pgm", "Arcade IGS PGM");
        SYSTEM_FOLDERS.put("pgm2", "Arcade IGS PGM2");
        SYSTEM_FOLDERS.put("naomi", "Arcade Sega Naomi");
        SYSTEM_FOLDERS.put("naomi2", "Arcade Sega Naomi 2");
        SYSTEM_FOLDERS.put("atomiswave", "Arcade Atomiswave");
        SYSTEM_FOLDERS.put("stv", "Arcade Sega ST-V");
        SYSTEM_FOLDERS.put("lindbergh", "Arcade Sega Lindbergh");
        SYSTEM_FOLDERS.put("daphne", "Arcade LaserDisc (Daphne)");
        SYSTEM_FOLDERS.put("pinball", "Pinball (Visual/Future Pinball)");
        SYSTEM_FOLDERS.put("pinballfx", "Pinball FX");
        SYSTEM_FOLDERS.put("pinballfx2", "Pinball FX 2");
        SYSTEM_FOLDERS.put("pinballfx3", "Pinball FX 3");
        SYSTEM_FOLDERS.put("pinballarcade", "Pinball Arcade");
        SYSTEM_FOLDERS.put("futurepinball", "Future Pinball (antes Winlator)");
        SYSTEM_FOLDERS.put("arcade", "Arcade");
        SYSTEM_FOLDERS.put("nesicaxlive", "Nesica X Live (arcade SEGA)");
        SYSTEM_FOLDERS.put("nesica", "Nesica X Live (arcade SEGA)");
        SYSTEM_FOLDERS.put("coinops", "CoinOps (multijogos de PC)");
        SYSTEM_FOLDERS.put("retroarch", "RetroArch (multi)");
        SYSTEM_FOLDERS.put("amiga", "Commodore Amiga");
        SYSTEM_FOLDERS.put("amigacd32", "Amiga CD32");
        SYSTEM_FOLDERS.put("c64", "Commodore 64");
        SYSTEM_FOLDERS.put("c128", "Commodore 128");
        SYSTEM_FOLDERS.put("vic20", "Commodore VIC-20");
        SYSTEM_FOLDERS.put("amstradcpc", "Amstrad CPC");
        SYSTEM_FOLDERS.put("cpc", "Amstrad CPC");
        SYSTEM_FOLDERS.put("msx", "MSX");
        SYSTEM_FOLDERS.put("msx2", "MSX 2");
        SYSTEM_FOLDERS.put("spectrum", "ZX Spectrum");
        SYSTEM_FOLDERS.put("zxspectrum", "ZX Spectrum");
        SYSTEM_FOLDERS.put("zx81", "Sinclair ZX-81");
        SYSTEM_FOLDERS.put("dos", "PC (DOS)");
        SYSTEM_FOLDERS.put("pcdos", "PC (DOS)");
        SYSTEM_FOLDERS.put("macintosh", "Macintosh");
        SYSTEM_FOLDERS.put("apple2", "Apple II");
        SYSTEM_FOLDERS.put("atarist", "Atari ST");
        SYSTEM_FOLDERS.put("x68000", "Sharp X68000");
        SYSTEM_FOLDERS.put("pc88", "NEC PC-8801");
        SYSTEM_FOLDERS.put("pc98", "NEC PC-9801");
        SYSTEM_FOLDERS.put("scummvm", "ScummVM");
        SYSTEM_FOLDERS.put("pc", "PC GAME");
        SYSTEM_FOLDERS.put("windows", "PC GAME");
        SYSTEM_FOLDERS.put("winlator", "PC Windows (GameHub)");
        SYSTEM_FOLDERS.put("fairchild", "Fairchild Channel F");
        SYSTEM_FOLDERS.put("channelf", "Fairchild Channel F");
        SYSTEM_FOLDERS.put("odyssey", "Magnavox Odyssey");
        SYSTEM_FOLDERS.put("odyssey2", "Odyssey 2");
        SYSTEM_FOLDERS.put("videopac", "Philips VideoPac");
        SYSTEM_FOLDERS.put("o2", "Odyssey 2");
        SYSTEM_FOLDERS.put("apfm1000", "APF-M1000");
        SYSTEM_FOLDERS.put("arcadia", "Arcadia 2001");
        SYSTEM_FOLDERS.put("vc4000", "Interton VC 4000");
        SYSTEM_FOLDERS.put("scv", "Super Cassette Vision");
        SYSTEM_FOLDERS.put("cassettevision", "Epoch Cassette Vision");
        SYSTEM_FOLDERS.put("gamecom", "Tiger Game.com");
        SYSTEM_FOLDERS.put("microvision", "Microvision");
        SYSTEM_FOLDERS.put("pokemini", "Pokemon Mini");
        SYSTEM_FOLDERS.put("arduboy", "Arduboy");
        SYSTEM_FOLDERS.put("uzebox", "Uzebox");
        SYSTEM_FOLDERS.put("vsmile", "VTech V.Smile");
        SYSTEM_FOLDERS.put("vflash", "VTech V.Flash");
        SYSTEM_FOLDERS.put("playdia", "Bandai Playdia");
        SYSTEM_FOLDERS.put("cdi", "Philips CD-i");
        SYSTEM_FOLDERS.put("pico", "Sega Pico");
        SYSTEM_FOLDERS.put("gamepock", "Game Pocket Computer");
        SYSTEM_FOLDERS.put("gameking", "GameKing");
        SYSTEM_FOLDERS.put("pocketchallenge", "Pocket Challenge V2");
        SYSTEM_FOLDERS.put("gp32", "GP32");
        SYSTEM_FOLDERS.put("gp2x", "GP2X");
        SYSTEM_FOLDERS.put("gizmondo", "Gizmondo");
        SYSTEM_FOLDERS.put("loopy", "Casio Loopy");
        SYSTEM_FOLDERS.put("rca", "RCA Studio II");
        SYSTEM_FOLDERS.put("studio2", "RCA Studio II");
        SYSTEM_FOLDERS.put("gmaster", "Game Master");
        SYSTEM_FOLDERS.put("myvision", "My Vision");
        SYSTEM_FOLDERS.put("xegs", "Atari XEGS");
        SYSTEM_FOLDERS.put("atarijaguarcd", "Atari Jaguar CD");
        SYSTEM_FOLDERS.put("superacan", "Super A'Can");
        SYSTEM_FOLDERS.put("satellaview", "Satellaview");
        SYSTEM_FOLDERS.put("sufami", "Sufami Turbo");
        SYSTEM_FOLDERS.put("sfc", "Super Famicom");
        SYSTEM_FOLDERS.put("n3ds", "New Nintendo 3DS");
        SYSTEM_FOLDERS.put("n64dd", "Nintendo 64DD");
        SYSTEM_FOLDERS.put("gameandwatch", "Game & Watch");
        SYSTEM_FOLDERS.put("apple2gs", "Apple IIgs");
        SYSTEM_FOLDERS.put("apple1", "Apple I");
        SYSTEM_FOLDERS.put("pet", "Commodore PET");
        SYSTEM_FOLDERS.put("c16", "Commodore 16");
        SYSTEM_FOLDERS.put("plus4", "Commodore Plus/4");
        SYSTEM_FOLDERS.put("samcoupe", "SAM Coupe");
        SYSTEM_FOLDERS.put("sordm5", "Sord M5");
        SYSTEM_FOLDERS.put("sorcerer", "Exidy Sorcerer");
        SYSTEM_FOLDERS.put("trs80", "TRS-80");
        SYSTEM_FOLDERS.put("coco", "TRS-80 Color Computer");
        SYSTEM_FOLDERS.put("dragon32", "Dragon 32");
        SYSTEM_FOLDERS.put("atom", "Acorn Atom");
        SYSTEM_FOLDERS.put("bbc", "BBC Micro");
        SYSTEM_FOLDERS.put("electron", "Acorn Electron");
        SYSTEM_FOLDERS.put("archimedes", "Acorn Archimedes");
        SYSTEM_FOLDERS.put("thomson", "Thomson MO/TO");
        SYSTEM_FOLDERS.put("tomytutor", "Tomy Tutor");
        SYSTEM_FOLDERS.put("pyuuta", "Tomy PyuTa");
        SYSTEM_FOLDERS.put("mtx", "Memotech MTX");
        SYSTEM_FOLDERS.put("vz200", "VTech VZ 200");
        SYSTEM_FOLDERS.put("laser200", "VTech Laser 200");
        SYSTEM_FOLDERS.put("laser310", "VTech Laser 310");
        SYSTEM_FOLDERS.put("laser500", "VTech Laser 500");
        SYSTEM_FOLDERS.put("uk101", "UK101");
        SYSTEM_FOLDERS.put("jupiter", "Jupiter Ace");
        SYSTEM_FOLDERS.put("aquarius", "Mattel Aquarius");
        SYSTEM_FOLDERS.put("x1", "Sharp X1");
        SYSTEM_FOLDERS.put("mz", "Sharp MZ");
        SYSTEM_FOLDERS.put("fm7", "Fujitsu FM-7");
        SYSTEM_FOLDERS.put("fm77av", "Fujitsu FM-77AV");
        SYSTEM_FOLDERS.put("fmtowns", "FM Towns");
        SYSTEM_FOLDERS.put("galaksija", "Galaksija");
        SYSTEM_FOLDERS.put("enterprise", "Enterprise 64");
        SYSTEM_FOLDERS.put("creativision", "CreatiVision");
        SYSTEM_FOLDERS.put("einstein", "Tatung Einstein");
        SYSTEM_FOLDERS.put("cpm", "CP/M");
        SYSTEM_FOLDERS.put("adam", "Coleco Adam");
        SYSTEM_FOLDERS.put("sc3000", "Sega SC-3000");
        SYSTEM_FOLDERS.put("ti99", "TI-99/4A");
        SYSTEM_FOLDERS.put("sol20", "Sol-20");
        SYSTEM_FOLDERS.put("nabu", "NABU PC");
        SYSTEM_FOLDERS.put("spectrumnext", "ZX Spectrum Next");
        SYSTEM_FOLDERS.put("vg5k", "Philips VG 5000");
        SYSTEM_FOLDERS.put("pv2000", "Casio PV-2000");
        SYSTEM_FOLDERS.put("pc6001", "NEC PC-6001");
        SYSTEM_FOLDERS.put("tvc", "Videoton TV Computer");
        SYSTEM_FOLDERS.put("comx", "COMX-35");
        SYSTEM_FOLDERS.put("mc1000", "CCE MC-1000");
        SYSTEM_FOLDERS.put("spectravideo", "Spectravideo");
        SYSTEM_FOLDERS.put("amstradnc", "Amstrad NC100");
        SYSTEM_FOLDERS.put("z88", "Cambridge Z88");
        SYSTEM_FOLDERS.put("newbrain", "Grundy NewBrain");
        SYSTEM_FOLDERS.put("sinclairql", "Sinclair QL");
        SYSTEM_FOLDERS.put("amigacdtv", "Amiga CDTV");
        SYSTEM_FOLDERS.put("apricot", "Apricot PC");
        SYSTEM_FOLDERS.put("kaypro", "Kaypro");
        SYSTEM_FOLDERS.put("interact", "Interact Computer");
        SYSTEM_FOLDERS.put("mc10", "Tandy MC-10");
        SYSTEM_FOLDERS.put("vector06c", "Vector-06C");
        SYSTEM_FOLDERS.put("socrates", "Sanyo Socrates");
        SYSTEM_FOLDERS.put("chihiro", "Chihiro (arcade)");
        SYSTEM_FOLDERS.put("triforce", "Triforce (arcade)");
        SYSTEM_FOLDERS.put("gaelco", "Gaelco (arcade)");
        SYSTEM_FOLDERS.put("hng64", "Hyper Neo Geo 64 (arcade)");
        SYSTEM_FOLDERS.put("megaplay", "Sega Mega Play (arcade)");
        SYSTEM_FOLDERS.put("megatech", "Sega Mega Tech (arcade)");
        SYSTEM_FOLDERS.put("playchoice10", "PlayChoice-10 (arcade)");
        SYSTEM_FOLDERS.put("pcecd", "PC Engine CD");
        SYSTEM_FOLDERS.put("tg16", "TurboGrafx-16");
        SYSTEM_FOLDERS.put("pico8", "PICO-8");
        SYSTEM_FOLDERS.put("tic80", "TIC-80");
        SYSTEM_FOLDERS.put("zmachine", "Infocom (Z-machine)");
        SYSTEM_FOLDERS.put("flash", "Adobe Flash");
        SYSTEM_FOLDERS.put("j2me", "Java ME (J2ME)");
        SYSTEM_FOLDERS.put("hypervision", "HyperScan");
        SYSTEM_FOLDERS.put("atari", "Atari (todos)");
        SYSTEM_FOLDERS.put("sega", "Sega (todos)");
        SYSTEM_FOLDERS.put("nintendo", "Nintendo (todos)");
        SYSTEM_FOLDERS.put("sony", "PlayStation (todos)");
        SYSTEM_FOLDERS.put("palm", "Palm OS");
        SYSTEM_FOLDERS.put("wince", "Windows CE");
        SYSTEM_FOLDERS.put("megajet", "Mega Jet");
        SYSTEM_FOLDERS.put("wondermega", "Wondermega");
        SYSTEM_FOLDERS.put("teradrive", "Teradrive");
        SYSTEM_FOLDERS.put("corrida", "Simulador de Corrida (arcade)");
        SYSTEM_FOLDERS.put("outrun", "OutRun (corrida)");
        SYSTEM_FOLDERS.put("daytona", "Daytona USA (corrida)");
        SYSTEM_FOLDERS.put("segarally", "Sega Rally (corrida)");
        SYSTEM_FOLDERS.put("cruisn", "Cruis'n USA (corrida)");
        SYSTEM_FOLDERS.put("ridgeracer", "Ridge Racer (corrida)");
        SYSTEM_FOLDERS.put("harddrivin", "Hard Drivin' (corrida)");
        SYSTEM_FOLDERS.put("tiro", "Simulador de Tiro (fliperama)");
        SYSTEM_FOLDERS.put("lightgun", "Pistola (Light Gun)");
        SYSTEM_FOLDERS.put("timecrisis", "Time Crisis (tiro)");
        SYSTEM_FOLDERS.put("hotd", "House of the Dead (tiro)");
        SYSTEM_FOLDERS.put("virtuacop", "Virtua Cop (tiro)");
        SYSTEM_FOLDERS.put("pointblank", "Point Blank (tiro)");
        SYSTEM_FOLDERS.put("opwolf", "Operation Wolf (tiro)");
        SYSTEM_FOLDERS.put("atarixl", "Atari XL/XE");
        SYSTEM_FOLDERS.put("atari800", "Atari 800");
        SYSTEM_FOLDERS.put("megacd", "Mega CD");
        SYSTEM_FOLDERS.put("32x", "Mega Drive 32X");
        SYSTEM_FOLDERS.put("pce", "PC Engine");
        SYSTEM_FOLDERS.put("sufamiturbo", "Sufami Turbo");
        SYSTEM_FOLDERS.put("ereader", "e-Reader");
        SYSTEM_FOLDERS.put("nsw", "Nintendo Switch");
        SYSTEM_FOLDERS.put("psxone", "PS One");
        SYSTEM_FOLDERS.put("playstation", "PlayStation (todos)");
        SYSTEM_FOLDERS.put("fliperama", "Fliperama (arcade)");
        SYSTEM_FOLDERS.put("kof", "The King of Fighters (arcade)");
        SYSTEM_FOLDERS.put("streetfighter", "Street Fighter (arcade)");
        SYSTEM_FOLDERS.put("mortalkombat", "Mortal Kombat (arcade)");
        SYSTEM_FOLDERS.put("marvelvscapcom", "Marvel vs. Capcom (arcade)");
        SYSTEM_FOLDERS.put("cruisnusa", "Cruis'n USA (arcade)");
    }

    /**
     * Sistemas "de linguiça" que NÃO entram na roda: séries de jogos tratadas
     * como emulador (rodam no MAME/HBMAME/FBA/Neo Geo), coringas "(todos)",
     * multi-genéricos e peso morto. A pasta ROMS correspondente é ignorada.
     */
    private static final HashSet<String> PLATFORM_BLOCKED = new HashSet<>(java.util.Arrays.asList(
            "arcade", "atari", "sega", "nintendo", "sony", "playstation", "fliperama",
            "coinops", "retroarch", "megajet", "wondermega", "teradrive",
            "palm", "wince", "xbla",
            // Atari (toda a familia)
            "atari2600", "a2600", "atari5200", "atari7800", "atari8bit", "atarixl",
            "atari800", "atarist", "atarilynx", "atarijaguar", "atarijaguarcd", "xegs",
            // WonderSwan
            "wonderswan", "wonderswancolor",
            // PC Engine / TG-16 / PC-FX
            "pcengine", "turbografx", "turbografx16", "pce", "pcecd", "tg16", "pcfx",
            // Computadores (retro)
            "amiga", "amigacd32", "amigacdtv", "c64", "c128", "vic20", "amstradcpc", "cpc",
            "msx", "msx2", "spectrum", "zxspectrum", "zx81", "macintosh", "apple2", "apple2gs",
            "apple1", "pet", "c16", "plus4", "samcoupe", "sordm5", "sorcerer", "trs80", "coco",
            "dragon32", "atom", "bbc", "electron", "archimedes", "thomson", "tomytutor", "pyuuta",
            "mtx", "vz200", "laser200", "laser310", "laser500", "uk101", "jupiter", "aquarius",
            "x1", "mz", "fm7", "fm77av", "fmtowns", "galaksija", "enterprise", "creativision",
            "einstein", "cpm", "adam", "sc3000", "ti99", "sol20", "nabu", "spectrumnext", "vg5k",
            "pv2000", "pc6001", "tvc", "comx", "mc1000", "spectravideo", "amstradnc", "z88",
            "newbrain", "sinclairql", "apricot", "kaypro", "interact", "mc10", "vector06c",
            "socrates", "scummvm", "dos",
            // Microconsolas/sistemas obscuros (sem pasta util no pacote)
            "gameking", "loopy", "myvision", "gmaster", "rca", "vc4000", "arcadia",
            "apfm1000", "astrocade", "cassettevision", "scv", "gamecom", "gizmondo",
            "hypervision", "playdia", "vflash", "gamepock", "pocketchallenge",
            "uzebox", "arduboy", "microvision", "pv1000", "megaduck", "gamate",
            "supervision", "ereader", "vsmile", "pico"));

    /**
     * Sistemas que SAEM da roda mas continuam jogaveis: os jogos das pastas
     * entram no emulador certo. (chave da pasta -> rotulo do sistema alvo)
     */
    private static final HashMap<String, String> PLATFORM_REDIRECT = new HashMap<>();
    static {
        // Arcades: MAME/CPS/Neo Geo/FBA viram HBMAME na roda
        PLATFORM_REDIRECT.put("mame", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("cps1", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("cps2", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("cps3", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("neogeo", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("neogeocd", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("fba", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("fbneo", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("finalburn", "Arcade HBMAME (homebrew/hacks)");
        // Series de jogos: entram no arcade tambem
        PLATFORM_REDIRECT.put("kof", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("streetfighter", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("mortalkombat", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("marvelvscapcom", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("cruisn", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("cruisnusa", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("corrida", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("outrun", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("daytona", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("segarally", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("ridgeracer", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("harddrivin", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("tiro", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("lightgun", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("timecrisis", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("hotd", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("virtuacop", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("pointblank", "Arcade HBMAME (homebrew/hacks)");
        PLATFORM_REDIRECT.put("opwolf", "Arcade HBMAME (homebrew/hacks)");
        // MUGEN roda no GameHub
        PLATFORM_REDIRECT.put("mugen", "PC Windows (GameHub)");
        // Aliases: fundem no sistema principal (nao criam entrada propria na roda)
        PLATFORM_REDIRECT.put("genesis", "Mega Drive");
        PLATFORM_REDIRECT.put("megacd", "Sega CD");
        PLATFORM_REDIRECT.put("sfc", "Super Nintendo");
        PLATFORM_REDIRECT.put("psxone", "PlayStation 1");
        PLATFORM_REDIRECT.put("n3ds", "Nintendo 3DS");
        PLATFORM_REDIRECT.put("n64dd", "Nintendo 64");
        PLATFORM_REDIRECT.put("videopac", "Odyssey 2");
    }

    /**
     * Rota do sistema -> app Android preferido (slash: MUGEN/TeknoParrot/Taito Type X e
     * qualquer jogo de Windows vao pelo Winlator; consoles usam o emulador nativo; se o
     * app preferido nao estiver instalado o jogo abre pelo escolhedor normal do Android).
     */
    private static final HashMap<String, String> SYSTEM_PACKAGES = new HashMap<>();
    static {
        SYSTEM_PACKAGES.put("psp", "org.ppsspp.ppsspp");
        SYSTEM_PACKAGES.put("ps2", "xyz.aethersx2.android");
        SYSTEM_PACKAGES.put("ps3", "net.rpcs3.rpcs3");
        SYSTEM_PACKAGES.put("psvita", "org.vita3k.emulator");
        SYSTEM_PACKAGES.put("vita", "org.vita3k.emulator");
        // Wii U: Fractal (novo, Android) primeiro; Cemu como fallback
        SYSTEM_PACKAGES.put("wiiu", "app.fractal.wiiu");
        SYSTEM_PACKAGES.put("switch", "dev.eden.eden_emulator");
        SYSTEM_PACKAGES.put("switch2", "dev.eden.eden_emulator");
        SYSTEM_PACKAGES.put("gamecube", "org.dolphinemu.dolphinemu");
        SYSTEM_PACKAGES.put("gc", "org.dolphinemu.dolphinemu");
        SYSTEM_PACKAGES.put("wii", "org.dolphinemu.dolphinemu");
        SYSTEM_PACKAGES.put("openbor", "org.openbor.engine");
        SYSTEM_PACKAGES.put("pinball", "org.vpinball.VPinballX");
        SYSTEM_PACKAGES.put("pinballfx", "com.zenstudios.PinballFx");
        SYSTEM_PACKAGES.put("pinballfx2", "com.zenstudios.zenpinball2");
        SYSTEM_PACKAGES.put("pinballfx3", "com.zenstudios.PinballFX3");
        SYSTEM_PACKAGES.put("pinballarcade", "com.farsight.PinballArcade");
        SYSTEM_PACKAGES.put("futurepinball", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("pc", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("windows", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("winlator", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("mugen", "com.xiaoji.gamehub");
        // Xbox: rota experimental via motor Windows (xemu/Xenia). O chihiro
        // (placa arcade do Xbox) roda no MAME/HBMAME nativo.
        SYSTEM_PACKAGES.put("xbox", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("xbla", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("xbox360", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("x360", "com.xiaoji.gamehub");
        // XenDroid Plus (nativo Android) tem prioridade na deteccao por nome
        // (alias acima); winlator fica como fallback quando nao instalado.
        SYSTEM_PACKAGES.put("teknoparrot", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("taitotypex", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("typex", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("lindbergh", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("nesicaxlive", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("nesica", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("coinops", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("dos", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("pcdos", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("pgm", "com.retroarch");
        SYSTEM_PACKAGES.put("pgm2", "com.retroarch");
        SYSTEM_PACKAGES.put("retroarch", "com.retroarch");
        // Arcade mesclado com HBMAME: HBMAME primeiro (standalone ou core),
        // RetroArch como fallback. Os sets mesclados de HBMAME cobrem PGM,
        // CPS-1/2/3, Neo Geo, Model 1/2/3, Zinc e FinalBurn.
        SYSTEM_PACKAGES.put("hbmame", "com.retroarch");
        SYSTEM_PACKAGES.put("pgm", "com.retroarch");
        SYSTEM_PACKAGES.put("pgm2", "com.retroarch");
        SYSTEM_PACKAGES.put("cps1", "com.retroarch");
        SYSTEM_PACKAGES.put("cps2", "com.retroarch");
        SYSTEM_PACKAGES.put("cps3", "com.retroarch");
        SYSTEM_PACKAGES.put("neogeo", "com.retroarch");
        SYSTEM_PACKAGES.put("neogeo64", "com.retroarch");
        SYSTEM_PACKAGES.put("fba", "com.retroarch");
        SYSTEM_PACKAGES.put("fbneo", "com.retroarch");
        SYSTEM_PACKAGES.put("finalburn", "com.retroarch");
        SYSTEM_PACKAGES.put("zinc", "com.retroarch");
        SYSTEM_PACKAGES.put("model1", "com.retroarch");
        SYSTEM_PACKAGES.put("model2", "com.retroarch");
        SYSTEM_PACKAGES.put("model3", "com.retroarch");
        SYSTEM_PACKAGES.put("triforce", "com.retroarch");
        SYSTEM_PACKAGES.put("mugen", "com.xiaoji.gamehub");
        SYSTEM_PACKAGES.put("teknoparrot", "com.xiaoji.gamehub");
    }

    /**
     * Rota do sistema -> nome do sistema no banco publico libretro-thumbnails
     * (raw.githubusercontent.com), usado pelo scraping de capas (igual ao
     * RetroArch). Sistemas fora do mapa (arcade/MAME) usam "Mame 2003 Plus".
     */
    private static final HashMap<String, String> LIBRETRO_SYSTEMS = new HashMap<>();
    static {
        LIBRETRO_SYSTEMS.put("nes", "Nintendo - Nintendo Entertainment System");
        LIBRETRO_SYSTEMS.put("famicom", "Nintendo - Nintendo Entertainment System");
        LIBRETRO_SYSTEMS.put("fds", "Nintendo - Family Computer Disk System");
        LIBRETRO_SYSTEMS.put("snes", "Nintendo - Super Nintendo Entertainment System");
        LIBRETRO_SYSTEMS.put("n64", "Nintendo - Nintendo 64");
        LIBRETRO_SYSTEMS.put("gameboy", "Nintendo - Game Boy");
        LIBRETRO_SYSTEMS.put("gb", "Nintendo - Game Boy");
        LIBRETRO_SYSTEMS.put("gbc", "Nintendo - Game Boy Color");
        LIBRETRO_SYSTEMS.put("gba", "Nintendo - Game Boy Advance");
        LIBRETRO_SYSTEMS.put("nds", "Nintendo - Nintendo DS");
        LIBRETRO_SYSTEMS.put("3ds", "Nintendo - Nintendo 3DS");
        LIBRETRO_SYSTEMS.put("virtualboy", "Nintendo - Virtual Boy");
        LIBRETRO_SYSTEMS.put("psx", "Sony - PlayStation");
        LIBRETRO_SYSTEMS.put("ps1", "Sony - PlayStation");
        LIBRETRO_SYSTEMS.put("ps2", "Sony - PlayStation 2");
        LIBRETRO_SYSTEMS.put("ps3", "Sony - PlayStation 3");
        LIBRETRO_SYSTEMS.put("psp", "Sony - PlayStation Portable");
        LIBRETRO_SYSTEMS.put("psvita", "Sony - PlayStation Vita");
        LIBRETRO_SYSTEMS.put("vita", "Sony - PlayStation Vita");
        LIBRETRO_SYSTEMS.put("dreamcast", "Sega - Dreamcast");
        LIBRETRO_SYSTEMS.put("saturn", "Sega - Saturn");
        LIBRETRO_SYSTEMS.put("megadrive", "Sega - Mega Drive - Genesis");
        LIBRETRO_SYSTEMS.put("genesis", "Sega - Mega Drive - Genesis");
        LIBRETRO_SYSTEMS.put("mastersystem", "Sega - Master System - Mark III");
        LIBRETRO_SYSTEMS.put("sms", "Sega - Master System - Mark III");
        LIBRETRO_SYSTEMS.put("gamegear", "Sega - Game Gear");
        LIBRETRO_SYSTEMS.put("segacd", "Sega - Mega-CD - Sega CD");
        LIBRETRO_SYSTEMS.put("sega32x", "Sega - 32X");
        LIBRETRO_SYSTEMS.put("neogeo", "SNK - Neo Geo");
        LIBRETRO_SYSTEMS.put("neogeopocket", "SNK - Neo Geo Pocket");
        LIBRETRO_SYSTEMS.put("wonderswan", "Bandai - WonderSwan");
        LIBRETRO_SYSTEMS.put("wonderswancolor", "Bandai - WonderSwan Color");
        LIBRETRO_SYSTEMS.put("atari2600", "Atari - 2600");
        LIBRETRO_SYSTEMS.put("a2600", "Atari - 2600");
        LIBRETRO_SYSTEMS.put("atari5200", "Atari - 5200");
        LIBRETRO_SYSTEMS.put("atari7800", "Atari - 7800");
        LIBRETRO_SYSTEMS.put("atarilynx", "Atari - Lynx");
        LIBRETRO_SYSTEMS.put("atarijaguar", "Atari - Jaguar");
        LIBRETRO_SYSTEMS.put("colecovision", "Coleco - ColecoVision");
        LIBRETRO_SYSTEMS.put("intellivision", "Mattel - Intellivision");
        LIBRETRO_SYSTEMS.put("vectrex", "GCE - Vectrex");
        LIBRETRO_SYSTEMS.put("gamecube", "Nintendo - GameCube");
        LIBRETRO_SYSTEMS.put("gc", "Nintendo - GameCube");
        LIBRETRO_SYSTEMS.put("wii", "Nintendo - Wii");
        LIBRETRO_SYSTEMS.put("wiiu", "Nintendo - Wii U");
        LIBRETRO_SYSTEMS.put("switch", "Nintendo - Switch");
        LIBRETRO_SYSTEMS.put("xbox", "Microsoft - Xbox");
        LIBRETRO_SYSTEMS.put("xbox360", "Microsoft - Xbox 360");
    }

    /** Cor de marca por sistema: anel do sistema selecionado no carrossel. */
    private static final HashMap<String, Integer> SYSTEM_COLORS = new HashMap<>();
    static {
        SYSTEM_COLORS.put("nes", 0xFFD2001C);
        SYSTEM_COLORS.put("famicom", 0xFFB33A3A);
        SYSTEM_COLORS.put("fds", 0xFFB33A3A);
        SYSTEM_COLORS.put("snes", 0xFF5B4A9E);
        SYSTEM_COLORS.put("n64", 0xFF3C6E47);
        SYSTEM_COLORS.put("gameboy", 0xFF9BA65D);
        SYSTEM_COLORS.put("gb", 0xFF9BA65D);
        SYSTEM_COLORS.put("gbc", 0xFF8B3FA8);
        SYSTEM_COLORS.put("gba", 0xFF6B5CA5);
        SYSTEM_COLORS.put("nds", 0xFF7E8894);
        SYSTEM_COLORS.put("3ds", 0xFFCC2E2E);
        SYSTEM_COLORS.put("virtualboy", 0xFFD02E2E);
        SYSTEM_COLORS.put("psx", 0xFF5A6B8C);
        SYSTEM_COLORS.put("ps1", 0xFF5A6B8C);
        SYSTEM_COLORS.put("ps2", 0xFF2B4C9B);
        SYSTEM_COLORS.put("ps3", 0xFF2B4C9B);
        SYSTEM_COLORS.put("psp", 0xFF4A5A6A);
        SYSTEM_COLORS.put("psvita", 0xFF00A0E9);
        SYSTEM_COLORS.put("vita", 0xFF00A0E9);
        SYSTEM_COLORS.put("dreamcast", 0xFFCC6600);
        SYSTEM_COLORS.put("saturn", 0xFF465AA4);
        SYSTEM_COLORS.put("megadrive", 0xFF1C6BB5);
        SYSTEM_COLORS.put("genesis", 0xFF1C6BB5);
        SYSTEM_COLORS.put("mastersystem", 0xFF2E5FA3);
        SYSTEM_COLORS.put("sms", 0xFF2E5FA3);
        SYSTEM_COLORS.put("gamegear", 0xFF6A3FA0);
        SYSTEM_COLORS.put("segacd", 0xFF3B7DBF);
        SYSTEM_COLORS.put("sega32x", 0xFF444A57);
        SYSTEM_COLORS.put("neogeo", 0xFFE8B32A);
        SYSTEM_COLORS.put("neogeopocket", 0xFF8A5CC0);
        SYSTEM_COLORS.put("wonderswan", 0xFF5E8FBF);
        SYSTEM_COLORS.put("wonderswancolor", 0xFF3F6FB5);
        SYSTEM_COLORS.put("atari2600", 0xFFD5442B);
        SYSTEM_COLORS.put("a2600", 0xFFD5442B);
        SYSTEM_COLORS.put("atari5200", 0xFFC25B3A);
        SYSTEM_COLORS.put("atari7800", 0xFFB5522E);
        SYSTEM_COLORS.put("atarilynx", 0xFF2E6E5A);
        SYSTEM_COLORS.put("atarijaguar", 0xFFB5342E);
        SYSTEM_COLORS.put("colecovision", 0xFFD98E2B);
        SYSTEM_COLORS.put("intellivision", 0xFFC29A3B);
        SYSTEM_COLORS.put("vectrex", 0xFF3F6FB5);
        SYSTEM_COLORS.put("gamecube", 0xFF5C4E9E);
        SYSTEM_COLORS.put("gc", 0xFF5C4E9E);
        SYSTEM_COLORS.put("wii", 0xFF5FB8E8);
        SYSTEM_COLORS.put("wiiu", 0xFF00A3E0);
        SYSTEM_COLORS.put("switch", 0xFFE60012);
        SYSTEM_COLORS.put("xbox", 0xFF107C10);
        SYSTEM_COLORS.put("xbox360", 0xFF9BC848);
    }

    private static int brandColor(String key) {
        Integer c = SYSTEM_COLORS.get(key);
        return c == null ? 0xFF35D06A : c;
    }

    private static final String[] GAME_FILE_EXTS = {
            ".zip", ".7z", ".rom", ".bin", ".iso", ".img", ".cue", ".chd", ".cso",
            ".nsp", ".xci", ".nca", ".nsz", ".xcz", ".pak", ".a26", ".a78", ".lnx", ".jag", ".j64",
            ".nes", ".fds", ".sfc", ".smc", ".gb", ".gbc", ".gba", ".nds", ".3ds",
            ".cia", ".v64", ".z64", ".n64", ".md", ".sms", ".gg", ".32x", ".pbp",
            ".vec", ".col", ".int", ".ws", ".wsc", ".ngp", ".ngc", ".dsk", ".cas",
            ".atr", ".exe",
            ".pce", ".sg", ".vpk", ".xex", ".wad", ".wbfs",
            ".gcm", ".rvz", ".adf", ".d64", ".t64", ".tap", ".tzx", ".m3u", ".prg",
            ".rar", ".cab", ".gcz", ".ciso", ".dol", ".elf", ".mdf",
            ".vpx", ".vpt", ".fpt", ".b2s",
    };
    private static final long WIPE_DELAY_MS = 250;

    private ArrayList<File> romDirs = new ArrayList<>();
    private ArrayList<File> snapDirs = new ArrayList<>();
    private ArrayList<File> emuDirs = new ArrayList<>();
    private ArrayList<SystemEntry> systems = new ArrayList<>();
    private File layoutDir;
    private ImageView layoutBg;
    private TextView emptyView;
    private TextView emuButton;
    private TextView padToggle;
    private TextView topTitle;
    private TextView topSystem;
    private View padView;
    private boolean storageGranted;
    private LinkedHashMap<String, File> themeDirs = new LinkedHashMap<>();
    private String activeTheme;
    /** Visual da lista de jogos: false = lista normal, true = roleta de wheels (REVOLUTION ARCADE). */
    private boolean roletaMode;
    /** Layout MULTIJOGOS: lista a esquerda, preview do jogo em moldura a direita. */
    private boolean multijogosMode;
    private View mjFrame;
    private boolean systemsMode;
    private boolean systemGamesMode;
    private boolean showFavs;
    private boolean emuListMode;
    private SystemEntry currentSystem;
    private TextView favToggle;
    private TextView sysToggle;
    private TextView gearBtn;
    private TextView gameNameView;
    private ImageView consoleView;
    private SysCarouselView carousel;
    private android.hardware.input.InputManager.InputDeviceListener deviceListener;

    private FrameLayout root;
    private TextView clockView;
    private TextView countView;
    private ListView list;
    private GameAdapter adapter;
    private SnapshotHost snapshotHost;
    private final Handler clockHandler = new Handler();
    private final Runnable clockTick = new Runnable() {
        @Override
        public void run() {
            updateClock();
            clockHandler.postDelayed(this, 15000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AssetInstaller.install(this);

        root = new FrameLayout(this);
        root.setBackgroundColor(COR_FUNDO);

        snapshotHost = new SnapshotHost(this);
        root.addView(snapshotHost, snapshotFrameParams());

        computeMediaDirs();
        storageGranted = hasStoragePermission();

        String savedTheme = getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .getString("theme", null);
        activeTheme = savedTheme == null ? "NATIVO: adv-multi"
                : (savedTheme.isEmpty() ? null : savedTheme);
        roletaMode = getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .getBoolean("roleta", false);
        multijogosMode = getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .getBoolean("multijogos", false);

        adapter = new GameAdapter();
        loadAdapterAsync(true, null);

        applyLayoutBackground();

        list = new ListView(this);
        list.setAdapter(adapter);
        list.setDivider(null);
        list.setVerticalFadingEdgeEnabled(true);
        list.setFadingEdgeLength(dp(48));
        list.setVerticalScrollBarEnabled(false);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (emuListMode) {
                    String k = adapter.romAt(position);
                    setEmuEnabled(k, !emuEnabled(k));
                    adapter.load(FrontendActivity.this);
                    list.setSelection(position);
                    updateCount(position);
                    return;
                }
                if (systemsMode) {
                    openSystemAt(position);
                } else if (systemGamesMode) {
                    openGameFile(adapter.fileAt(position), currentSystem.key);
                } else {
                    launch(adapter.romAt(position));
                }
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (systemsMode || systemGamesMode) {
                    return false;
                }
                showGameMenu(position);
                return true;
            }
        });
        list.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                adapter.selected = position;
                list.invalidateViews();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        root.addView(list, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        carousel = new SysCarouselView(this);
        carousel.setVisibility(View.GONE);
        carousel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                carousel.activate();
            }
        });
        carousel.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (systemsMode) {
                    openSystemAt(carousel.selected);
                    return true;
                }
                if (adapter.getCount() > 0
                        && carousel.selected < adapter.getCount()) {
                    showGameMenu(carousel.selected);
                    return true;
                }
                return false;
            }
        });
        root.addView(carousel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        gameNameView = new TextView(this);
        gameNameView.setSingleLine(true);
        gameNameView.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        gameNameView.setTextSize(26);
        gameNameView.setTextColor(Color.WHITE);
        gameNameView.setShadowLayer(dp(3), 0, dp(2), Color.BLACK);
        gameNameView.setGravity(Gravity.CENTER);
        gameNameView.setVisibility(View.GONE);
        FrameLayout.LayoutParams gnp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        gnp.topMargin = (int) (getResources().getDisplayMetrics().heightPixels * 0.535f);
        root.addView(gameNameView, gnp);

        consoleView = new ImageView(this);
        consoleView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        consoleView.setVisibility(View.GONE);
        FrameLayout.LayoutParams cvp = snapshotFrameParams();
        cvp.setMargins(dp(30), dp(30), dp(30), dp(30));
        root.addView(consoleView, cvp);

        int pad = dp(14);
        LinearLayout topbar = new LinearLayout(this);
        topbar.setOrientation(LinearLayout.VERTICAL);
        topbar.setGravity(Gravity.CENTER_HORIZONTAL);
        topbar.setPadding(pad, pad, pad, 0);

        TextView title = new TextView(this);
        title.setText("ADVMENU PLUS");
        title.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        title.setTextSize(22);
        title.setTextColor(COR_DETALHE);
        title.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        topbar.addView(title);
        topTitle = title;

        TextView system = new TextView(this);
        system.setText("ARCADE  •  ADVANCEMAME");
        system.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        system.setTextSize(13);
        system.setTextColor(COR_TEXTO);
        system.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        topbar.addView(system);
        topSystem = system;

        root.addView(topbar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        clockView = new TextView(this);
        clockView.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        clockView.setTextSize(18);
        clockView.setTextColor(COR_TEXTO);
        clockView.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        clockView.setPadding(0, pad, pad, 0);
        root.addView(clockView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END));

        countView = new TextView(this);
        countView.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        countView.setTextSize(13);
        countView.setTextColor(COR_DETALHE);
        countView.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        countView.setPadding(pad, 0, 0, pad);
        root.addView(countView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START));

        TextView themeBtn = new TextView(this);
        themeBtn.setText("TEMA");
        themeBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        themeBtn.setTextSize(14);
        themeBtn.setTextColor(COR_DETALHE);
        themeBtn.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        themeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemePicker();
            }
        });
        root.addView(themeBtn, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        TextView sysBtn = new TextView(this);
        sysBtn.setText("SISTEMAS");
        sysBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        sysBtn.setTextSize(14);
        sysBtn.setTextColor(COR_DETALHE);
        sysBtn.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        sysBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleSystemsView();
            }
        });
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        slp.rightMargin = dp(4);
        slp.bottomMargin = dp(40);
        root.addView(sysBtn, slp);
        sysToggle = sysBtn;
        sysToggle.setAlpha(0.45f);

        TextView favBtn = new TextView(this);
        favBtn.setText("FAVORITOS");
        favBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        favBtn.setTextSize(14);
        favBtn.setTextColor(COR_DETALHE);
        favBtn.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        favBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFavs();
            }
        });
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        flp.rightMargin = dp(4);
        flp.bottomMargin = dp(76);
        root.addView(favBtn, flp);
        favToggle = favBtn;

        TextView padBtn = new TextView(this);
        padBtn.setText("CONTROLE");
        padBtn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        padBtn.setTextSize(14);
        padBtn.setTextColor(COR_DETALHE);
        padBtn.setPadding(dp(6), 0, 0, dp(14));
        padBtn.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        padBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePad();
            }
        });
        padBtn.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showKeyMapDialog();
                return true;
            }
        });
        padToggle = padBtn;

        updateEmptyState();
        applyMultijogosLayout();

        setContentView(root);

        SharedPreferences prefs = getSharedPreferences("advmenu", Context.MODE_PRIVATE);
        boolean padOn = prefs.getBoolean("pad", false);
        loadKeyMap();
        padView = buildPadView();
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        plp.bottomMargin = dp(84);
        root.addView(padView, plp);
        padView.setVisibility(padOn ? View.VISIBLE : View.GONE);
        padToggle.setAlpha(padOn ? 1f : 0.45f);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        tlp.bottomMargin = dp(40);
        root.addView(padToggle, tlp);

        TextView gear = new TextView(this);
        gear.setText("\u2699");
        gear.setTextSize(16);
        gear.setTextColor(COR_DETALHE);
        gear.setAlpha(0.6f);
        gear.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        gear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsMenu();
            }
        });
        FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        glp.leftMargin = dp(8);
        glp.topMargin = dp(6);
        root.addView(gear, glp);
        gearBtn = gear;

        android.hardware.input.InputManager im =
                (android.hardware.input.InputManager) getSystemService(Context.INPUT_SERVICE);
        if (im != null) {
            deviceListener = new android.hardware.input.InputManager.InputDeviceListener() {
                @Override
                public void onInputDeviceAdded(int deviceId) {
                    updateControllerUi();
                }

                @Override
                public void onInputDeviceRemoved(int deviceId) {
                    updateControllerUi();
                }

                @Override
                public void onInputDeviceChanged(int deviceId) {
                    updateControllerUi();
                }
            };
            im.registerInputDeviceListener(deviceListener, null);
        }

        if (!storageGranted) {
            requestStoragePermission();
        }

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        list.post(new Runnable() {
            @Override
            public void run() {
                if (adapter.getCount() > 0) {
                    list.setSelection(0);
                }
                updateSnapshotVisibility();
                updateCount(0);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        clockHandler.post(clockTick);
        snapshotHost.resume();
        updateControllerUi();
        boolean granted = hasStoragePermission();
        if (granted != storageGranted) {
            storageGranted = granted;
            reloadGames();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        boolean granted = hasStoragePermission();
        if (granted != storageGranted) {
            storageGranted = granted;
            reloadGames();
        }
    }

    /** Recarrega ROMs/snapshots/layout/emuladores depois da permissao de armazenamento. */
    private void reloadGames() {
        applyLayoutBackground();
        applyEmulatorsButton();
        loadAdapterAsync(true, new Runnable() {
            @Override
            public void run() {
                if (adapter.selected >= adapter.getCount()) {
                    adapter.selected = 0;
                }
                if (adapter.getCount() > 0) {
                    list.setSelection(adapter.selected);
                }
                updateSnapshotVisibility();
                if (carousel != null && carousel.getVisibility() == View.VISIBLE) {
                    carousel.setSelectedIndex(carousel.selected, true);
                }
            }
        });
    }

    private final java.util.concurrent.ExecutorService bgExec =
            java.util.concurrent.Executors.newSingleThreadExecutor();

    /**
     * Recarrega pastas (temas/ROMs/midias/emuladores) e a lista FORA da thread
     * de UI. Evita o ANR "REVOLUTION ARCADE nao esta respondendo" ao abrir o app ou
     * trocar de modo quando ha muitas ROMs no cartao de memoria.
     */
    private void loadAdapterAsync(final boolean rescanDirs, final Runnable onDone) {
        final int sel = adapter.selected;
        bgExec.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    if (rescanDirs) {
                        computeMediaDirs();
                    }
                    final GameAdapter.Data data = adapter.loadData(FrontendActivity.this);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            adapter.publish(data);
                            if (adapter.selected >= adapter.getCount()) {
                                adapter.selected = Math.min(sel, Math.max(0, adapter.getCount() - 1));
                            }
                            list.invalidateViews();
                            updateEmptyState();
                            updateCount(adapter.selected);
                            if (onDone != null) {
                                onDone.run();
                            }
                        }
                    });
                } catch (Throwable t) {
                    android.util.Log.e("FrontendActivity", "loadAdapterAsync", t);
                }
            }
        });
    }

    /** Botao canto inferior-direito: EMULADORES (apps de PC instalados + APKs da pasta emuladores). */
    private void applyEmulatorsButton() {
        if (emuButton != null) {
            root.removeView(emuButton);
            emuButton = null;
        }
        TextView btn = new TextView(this);
        btn.setText("EMULADORES");
        btn.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        btn.setTextSize(14);
        btn.setTextColor(COR_DETALHE);
        btn.setPadding(0, 0, dp(14), dp(14));
        btn.setShadowLayer(dp(2), 0, 0, Color.BLACK);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEmulatorsList();
            }
        });
        root.addView(btn, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END));
        emuButton = btn;
    }

    /** D-pad vermelho com centro redondo (esquerda) + botoes redondos azuis (direita). */
    private View buildPadView() {
        FrameLayout overlay = new FrameLayout(this);

        LinearLayout cross = new LinearLayout(this);
        cross.setOrientation(LinearLayout.VERTICAL);
        cross.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        mid.setGravity(Gravity.CENTER_VERTICAL);
        cross.addView(padArrow("\u25B2", KeyEvent.KEYCODE_DPAD_UP));
        mid.addView(padArrow("\u25C0", KeyEvent.KEYCODE_DPAD_LEFT));
        mid.addView(padCenter());
        mid.addView(padArrow("\u25B6", KeyEvent.KEYCODE_DPAD_RIGHT));
        cross.addView(mid);
        cross.addView(padArrow("\u25BC", KeyEvent.KEYCODE_DPAD_DOWN));
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        clp.leftMargin = dp(10);
        clp.bottomMargin = dp(6);
        overlay.addView(cross, clp);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.setGravity(Gravity.CENTER);
        LinearLayout r1 = new LinearLayout(this);
        r1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout r2 = new LinearLayout(this);
        r2.setOrientation(LinearLayout.HORIZONTAL);
        r1.addView(padRound("X", KeyEvent.KEYCODE_PAGE_UP));
        r1.addView(padRound("Y", KeyEvent.KEYCODE_PAGE_DOWN));
        r2.addView(padRound("A", KeyEvent.KEYCODE_DPAD_CENTER));
        r2.addView(padRound("B", KeyEvent.KEYCODE_BACK));
        buttons.addView(r1);
        buttons.addView(r2);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        blp.rightMargin = dp(10);
        blp.bottomMargin = dp(6);
        overlay.addView(buttons, blp);
        return overlay;
    }

    private TextView padArrow(String arrow, final int keyCode) {
        final TextView b = new TextView(this);
        b.setText(arrow);
        b.setTextSize(30);
        b.setTextColor(Color.rgb(220, 40, 40));
        b.setGravity(Gravity.CENTER);
        int s = dp(44);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s, s);
        b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendKey(keyCode);
            }
        });
        return b;
    }

    private TextView padCenter() {
        final TextView b = new TextView(this);
        b.setGravity(Gravity.CENTER);
        int s = dp(46);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s, s);
        b.setLayoutParams(lp);
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(Color.rgb(204, 32, 32));
        b.setBackground(bg);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendKey(KeyEvent.KEYCODE_DPAD_CENTER);
            }
        });
        return b;
    }

    private TextView padRound(final String label, final int keyCode) {
        final TextView b = new TextView(this);
        b.setText(label);
        b.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        int s = dp(52);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(s, s);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        b.setLayoutParams(lp);
        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bg.setColor(Color.argb(215, 42, 106, 204));
        b.setBackground(bg);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendKey(keyCode);
            }
        });
        return b;
    }

    private void sendKey(int code) {
        long now = SystemClock.uptimeMillis();
        list.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0, 0));
        list.dispatchKeyEvent(new KeyEvent(now, now + 40, KeyEvent.ACTION_UP, code, 0, 0));
    }

    private void togglePad() {
        if (padView == null || padToggle == null) {
            return;
        }
        boolean visible = padView.getVisibility() != View.VISIBLE;
        padView.setVisibility(visible ? View.VISIBLE : View.GONE);
        padToggle.setAlpha(visible ? 1f : 0.45f);
        getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .edit().putBoolean("pad", visible).apply();
    }

    /** Mapeamento do gamepad fisico (menu): aperte CONTROLE por tempo longo para mapear. */
    private static final String[] PAD_ACTIONS = {
            "CIMA", "BAIXO", "ESQUERDA", "DIREITA", "A (CONFIRMAR)", "B (VOLTAR)",
            "PAGINA ACIMA", "PAGINA ABAIXO",
    };
    private int mapTarget = -1;
    private final int[] keyMap = {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_PAGE_UP, KeyEvent.KEYCODE_PAGE_DOWN,
    };

    private void showKeyMapDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("MAPEAR GAMEPAD F\u00cdSICO")
                .setItems(PAD_ACTIONS, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        mapTarget = which;
                        android.widget.Toast.makeText(FrontendActivity.this,
                                "Aperte no gamepad a tecla para " + PAD_ACTIONS[which],
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void loadKeyMap() {
        SharedPreferences p = getSharedPreferences("advmenu", Context.MODE_PRIVATE);
        for (int i = 0; i < keyMap.length; i++) {
            keyMap[i] = p.getInt("map" + i, keyMap[i]);
        }
    }

    private int actionForKey(int keyCode) {
        for (int i = 0; i < keyMap.length; i++) {
            if (keyMap[i] == keyCode) {
                return i;
            }
        }
        return -1;
    }

    /** Rodinha/scroll de mouse e outros aparelhos genericos (USB/Bluetooth/wireless). */
    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        if (list != null && (ev.getSource() & android.view.InputDevice.SOURCE_CLASS_POINTER) != 0
                && ev.getAction() == MotionEvent.ACTION_SCROLL) {
            return list.dispatchGenericMotionEvent(ev);
        }
        return super.dispatchGenericMotionEvent(ev);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (mapTarget >= 0) {
            keyMap[mapTarget] = keyCode;
            getSharedPreferences("advmenu", Context.MODE_PRIVATE).edit()
                    .putInt("map" + mapTarget, keyCode).apply();
            mapTarget = -1;
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_START && event != null
                && event.getRepeatCount() > 0) {
            return true; // START: ignora auto-repeat (evita ligar/desligar sozinho)
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_START) {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - lastStartAt < 500) {
                return true; // antirressalto: 1 toggle a cada 500ms
            }
            lastStartAt = now;
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_START && systemsMode
                && carousel != null && carousel.getVisibility() == View.VISIBLE) {
            // START: aperta uma vez = LIGA; aperta de novo = DESLIGA
            toggleCurrentSystem();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_START && emuListMode && list != null) {
            int pos = list.getSelectedItemPosition();
            if (pos >= 0 && pos < adapter.getCount()) {
                String k = adapter.romAt(pos);
                setEmuEnabled(k, !emuEnabled(k));
                adapter.load(this);
                list.setSelection(pos);
                updateCount(pos);
            }
            return true;
        }
        int act = actionForKey(keyCode);
        if (act < 0 && keyCode == KeyEvent.KEYCODE_BUTTON_Y) act = 6;   // LB/PgUp
        if (act < 0 && keyCode == KeyEvent.KEYCODE_BUTTON_X) act = 7;   // RB/PgDn
        if (act >= 0 && handleAction(act, event)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    /** Acao de navegacao (0..7) no carrossel OU na lista; reuso pelo joystick analogico. */
    private boolean handleAction(int act, KeyEvent event) {
        if (carousel != null && carousel.getVisibility() == View.VISIBLE) {
            if (act == 0 || act == 2) { carousel.move(-1); return true; }
            if (act == 1 || act == 3) { carousel.move(1); return true; }
            if (act == 4) {
                if (systemsMode && event != null && event.getRepeatCount() >= 2) {
                    openSystemAt(carousel.selected);
                } else {
                    carousel.activate();
                }
                return true;
            }
            if (act == 5) { onBackPressed(); return true; }
            if (act == 6) { carousel.move(-5); return true; }
            if (act == 7) { carousel.move(5); return true; }
        }
        if (list != null) {
            if (act == 0) { sendKey(KeyEvent.KEYCODE_DPAD_UP); return true; }
            if (act == 1) { sendKey(KeyEvent.KEYCODE_DPAD_DOWN); return true; }
            if (act == 2) { sendKey(KeyEvent.KEYCODE_DPAD_LEFT); return true; }
            if (act == 3) { sendKey(KeyEvent.KEYCODE_DPAD_RIGHT); return true; }
            if (act == 4) { sendKey(KeyEvent.KEYCODE_DPAD_CENTER); return true; }
            if (act == 5) { onBackPressed(); return true; }
            if (act == 6) { sendKey(KeyEvent.KEYCODE_PAGE_UP); return true; }
            if (act == 7) { sendKey(KeyEvent.KEYCODE_PAGE_DOWN); return true; }
        }
        return false;
    }

    /** Gamepad analogico: alavanca/hat viram navegacao (sem precisar mapear). */
    private long lastAxisAt = 0;

    /** Antirressalto do START (liga/desliga sistema/emulador). */
    private long lastStartAt = 0;

    @Override
    public boolean onGenericMotionEvent(MotionEvent ev) {
        if ((ev.getSource() & android.view.InputDevice.SOURCE_CLASS_JOYSTICK) != 0) {
            int act = -1;
            float hx = ev.getAxisValue(MotionEvent.AXIS_HAT_X);
            float hy = ev.getAxisValue(MotionEvent.AXIS_HAT_Y);
            float lx = ev.getAxisValue(MotionEvent.AXIS_X);
            float ly = ev.getAxisValue(MotionEvent.AXIS_Y);
            if (hx < -0.5f) act = 2; else if (hx > 0.5f) act = 3;
            else if (hy < -0.5f) act = 0; else if (hy > 0.5f) act = 1;
            else if (lx < -0.6f) act = 2; else if (lx > 0.6f) act = 3;
            else if (ly < -0.6f) act = 0; else if (ly > 0.6f) act = 1;
            if (act >= 0) {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - lastAxisAt > 160) {
                    lastAxisAt = now;
                    if (handleAction(act, null)) {
                        return true;
                    }
                } else {
                    return true;
                }
            }
        }
        return super.onGenericMotionEvent(ev);
    }

    /** Menu de navegacao de SISTEMAS/EMULADORES com o tema ativo; volta com o mesmo botao. */
    private void toggleSystemsView() {
        if (systemGamesMode) {
            backToSystems();
            return;
        }
        if (systemsMode) {
            backToArcade();
            return;
        }
        systemsMode = true;
        sysToggle.setAlpha(1f);
        topSystem.setText("SISTEMAS  \u2022  EMULADORES");
        adapter.load(this);
        list.setSelection(0);
        updateEmptyState();
        updateCount(0);
        list.setVisibility(View.GONE);
        carousel.setGamesMode(false);
        carousel.setVisibility(View.VISIBLE);
        carousel.setSelectedIndex(0, true);
        showGameName(null);
        updateSnapshotVisibility();
    }

    private void backToSystems() {
        systemGamesMode = false;
        currentSystem = null;
        applyLayoutBackground();
        systemsMode = true;
        sysToggle.setAlpha(1f);
        topSystem.setText("SISTEMAS  \u2022  EMULADORES");
        adapter.load(this);
        list.setSelection(0);
        updateEmptyState();
        updateCount(0);
        carousel.setGamesMode(false);
        carousel.setVisibility(View.VISIBLE);
        showGameName(null);
        updateSnapshotVisibility();
    }

    private void backToArcade() {
        systemsMode = false;
        systemGamesMode = false;
        currentSystem = null;
        applyLayoutBackground();
        sysToggle.setAlpha(0.45f);
        topSystem.setText("ARCADE  \u2022  ADVANCEMAME");
        adapter.load(this);
        list.setSelection(0);
        updateEmptyState();
        updateCount(0);
        list.setVisibility(View.GONE);
        carousel.setGamesMode(true);
        carousel.setVisibility(View.VISIBLE);
        carousel.setSelectedIndex(0, true);
        updateSnapshotVisibility();
    }

    private void openSystemAt(int position) {
        if (position >= systems.size()) {
            return;
        }
        SystemEntry e = systems.get(position);
        if (e.games.isEmpty()) {
            android.widget.Toast.makeText(this,
                    e.label + ": nenhum jogo (coloque ROMs na pasta " + e.key.toUpperCase(Locale.US)
                            + ")", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        systemGamesMode = true;
        currentSystem = e;
        applyLayoutBackground();
        topSystem.setText(e.label.toUpperCase(Locale.US) + "  (" + e.games.size() + " JOGOS)");
        adapter.load(this);
        list.setSelection(0);
        updateEmptyState();
        updateCount(0);
        list.setVisibility(View.GONE);
        carousel.setGamesMode(true);
        carousel.setVisibility(View.VISIBLE);
        carousel.setSelectedIndex(0, true);
        updateSnapshotVisibility();
    }

    /** Tela com TODOS os emuladores: clique (dedo ou botao) liga/desliga. */
    private void toggleEmuList() {
        if (emuListMode) {
            exitEmuList();
            return;
        }
        emuListMode = true;
        carousel.setVisibility(View.GONE);
        list.setVisibility(View.VISIBLE);
        adapter.load(this);
        list.setSelection(0);
        updateEmptyState();
        updateCount(0);
        showGameName(null);
        updateSnapshotVisibility();
        topSystem.setText("EMULADORES  \u2022  TOQUE PARA LIGAR/DESLIGAR");
    }

    private void exitEmuList() {
        emuListMode = false;
        loadAdapterAsync(true, null);
        list.setSelection(0);
        if (systemsMode) {
            list.setVisibility(View.GONE);
            carousel.setGamesMode(false);
            carousel.setVisibility(View.VISIBLE);
            carousel.setSelectedIndex(0, true);
        } else {
            list.setVisibility(View.GONE);
            carousel.setGamesMode(true);
            carousel.setVisibility(View.VISIBLE);
            carousel.setSelectedIndex(0, true);
        }
        topSystem.setText(systemsMode
                ? "SISTEMAS  \u2022  EMULADORES" : "ARCADE  \u2022  ADVANCEMAME");
        updateSnapshotVisibility();
    }

    /** Liga/desliga o emulador parado na bolinha (anel verde/vermelho na hora). */
    private void toggleCurrentSystem() {
        if (carousel == null || carousel.selected >= systems.size()) {
            return;
        }
        String k = systems.get(carousel.selected).key;
        boolean on = !emuEnabled(k);
        setEmuEnabled(k, on);
        if (on) {
            prepararSistema(k);
        }
        loadAdapterAsync(true, null);
        carousel.setSelectedIndex(carousel.selected, true);
        updateCount(carousel.selected);
        android.widget.Toast.makeText(this,
                systems.get(Math.min(carousel.selected, systems.size() - 1)).label
                        + ": " + (on ? "LIGADO" : "DESLIGADO"),
                android.widget.Toast.LENGTH_SHORT).show();
    }

    /**
     * Ao LIGAR um sistema no ON/OFF (estilo Advmenu Plus): cria na hora as
     * pastas do sistema em cada armazenamento (ROMS/<sistema>, snap/<sistema>,
     * BIOS/<sistema>, FIRMWARE/<sistema>, EMULADORES/<sistema>) e orienta o
     * usuario sobre o emulador (standalone instalado, APK na pasta EMULADORES
     * ou núcleo do RetroArch).
     */
    private void prepararSistema(String k) {
        String pkg = SYSTEM_PACKAGES.get(k);
        boolean appInstalado = false;
        if (pkg != null) {
            try {
                getPackageManager().getPackageInfo(pkg, 0);
                appInstalado = true;
            } catch (Throwable ignored) {
            }
        }
        // pastas por armazenamento
        ArrayList<File> roots = storageRoots();
        boolean criou = false;
        for (File r : roots) {
            if (!r.canWrite()) {
                continue;
            }
            String[] pastas = {
                    "ROMS/" + k, "snap/" + k, "BIOS/" + k,
                    "FIRMWARE/" + k, "EMULADORES/" + k,
            };
            for (String p : pastas) {
                if (new File(r, p).mkdirs()) {
                    criou = true;
                }
            }
            // aponta os APKs avulsos da pasta EMULADORES/<sistema> para a
            // lista de instalacao (EMULADORES do menu ja varre a raiz)
            new File(r, "EMULADORES/" + k).mkdirs();
        }
        String msg;
        if (appInstalado) {
            msg = "LIGADO. Pastas criadas: ROMS/" + k + ", snap/" + k
                    + ", BIOS/" + k + ", FIRMWARE/" + k;
        } else if (pkg != null) {
            msg = "LIGADO. Pastas criadas. Instale o emulador: veja EMULADORES"
                    + " no menu (APK avulso) ou use o RetroArch";
        } else {
            msg = "LIGADO. Pastas criadas: ROMS/" + k + ", snap/" + k
                    + ". Roda no RetroArch (baixe o nucleo) ou APK avulso";
        }
        if (criou || appInstalado || pkg != null) {
            android.widget.Toast.makeText(this, msg,
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void toggleFavs() {
        showFavs = !showFavs;
        favToggle.setAlpha(showFavs ? 1f : 0.45f);
        loadAdapterAsync(false, null);
        list.setSelection(0);
        updateCount(0);
        if (carousel != null && carousel.getVisibility() == View.VISIBLE) {
            carousel.setSelectedIndex(0, true);
        }
    }
    /** Emulador LIGADO por padrao; o usuario desliga na lista ON/OFF (economia). */
    private boolean emuEnabled(String key) {
        return getSharedPreferences("advmenu", MODE_PRIVATE)
                .getBoolean("emu_on_" + key, true);
    }

    private void setEmuEnabled(String key, boolean on) {
        getSharedPreferences("advmenu", MODE_PRIVATE).edit()
                .putBoolean("emu_on_" + key, on).apply();
    }

    private boolean isFavorite(String rom) {
        return getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .getBoolean("fav:" + rom, false);
    }

    /** Toque longo no jogo: marca/desmarca favorito. */
    private void showGameMenu(final int position) {
        final String rom = adapter.romAt(position);
        final File romFile = adapter.fileAt(position);
        boolean fav = isFavorite(rom);
        new android.app.AlertDialog.Builder(this)
                .setTitle(adapter.titles.get(position))
                .setItems(fav
                                ? new String[]{"REMOVER DOS FAVORITOS", "BAIXAR CAPA (internet)"}
                                : new String[]{"ADICIONAR AOS FAVORITOS", "BAIXAR CAPA (internet)"},
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                if (which == 1) {
                                    scrapeCover(rom, romFile);
                                    return;
                                }
                                boolean now = !isFavorite(rom);
                                getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                                        .edit().putBoolean("fav:" + rom, now).apply();
                                loadAdapterAsync(false, null);
                                list.invalidateViews();
                            }
                        })
                .show();
    }

    /** Scraping Revolution Arcade: baixa a capa/snapshot do jogo em background. */
    private void scrapeCover(final String rom, final File romFile) {
        android.widget.Toast.makeText(this,
                "Buscando capa de " + rom + "...",
                android.widget.Toast.LENGTH_SHORT).show();
        bgExec.execute(new Runnable() {
            @Override
            public void run() {
                String saved = null;
                try {
                    saved = downloadCover(rom, romFile);
                } catch (Throwable t) {
                    android.util.Log.e("FrontendActivity", "scrapeCover", t);
                }
                final String ok = saved;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        android.widget.Toast.makeText(FrontendActivity.this,
                                ok != null ? "Capa baixada (" + ok + ")"
                                        : "Capa nao encontrada (confira a internet)",
                                android.widget.Toast.LENGTH_SHORT).show();
                        if (ok != null) {
                            loadAdapterAsync(false, null);
                        }
                    }
                });
            }
        });
    }

    /**
     * Baixa snapshots/capas de TODOS os jogos da lista atual (estilo
     * Arley4dBypass), um por vez, em background. Usa o mesmo banco publico
     * libretro-thumbnails do RetroArch. O sistema vem da pasta do jogo
     * (ROMS/<sistema>) ou o padrao arcade/MAME.
     */
    private void scrapeAllCovers() {
        final ArrayList<File> alvo = new ArrayList<>();
        if (systemGamesMode && currentSystem != null) {
            alvo.addAll(currentSystem.games);
        } else {
            for (int i = 0; i < adapter.getCount(); i++) {
                File f = adapter.fileAt(i);
                if (f != null) {
                    alvo.add(f);
                }
            }
        }
        final int total = alvo.size();
        if (total == 0) {
            android.widget.Toast.makeText(this, "Nenhum jogo na lista",
                    android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        android.widget.Toast.makeText(this,
                "Baixando snapshots de " + total + " jogos...",
                android.widget.Toast.LENGTH_SHORT).show();
        bgExec.execute(new Runnable() {
            @Override
            public void run() {
                int ok = 0;
                for (int i = 0; i < alvo.size(); i++) {
                    File f = alvo.get(i);
                    String rom = f.getName();
                    int d = rom.lastIndexOf('.');
                    if (d > 0) {
                        rom = rom.substring(0, d);
                    }
                    try {
                        if (downloadCover(rom, f) != null) {
                            ok++;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                final int fim = ok;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        android.widget.Toast.makeText(FrontendActivity.this,
                                "Snapshots baixados: " + fim + " de " + total,
                                android.widget.Toast.LENGTH_SHORT).show();
                        loadAdapterAsync(false, null);
                    }
                });
            }
        });
    }

    /**
     * Importa jogos/ROMs de pastas comuns do celular (Download, Bluetooth,
     * WhatsApp, Telegram) e organiza em ROMS/<sistema> usando o nome da pasta
     * de origem. Copia (nao move): o original fica onde esta.
     */
    private void importGames() {
        android.widget.Toast.makeText(this, "Procurando jogos no celular...",
                android.widget.Toast.LENGTH_SHORT).show();
        bgExec.execute(new Runnable() {
            @Override
            public void run() {
                int ok = 0;
                try {
                    String[][] fontes = {
                            {"Download"}, {"Download/roms"}, {"Bluetooth"},
                            {"WhatsApp/Media/WhatsApp Documents"},
                            {"Telegram/Telegram Documents"},
                    };
                    for (File r : storageRoots()) {
                        for (String[] s : fontes) {
                            File dir = new File(r, s[0]);
                            copiarJogosDe(dir, dir, new int[]{2});
                        }
                    }
                } catch (Throwable t) {
                    android.util.Log.e("FrontendActivity", "importGames", t);
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        android.widget.Toast.makeText(FrontendActivity.this,
                                "Importacao concluida: confira a pasta ROMS",
                                android.widget.Toast.LENGTH_SHORT).show();
                        loadAdapterAsync(true, null);
                    }
                });
            }
        });
    }

    /** Copia arquivos de jogo de dir para ROMS/<pasta-de-origem>/, recursivo ate depth. */
    private int copiarJogosDe(File dir, File origemRoot, int[] depth) {
        if (dir == null || depth[0] < 0) {
            return 0;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        int n = 0;
        for (File f : files) {
            String nome = f.getName();
            String nl = nome.toLowerCase(Locale.US);
            if (f.isDirectory()) {
                if (nl.startsWith(".")) {
                    continue;
                }
                int[] d2 = {depth[0] - 1};
                n += copiarJogosDe(f, origemRoot, d2);
                continue;
            }
            if (!isGameFile(nl) || nl.endsWith(".exe") && isInstallerExe(nl)) {
                continue;
            }
            String sistema = dir.equals(origemRoot)
                    ? "outros" : dir.getName().toLowerCase(Locale.US);
            if (!SYSTEM_FOLDERS.containsKey(sistema) && !"pc".equals(sistema)) {
                sistema = sistema.replaceAll("[^a-z0-9_]", "");
                if (sistema.length() == 0) {
                    sistema = "outros";
                }
            }
            File destinoDir = new File(origemRoot.getParentFile(), "ROMS/" + sistema);
            destinoDir.mkdirs();
            File destino = new File(destinoDir, nome);
            if (destino.isFile() && destino.length() == f.length()) {
                continue;
            }
            java.io.InputStream in = null;
            java.io.FileOutputStream out = null;
            try {
                in = new java.io.FileInputStream(f);
                out = new java.io.FileOutputStream(destino);
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) > 0) {
                    out.write(buf, 0, r);
                }
                n++;
            } catch (Throwable ignored) {
                destino.delete();
            } finally {
                try { if (in != null) in.close(); } catch (Throwable ignored) {}
                try { if (out != null) out.close(); } catch (Throwable ignored) {}
            }
        }
        return n;
    }

    /**
     * Baixa a arte do jogo do banco publico libretro-thumbnails (o mesmo que o
     * RetroArch usa). Tenta Named_Boxarts (capa) e depois Named_Snaps (print).
     * Salva em files/media/<sistema>/<rom>.png, onde o front-end ja procura.
     */
    private String downloadCover(String rom, File romFile) throws Exception {
        String sysKey = systemGamesMode && currentSystem != null ? currentSystem.key : null;
        String system = sysKey != null ? LIBRETRO_SYSTEMS.get(sysKey) : null;
        if (system == null) {
            system = "Mame 2003 Plus"; // arcade/MAME usa o nome curto da ROM
        }
        String name = romFile != null ? romFile.getName() : rom + ".zip";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        File mediaDir = new File(getFilesDir(), "media");
        if (sysKey != null && sysKey.length() > 0) {
            mediaDir = new File(mediaDir, sysKey);
        }
        mediaDir.mkdirs();
        String encName = java.net.URLEncoder.encode(name, "UTF-8").replace("+", "%20");
        String encSys = java.net.URLEncoder.encode(system, "UTF-8").replace("+", "%20");
        String[] kinds = {"Named_Boxarts", "Named_Snaps"};
        for (String kind : kinds) {
            String url = "https://raw.githubusercontent.com/libretro-thumbnails/"
                    + encSys + "/master/" + kind + "/" + encName + ".png";
            java.net.HttpURLConnection c = null;
            try {
                c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(15000);
                if (c.getResponseCode() != 200) {
                    continue;
                }
                File dest = new File(mediaDir, rom + ".png");
                java.io.InputStream in = c.getInputStream();
                java.io.FileOutputStream out = new java.io.FileOutputStream(dest);
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                out.close();
                in.close();
                if (dest.length() > 0) {
                    return kind.equals("Named_Boxarts") ? "capa" : "snapshot";
                }
            } finally {
                if (c != null) {
                    c.disconnect();
                }
            }
        }
        return null;
    }

    /**
     * Controle fisico conectado: gamepad USB/Bluetooth/Type-C/WiFi, handhelds Android
     * com gamepad embutido e encoders de arcade (placa JAMMA / Zero Delay), que aparecem
     * como joystick ou como teclado USB fisico.
     */
    private boolean hasPhysicalController() {
        int[] ids = android.view.InputDevice.getDeviceIds();
        for (int id : ids) {
            android.view.InputDevice d = android.view.InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) {
                continue;
            }
            int src = d.getSources();
            if ((src & android.view.InputDevice.SOURCE_GAMEPAD) != 0
                    || (src & android.view.InputDevice.SOURCE_JOYSTICK) != 0
                    || (src & android.view.InputDevice.SOURCE_DPAD) != 0
                    || (src & android.view.InputDevice.SOURCE_KEYBOARD) != 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Com controle fisico conectado o controle virtual some (fica so a engrenagem
     * de configuracao no canto); sem controle, volta como estava nas preferencias.
     */
    private void updateControllerUi() {
        if (padView == null || padToggle == null || gearBtn == null) {
            return;
        }
        boolean phys = hasPhysicalController();
        if (phys) {
            padView.setVisibility(View.GONE);
            padToggle.setVisibility(View.GONE);
            gearBtn.setAlpha(1f);
        } else {
            padToggle.setVisibility(View.VISIBLE);
            boolean padOn = getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                    .getBoolean("pad", false);
            padView.setVisibility(padOn ? View.VISIBLE : View.GONE);
            padToggle.setAlpha(padOn ? 1f : 0.45f);
            gearBtn.setAlpha(0.6f);
        }
    }

    /** Menu de configuracao (engrenagem) no estilo Revolution Arcade. */
    private void showSettingsMenu() {
        final ArrayList<String> labels = new ArrayList<>();
        labels.add("TEMA (REVOLUTION ARCADE)...");
        labels.add("CONTROLE VIRTUAL: "
                + (padView != null && padView.getVisibility() == View.VISIBLE
                        ? "LIGADO" : "DESLIGADO"));
        labels.add("MAPEAR GAMEPAD FISICO...");
        labels.add("SISTEMAS / EMULADORES");
        labels.add("EMULADORES: LIGA / DESLIGA...");
        labels.add("FAVORITOS: " + (showFavs ? "LIGADO" : "DESLIGADO"));
        labels.add(hasPhysicalController()
                ? "GAMEPAD FISICO: DETECTADO" : "GAMEPAD FISICO: NAO DETECTADO");
        labels.add("VISUAL DA LISTA: "
                + (roletaMode ? "ROLETA DE WHEELS" : "LISTA CLASSICA"));
        labels.add("VISUAL MULTIJOGOS (PREVIEW EM MOLDURA): "
                + (multijogosMode ? "LIGADO" : "DESLIGADO"));
        labels.add("RECARREGAR JOGOS");
        labels.add("BAIXAR SNAPSHOTS (TODOS OS JOGOS)...");
        labels.add("IMPORTAR JOGOS/ROMs DO CELULAR...");
        themedDialog("REVOLUTION ARCADE - CONFIGURACAO", labels, new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                if (which == 0) {
                    showThemePicker();
                } else if (which == 1) {
                    togglePad();
                } else if (which == 2) {
                    showKeyMapDialog();
                } else if (which == 3) {
                    toggleSystemsView();
                } else if (which == 4) {
                    toggleEmuList();
                } else if (which == 5) {
                    toggleFavs();
                } else if (which == 7) {
                    toggleRoleta();
                } else if (which == 8) {
                    toggleMultijogos();
                } else if (which == 9) {
                    reloadGames();
                } else if (which == 10) {
                    scrapeAllCovers();
                } else if (which == 11) {
                    importGames();
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (emuListMode) {
            exitEmuList();
            return;
        }
        if (systemGamesMode) {
            backToSystems();
            return;
        }
        if (systemsMode) {
            backToArcade();
            return;
        }
        super.onBackPressed();
    }

    /**
     * Varre a pasta EMULADORES: APKs avulsos na raiz e em subpastas com o nome
     * de cada emulador (ate depth niveis). A subpasta bios/ e ignorada.
     */
    private void scanEmulatorApks(File dir, int depth, PackageManager pm,
            ArrayList<String> pkgs, ArrayList<File> apks, ArrayList<String> labels,
            HashSet<String> seenPkgs) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory() && depth > 0) {
                if ("bios".equals(f.getName().toLowerCase(Locale.US))) {
                    continue;
                }
                scanEmulatorApks(f, depth - 1, pm, pkgs, apks, labels, seenPkgs);
                continue;
            }
            if (!f.isFile() || !f.getName().toLowerCase(Locale.US).endsWith(".apk")) {
                continue;
            }
            android.content.pm.PackageInfo pi =
                    pm.getPackageArchiveInfo(f.getAbsolutePath(), 0);
            String pkg = pi != null && pi.packageName != null
                    ? pi.packageName : "apk:" + f.getName();
            if (seenPkgs.contains(pkg)) {
                continue;
            }
            seenPkgs.add(pkg);
            boolean installed = pm.getLaunchIntentForPackage(pkg) != null;
            pkgs.add(pkg);
            apks.add(installed ? null : f);
            labels.add((installed ? "\u25b6 " : "[instalar] ")
                    + f.getName().replaceFirst("(?i)\\.apk$", ""));
        }
    }

    private void showEmulatorsList() {
        ArrayList<String> labels = new ArrayList<>();
        final ArrayList<String> pkgs = new ArrayList<>();
        final ArrayList<File> apks = new ArrayList<>();
        final ArrayList<SystemEntry> sysHits = new ArrayList<>();
        int gameTotal = 0;
        for (SystemEntry e : systems) {
            if (!e.games.isEmpty()) {
                sysHits.add(e);
                gameTotal += e.games.size();
                labels.add(e.label + "  (" + e.games.size() + ")");
                pkgs.add(null);
                apks.add(null);
            }
        }
        if (!sysHits.isEmpty()) {
            labels.add("— APPS INSTALADOS —");
            pkgs.add("");
            apks.add(null);
        }
        PackageManager pm = getPackageManager();
        // UMA unica varredura de pacotes para todos os emuladores (o loop
        // anterior enumerava todos os apps 36x e travava a UI — ANR).
        java.util.List<android.content.pm.PackageInfo> installedPkgs;
        try {
            installedPkgs = pm.getInstalledPackages(0);
        } catch (Throwable ex) {
            installedPkgs = new java.util.ArrayList<>();
        }
        for (String[] alias : EMU_ALIASES) {
            if (!pkgs.contains(alias[0]) && emuPrefixInstalled(pm, installedPkgs, alias[0])) {
                pkgs.add(alias[0]);
                apks.add(null);
                labels.add("APP: " + alias[1]);
            }
        }
        labels.add("WEB: Pinball WPC (wpc-emu — navegador, T2 FreeWPC livre)");
        pkgs.add("web:https://neophob.github.io/wpc-emu/");
        apks.add(null);
        HashSet<String> seenPkgs = new HashSet<>(pkgs);
        for (File dir : emuDirs) {
            // EMULADORES/: APKs avulsos na raiz e em subpastas por emulador
            scanEmulatorApks(dir, 2, pm, pkgs, apks, labels, seenPkgs);
        }
        if (labels.isEmpty()) {
            labels.add("Pasta emuladores vazia (copie GameHub .apk no cartao)");
            pkgs.add(null);
            apks.add(null);
            sysHits.add(null);
        }
        String title = gameTotal > 0
                ? "SISTEMAS + EMULADORES  (" + gameTotal + " JOGOS)"
                : "EMULADORES / PC";
        themedDialog(title, labels, new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String pkg = pkgs.get(which);
                if ("".equals(pkg)) {
                    return;
                }
                if (pkg == null && apks.get(which) == null && which < sysHits.size()
                        && sysHits.get(which) != null) {
                    showSystemGames(sysHits.get(which));
                    return;
                }
                if (pkg != null && pkg.startsWith("web:")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(pkg.substring(4))));
                    } catch (Throwable ignored) {
                        android.widget.Toast.makeText(FrontendActivity.this,
                                "Nenhum navegador disponivel no aparelho",
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                    return;
                }
                launchEmulator(pkg, apks.get(which));
            }
        });
    }

    private void launchEmulator(String pkg, File apk) {
        if (pkg != null && !pkg.startsWith("apk:")) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION
                        | Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP
                        | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(launch);
                return;
            }
        }
        if (apk != null) {
            android.widget.Toast.makeText(this,
                    "Instale o APK manualmente: " + apk.getAbsolutePath(),
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private boolean hasStoragePermission() {
        if (Build.VERSION.SDK_INT >= 30) {
            return Environment.isExternalStorageManager();
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                startActivity(new Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (Throwable e) {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                } catch (Throwable ignored) {
                }
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        }
    }

    private void updateEmptyState() {
        if (emptyView != null) {
            root.removeView(emptyView);
            emptyView = null;
        }
        if (adapter.getCount() == 0) {
            emptyView = new TextView(this);
            emptyView.setText("Nenhum jogo.\n\nColoque as ROMs (zip/7z) no cartao de memoria em\n/sdcard/ROMs\nou em Android/data/com.edsonmfernando.advancemame/files/rom/");
            emptyView.setGravity(Gravity.CENTER);
            emptyView.setTextSize(16);
            emptyView.setTextColor(COR_NEIGHBOR);
            root.addView(emptyView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        }
    }

    /** Fundo do menu: imagem do tema ES (background) ou background.(jpg|png|...) da pasta layout. */
    private void applyLayoutBackground() {
        COR_FUNDO = COR_FUNDO_PADRAO;
        COR_TEXTO = COR_TEXTO_PADRAO;
        COR_NEIGHBOR = COR_NEIGHBOR_PADRAO;
        COR_DETALHE = COR_DETALHE_PADRAO;
        File themeDir = activeTheme != null ? themeDirs.get(activeTheme) : null;
        ThemeColors tc = new ThemeColors();
        if (themeDir != null && themeDir.isDirectory()) {
            parseThemeXml(new File(themeDir, "theme.xml"), tc, new HashMap<String, String>());
        }
        if (tc.bg != null) {
            COR_FUNDO = tc.bg;
        }
        if (tc.text != null) {
            COR_TEXTO = tc.text;
        }
        if (tc.neighbor != null) {
            COR_NEIGHBOR = tc.neighbor;
        }
        if (tc.detail != null) {
            COR_DETALHE = tc.detail;
        } else if (tc.accent != null) {
            COR_DETALHE = tc.accent;
        }
        recolorViews();

        if (layoutBg != null) {
            root.removeView(layoutBg);
            layoutBg = null;
        }
        File img = null;
        String bgKey = null;
        if (systemGamesMode && currentSystem != null) {
            bgKey = currentSystem.key;
        } else if (systemsMode && carousel != null
                && carousel.selected < systems.size()
                && !systems.get(carousel.selected).games.isEmpty()) {
            bgKey = systems.get(carousel.selected).key;
        }
        if (bgKey != null && themeDir != null && themeDir.isDirectory()) {
            String[] names = systemsMode
                    ? new String[]{"background_" + bgKey + "_sys.jpg",
                                   "background_" + bgKey + "_sys.png",
                                   "background_" + bgKey + ".jpg",
                                   "background_" + bgKey + ".png"}
                    : new String[]{"background_" + bgKey + ".png",
                                   "background_" + bgKey + ".jpg"};
            for (String nm : names) {
                File cand = new File(new File(themeDir, "art"), nm);
                if (cand.isFile()) {
                    img = cand;
                    break;
                }
            }
        }
        if (img == null && bgKey != null && layoutDir != null) {
            File bgs = new File(layoutDir, "backgrounds");
            File cand = new File(bgs, bgKey + ".png");
            if (!cand.isFile()) {
                cand = new File(bgs, bgKey + ".jpg");
            }
            if (cand.isFile()) {
                img = cand;
            }
        }
        if (img == null && tc.bgImage != null) {
            File cand = new File(tc.bgImage);
            if (!cand.isAbsolute() && themeDir != null) {
                cand = new File(themeDir, tc.bgImage);
            }
            if (cand.isFile()) {
                img = cand;
            }
        }
        if (img == null && layoutDir != null) {
            File known = new File(layoutDir, "background.jpg");
            if (!known.isFile()) {
                known = new File(layoutDir, "background.png");
            }
            if (known.isFile()) {
                img = known;
            } else {
                File[] fs = layoutDir.listFiles();
                if (fs != null) {
                    for (File f : fs) {
                        String n = f.getName().toLowerCase(Locale.US);
                        if (f.isFile()) {
                            for (String ext : IMAGE_EXTS) {
                                if (n.endsWith(ext)) {
                                    img = f;
                                }
                            }
                        }
                    }
                }
            }
        }
        if (img != null) {
            Bitmap bmp = decodeCover(img, Math.max(
                    getResources().getDisplayMetrics().widthPixels / 2,
                    getResources().getDisplayMetrics().heightPixels / 2));
            if (bmp != null) {
                layoutBg = new ImageView(this);
                layoutBg.setImageBitmap(bmp);
                layoutBg.setScaleType(ImageView.ScaleType.CENTER_CROP);
                layoutBg.setAlpha(0.55f);
                root.addView(layoutBg, 0, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }
    }

    /** Recolore o menu inteiro (barra, relogio, rodape, itens) com o tema ativo. */
    private void recolorViews() {
        root.setBackgroundColor(COR_FUNDO);
        if (topTitle != null) {
            topTitle.setTextColor(COR_DETALHE);
        }
        if (topSystem != null) {
            topSystem.setTextColor(COR_TEXTO);
        }
        if (clockView != null) {
            clockView.setTextColor(COR_TEXTO);
        }
        if (countView != null) {
            countView.setTextColor(COR_DETALHE);
        }
        if (emptyView != null) {
            emptyView.setTextColor(COR_NEIGHBOR);
        }
        if (emuButton != null) {
            emuButton.setTextColor(COR_DETALHE);
        }
        if (padToggle != null) {
            padToggle.setTextColor(COR_DETALHE);
        }
        if (favToggle != null) {
            favToggle.setTextColor(COR_DETALHE);
        }
        if (sysToggle != null) {
            sysToggle.setTextColor(COR_DETALHE);
        }
        if (list != null) {
            list.invalidateViews();
        }
    }

    /**
     * Layout MULTIJOGOS (estilo REVOLUTION ARCADE do fliperama): lista de jogos na
     * lateral esquerda e o preview (video/imagem) do jogo selecionado numa
     * moldura a direita. Desligado: preview ocupa o fundo da tela inteira.
     */
    private void applyMultijogosLayout() {
        if (root == null || snapshotHost == null || list == null) {
            return;
        }
        if (mjFrame != null) {
            root.removeView(mjFrame);
            mjFrame = null;
        }
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels;
        int h = dm.heightPixels;
        if (multijogosMode) {
            int fw = (int) (w * 0.54f);
            int fh = (int) (h * 0.66f);
            android.graphics.drawable.GradientDrawable frame =
                    new android.graphics.drawable.GradientDrawable();
            frame.setColor(0xFF10141C);
            frame.setStroke(dp(3), COR_DETALHE);
            frame.setCornerRadius(dp(8));
            mjFrame = new View(this);
            mjFrame.setBackgroundDrawable(frame);
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                    fw, fh, Gravity.END | Gravity.CENTER_VERTICAL);
            flp.rightMargin = dp(18);
            root.addView(mjFrame, flp);
            FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(
                    fw - dp(16), fh - dp(16), Gravity.END | Gravity.CENTER_VERTICAL);
            sp.rightMargin = dp(26);
            snapshotHost.setLayoutParams(sp);
            list.setLayoutParams(new FrameLayout.LayoutParams(
                    (int) (w * 0.42f), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START));
        } else {
            snapshotHost.setLayoutParams(snapshotFrameParams());
            list.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    /** Liga/desliga o layout MULTIJOGOS e reinicia a tela para aplicar. */
    private void toggleMultijogos() {
        multijogosMode = !multijogosMode;
        getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .edit().putBoolean("multijogos", multijogosMode).apply();
        recreate();
    }

    /** Liga/desliga o visual de roleta de wheels na lista de jogos (estilo REVOLUTION ARCADE). */
    private void toggleRoleta() {
        roletaMode = !roletaMode;
        getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                .edit().putBoolean("roleta", roletaMode).apply();
        list.invalidateViews();
        android.widget.Toast.makeText(this,
                roletaMode ? "Visual: ROLETA DE WHEELS" : "Visual: LISTA CLASSICA",
                android.widget.Toast.LENGTH_SHORT).show();
    }

    /** Seletor de temas: padrao REVOLUTION ARCADE + temas de front-end (pastas nativas ou do cartao). */
    private void showThemePicker() {
        ArrayList<String> names = new ArrayList<>();
        final ArrayList<String> keys = new ArrayList<>();
        names.add("PADRAO (ADVMENU)");
        keys.add(null);
        for (String k : themeDirs.keySet()) {
            names.add(k.toUpperCase(Locale.US));
            keys.add(k);
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle("TEMA (REVOLUTION ARCADE)")
                .setItems(names.toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        activeTheme = keys.get(which);
                        getSharedPreferences("advmenu", Context.MODE_PRIVATE)
                                .edit().putString("theme", activeTheme == null ? "" : activeTheme)
                                .apply();
                        applyLayoutBackground();
                    }
                })
                .show();
    }

    /**
     * de cada sistema ficam no mesmo visual do menu principal (tema aplicado).
     */
    private android.app.AlertDialog themedDialog(String title, ArrayList<String> labels,
            final android.content.DialogInterface.OnClickListener onClick) {
        final ListView lv = new ListView(this);
        lv.setDivider(null);
        lv.setVerticalScrollBarEnabled(false);
        lv.setVerticalFadingEdgeEnabled(true);
        lv.setFadingEdgeLength(dp(40));
        TextView head = new TextView(this);
        head.setText(title);
        head.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        head.setTextSize(18);
        head.setTextColor(COR_DETALHE);
        int hp = dp(14);
        head.setPadding(hp, hp, hp, hp / 2);
        lv.addHeaderView(head, null, false);
        lv.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return labels.size();
            }

            @Override
            public Object getItem(int position) {
                return labels.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = new TextView(FrontendActivity.this);
                tv.setText(labels.get(position));
                tv.setSingleLine(true);
                tv.setTypeface(Typeface.create("sans-serif-condensed",
                        position == lv.getSelectedItemPosition() ? Typeface.BOLD : Typeface.NORMAL));
                tv.setTextSize(position == lv.getSelectedItemPosition() ? 20 : 16);
                tv.setTextColor(position == lv.getSelectedItemPosition() ? COR_TEXTO : COR_NEIGHBOR);
                tv.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
                int p = dp(14);
                tv.setPadding(p, p / 2, p, p / 2);
                return tv;
            }
        });
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int real = position - lv.getHeaderViewsCount();
                if (real >= 0) {
                    onClick.onClick(null, real);
                }
            }
        });
        android.app.AlertDialog dlg = new android.app.AlertDialog.Builder(this).create();
        dlg.setView(lv);
        dlg.show();
        dlg.getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(COR_FUNDO));
        return dlg;
    }
    private void findThemes(ArrayList<File> roots) {
        themeDirs.clear();
        for (File rootDir : roots) {
            File[] children = rootDir.listFiles();
            if (children == null) {
                continue;
            }
            for (File child : children) {
                String n = child.getName().toLowerCase(Locale.US);
                File ld = null;
                for (String want : LAYOUT_DIR_NAMES) {
                    if (n.equals(want)) {
                        ld = child;
                    }
                }
                if (ld == null || !ld.isDirectory()) {
                    continue;
                }
                if (new File(ld, "theme.xml").isFile()) {
                    themeDirs.put("(na pasta layout)", ld);
                }
                File[] subs = ld.listFiles();
                if (subs == null) {
                    continue;
                }
                for (File sub : subs) {
                    if (!sub.isDirectory()) {
                        continue;
                    }
                    File td = findThemeXmlDir(sub, 2);
                    if (td != null) {
                        themeDirs.put(sub.getName(), td);
                    }
                }
            }
        }
        File nativeThemes = new File(getFilesDir(), "themes");
        File[] nat = nativeThemes.listFiles();
        if (nat != null) {
            for (File t : nat) {
                if (!t.isDirectory()) {
                    continue;
                }
                String name = "NATIVO: " + t.getName();
                File td = findThemeXmlDir(t, 1);
                if (td != null && !themeDirs.containsKey(name)) {
                    themeDirs.put(name, td);
                }
            }
        }
    }

    private File findThemeXmlDir(File dir, int depth) {
        if (new File(dir, "theme.xml").isFile()) {
            return dir;
        }
        if (depth <= 0) {
            return null;
        }
        File[] fs = dir.listFiles();
        if (fs == null) {
            return null;
        }
        for (File f : fs) {
            if (f.isDirectory()) {
                File td = findThemeXmlDir(f, depth - 1);
                if (td != null) {
                    return td;
                }
            }
        }
        return null;
    }

    /** Cores/imagem extraidas de qualquer theme.xml ES (auto-ajusta, nada manual). */
    private static final class ThemeColors {
        Integer bg;
        Integer text;
        Integer neighbor;
        Integer detail;
        Integer accent;
        String bgImage;
    }

    private static String substVars(String v, java.util.HashMap<String, String> vars) {
        if (v == null) {
            return null;
        }
        for (int i = 0; i < 3 && vars.size() > 0; i++) {
            String out = v;
            for (java.util.Map.Entry<String, String> e : vars.entrySet()) {
                out = out.replace("${" + e.getKey() + "}", e.getValue());
            }
            if (out.equals(v)) {
                break;
            }
            v = out;
        }
        return v;
    }

    private static Integer parseColor(String v) {
        if (v == null) {
            return null;
        }
        String h = v.trim().replace("#", "");
        if (h.equals("transparent")) {
            return 0;
        }
        if (h.length() != 6 && h.length() != 8) {
            return null;
        }
        try {
            long val = Long.parseLong(h, 16);
            return h.length() == 6 ? (int) (0xFF000000L | val) : (int) val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void themeColor(ThemeColors tc, String name, Integer c) {
        if (c == null || name == null) {
            return;
        }
        name = name.toLowerCase(Locale.US);
        if (name.contains("background")) {
            tc.bg = c;
        } else if (name.contains("selected")) {
            tc.detail = c;
        } else if (name.contains("selector")) {
            tc.detail = c & 0xFFFFFF | 0x33000000;
        } else if (name.contains("primary")) {
            tc.text = c;
        } else if (name.contains("secondary")) {
            tc.neighbor = c;
        } else if (name.contains("textcolor")) {
            tc.text = c;
        }
    }

    private void parseThemeXml(File xml, ThemeColors tc, java.util.HashMap<String, String> vars) {
        try {
            org.xmlpull.v1.XmlPullParser p = android.util.Xml.newPullParser();
            p.setInput(new java.io.FileReader(xml));
            int evt = p.getEventType();
            while (evt != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (evt == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    String tag = p.getName();
                    if ("variables".equals(tag)) {
                        while (p.next() == org.xmlpull.v1.XmlPullParser.TEXT
                                || p.getEventType() == org.xmlpull.v1.XmlPullParser.START_TAG) {
                            if (p.getEventType() == org.xmlpull.v1.XmlPullParser.START_TAG) {
                                vars.put(p.getName(), p.nextText());
                            }
                        }
                    } else if ("colorproperty".equals(tag) || "color".equals(tag)) {
                        themeColor(tc, p.getAttributeValue(null, "name"),
                                parseColor(substVars(p.nextText(), vars)));
                    } else if ("imageproperty".equals(tag) || "image".equals(tag)
                            || "staticimage".equals(tag)) {
                        String nm = p.getAttributeValue(null, "name");
                        boolean isBg = nm != null
                                && nm.toLowerCase(Locale.US).contains("background");
                        String tagEnd = tag;
                        int inner = p.getEventType();
                        while (inner != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                            inner = p.next();
                            if (inner == org.xmlpull.v1.XmlPullParser.START_TAG) {
                                String ct = p.getName();
                                if ("path".equals(ct)) {
                                    String path = substVars(p.nextText(), vars);
                                    if (isBg && path != null) {
                                        File img = new File(path);
                                        if (!img.isAbsolute()) {
                                            img = new File(xml.getParentFile(), path);
                                        }
                                        if (img.isFile()) {
                                            tc.bgImage = img.getAbsolutePath();
                                        }
                                    }
                                } else if ("color".equals(ct)) {
                                    Integer c = parseColor(substVars(p.nextText(), vars));
                                    if (c != null && (c >>> 24) >= 0xC0 && tc.accent == null) {
                                        tc.accent = c;
                                    }
                                }
                            } else if (inner == org.xmlpull.v1.XmlPullParser.END_TAG
                                    && tagEnd.equals(p.getName())) {
                                break;
                            }
                        }
                    } else if ("include".equals(tag)) {
                        String inc = substVars(p.nextText(), vars);
                        if (inc != null) {
                            File f = new File(xml.getParentFile(), inc);
                            if (!f.isFile()) {
                                f = new File(xml.getParentFile(), inc.replaceFirst("^\\./", ""));
                            }
                            if (f.isFile()) {
                                parseThemeXml(f, tc, vars);
                            }
                        }
                    }
                }
                evt = p.next();
            }
        } catch (Throwable ignored) {
            // tema malformado: segue com o que ja foi lido (auto-ajuste, sem travar)
        }
    }

    /** Raizes de armazenamento: memoria interna emulada + cartao de memoria fisico. */
    private ArrayList<File> storageRoots() {
        return AssetInstaller.storageRoots(this);
    }

    /**
     * Diretorios de jogo/midia: internos primeiro (rom/, media/) e depois as
     * pastas ROMs/, snapshot/ e layout/ de cada armazenamento.
     */
    /** Pastas basicas criadas automaticamente no cartao (nada manual). */
    private static final String[] CARD_DIR_NAMES = {
            "ROMS", "snap", "EMULADORES", "layout", "BIOS", "FIRMWARE",
    };

    /** Subpastas por emulador (BIOS/<emulador>, FIRMWARE/<emulador>, EMULADORES/<emulador>). */
    private static final String[] EMU_SUBDIRS = {
            "retroarch", "eden", "rpcs3", "aps3e", "armsx3", "aethersx2",
            "winlator", "gamehub", "mobox", "duckstation", "melonds",
            "drastic", "citra", "flycast", "yabasanshiro", "vpinball",
            "nethersx2", "play", "damonps2", "armsx2", "armsx1",
            "epsxe", "fpse", "lemuroid",
            "yuzu", "ryujinx", "sudachi", "citron", "kenjinx",
            "nxemu", "nyushu", "lemon",
            // N64 e outros sistemas (catalogo amplo)
            "mupen64plus", "megan64", "project64", "simple64",
            "redream", "reicast", "dolphin", "citra", "azahar", "lime3ds", "mandarine",
            "snes9x", "mdemu", "stella", "openmsx", "yabause", "yabasanshioro2", "super3", "melon", "hakux", "x1box", "gamenative", "strato", "fractal",
            "mgba", "pizzaboy",
    };

    /** Cria (uma unica vez, se faltando) as pastas de sistema + basicas em cada armazenamento. */
    private static final ArrayList<String> CANONICAL_SYSTEM_DIRS = new ArrayList<>();
    static {
        HashSet<String> seen = new HashSet<>();
        for (java.util.Map.Entry<String, String> e : SYSTEM_FOLDERS.entrySet()) {
            if (seen.add(e.getValue())) {
                CANONICAL_SYSTEM_DIRS.add(e.getKey());
            }
        }
    }

    private void ensureCardDirs(ArrayList<File> roots) {
        if (!storageGranted) {
            return;
        }
        for (File r : roots) {
            if (!r.canWrite()) {
                continue;
            }
            // pastas basicas (memoria interna, cartao SD ou SSD USB, o que existir)
            for (String n : CARD_DIR_NAMES) {
                new File(r, n).mkdirs();
            }
            // BIOS, FIRMWARE e EMULADORES com subpasta de cada emulador
            for (String e : EMU_SUBDIRS) {
                new File(r, "BIOS/" + e).mkdirs();
                new File(r, "FIRMWARE/" + e).mkdirs();
                new File(r, "EMULADORES/" + e).mkdirs();
            }
            // bios geral dos emuladores standalone (compatibilidade)
            new File(r, "EMULADORES/bios").mkdirs();
            // pasta de cada sistema DENTRO de ROMS/ e snap/ (raiz fica limpa,
            // como no EmulationStation); pastas antigas na raiz continuam sendo lidas
            for (String n : CANONICAL_SYSTEM_DIRS) {
                new File(r, "ROMS/" + n).mkdirs();
                new File(r, "snap/" + n).mkdirs();
            }
        }
    }

    private void computeMediaDirs() {
        findThemes(storageRoots());
        romDirs = new ArrayList<>();
        romDirs.add(new File(getFilesDir(), "rom"));
        snapDirs = new ArrayList<>();
        snapDirs.add(new File(getFilesDir(), "media"));
        layoutDir = null;
        emuDirs = new ArrayList<>();
        ArrayList<File> roots = storageRoots();
        ensureCardDirs(roots);
        systems = collectSystems(roots);
        addNamedDirs(romDirs, roots, ROM_DIR_NAMES);
        addNamedDirs(snapDirs, roots, SNAP_DIR_NAMES);
        addNamedDirs(emuDirs, roots, EMU_DIR_NAMES);
        ArrayList<File> layouts = new ArrayList<>();
        addNamedDirs(layouts, roots, LAYOUT_DIR_NAMES);
        if (!layouts.isEmpty()) {
            layoutDir = layouts.get(0);
        }
    }

    /** Pastas de sistema (atari2600, nes, snes, ps1, psp, switch, hbmame, fba...) em cada armazenamento. */
    /** Verdade se alguma raiz (cartao/interna) tem pasta desse sistema. */
    private static boolean systemFolderExists(ArrayList<File> roots, String label) {
        if (roots == null) {
            return false;
        }
        for (File rootDir : roots) {
            File[] children = rootDir.listFiles();
            if (children == null) {
                continue;
            }
            for (File child : children) {
                if (!child.isDirectory()) {
                    continue;
                }
                String n = child.getName().toLowerCase(Locale.US);
                String l = SYSTEM_FOLDERS.get(n);
                if (label.equals(l)) {
                    return true;
                }
                // sistemas organizados dentro de ROMS/<sistema> ou snap/<sistema>
                if ("roms".equals(n) || "snap".equals(n) || "snapshot".equals(n)) {
                    File[] subs = child.listFiles();
                    if (subs != null) {
                        for (File sub : subs) {
                            if (sub.isDirectory()
                                    && label.equals(SYSTEM_FOLDERS.get(
                                            sub.getName().toLowerCase(Locale.US)))) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private ArrayList<SystemEntry> collectSystems(ArrayList<File> roots) {
        LinkedHashMap<String, SystemEntry> byLabel = new LinkedHashMap<>();
        // TODOS os sistemas do catalogo entram no carrossel (anel verde/vermelho);
        // a pasta so e varrida se o emulador estiver LIGADO.
        for (java.util.Map.Entry<String, String> en : SYSTEM_FOLDERS.entrySet()) {
            String k = en.getKey();
            if (PLATFORM_BLOCKED.contains(k) || PLATFORM_REDIRECT.containsKey(k)) {
                continue;
            }
            String lb = PINBALL_SCAN_KEYS.contains(k) ? "PINBALL (tudo)" : en.getValue();
            if (byLabel.containsKey(lb)) {
                continue;
            }
            // So entra na roda o sistema que realmente tem pasta de ROMs no cartao
            // (sumiu a linguiça: sistemas vazios nao aparecem mais).
            if (!systemFolderExists(roots, lb)) {
                continue;
            }
            byLabel.put(lb, new SystemEntry(k, lb));
        }
        for (File rootDir : roots) {
            File[] children = rootDir.listFiles();
            if (children == null) {
                continue;
            }
            for (File child : children) {
                if (!child.isDirectory()) {
                    continue;
                }
                String n = child.getName().toLowerCase(Locale.US);
                String label = SYSTEM_FOLDERS.get(n);
                if (label == null || PLATFORM_BLOCKED.contains(n)) {
                    continue;
                }
                // Pasta de sistema redirecionada (MAME/CPS/Neo Geo/series): os
                // jogos entram no emulador alvo, a pasta nao cria sistema novo.
                String alvo = PLATFORM_REDIRECT.get(n);
                if (alvo != null) {
                    label = alvo;
                }
                if (!emuEnabled(n)) {
                    continue;
                }
                if (PINBALL_SCAN_KEYS.contains(n)) {
                    label = "PINBALL (tudo)";
                }
                SystemEntry entry = byLabel.get(label);
                if (entry == null) {
                    entry = new SystemEntry(n, label);
                    byLabel.put(label, entry);
                }
                scanGameDir(child, entry.games, PC_SCAN_SYSTEMS.contains(n) ? 3 : 1);
            }
        }
        // Jogos organizados em ROMS/<sistema> (estrutura nova, raiz limpa)
        for (File rootDir : roots) {
            File[] romSubs = new File(rootDir, "ROMS").listFiles();
            if (romSubs == null) {
                continue;
            }
            for (File sub : romSubs) {
                if (!sub.isDirectory()) {
                    continue;
                }
                String n = sub.getName().toLowerCase(Locale.US);
                String label = SYSTEM_FOLDERS.get(n);
                if (label == null || PLATFORM_BLOCKED.contains(n)) {
                    continue;
                }
                String alvo = PLATFORM_REDIRECT.get(n);
                if (alvo != null) {
                    label = alvo;
                }
                if (!emuEnabled(n)) {
                    continue;
                }
                SystemEntry entry = byLabel.get(label);
                if (entry == null) {
                    entry = new SystemEntry(alvo != null ? alvo : n, label);
                    byLabel.put(label, entry);
                }
                scanGameDir(sub, entry.games, PC_SCAN_SYSTEMS.contains(n) ? 3 : 1);
            }
        }
        ArrayList<SystemEntry> out = new ArrayList<>(byLabel.values());
        if (out.isEmpty()) {
            // Fallback: se nenhuma pasta foi encontrada ainda (permissao nao
            // dada, cartao fora), mostra o catalogo sem as linguiças.
            for (java.util.Map.Entry<String, String> en : SYSTEM_FOLDERS.entrySet()) {
                String k = en.getKey();
                if (PLATFORM_BLOCKED.contains(k)) {
                    continue;
                }
                String lb = PINBALL_SCAN_KEYS.contains(k) ? "PINBALL (tudo)" : en.getValue();
                if (!byLabel.containsKey(lb)) {
                    byLabel.put(lb, new SystemEntry(k, lb));
                }
            }
            out = new ArrayList<>(byLabel.values());
        }
        for (SystemEntry e : out) {
            Collections.sort(e.games, new java.util.Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });
        }
        return out;
    }

    /** Pastas de pinball fundem numa tela unica; a rota por jogo escolhe o emulador. */
    private static final HashSet<String> PINBALL_SCAN_KEYS = new HashSet<>(java.util.Arrays.asList(
            "pinball", "pinballfx", "pinballfx2", "pinballfx3", "pinballarcade", "futurepinball"));

    /** Sistemas de Windows: varrem mais fundo (jogos ficam aninhados de verdade). */
    private static final HashSet<String> PC_SCAN_SYSTEMS = new HashSet<>(java.util.Arrays.asList(
            "pc", "windows", "winlator", "mugen", "teknoparrot", "taitotypex", "typex",
            "nesicaxlive", "nesica", "lindbergh", "coinops", "dos", "pcdos",
            "pinballfx", "pinballfx2", "pinballfx3", "pinballarcade", "futurepinball"));

    /** Exes de instalacao/limpeza que nao sao jogos. */
    private static final String[] EXE_SKIP = {
            "uninstall", "setup", "dxsetup", "vc_redist", "redist", "directx",
            "installscript", "crashreport", "crashhandler", "updater", "launcher_installer",
    };

    private void scanGameDir(File dir, ArrayList<File> out, int depth) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            String n = f.getName().toLowerCase(Locale.US);
            if (f.isFile()) {
                if (!isGameFile(n) || n.endsWith(".exe") && isInstallerExe(n)) {
                    continue;
                }
                out.add(f);
            } else if (f.isDirectory() && depth > 0
                    && !n.startsWith(".") && !n.equals("__macosx")) {
                scanGameDir(f, out, depth - 1);
            }
        }
    }

    private static boolean isInstallerExe(String nameLower) {
        for (String s : EXE_SKIP) {
            if (nameLower.contains(s)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGameFile(String nameLower) {
        for (String ext : GAME_FILE_EXTS) {
            if (nameLower.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private static String mimeFor(File f) {
        String n = f.getName().toLowerCase(Locale.US);
        if (n.endsWith(".zip")) {
            return "application/zip";
        }
        if (n.endsWith(".7z")) {
            return "application/x-7z-compressed";
        }
        if (n.endsWith(".iso")) {
            return "application/x-iso9660-image";
        }
        if (n.endsWith(".rar")) {
            return "application/x-rar-compressed";
        }
        return "application/octet-stream";
    }

    /** Pacote do GameHub instalado (oficial xiaoji, lite ou forks). */
    private String gamehubPackage() {
        String gh = findEmuByPrefixes(new String[]{"gamehub", "com.xiaoji", "gamenative", "peanut"});
        return gh != null ? gh : "com.xiaoji.gamehub";
    }

    /** Jogos de Windows (TeknoParrot/MUGEN/PC/Type X/DOS): abre pelo GameHub
     *  (instalado), com menu de shortcuts como fallback. */
    private boolean launchWinlatorCombo(File f) {
        PackageManager pm = getPackageManager();
        String gh = findEmuByPrefixes(new String[]{"gamehub", "com.xiaoji", "gamenative", "peanut"});
        if (gh == null) {
            return false;
        }
        try {
            Intent i = new Intent();
            i.setClassName(gh, gh + ".ContentActivity");
            i.putExtra("shortcut_path", f.getAbsolutePath());
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            i.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION
                    | Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(i);
            return true;
        } catch (Throwable ignored) {
            android.widget.Toast.makeText(this,
                    "GameHub aberto — crie/abra o shortcut do " + f.getName()
                            + " (setup unico, so na primeira vez)",
                    android.widget.Toast.LENGTH_LONG).show();
            android.content.Intent gh2 = pm.getLaunchIntentForPackage(gh);
            if (gh2 != null) {
                gh2.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(gh2);
            }
            return true;
        }
    }

    /** Casa o prefixo do pacote em UMA unica varredura (sem ANR). */
    private boolean emuPrefixInstalled(PackageManager pm,
            java.util.List<android.content.pm.PackageInfo> installed, String prefix) {
        String pre = prefix.toLowerCase(Locale.US);
        for (android.content.pm.PackageInfo pi : installed) {
            if (pi == null || pi.packageName == null) {
                continue;
            }
            String p = pi.packageName.toLowerCase(Locale.US);
            if (!p.startsWith(pre) && !p.contains(pre)) {
                continue;
            }
            if (pm.getLaunchIntentForPackage(pi.packageName) != null) {
                return true;
            }
        }
        return false;
    }

    /** Acha emulador instalado casando prefixos de pacote conhecidos. */
    private String findEmuByPrefixes(String[] prefixes) {
        for (String pre : prefixes) {
            String found = pinballAppPackage(pre);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /** Emulador instalado: casa por prefixo de pacote OU pelo nome do app
     *  (apanha forks como SharpEmu/AnyPS5 que usam applicationId generico). */
    private String pinballAppPackage(String prefix) {
        PackageManager pm = getPackageManager();
        String pre = prefix.toLowerCase(Locale.US);
        try {
            for (android.content.pm.PackageInfo pi : pm.getInstalledPackages(0)) {
                String p = pi.packageName.toLowerCase(Locale.US);
                CharSequence lbl = null;
                try {
                    lbl = pm.getApplicationLabel(pi.applicationInfo);
                } catch (Throwable ignored) {
                }
                boolean labelHit = lbl != null
                        && lbl.toString().toLowerCase(Locale.US).contains(pre);
                if ((p.startsWith(pre) || labelHit)
                        && pm.getLaunchIntentForPackage(pi.packageName) != null) {
                    return pi.packageName;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** App do Visual Pinball (VPX) instalado: port Android oficial ou forks conhecidos. */
    private String pinballPackage() {
        PackageManager pm = getPackageManager();
        String[] known = {"org.vpinball.VPinballX", "org.vpinball.app.gl", "com.retroeki.pinball"};
        for (String k : known) {
            if (pm.getLaunchIntentForPackage(k) != null) {
                return k;
            }
        }
        try {
            for (android.content.pm.PackageInfo pi : pm.getInstalledPackages(0)) {
                String p = pi.packageName.toLowerCase(Locale.US);
                if (p.contains("vpinball") || p.startsWith("com.retroeki.pinball")) {
                    if (pm.getLaunchIntentForPackage(pi.packageName) != null) {
                        return pi.packageName;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Abre o jogo no emulador do sistema (app preferido) ou, se nao houver, no registrado para o tipo de arquivo. */
    private void openGameFile(File f, String sysKey) {
        String nl = f.getName().toLowerCase(Locale.US);
        if (nl.endsWith(".exe") && sysKey != null
                && (sysKey.startsWith("pinballfx") || "pinballarcade".equals(sysKey)
                        || "futurepinball".equals(sysKey))) {
            if (launchWinlatorCombo(f)) {
                return;
            }
        }
        String pkg = sysKey == null ? null : SYSTEM_PACKAGES.get(sysKey);
        if ("pinball".equals(sysKey) && !nl.endsWith(".exe")) {
            if (nl.endsWith(".vpx") || nl.endsWith(".vpt")) {
                String vpx = pinballPackage();
                if (vpx != null) {
                    pkg = vpx;
                }
            } else {
                pkg = gamehubPackage();
            }
        }
        if ("model3".equals(sysKey)) {
            pkg = gamehubPackage();
        }
        if ("hbmame".equals(sysKey)) {
            String hbm = findEmuByPrefixes(new String[]{"hbmame"});
            if (hbm != null) {
                pkg = hbm;
            }
        }
        if ("xbox".equals(sysKey)) {
            String[] hak = {"hakux", "x1box", "chihiro"};
            String h = findEmuByPrefixes(hak);
            if (h != null) {
                pkg = h;
            } else {
                pkg = gamehubPackage();
            }
        }
        if ("xbox360".equals(sysKey)) {
            String[] xb = {"xenolith", "xendroid", "x360mobile", "org.xeniaae"};
            String xen = findEmuByPrefixes(xb);
            if (xen != null) {
                pkg = xen;
            }
        }
        if ("ps2".equals(sysKey)) {
            String[] ps2 = {"nethersx2", "armsx2", "aethersx2", "ps2"};
            String ps2emu = findEmuByPrefixes(ps2);
            if (ps2emu != null) {
                pkg = ps2emu;
            }
        }
        if ("ps3".equals(sysKey)) {
            String[] ps3 = {"armsx3", "rpcs3", "aps3e", "rpcsx", "ps3native", "ps3"};
            String ps3emu = findEmuByPrefixes(ps3);
            if (ps3emu != null) {
                pkg = ps3emu;
            }
        }
        if ("ps4".equals(sysKey)) {
            String[] ps4 = {"bachata", "shadps4", "shandroid", "sharpemu", "sharp", "kyty", "shad"};
            String shad = findEmuByPrefixes(ps4);
            if (shad != null) {
                pkg = shad;
            }
        }
        if ("ps5".equals(sysKey)) {
            String[] ps5 = {"kyty", "ps5droid", "sharpemu", "sharp", "omniemu", "anyps5", "shad"};
            String x = findEmuByPrefixes(ps5);
            if (x != null) {
                pkg = x;
            }
        }
                if ("pinball".equals(sysKey)) {
            String vpx = pinballPackage();
            if (vpx != null) {
                pkg = vpx;
            }
        } else if (sysKey != null && sysKey.startsWith("pinballfx")) {
            String zen = pinballAppPackage("com.zenstudios");
            if (zen != null) {
                pkg = zen;
            }
        } else if ("pinballarcade".equals(sysKey)) {
            String farsight = pinballAppPackage("com.farsight");
            if (farsight != null) {
                pkg = farsight;
            }
        }
        if (gamehubPackage() != null && pkg != null && pkg.startsWith("com.xiaoji")
                && launchWinlatorCombo(f)) {
            return;
        }
        if (pkg == null || getPackageManager().getLaunchIntentForPackage(pkg) == null) {
            String alt = null;
            if (sysKey != null) {
                if (sysKey.startsWith("switch")) {
                    alt = findEmuByPrefixes(new String[]{"peanuts", "eden", "strato", "sudachi", "citron", "yuzu", "skyline"});
                } else if (sysKey.startsWith("wiiu")) {
                    alt = findEmuByPrefixes(new String[]{"fractal", "cemu"});
                } else if (sysKey.startsWith("vita") || sysKey.startsWith("psvita")) {
                    alt = findEmuByPrefixes(new String[]{"vita3k"});
                } else if (sysKey.startsWith("psp")) {
                    alt = findEmuByPrefixes(new String[]{"ppsspp"});
                }
            }
            if (alt == null) {
                alt = findEmuByPrefixes(new String[]{"retroarch"});
            }
            if (alt != null) {
                pkg = alt;
            }
        }
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mimeFor(f));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            // abertura direta (zero-loading): sem transicao/animacao ao entrar no emulador
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION
                    | Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP
                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            if (pkg != null && getPackageManager().getLaunchIntentForPackage(pkg) != null) {
                intent.setPackage(pkg);
            }
            startActivity(intent);
        } catch (Throwable t) {
            android.widget.Toast.makeText(this,
                    "Nenhum emulador abriu " + f.getName()
                            + ". Instale o app do sistema (EMULADORES) ou RetroArch.",
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void showSystemGames(final SystemEntry system) {
        ArrayList<String> names = new ArrayList<>();
        for (File g : system.games) {
            String n = g.getName();
            int dot = n.lastIndexOf('.');
            names.add(dot > 0 ? n.substring(0, dot) : n);
        }
        themedDialog(system.label + "  (" + names.size() + " JOGOS)", names,
                new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        openGameFile(system.games.get(which), system.key);
                    }
                });
    }

    private static final class SystemEntry {
        final String key;
        final String label;
        final ArrayList<File> games = new ArrayList<>();

        SystemEntry(String key, String label) {
            this.key = key;
            this.label = label;
        }
    }

    private void addNamedDirs(ArrayList<File> out, ArrayList<File> roots, String[] names) {
        for (File rootDir : roots) {
            File[] children = rootDir.listFiles();
            if (children == null) {
                continue;
            }
            for (File child : children) {
                if (!child.isDirectory() || out.contains(child)) {
                    continue;
                }
                String n = child.getName().toLowerCase(Locale.US);
                for (String want : names) {
                    if (n.equals(want)) {
                        out.add(child);
                        break;
                    }
                }
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        clockHandler.removeCallbacks(clockTick);
        snapshotHost.pause();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private void updateClock() {
        clockView.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
    }

    private void updateCount(int position) {
        if (adapter.getCount() > 0) {
            countView.setText((position + 1) + "/" + adapter.getCount());
        }
    }

    /** Quadro central do tema (moldura metalica) onde o snapshot do jogo aparece. */
    private FrameLayout.LayoutParams snapshotFrameParams() {
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = (int) (dm.widthPixels * 0.416f);
        int h = (int) (dm.heightPixels * 0.481f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h,
                Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        lp.topMargin = (int) (dm.heightPixels * 0.120f);
        return lp;
    }

    /** O snapshot aparece no quadro central so no menu de JOGOS. */
    private void updateSnapshotVisibility() {
        if (snapshotHost == null) {
            return;
        }
        boolean vis = !systemsMode;
        snapshotHost.setVisibility(vis ? View.VISIBLE : View.GONE);
        if (!vis) {
            snapshotHost.show(null);
        }
        updateConsoleImage();
    }

    /**
     * Menu de SISTEMAS: no lugar do antigo quadro aparece a imagem do console
     * que representa o emulador selecionado (muda so quando muda o emulador).
     */
    private void updateConsoleImage() {
        if (consoleView == null) {
            return;
        }
        boolean vis = systemsMode && carousel != null
                && carousel.getVisibility() == View.VISIBLE
                && carousel.selected < systems.size()
                && !systems.get(carousel.selected).games.isEmpty();
        if (!vis) {
            consoleView.setVisibility(View.GONE);
            return;
        }
        String key = systems.get(carousel.selected).key;
        Bitmap bmp = null;
        File themeDir = activeTheme != null ? themeDirs.get(activeTheme) : null;
        if (themeDir != null && themeDir.isDirectory()) {
            bmp = BitmapFactory.decodeFile(new File(new File(themeDir, "art"),
                    "console_" + key + ".png").getAbsolutePath());
        }
        if (bmp == null) {
            try {
                java.io.InputStream is = getAssets().open(
                        "themes/adv-multi/art/console_" + key + ".png");
                try {
                    bmp = BitmapFactory.decodeStream(is);
                } finally {
                    is.close();
                }
            } catch (Throwable t) {
                bmp = null;
            }
        }
        if (bmp == null) {
            consoleView.setVisibility(View.GONE);
            return;
        }
        consoleView.setImageBitmap(bmp);
        consoleView.setVisibility(View.VISIBLE);
    }

    private void showGameName(String t) {
        if (gameNameView == null) {
            return;
        }
        if (t == null) {
            gameNameView.setVisibility(View.GONE);
            return;
        }
        gameNameView.setText(t);
        gameNameView.setVisibility(View.VISIBLE);
    }


    private void launch(final String rom) {
        View wipe = new View(this);
        wipe.setBackgroundColor(Color.BLACK);
        root.addView(wipe, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        wipe.setAlpha(0f);
        wipe.animate().alpha(1f).setDuration(WIPE_DELAY_MS).withEndAction(new Runnable() {
            @Override
            public void run() {
                snapshotHost.pause();
                Intent intent = new Intent(FrontendActivity.this, MainActivity.class)
                        .putExtra("rom", rom);
                ArrayList<String> paths = new ArrayList<>();
                for (File d : romDirs) {
                    paths.add(d.getAbsolutePath());
                }
                intent.putStringArrayListExtra("romDirs", paths);
                startActivity(intent);
                overridePendingTransition(0, 0);
            }
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private File mediaFile(String rom, String[] exts) {
        for (File dir : snapDirs) {
            for (String ext : exts) {
                File f = new File(dir, rom + ext);
                if (f.isFile()) {
                    return f;
                }
            }
        }
        return null;
    }

    /**
     * Midia com SUBPASTA por sistema (estilo bases grandes tipo EmuMovies):
     * procura primeiro em snapshot/<sistema>/<rom>.<ext> em todas as raizes
     * de snapshot; se nao achar, cai na busca plana de sempre.
     */
    private File mediaFile(String rom, String[] exts, String sysKey) {
        if (sysKey != null && sysKey.length() > 0) {
            for (File dir : snapDirs) {
                File sub = new File(dir, sysKey);
                if (sub.isDirectory()) {
                    for (String ext : exts) {
                        File f = new File(sub, rom + ext);
                        if (f.isFile()) {
                            return f;
                        }
                    }
                }
            }
        }
        return mediaFile(rom, exts);
    }

    private Bitmap decodeCover(File f, int maxPx) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
            int bigger = Math.max(opts.outWidth, opts.outHeight);
            opts.inSampleSize = Math.max(1, bigger / Math.max(1, maxPx));
            opts.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Quadro de fundo: mostra o VIDEO (looping, muted) ou a IMAGEM do jogo
     * selecionado; MediaPlayer e liberado em selecao/pausa.
     */
    private final class SnapshotHost extends FrameLayout implements TextureView.SurfaceTextureListener {

        private final TextureView texture;
        private final ImageView image;
        private final ImageView dim;
        private MediaPlayer player;
        private String currentRom;
        private File pendingVideo;
        private boolean resumed;

        SnapshotHost(Context ctx) {
            super(ctx);
            texture = new TextureView(ctx);
            texture.setSurfaceTextureListener(this);
            texture.setVisibility(GONE);
            image = new ImageView(ctx);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setVisibility(GONE);
            dim = new ImageView(ctx);
            dim.setBackgroundColor(Color.BLACK);
            dim.setAlpha(0.20f);
            dim.setVisibility(GONE);
            addView(texture, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            addView(image, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            addView(dim, new LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        void show(String rom) {
            currentRom = rom;
            clear(false);
            if (rom == null) {
                return;
            }
            String sysKey = currentSystem != null ? currentSystem.key : null;
            File video = mediaFile(rom, VIDEO_EXTS, sysKey);
            if (video != null) {
                playVideo(video);
            } else {
                showImage(mediaFile(rom, IMAGE_EXTS, sysKey));
            }
            updateCount(adapter.selected);
        }

        private void playVideo(File video) {
            SurfaceTexture tex = texture.getSurfaceTexture();
            if (tex == null) {
                pendingVideo = video;
                texture.setVisibility(VISIBLE);
                return;
            }
            startPlayer(video, new Surface(tex));
        }

        private void startPlayer(File video, Surface surface) {
            try {
                player = new MediaPlayer();
                player.setDataSource(video.getAbsolutePath());
                player.setSurface(surface);
                player.setLooping(true);
                player.setVolume(0f, 0f);
                player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer mp) {
                        dim.setVisibility(VISIBLE);
                        texture.setVisibility(VISIBLE);
                        if (resumed) {
                            mp.start();
                        }
                    }
                });
                player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                    @Override
                    public boolean onError(MediaPlayer mp, int what, int extra) {
                        clear(false);
                        showImage(mediaFile(currentRom, IMAGE_EXTS, currentSystem != null ? currentSystem.key : null));
                        return true;
                    }
                });
                player.prepareAsync();
            } catch (Throwable t) {
                clear(false);
                showImage(mediaFile(currentRom, IMAGE_EXTS, currentSystem != null ? currentSystem.key : null));
            }
        }

        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
            if (pendingVideo != null) {
                File video = pendingVideo;
                pendingVideo = null;
                startPlayer(video, new Surface(surface));
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
            clear(false);
            return true;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        }

        private void showImage(File img) {
            Bitmap bmp = img != null ? decodeCover(img, Math.max(
                    getResources().getDisplayMetrics().widthPixels / 2,
                    getResources().getDisplayMetrics().heightPixels / 2)) : null;
            if (bmp != null) {
                image.setImageBitmap(bmp);
                image.setVisibility(VISIBLE);
                dim.setVisibility(VISIBLE);
            }
        }

        private void clear(boolean forPause) {
            if (player != null) {
                try {
                    player.stop();
                } catch (Throwable ignored) {
                }
                player.release();
                player = null;
            }
            pendingVideo = null;
            texture.setVisibility(GONE);
            image.setVisibility(GONE);
            dim.setVisibility(GONE);
        }

        void pause() {
            resumed = false;
            if (player != null) {
                player.pause();
            }
        }

        void resume() {
            resumed = true;
            if (player != null) {
                player.start();
            }
        }
    }

    /**
     * Carrossel de bolinhas metalicas: no menu de SISTEMAS cada bolinha mostra
     * o NOME DO EMULADOR dentro; no menu de JOGOS cada bolinha mostra o NOME
     * DO JOGO dentro e o quadro central do tema mostra a snapshot (video ou
     * imagem) do jogo parado na bolinha.
     */
    private final class SysCarouselView extends View {

        private boolean forGames;
        private int selected;

        SysCarouselView(Context ctx) {
            super(ctx);
        }

        void setGamesMode(boolean games) {
            forGames = games;
        }

        private int count() {
            return forGames ? adapter.getCount() : systems.size();
        }

        private String labelAt(int idx) {
            return forGames ? adapter.titleAt(idx) : systems.get(idx).label;
        }

        void setSelectedIndex(int index, boolean center) {
            int n = count();
            if (n <= 0) {
                selected = 0;
                invalidate();
                return;
            }
            selected = Math.max(0, Math.min(index, n - 1));
            adapter.selected = selected;
            if (forGames) {
                snapshotHost.show(adapter.romAt(selected));
                showGameName(adapter.titleAt(selected));
            } else {
                applyLayoutBackground();
                updateConsoleImage();
            }
            updateCount(selected);
            invalidate();
        }

        void move(int delta) {
            setSelectedIndex(selected + delta, true);
        }

        /** Botao CENTER: liga/desliga o emulador (menu SISTEMAS) ou abre o jogo. */
        void activate() {
            if (systemsMode) {
                toggleCurrentSystem();
            } else if (adapter.getCount() > 0 && selected < adapter.getCount()) {
                if (systemGamesMode) {
                    openGameFile(adapter.fileAt(selected), currentSystem.key);
                } else {
                    launch(adapter.romAt(selected));
                }
            }
        }

        private java.util.ArrayList<String> wrap(Paint p, String text, float maxW, int maxLines) {
            java.util.ArrayList<String> out = new java.util.ArrayList<>();
            String[] words = text.split(" ");
            String cur = "";
            for (String wd : words) {
                String t = cur.isEmpty() ? wd : cur + " " + wd;
                if (p.measureText(t) <= maxW || cur.isEmpty()) {
                    cur = t;
                } else {
                    out.add(cur);
                    cur = wd;
                    if (out.size() == maxLines) {
                        break;
                    }
                }
            }
            if (out.size() < maxLines && !cur.isEmpty()) {
                out.add(cur);
            }
            return out;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int n = count();
            if (n <= 0) {
                return;
            }
            float cy = h * 0.76f;
            float spacing = h * 0.30f;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = -2; i <= 2; i++) {
                    int idx = selected + i;
                    if (idx < 0 || idx >= n) {
                        continue;
                    }
                    boolean sel = i == 0;
                    if ((pass == 0) == sel) {
                        continue;
                    }
                    float r = sel ? h * 0.155f : h * 0.105f;
                    float cx = w / 2f + i * spacing;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(0xFF0C0A10);
                    canvas.drawCircle(cx, cy, r, p);
                    if (sel) {
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(5));
                        if (!forGames && systems.get(idx).games.isEmpty()) {
                            p.setColor(0xFFE04848); // sem jogos: vermelho
                        } else {
                            p.setColor(brandColor(systems.get(idx).key));
                        }
                        canvas.drawCircle(cx, cy, r, p);
                    } else {
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(3));
                        p.setColor(0xFFCED2DC);
                        canvas.drawCircle(cx, cy, r, p);
                    }
                    String label = labelAt(idx);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(sel ? 0xFFFFFFFF : 0xFFC9CDD8);
                    p.setFakeBoldText(sel);
                    p.setTextSize(sel ? dp(16) : dp(10));
                    p.setShadowLayer(dp(3), 0, dp(2), Color.BLACK);
                    java.util.ArrayList<String> lines = wrap(p, label, r * 1.6f, 3);
                    float lineH = p.getTextSize() * 1.15f;
                    float y0 = cy - (lines.size() - 1) * lineH / 2f + p.getTextSize() / 3f;
                    for (int li = 0; li < lines.size(); li++) {
                        float tw = p.measureText(lines.get(li));
                        canvas.drawText(lines.get(li), cx - tw / 2f, y0 + li * lineH, p);
                    }
                    p.setShadowLayer(0, 0, 0, 0);
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                int w = getWidth();
                int h = getHeight();
                float cy = h * 0.76f;
                float spacing = h * 0.30f;
                float r = h * 0.155f;
                if (Math.abs(ev.getY() - cy) <= r * 1.2f) {
                    int n = count();
                    int best = -1;
                    float bestD = spacing;
                    for (int i = -2; i <= 2; i++) {
                        int idx = selected + i;
                        if (idx < 0 || idx >= n) {
                            continue;
                        }
                        float d = Math.abs(ev.getX() - (w / 2f + i * spacing));
                        if (d < bestD) {
                            bestD = d;
                            best = idx;
                        }
                    }
                    if (best >= 0) {
                        setSelectedIndex(best, true);
                        return true;
                    }
                }
            }
            return super.onTouchEvent(ev);
        }
    }

    private final class GameAdapter extends BaseAdapter {

        private final ArrayList<String> roms = new ArrayList<>();
        private final ArrayList<String> titles = new ArrayList<>();
        private final ArrayList<File> files = new ArrayList<>();
        private int selected;
        private final HashMap<String, Bitmap> thumbs = new HashMap<>();

        void load(FrontendActivity act) {
            publish(loadData(act));
        }

        /** Publica os dados carregados; chamar na thread de UI. */
        void publish(Data d) {
            roms.clear();
            roms.addAll(d.roms);
            titles.clear();
            titles.addAll(d.titles);
            files.clear();
            files.addAll(d.files);
            thumbs.clear();
        }

        final class Data {
            final ArrayList<String> roms;
            final ArrayList<String> titles;
            final ArrayList<File> files;

            Data(ArrayList<String> r, ArrayList<String> t, ArrayList<File> f) {
                roms = r;
                titles = t;
                files = f;
            }
        }

        /**
         * Varre pastas e monta as listas. Nao toca nos campos da adapter,
         * entao pode rodar em background (evita ANR com muitas ROMs).
         */
        Data loadData(FrontendActivity act) {
            ArrayList<String> roms = new ArrayList<>();
            ArrayList<String> titles = new ArrayList<>();
            ArrayList<File> files = new ArrayList<>();
            if (act.emuListMode) {
                for (java.util.Map.Entry<String, String> en
                        : act.SYSTEM_FOLDERS.entrySet()) {
                    roms.add(en.getKey());
                    titles.add(en.getValue());
                }
                return new Data(roms, titles, files);
            }
            if (act.systemsMode) {
                for (SystemEntry e : act.systems) {
                    roms.add(e.key);
                    titles.add(e.label + "  (" + e.games.size() + ")");
                }
                return new Data(roms, titles, files);
            }
            if (act.systemGamesMode && act.currentSystem != null) {
                for (File g : act.currentSystem.games) {
                    String n = g.getName();
                    int dot = n.lastIndexOf('.');
                    String b = dot > 0 ? n.substring(0, dot) : n;
                    roms.add(b);
                    titles.add(prettyName(n));
                    files.add(g);
                }
                return new Data(roms, titles, files);
            }
            HashSet<String> seen = new HashSet<>();
            SharedPreferences pfav = act.getSharedPreferences("advmenu", Context.MODE_PRIVATE);
            for (File dir : act.romDirs) {
                scanRomDir(roms, dir, seen, 2);
            }
            Collections.sort(roms);
            ArrayList<String> keep = new ArrayList<>();
            for (String rom : roms) {
                boolean fav = pfav.getBoolean("fav:" + rom, false);
                if (act.showFavs && !fav) {
                    continue;
                }
                titles.add((fav ? "\u2605 " : "") + prettyName(rom));
                keep.add(rom);
            }
            roms.addAll(keep);
            return new Data(roms, titles, files);
        }

        private void scanRomDir(ArrayList<String> out, File dir, HashSet<String> seen, int depth) {
            File[] files = dir.listFiles();
            if (files == null) {
                return;
            }
            for (File f : files) {
                String n = f.getName().toLowerCase(Locale.US);
                if (f.isFile() && (n.endsWith(".zip") || n.endsWith(".7z"))) {
                    String rom = n.substring(0, n.lastIndexOf('.'));
                    if (seen.add(rom)) {
                        out.add(rom);
                    }
                } else if (f.isDirectory() && depth > 0) {
                    scanRomDir(out, f, seen, depth - 1);
                }
            }
        }

        String romAt(int position) {
            return roms.get(position);
        }

        String titleAt(int position) {
            return titles.get(position);
        }

        File fileAt(int position) {
            return files.get(position);
        }

        private Bitmap thumb(String rom, int sizePx) {
            Bitmap cached = thumbs.get(rom);
            if (cached != null) {
                return cached;
            }
            File img = mediaFile(rom, IMAGE_EXTS,
                    FrontendActivity.this.systemGamesMode && FrontendActivity.this.currentSystem != null
                            ? FrontendActivity.this.currentSystem.key : null);
            if (img == null) {
                return null;
            }
            Bitmap bmp = decodeCover(img, sizePx * 2);
            if (bmp == null) {
                return null;
            }
            thumbs.put(rom, bmp);
            return bmp;
        }

        @Override
        public int getCount() {
            return roms.size();
        }
        @Override
        public Object getItem(int position) {
            return roms.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final boolean sel = (position == selected);
            LinearLayout row = new LinearLayout(FrontendActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            int pad = dp(sel ? 6 : 2);
            row.setPadding(dp(16), pad, dp(16), pad);

            if (roletaMode) {
                // Visual "roleta de wheels" (REVOLUTION ARCADE): placas em roda,
                // item central grande e colorido, vizinhos menores e apagados.
                int dist = Math.abs(position - selected);
                if (dist > 3) {
                    dist = 3;
                }
                android.graphics.drawable.GradientDrawable plate =
                        new android.graphics.drawable.GradientDrawable();
                plate.setCornerRadius(dp(18));
                int plateColor;
                if (dist == 0) {
                    plateColor = 0xFF2A4A66;   // selecionado
                } else if (dist == 1) {
                    plateColor = 0xFF1C2E40;
                } else {
                    plateColor = 0xFF131C28;
                }
                plate.setColor(plateColor);
                plate.setStroke(dp(dist == 0 ? 3 : 1),
                        dist == 0 ? COR_DETALHE : 0xFF3A4A5C);
                row.setBackgroundDrawable(plate);
                int vpad = dp(dist == 0 ? 10 : (dist == 1 ? 6 : 3));
                row.setPadding(dp(20), vpad, dp(20), vpad);

                if (emuListMode) {
                    TextView dot = new TextView(FrontendActivity.this);
                    dot.setText("\u25CF");
                    dot.setTextSize(dist == 0 ? 30 : 20);
                    dot.setTextColor(emuEnabled(roms.get(position))
                            ? 0xFF35D06A : 0xFFE04848);
                    dot.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    dlp.rightMargin = dp(12);
                    row.addView(dot, dlp);
                }

                Bitmap cover = emuListMode ? null : thumb(roms.get(position), dp(dist == 0 ? 56 : 40));
                if (cover != null) {
                    ImageView img = new ImageView(FrontendActivity.this);
                    img.setImageBitmap(cover);
                    img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            dp(dist == 0 ? 56 : 40), dp(dist == 0 ? 56 : 40));
                    lp.rightMargin = dp(12);
                    row.addView(img, lp);
                }

                TextView tv = new TextView(FrontendActivity.this);
                tv.setText(titles.get(position));
                tv.setSingleLine(true);
                tv.setTypeface(Typeface.create("sans-serif-condensed",
                        dist == 0 ? Typeface.BOLD : Typeface.NORMAL));
                tv.setTextSize(dist == 0 ? 24 : (dist == 1 ? 17 : 13));
                tv.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
                if (dist == 0) {
                    tv.setTextColor(COR_TEXTO);
                } else if (dist == 1) {
                    tv.setTextColor(0xFFB8C4D0);
                } else {
                    tv.setTextColor(0xFF5A6674);
                }
                row.addView(tv, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                return row;
            }

            if (emuListMode) {
                TextView dot = new TextView(FrontendActivity.this);
                dot.setText("\u25CF");
                dot.setTextSize(28);
                dot.setTextColor(emuEnabled(roms.get(position))
                        ? 0xFF35D06A : 0xFFE04848);
                dot.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.rightMargin = dp(12);
                row.addView(dot, dlp);
            }

            Bitmap cover = emuListMode ? null : thumb(roms.get(position), dp(48));
            if (cover != null) {
                ImageView img = new ImageView(FrontendActivity.this);
                img.setImageBitmap(cover);
                img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
                lp.rightMargin = dp(10);
                row.addView(img, lp);
            }

            TextView tv = new TextView(FrontendActivity.this);
            tv.setText(titles.get(position));
            tv.setSingleLine(true);
            tv.setTypeface(Typeface.create("sans-serif-condensed", sel ? Typeface.BOLD : Typeface.NORMAL));
            tv.setTextSize(sel ? 24 : 16);
            tv.setTextColor(sel ? COR_TEXTO : COR_NEIGHBOR);
            tv.setShadowLayer(dp(2), 0, dp(1), Color.BLACK);
            row.addView(tv, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return row;
        }
    }

    private static String prettyName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        String name = dot > 0 ? fileName.substring(0, dot) : fileName;
        return name.replace('_', ' ').toUpperCase();
    }
}





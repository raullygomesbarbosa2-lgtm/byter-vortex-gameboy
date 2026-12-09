# BYTER VORTEX GAME BOY

Projeto Android nativo (Java/Android SDK, sem WebView) para um emulador DMG/Game Boy clássico. Não inclui BIOS, ROM ou conteúdo comercial.

## Arquitetura
- `core/Cartridge`: valida cabeçalho, ROM, MBC1/MBC2/MBC3/MBC5 e RAM persistente.
- `core/Bus`: mapa de memória, registradores de I/O, joypad, DMA e timer.
- `core/Cpu`: SM83 com decodificação de instruções principais e prefixo CB.
- `core/Ppu`: linhas de vídeo, fundos/tilemap e sprites DMG.
- `core/Apu`: geração PCM dos canais de áudio básicos.
- `ui/EmulatorView`: renderização Canvas e controles multitouch.
- `MainActivity`: seletor SAF de ROM e execução em landscape.

## Build
Abra no Android Studio ou execute `gradle :app:assembleDebug` com Android SDK 35 instalado. O workflow GitHub Actions compila o APK debug.

## Limites explícitos da primeira versão
Implementação original em desenvolvimento, sem ROM fornecida pelo usuário. O núcleo ainda requer validação contra suítes públicas de conformidade e jogos reais; áudio e temporização não são ciclo-perfeitos. Não considere compatibilidade geral ou funcionamento de jogos garantidos antes desses testes. Salvos de cartucho são persistidos localmente; save states não fazem parte desta primeira entrega.

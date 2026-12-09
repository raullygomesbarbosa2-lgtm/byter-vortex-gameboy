# BYTER VORTEX GAME BOY + ADVANCE

Aplicativo Android nativo com núcleo mGBA via JNI: GB, GBC e GBA. Suporte real às arquiteturas LR35902/SM83 e ARM7TDMI fornecido pelo núcleo integrado. A implementação anterior de CPU/PPU independente foi substituída pois não era compatível com hardware GBA.

## Projeto e licenças
O frontend Android e integração nativa são derivados do projeto aGBA (`https://github.com/neofodere/agba`), que integra mGBA (`https://github.com/mgba-emu/mgba`). Mantemos `LICENSE` (MPL-2.0), os avisos de atribuição e licença BSD-3-Clause para inih em `app/src/main/assets/licenses/`. Este fork preserva avisos legais, créditos e obrigações MPL. BYTER VORTEX não é afiliado à Nintendo.

## Uso
Escolha as pastas/arquivos de ROM do usuário na biblioteca. Extensões detectadas incluem `.gb`, `.gbc`, `.gba` e `.agb`. Não inclui jogos comerciais. Os controles sensíveis ao toque podem ser movidos e redimensionados no editor de layout; posições iniciais foram espaçadas para reduzir sobreposição, principalmente em landscape.

## Build
Requisitos: JDK 21, Android SDK Platform 37, NDK 28.0.13004108 e CMake 3.22.1. Execute `./gradlew :app:assembleDebug`. O workflow GitHub Actions compila o APK debug e publica o artefato do build.

## Testes e limitações desta atualização
A compilação verifica o app e o core nativo, não prova a execução de uma ROM específica nem toque físico. Ainda devem ser rodadas ROMs homebrew/de teste autorizadas de GB, GBC e GBA e validada a interface em aparelhos de tamanhos diversos. Nenhuma ROM BIOS ou jogo comercial é empacotado. A compatibilidade do núcleo mGBA é ampla, mas recursos/cartridges periféricos variam conforme o jogo e aparelho.

# SmoothCombat

Mod **exclusivamente client-side** para **Minecraft 1.8.9 + Forge** que suaviza visualmente as animações de ataque no PvP, sem alterar nenhuma mecânica do jogo.

> **Smooth Combat Feel — Clean, Natural and Vanilla.**

## Objetivo

Melhorar a sensação visual dos golpes (continuidade e suavidade do swing) preservando por completo a identidade do 1.8.9. O mod **não** aumenta FPS, **não** mexe em movimentação e **não** toca em knockback, reach, hit registration, velocidade de ataque, combos, W-Tap/S-Tap, strafing, colisões, cliques ou comunicação com o servidor. Não envia nem altera pacotes. Não usa Mixin/ASM: apenas eventos do Forge.

## Como funciona (Hit Smoothness)

No 1.8.9 o swing avança em passos de tick (`swingProgress`) e `EntityLivingBase#getSwingProgress(partialTicks)` interpola linearmente entre o tick anterior e o atual. O `ItemRenderer` (primeira pessoa) e o `RenderPlayer` (terceira pessoa) transformam esse número em pose.

O SmoothCombat remodela **somente o valor mostrado**, apenas durante o desenho de cada quadro:

1. Antes de desenhar a mão (`RenderHandEvent`) ou o modelo de um jogador (`RenderPlayerEvent.Pre`), calcula o progresso suavizado e o grava nos campos de swing da entidade.
2. Depois do desenho (`RenderPlayerEvent.Post`, e no fim de todo quadro via `RenderTickEvent`) devolve os valores originais. A lógica de tick do jogo nunca enxerga um valor alterado.

Garantias de sincronização (por construção, testadas por simulação):

- A curva satisfaz `f(0) = 0` e `f(1) = 1`: o golpe começa e termina **nos mesmos instantes** do vanilla. Não existe nenhum cálculo de tempo/atraso no mod.
- A curva é estritamente crescente: a espada nunca recua durante o golpe.
- Com `smoothness = 0` (ou mod desligado) nada é alterado: animação 100% vanilla.
- Quando o jogo reinicia o swing no meio do golpe (permitido após 50%), o mod segue em linha reta até o repouso, chegando no mesmo instante do vanilla, sem criar pulo visual e sem amortecer um golpe que já vai recomeçar.

### Curvas

| Curva | Comportamento |
|---|---|
| `SOFT_LANDING` (padrão) | Início idêntico ao vanilla (sem atraso no clique); só o final é amortecido, com a espada pousando no repouso com velocidade reduzida. |
| `SMOOTHSTEP` | Ease-in-out clássico misturado com o linear. Suaviza início e fim, mas atrasa levemente o início visual do golpe. |

## Recursos

- Smooth Combat ON/OFF.
- Smoothness (0.0 a 1.0, com limite seguro por curva) e escolha da curva.
- Aplicação separada em primeira pessoa e em terceira pessoa/outros jogadores.
- Reset to Default (botão "Default" na tela de config e `/smoothcombat reset`).
- Tela de configuração em Mods → SmoothCombat → Config.
- Comando local `/smoothcombat <on|off|toggle|status|reset|smoothness <0-1>|curve <nome>>` (nunca enviado ao servidor).
- Tecla opcional para ligar/desligar (Opções → Controles → SmoothCombat, sem tecla padrão).
- Configuração persistente em `config/smoothcombat.cfg`.
- Sem partículas, motion blur, brilhos, texturas, modelos, sons ou HUD.

## Requisitos

- Minecraft 1.8.9, Forge 1.8.9 (11.15.1.2318), Java 8.
- Para compilar: Java 8 (JDK) e acesso à internet (o ForgeGradle 2.1 baixa o Minecraft/Forge/MCP).

## Instalação

1. Instale o Minecraft Forge 1.8.9.
2. Copie `SmoothCombat-1.0.0.jar` para a pasta `mods` do Minecraft.
3. Abra o jogo. Funciona em singleplayer e em qualquer servidor (nada é exigido do servidor).

## Compilação local

```bash
# Linux/macOS
./gradlew setupDecompWorkspace   # primeira vez (baixa e prepara o ambiente)
./gradlew build

# Windows
gradlew.bat setupDecompWorkspace
gradlew.bat build
```

O JAR final fica em `build/libs/SmoothCombat-1.0.0.jar`. (Use Java 8; o ForgeGradle 2.1 / Gradle 2.14 não funciona em Java 9+.)

## Compilação pelo GitHub Actions

O workflow `.github/workflows/build.yml` roda em `push`, `pull_request` e manualmente (`workflow_dispatch`), usa Java 8 (Temurin), executa `./gradlew setupCIWorkspace` e `./gradlew build` e publica o JAR como artifact. Não usa secrets.

### Criar o repositório e fazer a primeira compilação

1. No GitHub: **New repository** → nome `SmoothCombat` (sem README/.gitignore, pois o projeto já tem).
2. Na pasta do projeto:
   ```bash
   git init
   git add .
   git commit -m "SmoothCombat 1.0.0"
   git branch -M main
   git remote add origin https://github.com/SEU_USUARIO/SmoothCombat.git
   git push -u origin main
   ```
3. Abra a aba **Actions**. O workflow "Build SmoothCombat" inicia sozinho no push (ou use **Run workflow**).
4. Se falhar, abra a execução → passo que falhou → copie o log. Os erros do `--stacktrace` aparecem no próprio passo.

### Baixar o JAR

**Actions** → clique na execução concluída (✔) → role até **Artifacts** → baixe **SmoothCombat-jar** (um .zip). Extraia e use o `SmoothCombat-1.0.0.jar`.

## Configurações

| Opção | Padrão | Descrição |
|---|---|---|
| `enabled` | `true` | Liga/desliga. Desligado = vanilla. |
| `smoothness` | `0.5` | 0.0 = vanilla, 1.0 = máximo seguro (sempre limitado). |
| `curve` | `SOFT_LANDING` | `SOFT_LANDING` ou `SMOOTHSTEP`. |
| `firstPerson` | `true` | Suaviza a espada em primeira pessoa. |
| `thirdPerson` | `true` | Suaviza modelos de jogadores (terceira pessoa e outros). |

## Estrutura

```
src/main/java/com/smoothcombat/
├── SmoothCombat.java            mod principal
├── animation/  CurveType, SwingMath      matemática pura (sem Minecraft)
├── render/     SwingRenderHandler, SwingStateGuard, FrameClock
├── event/      ClientEvents              fim de quadro, tecla, config
├── command/    SmoothCombatCommand
├── config/     SmoothCombatConfig, GuiFactory, ConfigScreen
└── util/       MathUtil, ChatUtil
```

## Limitações conhecidas

- Só é possível remodelar a **curva do progresso**; a pose da espada é calculada pelo `ItemRenderer` a partir desse progresso (translação e rotação usam funções diferentes dele). Por isso o mod não "funde" dois golpes em uma pose intermediária: isso exigiria alterar o `ItemRenderer` (Mixin/ASM) e arriscaria a sincronia. Nesses reinícios mantém-se o comportamento vanilla (com continuidade).
- Quando você clica muito rápido, o vanilla só reinicia o swing visual após 50% do golpe; isso é do jogo e é preservado.
- A suavização vale para qualquer swing (inclusive minerar), pois todos usam o mesmo progresso.
- Outros mods que também alteram `swingProgress` durante o desenho podem interagir; o mod restaura os valores ao fim de cada quadro. OptiFine não cancela os eventos usados, mas isso não foi testado em jogo.
- Em servidores com anticheat o mod não é detectável por pacotes (não envia nada), mas, como qualquer mod de cliente, siga as regras do servidor.

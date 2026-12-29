# SeuClient (Forge 1.8.9)

Ainda NAO foi compilado nem testado em jogo. O primeiro build e o primeiro teste podem mostrar erros.

## Gerar o .jar pelo GitHub
1. Crie uma conta e um repositorio no GitHub.
2. Envie o CONTEUDO da pasta `seuclient` (Add file > Upload files).
3. Confira se `.github/workflows/build.yml` subiu. A pasta `.github` e oculta e as vezes fica de fora.
   Se faltar: Add file > Create new file, digite esse caminho como nome e cole o conteudo.
4. Aba Actions > build. Espere terminar.
5. Baixe o artefato `seuclient-jar`, extraia e coloque `seuclient-1.0.0.jar` em `.minecraft/mods`.
6. Se o build falhar, copie o erro do log e envie para o Claude.

## Gerar no PC
Instale JDK 17 e Gradle 8.8, rode `gradle build` na pasta. O jar sai em `build/libs`.

## Uso
RShift abre o menu. Clique no nome para ver as opcoes e em ON/OFF para alternar.
Toggle Sprint/Sneak: aperte a propria tecla de correr ou agachar.

## Desempenho (sem garantia de FPS)
| Item | O que faz | Onde ajuda |
|---|---|---|
| Graficos leves | particulas minimas, sem nuvens, sem smooth lighting, graficos rapidos | costuma ser o maior ganho |
| Culling | nao desenha mobs (nunca jogadores) e baus/placas distantes | so em lugares cheios |
| Cache da HUD | texto refeito 10x/s, CPS sem alocacao por clique | evita que a HUD pese; nao aumenta o FPS base |

Ir de 100 para 150+ depende do seu PC, da cena e das opcoes atuais. Se o OptiFine ja esta
no minimo, o ganho pode ser pequeno. Motion Blur CUSTA FPS.

## Checklist de testes
Meca o FPS no mesmo lugar, olhando para o mesmo ponto, com "Max Framerate: Unlimited" e VSync desligado.
Anote a media antes e depois, ligando um modulo por vez.

- [ ] CPS: clique nos dois botoes; volta a 0 apos 1 s
- [ ] FPS: parecido com o do F3
- [ ] Combo: acerte um mob seguidas vezes; leve dano e veja zerar; pare 3 s
- [ ] Reach: aparece apos um hit (no survival, ate cerca de 3 blocos)
- [ ] Sprint/Sneak: alterne, abra o inventario, feche, teste de novo
- [ ] Motion Blur: gire a camera; redimensione a janela
- [ ] Hurt Cam: intensidade 0 e 1
- [ ] Crosshair: mude cor, gap e contorno; coracoes e fome continuam normais
- [ ] Culling: afaste-se de mobs e baus
- [ ] Graficos leves: ligue e desligue; opcoes voltam
- [ ] HUD editor: arraste, reinicie o jogo, posicoes mantidas

## OptiFine 1.8.9
- Motion Blur com shaders ligados pode falhar ou escurecer: desligue um dos dois.
- Tela piscando ou preta: desligue Fast Render e Antialiasing.
- Outra mira de outro mod: desative uma delas.
- Crash ao iniciar citando mixin: teste sem OptiFine para isolar e envie o crash report.

Reach e Combo sao estimativas do cliente (ping afeta; em lutas em grupo o hit de outro
jogador no mesmo alvo pode contar). Confira as regras do servidor antes de usar.

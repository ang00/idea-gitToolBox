# GitToolBox Lite

Idioma: [简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

Um plugin leve de auxílio ao Git para IntelliJ IDEA, inspirado nos principais recursos do [GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox) e feito para instalação offline. A interface oferece suporte a inglês, chinês simplificado, chinês tradicional, japonês, coreano, russo, espanhol e português.

## Instalação offline

Pacote: `GitToolBoxLite-1.3.0.zip` (SHA-256: `c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`)

1. Abra o IntelliJ IDEA e acesse **Settings / Preferences → Plugins**.
2. Clique no ícone de engrenagem na barra de ferramentas de Plugins → **Install Plugin from Disk...**.
3. Selecione `GitToolBoxLite-1.3.0.zip` e clique em **OK**.
4. Reinicie o IDE quando solicitado.

Requisitos:

- IntelliJ IDEA **2026.2 – 2026.3.x** (`since-build = 262`, `until-build = 263.*`; compilado, verificado e testado no IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 e 2026.3.1 / build 263.8311.190 com JDK 25).
- O plugin **Git** integrado deve estar habilitado.
- O cliente de linha de comando `git` deve estar instalado (o caminho do Git configurado no IDEA é usado primeiro; se não encontrado, usa-se o `git` do PATH).

### Aviso após a primeira instalação no 2026.3 (não é falha de instalação)

No IntelliJ IDEA 2026.3, após instalar um plugin a partir do disco, o IDE exibe uma notificação única:

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

Trata-se do novo aviso de "origem de atualizações de plugins" introduzido no 2026.3 — **não significa que a instalação falhou**. O plugin já está carregado e funcionando. Você pode lidar com isso de duas formas:

- Clique em **Choose where to get updates from** na notificação e conclua o assistente (para uso offline, pode ignorar ou fechar o aviso).
- Ou execute **Help → Find Action → Registry...**, desmarque `platform.enable.plugin.update.source.feature` e reinicie o IDE.

### Coexistência com o GitToolBox oficial

Desde a versão 1.0.1, todos os IDs de grupos de ações, página de configurações, widget da barra de status e grupos de notificações usam o prefixo `LocalGitToolBox.*`. Isso corrigiu o conflito de ID do grupo de ações `GitToolBox.Menu` com o plugin oficial GitToolBox (`zielu.gittoolbox`), que causava `PluginException` no 2026.3. Agora ambos podem ser instalados e iniciados juntos, mas os recursos se sobrepõem (barra de status, blame em linha, cores e decoração de branch na visualização Project). Desative um deles se não precisar de ambos para evitar exibição duplicada.

## Recursos

### 1. Blame em linha no editor

No fim da linha onde está o cursor, as informações do último commit da linha são exibidas em cinza e itálico, por exemplo:

```
Alice, 1 year ago • Initial commit
```

- Atualiza ao mover o cursor; atualiza após trocar de arquivo, salvar edições, trocar de branch ou fazer commit.
- Alterações não commitadas são exibidas como `You, just now • Uncommitted changes` (na interface em português: `Você, agora mesmo • Alterações não commitadas`).
- É possível ativar/desativar separadamente autor, data e mensagem do commit, além do formato de tempo relativo/absoluto e do tamanho máximo da mensagem.
- No Windows, separadores e diferenças de maiúsculas/minúsculas entre caminhos de eventos VFS (`/`) e caminhos locais (`\\`) são tratados corretamente.

### 2. Widget da barra de status

A barra de status mostra o repositório ativo e as informações da linha atual, por exemplo:

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- Nome do branch, contagens ahead ↑ / behind ↓ e `●` quando a árvore de trabalho tem alterações.
- Após a barra vertical: resumo de blame da linha do cursor.
- A dica ao passar o mouse mostra: branch upstream, ahead/behind, arquivos modificados, último commit e blame da linha atual.
- Clicar no widget abre um painel rápido com:
  - Branch, upstream, ahead/behind, arquivos modificados, último commit e blame da linha atual
  - Botões `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings`
  - Alternador `Show inline blame`

### 3. Menu Tools

Em **Tools → GitToolBox**:

- **Fetch All Repositories**: executa `git fetch --all --prune` em todos os repositórios do projeto
- **Pull**: executa `git pull` no repositório atual
- **Push**: executa `git push` no repositório atual
- **Show File Blame**: diálogo em tabela com blame linha a linha do arquivo atual (linha, autor, data, commit, resumo, linha de código)
- **Show Repository Log**: diálogo de texto com o grafo de commits recentes (`git log --graph --decorate --oneline --all`)
- **Inline Blame**: alterna o blame em linha
- **Settings...**: abre as configurações do plugin

### 4. Branch e status de push/pull na visualização Project

O nó raiz do projeto (e qualquer nó de diretório que seja raiz de um repositório Git) na árvore Project mostra o branch atual, commits a enviar, atualizações a receber e a marca de alterações da árvore de trabalho, por exemplo:

```
sample-repo  main ↑1 ↓1 ●
```

- Nome do branch em laranja e negrito (HEAD destacado mostra o commit curto com `(detached)`).
- `↑N`: commits à frente do upstream (a enviar); exibido em cinza quando 0.
- `↓N`: commits atrás do upstream (atualizações a receber); exibido em cinza quando 0.
- `●`: exibido quando a árvore de trabalho tem alterações não commitadas.
- A dica ao passar o mouse mostra branch, upstream, To push (a enviar), Updates to pull (atualizações a receber) e arquivos modificados.
- Atualiza automaticamente após fetch / pull / push / troca de branch / commit.
- Pode ser ativado ou desativado separadamente nas configurações.

### 5. Cores de status de arquivos na visualização Project

Os nomes dos arquivos na visualização Project são coloridos conforme o status da árvore de trabalho do Git:

| Status | Cor |
| --- | --- |
| Modified | Azul |
| Added | Verde |
| Untracked | Marrom-amarelado |
| Deleted | Cinza |
| Renamed | Verde-azulado |
| Conflict | Vermelho |

### 6. Internacionalização (i18n)

- Todos os textos da interface ficam em pacotes de recursos:
  - `src/main/resources/messages/GitToolBoxBundle.properties` (inglês padrão)
  - `GitToolBoxBundle_zh_CN.properties` (chinês simplificado)
  - `GitToolBoxBundle_zh_TW.properties` (chinês tradicional)
  - `GitToolBoxBundle_ja.properties` (japonês)
  - `GitToolBoxBundle_ko.properties` (coreano)
  - `GitToolBoxBundle_ru.properties` (russo)
  - `GitToolBoxBundle_es.properties` (espanhol)
  - `GitToolBoxBundle_pt.properties` (português)
- Cobertura: ações e descrições do menu Tools, página de configurações, widget da barra de status e dica, painel rápido, diálogos Blame / Log, notificações, dicas da visualização Project, tempo relativo (just now / x minutes ago etc.) e erros de comandos git.
- Segue automaticamente o idioma do IDE: IDE em inglês mostra inglês, IDE em chinês simplificado (`zh-CN`) mostra chinês simplificado, IDE em chinês tradicional (`zh-TW`) mostra chinês tradicional, e o mesmo para japonês (`ja`), coreano (`ko`), russo (`ru`), espanhol (`es`) e português (`pt` / `pt-BR`). Para adicionar um idioma, basta criar o arquivo `GitToolBoxBundle_<locale>.properties`.

### 7. Página de configurações

Caminho: **Settings → Tools → GitToolBox Lite** (ou Tools → GitToolBox → Settings...). Salvo por projeto.

- Ativar / desativar blame em linha
- Mostrar autor / data / mensagem do commit
- Usar tempo relativo e padrão de data absoluta (padrão `java.time`, por padrão `yyyy-MM-dd HH:mm`)
- Tamanho máximo da mensagem de commit (0 = sem limite, padrão 100)
- Alternador de cores por status do Git na visualização Project
- Alternador de exibição de branch e ahead/behind na visualização Project
- Alternador e intervalo de fetch automático em segundo plano (minutos, desativado por padrão; quando ativado, executa `git fetch --all --prune` em cada repositório no intervalo definido)

## Notas de implementação

- ID do plugin: `com.local.gittoolbox`
- Estrutura do código:
  - `core/`: execução do git e análise da saída porcelain (blame, status, log, last commit), serviços de cache, serviço de fetch automático
  - `ui/`: renderização do blame em linha, widget da barra de status, painel pop-up, diálogos Blame/Log, decorador da visualização Project
  - `settings/`: configurações persistentes e página de configurações
  - `actions/`: ações de menu
  - `GitToolBoxBundle.java`: ponto de entrada dos pacotes de recursos baseado em `DynamicBundle` do IntelliJ
- Sem dependências de terceiros; apenas o `git` local é chamado. Todas as chamadas git definem `GIT_TERMINAL_PROMPT=0` para evitar travamentos em autenticações interativas; a autenticação de Pull/Push deve ser configurada previamente via credential helper ou chaves SSH.
- O carregamento de blame / status roda em threads em segundo plano com cache e é invalidado automaticamente quando o repositório muda, arquivos são salvos ou o diretório `.git` é alterado.

## Compilação e testes

Requer JDK 25 (o bytecode da plataforma IDEA 2026.2/2026.3 é Java 25), Gradle 9.5.1 e IntelliJ Platform Gradle Plugin 2.20.1.

```bash
# Executar testes unitários e de integração com repositórios git reais (22 testes, incluindo consistência de recursos e i18n)
gradle test

# Compilar o pacote offline build/distributions/GitToolBoxLite-1.3.0.zip (plataforma alvo IU 2026.3.1)
gradle buildPlugin

# Verificar compatibilidade com IU-2026.3.1 e IU-2026.2.2 usando o JetBrains Plugin Verifier
gradle verifyPlugin
```

Resultados de testes e verificação:

- Todos os 22 testes unitários / de integração passam (análise de blame, formatação de data, análise de status, testes de ponta a ponta com repositórios git reais, consistência de chaves e traduções dos 8 pacotes de idioma etc.).
- JetBrains Plugin Verifier: **Compatible** em `IU-263.8311.190` (2026.3.1) e `IU-262.10315.125` (2026.2.2), sem usos de API obsoleta (deprecated).
- IntelliJ IDEA 2026.3.1 real (sandbox): o pacote 1.3.0 carrega normalmente em um sandbox real do IntelliJ IDEA 2026.3.1 (junto com o GitToolBox oficial 600.3.9) sem erros do plugin; a interface em chinês simplificado (barra de status `1 小时前`, visualização Project `sample-repo main ↑1 ↓1 ●`) foi verificada por captura de tela na 1.2.0, e o carregamento dos pacotes dos novos idiomas é coberto por testes unitários.

## Limitações conhecidas

- O blame em linha é desenhado no fim da linha; em linhas longas com área visível estreita, o texto final pode ser cortado na borda direita do editor.
- Alterações não salvas no editor não são refletidas nos números de linha do blame até serem salvas (atualiza após salvar).
- Pull / Push são comandos não interativos e não exibem diálogos de credenciais.
- As informações de branch da visualização Project aparecem no nó raiz do projeto (e em nós de diretório que sejam raiz de repositório); em projetos com vários repositórios, repositórios aninhados aparecem em seu diretório raiz.
- Compilado e verificado apenas para IntelliJ IDEA 2026.2 / 2026.3 (build 262 / 263); versões anteriores ou posteriores não foram verificadas.

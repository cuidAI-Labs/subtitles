# Subtitle Cleaner

Aplicação Java de linha de comando que extrai o texto de arquivos de legenda
SubRip (`.srt`). Ela remove a numeração dos blocos, os intervalos de tempo e as
linhas vazias, preservando as falas na ordem original.

O projeto foi recuperado de um código pessoal criado em 2017 no Eclipse e
reestruturado para desenvolvimento moderno com Java, Maven, testes automatizados
e Visual Studio Code.

## O que o projeto faz

Considere esta legenda:

```text
1
00:00:01,000 --> 00:00:03,500
Este texto veio de uma legenda.
```

A saída será:

```text
Este texto veio de uma legenda.
```

O programa aceita:

- um único arquivo `.srt`, gerando um `.txt` ao lado dele;
- uma pasta, convertendo todos os arquivos `.srt` diretamente dentro dela;
- um caminho de saída opcional.

Todo o processamento acontece localmente. Nenhum arquivo é enviado para a
internet.

## Correções aplicadas

O código original demonstrava corretamente a ideia central, mas era um
experimento dependente da máquina em que foi criado. Esta versão corrige:

- caminhos absolutos de macOS vinculados ao usuário original;
- saída sempre gravada com o nome `teste.srt`;
- sobrescrita da mesma saída ao processar vários arquivos;
- risco de processar novamente o próprio arquivo de saída;
- recursos de leitura que não eram fechados explicitamente;
- remoção de qualquer linha apenas numérica, mesmo quando ela era uma fala;
- ausência de argumentos, mensagens de erro e código de retorno;
- falta de testes, estrutura de build e configuração para o VS Code.

O arquivo de episódio usado no experimento antigo não faz parte deste
repositório. O diretório `samples` contém apenas um exemplo sintético.

## Requisitos

- Java Development Kit (JDK) 17 ou superior;
- Visual Studio Code com o
  [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack).

O Maven não precisa estar instalado globalmente: o repositório inclui o Maven
Wrapper.

## Abrir no VS Code

```powershell
git clone https://github.com/cuidAI-Labs/subtitles.git
cd subtitles
code .
```

Ao abrir a pasta, o VS Code oferecerá a extensão Java recomendada. Aguarde a
importação do projeto Maven antes de executar ou depurar as classes.

## Compilar e testar

No Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

O segundo comando cria `target\subtitle-cleaner.jar`.

## Usar

Para converter um arquivo e gerar `samples\exemplo.txt`:

```powershell
java -jar target\subtitle-cleaner.jar samples\exemplo.srt
```

Para escolher o arquivo de saída:

```powershell
java -jar target\subtitle-cleaner.jar entrada.srt resultado.txt
```

Para processar todos os arquivos `.srt` de uma pasta:

```powershell
java -jar target\subtitle-cleaner.jar C:\legendas
```

Nesse caso, os textos são gravados em `C:\legendas\texto-limpo`. A busca atual
não percorre subpastas.

## Estrutura

```text
src/main/java/   código da aplicação
src/test/java/   testes automatizados
samples/         arquivos pequenos para demonstração
.vscode/         recomendações do projeto para o VS Code
pom.xml          configuração de compilação e dependências
```

## Limitações atuais

- lê arquivos em UTF-8;
- aceita apenas o formato SubRip (`.srt`);
- preserva marcações internas, como `<i>` e `<b>`;
- não une automaticamente falas quebradas em várias linhas;
- processa apenas o primeiro nível de uma pasta.

## Melhorias possíveis

- detectar automaticamente codificações antigas, como Windows-1252;
- oferecer suporte a WebVTT (`.vtt`) e outros formatos;
- adicionar opção recursiva para percorrer subpastas;
- permitir remover ou preservar marcações HTML por parâmetro;
- criar uma interface gráfica simples;
- distribuir executáveis nativos para Windows, macOS e Linux;
- publicar versões automatizadas com GitHub Actions;
- adicionar opções para unir linhas, manter blocos ou gerar texto corrido.

## Estado do repositório

Esta reconstrução mantém a proposta original, mas transforma o experimento em
um projeto executável, testável e preparado para evolução e publicação.

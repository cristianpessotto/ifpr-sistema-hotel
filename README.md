<div align="center">

<p align="center">
  <img src="assets/images/logo-aurora-large.png" alt="Logo do Sistema Hotel" style="width: 300px" />
</p>

Aplicação de desktop desenvolvida com Java para gestão de estadias.

![Java](https://img.shields.io/badge/Java-25_LTS%2B-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.10%2B-C71A36?logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4%2B-4479A1?logo=mysql&logoColor=white)
![Licença](https://img.shields.io/badge/licen%C3%A7a-GPL--3.0-blue)

</div>

## Sobre o projeto

O projeto consiste em um CRUD simples para desktop, desenvolvido como trabalho final da disciplina de Programação III. O projeto adota a arquitetura MVC, acesso ao banco via JDBC, interface gráfica em Swing com o tema FlatLaf e usa o Maven como sistema de build.

![Telas de pré visualização do sistema](assets/images/preview.png)

[Clique aqui](https://drive.google.com/file/d/1VImisInTr1B72kG3ExF9zjo-mqReeFuI/view) para ver um vídeo demonstrativo 📺

## Como executar

Por ser um projeto Maven, não depende de Editor/IDE para ser executado. Você consegue rodar ele com as instruções abaixo:

> [!TIP]
> **Você não precisa instalar o Maven.** O projeto inclui o _Maven Wrapper_, basta substituir o comando `mvn` pelo utilitário `mvnw` para Linux/macOS ou `mvnw.cmd` para Windows.

### Passo 1 - Clonar o repositório

```shell
git clone https://github.com/cristianpessotto/ifpr-sistema-hotel
cd ifpr-sistema-hotel
```

### Passo 2 - Criar o banco de dados

Para criar o banco de dados rode o script sql abaixo:

```shell
mysql -u root -p -e "source assets/sql/create.sql"
```

Para apagar tudo o que foi criado incluindo o usuário do banco, rode:

```shell
mysql -u root -p -e "source assets/sql/drop.sql"
```

### Passo 3 - Empacotar e executar o projeto

```shell
mvn clean package && java -jar target/SistemaHotel.jar
```

## Comandos úteis do Maven

Os comandos abaixo usam `mvn` com o Maven Wrapper, troque por `mvnw` (Linux/macOS) ou `mvnw.cmd` (Windows).

| Comando                     | Funcionalidade                                                                                       |
| --------------------------- | ---------------------------------------------------------------------------------------------------- |
| `mvn clean`                 | Apaga o build da última compilação e a pasta `target/`                                               |
| `mvn compile`               | Compila o código para `target/classes`, gerando arquivos `.class`                                    |
| `mvn test`                  | Executa todos os testes unitários                                                                    |
| `mvn package`               | Gera o JAR executável na pasta `target/`                                                             |
| `mvn package -DskipTests`   | Gera o JAR executável na pasta `target/`, mas pula os testes unitários                               |
| `mvn dependency:tree`       | Mostra a árvore de dependências do projeto                                                           |
| `mvn dependency:go-offline` | Instala todas as dependências do projeto e dos plugins usados pelo Maven para trabalhar sem internet |

## Desenvolvimento no VSCode / VSCodium

O repositório já traz uma configuração pronta para o editor em `.vscode/`. Abra a pasta raiz do projeto no editor e aceite a sugestão de instalar as [**extensões recomendadas**](.vscode/extensions.json). O projeto também inclui [**tarefas**](.vscode/tasks.json) do Maven prontas, acessíveis pela paleta de comandos (`Ctrl+Shift+P`) com **Tasks: Run Task** ou com `Ctrl+Shift+B` se não houver nenhuma tarefa padrão global.

O código é formatado automaticamente ao salvar, seguindo `.vscode/java-formatter.xml` e `.editorconfig`. Caso esteja usando outro editor/IDE, ele deve ter suporte ao **ecossistema JDT**; importe o [**java-formatter.xml**](.vscode/java-formatter.xml) para a formatação do código.

## Estrutura de pastas

```text
./src/main/java/br/edu/ifpr/palmas/hotel/
│
├── controller      - Comunicação com os dados, aplica regras e orquestra os DAOs
├── domain          - Modelo do sistema: entidades, enums e contratos de DAO
├── infrastructure  - Implementações técnicas: conexão MySQL/DAOs JDBC, recursos e logging
└── view            - Interface Swing: janela, navegação, telas, eventos e temas
```

## Documentação de apoio

- [Java 25 (API)](https://docs.oracle.com/en/java/javase/25/docs/api/)
- [Swing (tutorial)](https://docs.oracle.com/javase/tutorial/uiswing/)
- [JTable (tutorial)](https://docs.oracle.com/javase/tutorial/uiswing/components/table.html)
- [JDBC (tutorial)](https://docs.oracle.com/javase/tutorial/jdbc/)
- [MySQL (documentação)](https://dev.mysql.com/doc/)
- [MySQL 8.4 (referência)](https://dev.mysql.com/doc/refman/8.4/en/)
- [MySQL Connector/J](https://dev.mysql.com/doc/connector-j/en/)
- [Catppuccin (paleta de cores)](https://catppuccin.com/palette/)
- [FlatLaf (customização)](https://www.formdev.com/flatlaf/customizing/)
- [FlatLaf (projeto)](https://github.com/JFormDesigner/FlatLaf)
- [JUnit (documentação)](https://junit.org/)
- [Maven (documentação)](https://maven.apache.org/)
- [Maven Wrapper](https://maven.apache.org/wrapper/)
- [Maven: layout padrão de diretórios](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html)
- [Maven Shade Plugin](https://maven.apache.org/plugins/maven-shade-plugin/index.html)
- [Maven Enforcer Plugin](https://maven.apache.org/enforcer/)
- [EditorConfig](https://editorconfig.org/)

### Erros de conexão MySQL

Referências usadas na classificação do `SQLException` em `DatabaseConnectionException`:

- [MySQL Connector/J: mapeamento de erros para SQLState](https://dev.mysql.com/doc/connector-j/en/connector-j-reference-error-sqlstates.html)
- [MySQL 8.4: referência de erros do servidor](https://dev.mysql.com/doc/mysql-errors/8.4/en/server-error-reference.html)
- [Java 25: `SQLException`](https://docs.oracle.com/en/java/javase/25/docs/api/java.sql/java/sql/SQLException.html)

## Licença

Distribuído sob a licença [GPL-3.0](./LICENSE).

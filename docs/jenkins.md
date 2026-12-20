# Integração contínua com Jenkins

Use um Jenkins com os plugins Pipeline, Git e JUnit e um agente Linux dedicado ao laboratório. O Jenkinsfile utiliza o primeiro agente disponível. Para uma instalação com vários agentes, selecione um rótulo apropriado no lugar de `agent any`.

## Preparar o agente

O agente precisa de Git, Java 21, curl, unzip, Node 24 com npm e Docker com Compose v2 e BuildKit. Execute `java -version`, `node -v`, `docker info` e `docker compose version` como o usuário do agente. Os testes de integração criam um PostgreSQL temporário com Testcontainers.

O acesso ao Docker dá ao agente controle amplo da máquina. Use um ambiente isolado para código confiável. As credenciais do administrador da aplicação ficam fora do Jenkins.

## Criar o job

1. Em **Novo item**, escolha **Pipeline** e use o nome **cadastro-usuarios**.
2. Em **Pipeline**, escolha **Pipeline script from SCM** e **Git**.
3. Informe `https://github.com/chmoreira12/cadastro-usuarios.git`, a branch `*/main` e o caminho `Jenkinsfile`. Para repositório privado, selecione uma credencial de leitura no Jenkins.
4. Salve e clique em **Build Now**. Abra a saída do console e os resultados JUnit.
5. Para automatizar a verificação, ative **Poll SCM** com `H/5 * * * *`. A cada cinco minutos o Jenkins procura novos commits.

## O que observar

Primeiro passam os testes Java. Depois o agente instala, testa e compila o React. Por fim valida o Compose e constrói três imagens locais. A implantação no kind é um exercício separado. O pipeline termina sem publicar imagens ou modificar o cluster do aluno.

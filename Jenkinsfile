// Pipeline declarativo. O agente Linux recebe o código do repositório pelo Jenkins.
pipeline {
    agent any
    options {
        // Uma execução por vez evita disputar as tags locais das imagens.
        disableConcurrentBuilds()
        timeout(time: 40, unit: 'MINUTES')
    }
    stages {
        stage('API e notificações') {
            steps {
                // O verify inclui os testes de integração com PostgreSQL via Testcontainers.
                sh './mvnw -B -ntp clean verify'
                sh './mvnw -B -ntp -f notificacoes/pom.xml clean verify'
            }
            post {
                always {
                    // Os relatórios do JUnit ficam disponíveis no histórico do build.
                    junit testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
                }
            }
        }
        stage('Interface React') {
            steps {
                // O diretório do frontend contém o lockfile e os scripts npm.
                dir('frontend') {
                    sh 'npm ci'
                    sh 'npm test'
                    sh 'npm run build'
                }
            }
        }
        stage('Imagens locais') {
            environment {
                // Valores de preenchimento para validar o Compose. O build não sobe o banco.
                DB_PASSWORD = 'apenas-build'
                ADMIN_PASSWORD = 'apenas-build'
            }
            steps {
                sh 'docker compose config --quiet'
                // As imagens ficam no Docker do agente. Nenhum segredo é um argumento de build.
                sh 'docker compose build api notificacoes web'
            }
        }
    }
}

pipeline {
    agent { label 'dev' }

    environment {
        IMAGE_NAME = "jneyralo/shopping-service"
        VERSION = "1.0.0"
        DOCKERHUB_CREDENTIALS = "DOCKER_HUB_CREDENTIALS"
        NEXUS_CREDENTIALS = "NEXUS_CREDENTIALS"
    }

    stages {

        stage('🧹 Limpiar workspace') {
            steps {
                deleteDir()
            }
        }

        stage('🔍 Detectar rama y commit') {
            steps {
                checkout scm
                script {
                    env.BRANCH_NAME = sh(script: "git rev-parse --abbrev-ref HEAD", returnStdout: true).trim()
                    env.COMMIT_HASH = sh(script: "git rev-parse --short HEAD", returnStdout: true).trim()
                    echo "🌿 Rama: ${env.BRANCH_NAME}"
                    echo "🔖 Commit Hash: ${env.COMMIT_HASH}"
                }
            }
        }

        stage('🔨 Compilar aplicación') {
            steps {
                withCredentials([usernamePassword(credentialsId: NEXUS_CREDENTIALS, usernameVariable: 'NEXUS_USER', passwordVariable: 'NEXUS_PASS')]) {
                    configFileProvider([configFile(fileId: 'nexus-settings', variable: 'MAVEN_SETTINGS')]) {
                        sh "mvn clean package -s ${MAVEN_SETTINGS}"
                    }
                }
            }
        }

        stage('🐳 Construir imagen Docker') {
            steps {
                script {
                    def tag = env.COMMIT_HASH
                    env.DYNAMIC_TAG = tag

                    echo "🚧 Construyendo imagen: ${IMAGE_NAME}:${tag}"
                    sh "docker build -t ${IMAGE_NAME}:${tag} ."

                    if (env.BRANCH_NAME == "main" && !env.CHANGE_ID) {
                        sh "docker tag ${IMAGE_NAME}:${tag} ${IMAGE_NAME}:${VERSION}"
                        sh "docker tag ${IMAGE_NAME}:${tag} ${IMAGE_NAME}:latest"
                    }
                }
            }
        }

        stage('📤 Push a Docker Hub') {
            when {
                allOf {
                    expression { !env.CHANGE_ID }
                    branch 'main'
                }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: DOCKERHUB_CREDENTIALS, usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh """
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push ${IMAGE_NAME}:${DYNAMIC_TAG}
                        docker push ${IMAGE_NAME}:${VERSION}
                        docker push ${IMAGE_NAME}:latest
                    """
                }
            }
        }
    }

    post {
        success {
            echo '✅ ¡Pipeline ejecutado con éxito!'
        }
        failure {
            echo '❌ Falló el pipeline.'
        }
    }
}

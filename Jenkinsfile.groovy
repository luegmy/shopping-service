pipeline {
    agent { label 'dev' }

    environment {
        IMAGE_NAME = "jneyralo/shopping-service"
        VERSION = "1.0.0"
        DOCKERHUB_CREDENTIALS = "DOCKER_HUB_CREDENTIALS"
        NEXUS_CREDENTIALS = "NEXUS_CREDENTIALS"
    }

    stages {

        stage('Detectar tipo de build y rama') {
            steps {
                checkout scm
                script {
                    // Detectar nombre de rama manualmente
                    def branchName = sh(
                    script: "git branch -r --contains HEAD | grep origin | grep -v HEAD | head -n 1 | sed 's|origin/||' | tr -d ' '" ,
                    returnStdout: true
                    ).trim()
                    env.BRANCH_NAME = branchName

                    if (env.CHANGE_ID) {
                        echo "🔁 Pull Request desde ${env.CHANGE_BRANCH} hacia ${env.CHANGE_TARGET}"
                    } else {
                        echo "✅ Push o merge directo a ${env.BRANCH_NAME}"
                    }

                    echo "🌿 Rama detectada: ${env.BRANCH_NAME}"
                }
            }
        }

        stage('Compilar la aplicación') {
            steps {
                withCredentials([usernamePassword(credentialsId: NEXUS_CREDENTIALS, usernameVariable: 'NEXUS_USER', passwordVariable: 'NEXUS_PASS')]) {
                    configFileProvider([configFile(fileId: 'nexus-settings', variable: 'MAVEN_SETTINGS')]) {
                        script {
                            echo "Construyendo con la configuración de Maven: ${MAVEN_SETTINGS}"
                            sh "mvn clean package -s ${MAVEN_SETTINGS}"
                        }
                    }
                }
            }
        }

        stage('Construir imagen Docker') {
            steps {
                script {
                    def dynamicTag = env.CHANGE_ID ? "pr-${env.CHANGE_ID}" : "${env.BRANCH_NAME}-${env.BUILD_NUMBER}"
                    env.DYNAMIC_TAG = dynamicTag

                    echo "🚧 Construyendo imagen: ${IMAGE_NAME}:${dynamicTag}"
                    sh "docker build -t ${IMAGE_NAME}:${dynamicTag} ."

                    if (!env.CHANGE_ID && env.BRANCH_NAME == "main") {
                        sh "docker tag ${IMAGE_NAME}:${dynamicTag} ${IMAGE_NAME}:${VERSION}"
                        sh "docker tag ${IMAGE_NAME}:${dynamicTag} ${IMAGE_NAME}:latest"
                    }
                }
            }
        }

        stage('🔁🔁Push a Docker Hub (solo en main)') {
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
                    """
                }
            }
        }
    }

    post {
        success {
            echo '✅ ¡Despliegue exitoso!'
        }
        failure {
            echo '❌ ¡Despliegue fallido!'
        }
    }
}

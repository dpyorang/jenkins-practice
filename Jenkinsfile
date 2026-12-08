pipeline {
    agent any

    stages {
        stage('Test') {
            steps {
                sh './gradlew clean test'
            }
            post {
                always {
                    junit 'build/test-results/test/TEST-*.xml'
                }
            }
        }

        stage('Package JAR') {
            steps {
                sh './gradlew jar'
                archiveArtifacts artifacts: 'build/libs/shipping-fee.jar', fingerprint: true
            }
        }
    }
}

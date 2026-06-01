pipeline {

    agent any

    tools {
        maven 'Maven3'
    }

    parameters {
        choice(
            name:        'ENVIRONMENT',
            choices:     ['dev', 'staging', 'prod'],
            description: 'Environnement cible'
        )
        booleanParam(
            name:         'SKIP_TESTS',
            defaultValue: false,
            description:  'Passer les tests (urgence uniquement)'
        )
    }

    stages {

        stage('Checkout') {
            steps {
                echo "Démarrage du build"
                echo "Environnement : ${params.ENVIRONMENT}"
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile -f C:\\tp-jenkins\\pom.xml -B'
            }
        }

        stage('Tests unitaires') {
            when {
                not { expression { return params.SKIP_TESTS } }
            }
            steps {
                bat 'mvn test -f C:\\tp-jenkins\\pom.xml -B'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'C:/tp-jenkins/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Tests integration') {
            when {
                not { expression { return params.SKIP_TESTS } }
            }
            steps {
                bat 'mvn verify -f C:\\tp-jenkins\\pom.xml -Dsurefire.skip=true -B'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'C:/tp-jenkins/target/failsafe-reports/*.xml'
                }
            }
        }

        stage('Couverture JaCoCo') {
            steps {
                echo 'Rapport JaCoCo genere pendant verify'
            }
            post {
                always {
                    jacoco(
                        execPattern: 'C:/tp-jenkins/target/jacoco.exec',
                        classPattern: 'C:/tp-jenkins/target/classes',
                        sourcePattern: 'C:/tp-jenkins/src/main/java'
                    )
                }
            }
        }

        stage('Qualite') {
            steps {
                bat 'mvn checkstyle:checkstyle pmd:pmd pmd:cpd -f C:\\tp-jenkins\\pom.xml -B'
            }
            post {
                always {
                    recordIssues(
                        enabledForFailure: true,
                        tools: [
                            checkStyle(pattern: 'C:/tp-jenkins/target/checkstyle-result.xml'),
                            pmdParser(pattern: 'C:/tp-jenkins/target/pmd.xml'),
                            cpd(pattern: 'C:/tp-jenkins/target/cpd.xml')
                        ]
                    )
                }
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts(
                    artifacts: 'C:/tp-jenkins/target/*.jar',
                    allowEmptyArchive: true
                )
            }
        }

        stage('Validation PROD') {
            when {
                expression { return params.ENVIRONMENT == 'prod' }
            }
            steps {
                timeout(time: 1, unit: 'HOURS') {
                    input(
                        message: 'Deployer en PRODUCTION ?',
                        ok: 'Oui, deployer'
                    )
                }
            }
        }

    }

    post {
        success {
            echo "Build reussi - ${env.JOB_NAME} #${env.BUILD_NUMBER}"
        }
        failure {
            echo "Build en echec - ${env.JOB_NAME} #${env.BUILD_NUMBER}"
        }
    }

}
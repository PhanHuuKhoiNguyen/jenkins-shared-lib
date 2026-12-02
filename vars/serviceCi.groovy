def call(Map cfg) {
    if (!cfg.image || !cfg.registry || !cfg.registryCredentials) {
        error 'Configure image, registry and registryCredentials.'
    }
    if (!cfg.image.startsWith(cfg.registry + '/')) {
        error 'image must begin with registry followed by a slash.'
    }
    if (cfg.gitops && !(cfg.gitops.url && cfg.gitops.credentials && cfg.gitops.overlay && cfg.gitops.imageKey)) {
        error 'Configure gitops.url, credentials, overlay and imageKey.'
    }
    pipeline {
        agent { label 'docker-ci' }
        options {
            skipDefaultCheckout()
            disableConcurrentBuilds()
        }
        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                    script {
                        def sha = sh(script: 'git rev-parse HEAD', returnStdout: true).trim()
                        env.CI_IMAGE = cfg.image + ':' + sha + '-' + env.BUILD_NUMBER
                    }
                }
            }
            stage('Test') {
                steps { sh 'bash ci/test.sh' }
            }
            stage('Build image') {
                steps { buildCiImage(env.CI_IMAGE, cfg.dockerfile ?: 'Dockerfile', cfg.context ?: '.') }
            }
            stage('Publish image') {
                when { expression { env.BRANCH_NAME == (cfg.releaseBranch ?: 'main') && !env.CHANGE_ID } }
                steps { publishCiImage(env.CI_IMAGE, cfg.registry, cfg.registryCredentials) }
            }
            stage('Update GitOps') {
                when { expression { cfg.gitops && env.BRANCH_NAME == (cfg.releaseBranch ?: 'main') && !env.CHANGE_ID } }
                steps { updateGitopsImage(env.CI_IMAGE, cfg.gitops) }
            }
        }
    }
}

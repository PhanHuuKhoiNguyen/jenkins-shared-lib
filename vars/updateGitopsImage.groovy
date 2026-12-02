def call(String image, Map target) {
    dir(pwd(tmp: true) + '/gitops') {
        deleteDir()
        sshagent(credentials: [target.credentials]) {
            withEnv(["TARGET_IMAGE=${image}", "GITOPS_URL=${target.url}",
                     "GITOPS_BRANCH=${target.branch ?: 'main'}", "OVERLAY=${target.overlay}",
                     "IMAGE_KEY=${target.imageKey}"]) {
                sh libraryResource('ci/update-gitops.sh')
            }
        }
    }
}

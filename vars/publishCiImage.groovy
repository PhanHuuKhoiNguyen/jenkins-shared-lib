def call(String image, String registry, String credentialId) {
    withEnv(["TARGET_IMAGE=${image}", "REGISTRY=${registry}"]) {
        withCredentials([usernamePassword(credentialsId: credentialId,
                         usernameVariable: 'REG_USER', passwordVariable: 'REG_PASSWORD')]) {
            sh libraryResource('ci/publish.sh')
        }
    }
}

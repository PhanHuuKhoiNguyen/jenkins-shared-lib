def call(String image, String dockerfile = 'Dockerfile') {
    withEnv(["TARGET_IMAGE=${image}", "DOCKERFILE=${dockerfile}"]) {
        sh 'docker build --file "$DOCKERFILE" --tag "$TARGET_IMAGE" .'
    }
}

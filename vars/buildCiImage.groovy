def call(String image, String dockerfile = 'Dockerfile', String context = '.') {
    withEnv(["TARGET_IMAGE=${image}", "DOCKERFILE=${dockerfile}", "BUILD_CONTEXT=${context}"]) {
        sh 'docker build --file "$DOCKERFILE" --tag "$TARGET_IMAGE" "$BUILD_CONTEXT"'
    }
}

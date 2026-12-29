# Releasing TODO Issue Linker

The Marketplace ID is `com.github.stephenstarkie.gitlabtodos`. Preserve it and the existing Password Safe key when updating the plugin. The ZIP basename remains `GitlabToDos` for existing tooling.

## Before submission

1. Set the version in `gradle.properties` and write the matching section in [CHANGELOG.md](CHANGELOG.md). Gradle embeds the marked description from [README.md](README.md) and the versioned notes.
2. Review the Build results for Rider 2026.1, 2026.2 and 2026.3. CI compiles against a single pinned Rider version with Java 21 bytecode. Reproduce a verifier run with `./gradlew verifyPlugin -PverifyRider=2026.2.6`. Use JDK 25 to run Gradle.
3. Install the candidate from disk in an isolated Rider profile. Configure a disposable GitLab project with a pushed commit and create an issue from `// TODO: Handle empty results`. Check the title, labels, permalink, indentation and undo. Open the resulting reference twice and check that Rider reuses the tab. Confirm the external browser action works. Test an invalid token and confirm the file stays unchanged.
4. Capture the editor action and the resulting reference or issue tab in a demo project at 1280 × 800. Exclude credentials, internal URLs and real customer data. Review the light and dark icons.
5. Merge the reviewed release branch before producing the submission ZIP from main.

## Signing

Create a GitHub Actions environment named `marketplace`. Restrict deployment to main and trusted release tags and require review where available. Keep the signing key and backup outside the checkout. Follow the [JetBrains signing guide](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html) to create the release certificate and encrypted RSA key.

Store the PEM certificate chain as `CERTIFICATE_CHAIN`, the encrypted PEM key as `PRIVATE_KEY` and its passphrase as `PRIVATE_KEY_PASSWORD` in environment secrets. Preserve multiline formatting. Never attach them to an issue or commit them.

Run **Actions → Marketplace release → Run workflow** on main. This checks compatibility, signs the distribution and verifies its signature. Download the `marketplace-0.1.0` artifact and extract the outer Actions archive once. The submission file is `GitlabToDos-0.1.0-signed.zip`. A manual run never uploads to Marketplace.

For local signing, inject those three environment variables from a secret manager and run `./gradlew --no-daemon --no-configuration-cache verifyPluginSignature`. Use the signed ZIP under `build/distributions`. Never submit a package signed with a test certificate.

## First listing

Sign in with the JetBrains account authorised to represent **CQuence Robotics Ltd**. Use [Add new plugin](https://plugins.jetbrains.com/plugin/add) and follow the [first publication instructions](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html).

| Field | Value |
| --- | --- |
| Name | TODO Issue Linker |
| Vendor | CQuence Robotics Ltd |
| Distribution | Free, Apache License 2.0 |
| Support | stephen.starkie@cquencerobotics.com |
| Homepage | https://github.com/stephenstarkie/GitlabToDos |
| Issues | https://github.com/stephenstarkie/GitlabToDos/issues |
| Privacy | https://github.com/stephenstarkie/GitlabToDos/blob/main/PRIVACY.md |
| Licence | https://github.com/stephenstarkie/GitlabToDos/blob/main/LICENSE |

Upload the signed ZIP and screenshots, verify the imported metadata and review the agreements. Submit for JetBrains review. After approval, add the public listing link to the README and check an upgrade from the original local installation using Marketplace as the update source.

## Subsequent stable versions

Add a Marketplace personal access token as `PUBLISH_TOKEN` in the same protected environment. Publish a stable GitHub release from the reviewed commit with a matching tag such as `v0.1.1`. The workflow checks the tag and changelog before signing and submitting to Marketplace. Prereleases do not trigger submission. Version 0.1.0 is excluded from automated upload in both the workflow and Gradle.

If an upload is interrupted, check the Marketplace version history before retrying.

# TODO Issue Linker

<!-- Plugin description -->
Turn a `// TODO:` comment into a GitLab issue from the Rider editor. The issue includes a link to the file and line at the current Git commit, so the next person can see where the work started.

- Create issues from the editor context menu or intention actions.
- Keep the comment text and indentation alongside a reference such as `// GitLab #42: Handle empty results`.
- Open a referenced issue in the GitLab Issues tool window without leaving Rider.
- Choose a GitLab project and optional default labels, including on self-managed GitLab servers.
<!-- Plugin description end -->

## Set up Rider

1. Use Rider 2026.1 or later with Git available on the command line. For a local build, choose **Settings → Plugins → ⚙ → Install Plugin from Disk** and select the distribution ZIP without extracting it.
2. Open **Settings → GitLab TODOs**. Enter the HTTPS server URL (for example, `https://gitlab.com`) and the project path (for example, `team/service`) or numeric project ID. These settings apply to **all projects in this IDE**.
3. Supply a token allowed to create issues for that project. Prefer a project-scoped token with API access and the smallest role that can create issues. Optionally enter comma-separated labels.
4. Check that the file belongs to a Git checkout with an `origin` remote. Push the commit before sharing the link. The link uses local HEAD and the editor line number, so uncommitted changes can shift the destination.

## Create and reopen an issue

Place the caret on a standalone comment like this one.

```csharp
    // TODO: Handle empty results
```

Choose **Create GitLab Issue from TODO** from the editor context menu or intention menu. This sends the issue immediately to the configured project. If GitLab returns issue 42, the line becomes

```csharp
    // GitLab #42: Handle empty results
```

Choose **Open GitLab Issue in IDE** on the reference. The embedded browser requires JCEF and may ask you to sign in to GitLab. **Open in Browser** opens the page in your default browser.

Only single-line `// TODO:` comments are converted. The project path determines the source and issue links. With a numeric ID, the plugin derives those links from `origin`. Keep the configured project and checkout aligned. Undoing an edit does not delete an issue. If a request times out, check GitLab before trying again.

## Build and verify

Use JDK 25 and the Gradle wrapper. The default build downloads the pinned Rider version. To use an installed Rider 2026.3 on macOS, append `-PlocalRider=/Applications/Rider.app`.

```sh
./gradlew test buildPlugin verifyPluginStructure verifyPlugin
```

Find the ZIP under `build/distributions/`. See the [release guide](RELEASING.md) for signing, compatibility checks and Marketplace submission.

## Support and licence

[Report a bug](https://github.com/stephenstarkie/GitlabToDos/issues) or email [CQuence Robotics Ltd](mailto:stephen.starkie@cquencerobotics.com). Remove tokens, private URLs and confidential source text from reports.

Copyright 2026 CQuence Robotics Ltd. Distributed under the [Apache License 2.0](LICENSE). See [data handling](PRIVACY.md).

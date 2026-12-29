# TODO Issue Linker data handling

CQuence Robotics Ltd provides this plugin. It has no analytics, telemetry or developer-operated backend.

Rider stores the GitLab URL, project identifier and default labels in application settings. The plugin stores the token through the IDE Password Safe. Storage persistence depends on the IDE and operating system configuration. Clear the token in **Settings → GitLab TODOs** to remove it from Password Safe and revoke it in GitLab to invalidate it.

When you choose **Create GitLab Issue from TODO**, the plugin runs Git locally to read repository information. It authenticates to the configured GitLab server over HTTPS and sends the project identifier, comment text, filename, labels and a source link containing the project URL, commit, relative path and line number. Check the destination and issue visibility before using this action. GitLab controls access to and retention of the resulting issue.

Opening a reference loads the GitLab page in Rider's embedded browser. With a numeric project ID or no configured project path, the address comes from the checkout's origin remote. The browser uses its own session and cookies. The plugin does not pass the API token to the browser. **Open in Browser** passes the issue URL to your default browser.

Contact [stephen.starkie@cquencerobotics.com](mailto:stephen.starkie@cquencerobotics.com) with questions.

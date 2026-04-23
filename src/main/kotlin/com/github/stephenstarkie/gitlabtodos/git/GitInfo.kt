package com.github.stephenstarkie.gitlabtodos.git

data class GitInfo(
    val rootPath: String,
    val relativeFilePath: String,
    val lineNumber: Int,
    val commitSha: String,
    val remoteUrl: String,
    val webProjectUrl: String,
) {
    val sourcePermalink: String
        get() = "$webProjectUrl/-/blob/$commitSha/$relativeFilePath#L$lineNumber"
}

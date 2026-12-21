# 简体中文插件
[![Jenkins Plugin](https://img.shields.io/jenkins/plugin/v/localization-zh-cn.svg)](https://plugins.jenkins.io/localization-zh-cn)
[![Jenkins Plugin Installs](https://img.shields.io/jenkins/plugin/i/localization-zh-cn.svg?color=blue)](https://plugins.jenkins.io/localization-zh-cn)

本插件包括 Jenkins 核心以及插件的中文本地化。查看 [JEP-216](https://github.com/jenkinsci/jep/blob/master/jep/216/README.adoc) 了解设计细节。

# 部分文字仍是英文

Jenkins 启动早期会缓存 Java 代码里的文字。如果服务器的默认语言是中文，或者安装本插件后没有重启，这部分文字可能一直显示英文，而页面其余部分是中文。可以这样避免：

- 安装或更新本插件后，重启一次 Jenkins。
- 让 JVM 的默认语言保持英文，例如在 `JAVA_OPTS` 中加入 `-Duser.language=en -Duser.country=US`。页面仍按浏览器的语言显示，所以依然是中文。
- 在浏览器的语言设置里选择中文，不要用 Locale 插件强制设置 `zh_CN`。

# 入门教程

这里有一些关于 [如何为 Jenkins 插件贡献本地化](https://www.jenkins.io/doc/developer/internationalization/) 的教程。

# 贡献

欢迎提交 PR。遇到问题、发现缺失的翻译或有疑问，请提交 [GitHub Issue](https://github.com/jenkinsci/localization-zh-cn-plugin/issues)，或者到 [community.jenkins.io](https://community.jenkins.io/) 提问。

翻译文件使用 UTF-8 编码，请直接书写中文（由 `PropertiesEncodingTest` 检查）。

注意，每位贡献者都应该遵循[翻译规范](https://github.com/jenkins-zh/translation-spec/blob/master/specification.md)。

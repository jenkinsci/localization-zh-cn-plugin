## Simplified Chinese Plugin
[![Jenkins Plugin](https://img.shields.io/jenkins/plugin/v/localization-zh-cn.svg)](https://plugins.jenkins.io/localization-zh-cn)
[![Jenkins Plugin Installs](https://img.shields.io/jenkins/plugin/i/localization-zh-cn.svg?color=blue)](https://plugins.jenkins.io/localization-zh-cn)

Simplified Chinese Localization for Jenkins core and plugins.  
See [JEP-216](https://github.com/jenkinsci/jep/blob/master/jep/216/README.adoc) for design details.

## Some text stays in English

Jenkins caches text from its Java code early during startup. If Jenkins starts with Chinese as the server's default language, or this plugin was installed without a restart, that text can stay in English while the rest of the page is in Chinese. To avoid it:

- Restart Jenkins once after installing or updating this plugin.
- Start Jenkins with English as the default language of the JVM, for example `-Duser.language=en -Duser.country=US` in `JAVA_OPTS`. Pages still follow the browser's language, so they show in Chinese.
- Choose Chinese in the browser's language settings instead of forcing `zh_CN` with the Locale plugin.

## How-To Guides

Here are some guides about [how to contribute localization](https://www.jenkins.io/doc/developer/internationalization/) for a Jenkins plugin.

## Contribution

Pull requests are welcome. For bugs, missing translations and questions, open a [GitHub issue](https://github.com/jenkinsci/localization-zh-cn-plugin/issues) or ask on [community.jenkins.io](https://community.jenkins.io/).

Translation files are UTF-8, so write Chinese characters directly (`PropertiesEncodingTest` checks this).

Everyone should follow the [translation specification](https://github.com/jenkins-zh/translation-spec/blob/master/specification.md).

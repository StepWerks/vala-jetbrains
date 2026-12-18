# WTK for JetBrains IDEs

Support for programs written in Vala with WTK. Based on
[Vala Language](https://github.com/vala-lang/vala-jetbrains) (MIT license), whose place it takes:
only one of the two can be enabled.

- **Commands**: *Tools > WTK* and the context menu in the project view have Run, Run Native, Open in
  Browser, Serve, the builds and Clean. They work on the program that the current file belongs
  to: the closest directory above it whose `meson.build` has `dependency('wtk')` or
  `dependency('wtk-browser')`.
- **Run configurations** of the type *WTK* do the same, and can pass options such as `--net`. Programs
  are built before they run. By default, they open in the browser if
  they have an `index.html`. Places in the compiler's messages are links.
- **New projects**: *WTK project* creates `meson.build`, `index.html` and `src/Main.vala`.
- **Language server**: it is found by itself and is told where WTK is. Warnings about
  attributes that valac does not know, such as `[Outlet]`, are not shown in the editor.
- **Settings**: *Settings > Tools > WTK*. The paths can stay empty.

## Build

With the Java within CLion (25), or any JDK from version 21 on:

    export JAVA_HOME=/Applications/CLion.app/Contents/jbr/Contents/Home
    ./gradlew -PjavaVersion=25 buildPlugin

Install `build/distributions/wtk-jetbrains-*.zip` with *Settings > Plugins > ⚙️ > Install Plugin
from Disk…*.

`./gradlew -PjavaVersion=25 test --tests 'wtk.*'` runs the tests of what is specific to WTK. Those in
`parser.public_repos` download and parse many projects, which takes very long.

[Development](docs/Development.md) and [Language server](docs/LanguageServer.md) are from the
original plugin.

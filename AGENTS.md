## Android update flow

- Android版の版更新を行う場合は `ANDROID_UPDATE_FLOW.md` に従う。
  本書は `main` ブランチ専用である。

## F-Droid metadata

- `fdroid/metadata/io.github.rinoprogram.audiovisualizer.yml` の
  `Builds[].commit` ハッシュだけを更新する専用コミットは作らない。
- ハッシュを直す場合は、別の作業コミットに「ついで」として含めてよい。
  コミットメッセージにその旨を書く必要はない。
- ハッシュ更新を省略してもよい。F-Droid側ではタグから復元される。

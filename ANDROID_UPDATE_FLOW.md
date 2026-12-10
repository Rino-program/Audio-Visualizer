# Android版アップデート手順（main専用）

## 目的・適用範囲

- 本書は `main` ブランチ専用です。
- 対象はAndroid版（`android-app/`）の版更新です。
- PC版フォーク（`desktop-app/`）には適用しません。
- `FDROID.md` は初回収録と署名鍵管理のためのメモであり、通常の版更新は本書の手順に従います。

## 1. 事前確認

- 現在のブランチが `main` であることを確認します。
- 作業ツリーに、版更新と無関係な変更が含まれていないことを確認します。
- 最新のタグとタグ以降のコミットを確認し、変更範囲を把握します。
- 新しい `versionName` と `versionCode` を決めます。
  - タグ名は `v<versionName>` とします。
  - `versionCode` は前回リリースより大きい値にします。
- 署名鍵、パスワード、`keystore.properties` などの秘密情報がコミット対象に含まれていないことを確認します。

## 2. 更新ファイル

### バージョン表記

- `android-app/android/app/build.gradle`
  - `versionCode`
  - `versionName`
- `android-app/package.json`
- `android-app/package-lock.json`
- `android-app/www/index.html` のアプリ内バージョン表示
- `README.md`
- `README.en.md`
- `README.ko-KR.md`
- `README.zh-CN.md`

### Changelog

- `changelog_MD/ja-JP/<versionCode>.md`
- `changelog_MD/en-US/<versionCode>.md`
- `changelog_MD/zh-CN/<versionCode>.md`
- `changelog_MD/ko-KR/<versionCode>.md`
- `fastlane/metadata/android/ja-JP/changelogs/<versionCode>.txt`
- `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`
- `fastlane/metadata/android/zh-CN/changelogs/<versionCode>.txt`
- `fastlane/metadata/android/ko-KR/changelogs/<versionCode>.txt`

要件：

- fastlane側の短縮版は500文字以内に収めます。
- 全文changelogへのリンクを含めます。
- 実際の変更点だけを記載します。
- バージョンを更新したこと自体を成果として列挙しません。

### ストア掲載情報

次のような変更がある場合は、併せて確認します。

- 機能が増減した場合のREADMEの機能一覧
- 権限や対応範囲が変わった場合の説明文
- `fastlane/metadata/android/<locale>/short_description.txt`
- `fastlane/metadata/android/<locale>/full_description.txt`
- `fastlane/metadata/android/<locale>/title.txt`
- アイコンやスクリーンショット

### F-Droidメタデータ（ローカルコピー）

対象ファイル：

- `fdroid/metadata/io.github.rinoprogram.audiovisualizer.yml`

更新する項目：

- `Builds[].versionName`
- `Builds[].versionCode`
- `CurrentVersion`
- `CurrentVersionCode`

`Builds[].commit` については、ハッシュだけを更新するための専用コミットを作りません。
ハッシュを変更する場合は別の作業コミットに含めても構いませんが、コミットメッセージにその旨を書く必要はありません。
ハッシュ更新を省略しても構いません。F-Droid側ではタグから復元されます。

ビルドレシピ自体を変更する場合は、対象範囲に次を含めます。

- `Builds[].subdir`
- `Builds[].sudo`
- `Builds[].prebuild`
- `Builds[].gradle`
- `Builds[].scandelete`

## 3. ライセンス確認

依存関係に変更がある場合は、版更新の前に次を実行します。

```powershell
cd android-app
npm run licenses:check
```

確認内容：

- npm依存関係のライセンス一覧に、許可されないものが混ざっていないこと
- Android依存関係について、Licenseeのreleaseレポートを確認すること
  - `android-app/android/app/build/reports/licensee/androidRelease/`
- 新しい依存関係やライセンス条件が増えた場合は、次を更新すること
  - `THIRD_PARTY_LICENSES.md`
  - `android-app/www/licenses/THIRD_PARTY_LICENSES.txt`

`build.gradle` のLicensee設定で許可するライセンスを変更する場合は、その理由を報告に含めます。

## 4. ローカル検証

- `node --check android-app/www/script.js`
- `android-app/www/I18N/*.json` のパース確認
- `android-app` で依存関係を同期し、Capacitorの同期を実行する
- `assembleDebug` を実行する
- `assembleRelease` を実行する
- 生成物の `output-metadata.json` で `versionCode` / `versionName` を確認する
- 次を確認する
  - `git diff --check`
  - `git status`
  - 生成物やビルド出力が意図せず差分に含まれていないこと
  - Capacitor同期で生じた生成差分が、版更新に必要な範囲に収まっていること

実行可能な場合は、実機またはエミュレータで次を確認します。

- 前版からの上書きインストールで、設定やプレイリストが保持されること
- ローカルファイルの再生と一時停止
- 今回の変更範囲に該当する機能
- 設定画面のバージョン表示

## 5. コミット

- 版更新は単一コミットを基本とします。
- コミットメッセージの形式は次を基本とします。

```text
v<versionName> (<versionCode>): <主な変更点>
```

## 6. 公開

1. `main` をpushします。
2. タグ `v<versionName>` を付け、リリースコミットを指すようにします。
3. タグをpushします。
4. GitHub Actions の `Build Android APK (Reproducible)` を、そのタグを対象に手動実行します。
5. 生成された `app-release.apk` を確認します。
   - `versionName` / `versionCode`
   - パッケージ名
   - 署名証明書のSHA-256フィンガープリント
   - フィンガープリントが `AllowedAPKSigningKeys` と一致すること
6. GitHub Release `v<versionName>` を作成し、短縮版changelogを基にしたリリースノートとともに `app-release.apk` を添付します。

## 7. 検証リポジトリでの確認

本体側の一通りが終わった後に行います。

- 検証リポジトリ：<https://github.com/Rino-program/fdroidserver-GitHub>
- ローカル作業コピー：`C:\Rino-program\fdroidserver-GitHub`
- 対象ファイル：`metadata/io.github.rinoprogram.audiovisualizer.yml`

手順：

1. `Builds[].versionName` / `Builds[].versionCode` を新バージョンに更新します。
2. `Builds[].commit` を、対象リリースコミットの完全ハッシュに更新します。
3. `CurrentVersion` / `CurrentVersionCode` を新バージョンに更新します。
4. ビルドレシピを変更した場合は、検証用メタデータにも同じ内容を反映します。
5. 検証リポジトリ側でコミットしてpushします。
6. GitHub Actions の `F-Droid CI/CD` ワークフローを手動実行します。
7. 実行結果を確認し、結果を報告します。

検証ワークフローが失敗した場合は、修正を行わず、失敗ステップとログをもとに原因を調査して報告します。

調査時は、少なくとも次を切り分けます。

- 対象コミットの取得可否
- `prebuild`（依存関係の取得とCapacitor同期）
- Gradleビルド
- バージョン名／バージョンコードの照合
- 署名検証
- `Binaries` で指定された上流APKとの照合

## 8. F-Droid側の扱い

- F-Droid側の版検出は非同期処理です。
- 本書の手順では、タグとRelease資産が揃ったことを確認して完了とし、F-Droid側の検出完了まで待機しません。
- 検出状態は、必要に応じてその時点で一度だけ確認し、結果を報告に含めます。

## 9. 完了報告

完了報告には次を含めます。

- リリースコミット
- タグ名
- 更新したファイルの概要
- ライセンス確認の結果
- ローカル検証の結果
- GitHub Release の資産
- 検証リポジトリでのActions実行結果
- 失敗した場合は、失敗ステップと調査した原因
- 未実施の項目と、その理由

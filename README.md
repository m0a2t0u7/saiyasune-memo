# 最安値メモ 1.0.0
Android 8.0 以上。アカウント・通信権限不要。購入記録は SQLite、テーマは SharedPreferences に保存。データはアンインストール時に消えます。
品目カードをタップすると履歴を比較できます。履歴を開くと編集と削除ができます。同名かつ換算可能な単位で最安単価を求め、同率なら直近の購入を代表表示します。枚数は全箱分の合計を入力してください。

## 配布
Actions で未署名 APK をビルドし、テスト成功後に distribution 内のローカル署名済み APK のハッシュ、証明書、版を確認して配布します。署名鍵はリポジトリに含めません。

## ローカルビルド
JDK 17、Android SDK Platform 35、Build Tools 35.0.0、zip が必要です。ANDROID_HOME を SDK の場所に設定します。
```bash
export KS="$PWD/../memo.p12"
export PASS="$(cat ../memo-pass.txt)"
bash build.sh
unset PASS
```

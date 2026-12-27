# プライバシーポリシー — FrostGauge

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** `maanindersinghsidhu@gmail.com`  
**ホストされたポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. オフラインファーストアーキテクチャ
FrostGaugeは、冷媒の圧力・温度（PT）計算、過熱度、過冷却度、およびチャージ診断をすべてデバイス上でローカルに実行します。コアとなるデュアルマニホールドコンソール、PTチャート、Glanceウィジェット、ローカルサービスチケットの利用にあたり、アカウント作成やインターネット接続は必要ありません。

## 2. ローカルに保存されるデータ
サービス記録、機器資産タグ、お好みの単位（`°F / PSIG` または `°C / bar`）、現場の標高、お気に入りの冷媒は、Android RoomおよびDataStore Preferencesを使用してデバイス上にローカル保存されます。

## 3. オプショナルクラウド同期とGoogleサインイン (Pro)
マルチデバイスクラウドバックアップを有効にするために設定画面でGoogleサインインを選択した場合、FrostGaugeはGoogle Credential ManagerおよびFirebase Identity Platform (`tenantId: frostgauge-63lfy`) を通じて認証を行い、ユーザー専用のCloud Firestoreパス（`/users/{uid}/...`）に同期されたサービスチケット、ラック資産、アプリ設定のみを保存します。

## 4. オプショナルAI銘板インタープリター (Pro)
AI銘板インタープリターで明示的に**銘板写真を選択**をタップすると、選択された画像はメーカー、モデル、目標過冷却度、冷媒コード、修理メモを抽出するためだけにFirebase AI Logic (`gemini-2.5-flash`) を介して送信されます。画像が販売されたり広告に使用されることはありません。

## 5. 購入と広告
FrostGaugeは、**サードパーティ広告を一切表示せず**、**広告追跡SDKも一切使用しません**。Proサブスクリプションおよびライフタイム購入は、Google Play Billingを通じてのみ処理されます。

## 6. データの削除
アプリ内でいつでもローカルのチケットや資産を削除するか、アプリのストレージをクリアできます。クラウドに同期されたレコードの削除をリクエストするには、`maanindersinghsidhu@gmail.com` までメールでお問い合わせください。
# Андроид-приложение для open1

Собираем apk в Android Studio, предварительно сделав правки:

* `app/src/main/res/values/strings.xml` название приложения `app_name`
* `app/src/main/AndroidManifest.xml` как будет называться иконка android:label
* `app/src/main/java/net/spiritkind/vorota/MainActivity.java` тут правим `TARGET_URL` и `.setTitle` для диалогового окна при ввода токена (если нужно)

Открываете проект в Android Studio, вносите правки и идете в Generate APK.

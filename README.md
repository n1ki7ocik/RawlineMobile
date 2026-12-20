<div align="center">

<img src="docs/screenshots/icon.png" width="128" alt="Rawline">

# RawlineMobile

**Android-клиент на ядрах sing-box и Xray**

<p>
<a href="https://www.android.com"><img src="https://img.shields.io/badge/Android-24292f?style=flat-square&logo=android&logoColor=3DDC84" alt="Android" height="26"></a>
<a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-24292f?style=flat-square&logo=kotlin&logoColor=7F52FF" alt="Kotlin" height="26"></a>
<a href="https://go.dev"><img src="https://img.shields.io/badge/Go-24292f?style=flat-square&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgNS41IDI0IDEzIj48cGF0aCBmaWxsPSIjMDBBREQ4IiBkPSJNMS44MTEgMTAuMjMxYy0uMDQ3IDAtLjA1OC0uMDIzLS4wMzUtLjA1OWwuMjQ2LS4zMTVjLjAyMy0uMDM1LjA4MS0uMDU4LjEyOC0uMDU4aDQuMTcyYy4wNDYgMCAuMDU4LjAzNS4wMzUuMDdsLS4xOTkuMzAzYy0uMDIzLjAzNi0uMDgyLjA3LS4xMTcuMDd6TS4wNDcgMTEuMzA2Yy0uMDQ3IDAtLjA1OS0uMDIzLS4wMzUtLjA1OGwuMjQ1LS4zMTZjLjAyMy0uMDM1LjA4Mi0uMDU4LjEyOS0uMDU4aDUuMzI4Yy4wNDcgMCAuMDcuMDM1LjA1OC4wN2wtLjA5My4yOGMtLjAxMi4wNDctLjA1OC4wNy0uMTA1LjA3em0yLjgyOCAxLjA3NWMtLjA0NyAwLS4wNTktLjAzNS0uMDM1LS4wN2wuMTYzLS4yOTJjLjAyMy0uMDM1LjA3LS4wNy4xMTctLjA3aDIuMzM3Yy4wNDcgMCAuMDcuMDM1LjA3LjA4MmwtLjAyMy4yOGMwIC4wNDctLjA0Ny4wODItLjA4Mi4wODJ6bTEyLjEyOS0yLjM2Yy0uNzM2LjE4Ny0xLjIzOS4zMjctMS45NjMuNTE0LS4xNzYuMDQ2LS4xODcuMDU4LS4zNC0uMTE3LS4xNzQtLjE5OS0uMzAzLS4zMjctLjU0OC0uNDQ0LS43MzctLjM2Mi0xLjQ1LS4yNTctMi4xMTUuMTc1LS43OTUuNTE0LTEuMjA0IDEuMjc0LTEuMTkyIDIuMjIuMDExLjkzNS42NTQgMS43MDYgMS41NzcgMS44MzUuNzk1LjEwNSAxLjQ2LS4xNzUgMS45ODctLjc3LjEwNS0uMTMuMTk4LS4yNy4zMTUtLjQzNEgxMC40N2MtLjI0NSAwLS4zMDQtLjE1Mi0uMjIyLS4zNS4xNTItLjM2Mi40MzItLjk3LjU5Ni0xLjI3NGEuMzE1LjMxNSAwIDAxLjI5Mi0uMTg3aDQuMjUzYy0uMDIzLjMxNi0uMDIzLjYzMS0uMDcuOTQ3YTQuOTgzIDQuOTgzIDAgMDEtLjk1OCAyLjI5Yy0uODQxIDEuMTEtMS45NCAxLjgtMy4zMyAxLjk4Ni0xLjE0NS4xNTItMi4yMDktLjA3LTMuMTQzLS43Ny0uODY1LS42NTUtMS4zNTYtMS41Mi0xLjQ4NC0yLjU5NS0uMTUyLTEuMjc0LjIyMi0yLjQxOS45OTMtMy40MjQuODMtMS4wODYgMS45MjgtMS43NzYgMy4yNzItMi4wMiAxLjA5OC0uMiAyLjE1LS4wNyAzLjA5Ni41NzEuNjIuNDEgMS4wNjMuOTcgMS4zNTYgMS42NDguMDcuMTA1LjAyMy4xNjQtLjExNy4ybTMuODY4IDYuNDYxYy0xLjA2NC0uMDI0LTIuMDM0LS4zMjgtMi44NTItMS4wMjlhMy42NjUgMy42NjUgMCAwMS0xLjI2Mi0yLjI1NWMtLjIxLTEuMzIuMTUyLTIuNDg5Ljk0Ny0zLjUyOS44NTMtMS4xMjIgMS44ODEtMS43MDYgMy4yNzItMS45NSAxLjE5Mi0uMjEgMi4zMTQtLjA5NSAzLjMzLjU5NS45MjMuNjMgMS40OTYgMS40ODQgMS42NDggMi42MDUuMTk4IDEuNTc4LS4yNTcgMi44NjMtMS4zNDQgMy45NjItLjc3MS43ODMtMS43MTggMS4yNzMtMi44MDUgMS40OTUtLjMxNS4wNi0uNjMuMDctLjkzNC4xMDZ6bTIuNzgtNC43MmMtLjAxMS0uMTUzLS4wMTEtLjI3LS4wMzQtLjM4Ny0uMjEtMS4xNTctMS4yNzQtMS44MS0yLjM4NC0xLjU1NC0xLjA4Ny4yNDUtMS43ODguOTM1LTIuMDQ1IDIuMDMzLS4yMS45MTIuMjM0IDEuODM1IDEuMDc1IDIuMjEuNjQzLjI4IDEuMjg1LjI0NCAxLjkwNS0uMDcuOTIzLS40OCAxLjQyNS0xLjIyOCAxLjQ4NC0yLjIzM3oiLz48L3N2Zz4=&logoSize=auto" alt="Go" height="26"></a>
<a href="https://github.com/SagerNet/sing-box"><img src="https://img.shields.io/badge/sing--box-24292f?style=flat-square&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjI1NSAyNTAgNTE0IDU3NiI+PHBhdGggZD0iTTUxMiwyNjIgNzU0LjUsNDAyIDUxMiw1NDIgMjY5LjUsNDAyWiIgZmlsbD0iIzZmODc5NCIvPjxwYXRoIGQ9Ik0yNjkuNSw0MDIgNTEyLDU0MiA1MTIsODEyIDI2OS41LDY3MloiIGZpbGw9IiM0YTVkNjgiLz48cGF0aCBkPSJNNTEyLDU0MiA3NTQuNSw0MDIgNzU0LjUsNjcyIDUxMiw4MTJaIiBmaWxsPSIjNWI3MDdjIi8+PHBhdGggZD0iTTM5MC43NSw0NzIgNjMzLjI1LDMzMiIgZmlsbD0ibm9uZSIgc3Ryb2tlPSIjMmYzYzQ0IiBzdHJva2Utd2lkdGg9IjQiLz48cGF0aCBkPSJNNTEyLDI2MiA3NTQuNSw0MDIiIGZpbGw9Im5vbmUiIHN0cm9rZT0iIzY2ODA4RCIgc3Ryb2tlLXdpZHRoPSIyLjUiLz48cGF0aCBkPSJNNTEyLDI2MiAyNjkuNSw0MDIiIGZpbGw9Im5vbmUiIHN0cm9rZT0iIzVBNzM3RiIgc3Ryb2tlLXdpZHRoPSIyLjUiLz48cGF0aCBkPSJNNTEyLDU0MiA1MTIsODEyIiBmaWxsPSJub25lIiBzdHJva2U9IiM3YTkxOWQiIHN0cm9rZS13aWR0aD0iMiIvPjxwYXRoIGQ9Ik0zNTYuOCwzNTEuNiAzOTAuNzUsMzMyIDYzMy4yNSw0NzIgNTk5LjMsNDkxLjZaIiBmaWxsPSIjOTlBQUI1Ii8+PHBhdGggZD0iTTM5MC43NSwzMzIgNDI0LjcsMzEyLjQgNjY3LjIsNDUyLjQgNjMzLjI1LDQ3MloiIGZpbGw9IiNFMUU4RUQiLz48cGF0aCBkPSJNNTk5LjMsNDkxLjYgNjMzLjI1LDQ3MiA2MzMuMjUsNTkyIDU5OS4zLDYxMS42WiIgZmlsbD0iIzgyOTZBMSIvPjxwYXRoIGQ9Ik02MzMuMjUsNDcyIDY2Ny4yLDQ1Mi40IDY2Ny4yLDU3Mi40IDYzMy4yNSw1OTJaIiBmaWxsPSIjQ0NENkREIi8+PC9zdmc+" alt="sing-box" height="26"></a>
<a href="https://github.com/XTLS/Xray-core"><img src="https://img.shields.io/badge/Xray-24292f?style=flat-square&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAwIDEwMDAiPjxnIGZpbGw9IiNkZmRmZDYiPjxwb2x5Z29uIHBvaW50cz0iNTMwLDUzMCA5MDAsNTMwIDY1MCw2NTAgNTMwLDEwMDAiLz48cG9seWdvbiBwb2ludHM9IjQ3MCw1MzAgNDcwLDkwMCAzNTAsNjUwIDAsNTMwIi8+PHBvbHlnb24gcG9pbnRzPSI1MzAsNDcwIDUzMCwxMDAgNjUwLDM1MCAxMDAwLDQ3MCIvPjxwb2x5Z29uIHBvaW50cz0iNDcwLDQ3MCAxMDAsNDcwIDM1MCwzNTAgNDcwLDAiLz48L2c+PC9zdmc+" alt="Xray" height="26"></a>
<a href="https://t.me/raw_comm"><img src="https://img.shields.io/badge/Telegram-%40raw__comm-30363d?style=flat-square&logo=telegram&logoColor=26A5E4&labelColor=24292f" alt="Telegram" height="26"></a>
</p>

</div>

Помимо стандартных протоколов sing-box и Xray поддерживает MRTT, qWDTT, CSQTT, WDTT Plus, FreeTurn, olcRTC, OpenFlux, DNSTT, VayDNS, SlipStream, MasterDNS, CottenDNS, Soar, S3 Bypass и обфускацию WireGuard (wg-obfuscator, Phobos, wgobfs) - с подписками, тестом пинга и раздельной маршрутизацией.

<p align="center">
  <img src="docs/screenshots/home-button.png" width="300" alt="Главный экран с кнопкой подключения">
  &nbsp;&nbsp;
  <img src="docs/screenshots/home-switches.png" width="300" alt="Главный экран с переключателями режимов">
</p>

## Скачать

Свежий APK - в [Releases](https://github.com/ttrroyy/RawlineMobile/releases/latest). Нужен Android 7.0 или новее; сборки есть для arm64-v8a, armeabi-v7a и x86_64. Приложение само сообщает о новых версиях.

## Особенности

**Новые протоколы.** MRTT, qWDTT, CSQTT, WDTT Plus, FreeTurn, olcRTC, OpenFlux, DNS-туннели и S3 Bypass запускаются через оригинальные клиенты этих проектов. Работают как обычные профили: с маршрутизацией, цепочками и тестом пинга.

**Привязка аккаунтов VK и MAX.** Звонки для MRTT, qWDTT, CSQTT и WDTT Plus можно создавать автоматически.

**Деплой сервера.** Сервер MRTT, qWDTT, CSQTT, WDTT Plus или FreeTurn можно развернуть на VPS по SSH прямо из приложения, управлять клиентами и сразу получить ссылку или QR-код профиля. Подробнее - в [docs/vk-relay-deployment.md](docs/vk-relay-deployment.md).

## Протоколы

| Тип | Протоколы |
|---|---|
| Стандартные | VLESS, VMess, Trojan, Shadowsocks, ShadowsocksR, SOCKS, HTTP(S), SSH |
| QUIC | Hysteria, Hysteria2, TUIC, MASQUE |
| VPN | WireGuard, AmneziaWG, OpenVPN, OpenConnect, SSTP |
| Другие прокси | ShadowTLS, NaïveProxy, AnyTLS, Mieru, Snell, Juicity, TrustTunnel |
| VK и WebRTC | MRTT, qWDTT, CSQTT, WDTT Plus, FreeTurn, olcRTC, OpenFlux |
| DNS-туннели | DNSTT, VayDNS, SlipStream, MasterDNS (и StormDNS), CottenDNS, Soar |
| Обфускация WireGuard | wg-obfuscator (маскировка STUN и MEDIA под видеозвонок), Phobos (STUN, MEDIA, TLS, режим SOCKS5), wgobfs |
| S3-хранилище | S3 Bypass |

Также поддерживаются пользовательские outbound, полные конфиги sing-box и Xray, цепочки прокси и дополнительные ядра.

## Как добавить профиль

Кнопка «+» на главном экране: из буфера обмена, по QR-коду, из файла, по ссылке на подписку или вручную. Понимает ссылки всех перечисленных протоколов - в том числе `mrtt://`, `freeturn://`, `qwdtt://`, `csqtt://`, `olcrtc://`, `openflux://`, `dnst://`, `slipnet://`, `masterdns://`, `stormdns://`, `cottendns://`, `soar://` и `phobos://`, - а также JSON-конфиги sing-box и Xray (S3 Bypass импортируется из Xray-конфига с outbound `fedarisha`). Обфускатор WireGuard и ключ Phobos задаются и вручную, в редакторе профиля.

## Сборка

APK собирает CI: [`.github/workflows/ci.yml`](.github/workflows/ci.yml), шаги - в [`.github/actions/android-build`](.github/actions/android-build). Нативные клиенты протоколов собираются отдельно ([`carriers.yml`](.github/workflows/carriers.yml)) из закреплённых коммитов оригинальных репозиториев; их архивы и контрольные суммы записаны в [`native-transports.lock.json`](native-transports.lock.json), а `scripts/stage_native_transports.py` скачивает и проверяет их перед сборкой.

## Лицензия

[GPL-3.0](LICENSE). У клиентов сторонних протоколов свои лицензии - они лежат в приложении рядом с бинарниками (`assets/carrier-licenses`).

## Благодарности

- Ядра: [SagerNet/sing-box](https://github.com/SagerNet/sing-box), [XTLS/Xray-core](https://github.com/XTLS/Xray-core), [RawlineCore](https://github.com/ttrroyy/Rawline)
- Основа клиента: [ThroneForAndroid](https://github.com/throneproj/ThroneForAndroid), [NekoBoxForAndroid](https://github.com/MatsuriDayo/NekoBoxForAndroid), [SagerNet](https://github.com/SagerNet/SagerNet)
- VK и WebRTC: [MRTT](https://github.com/ttrroyy/mrtt), [proxy-turn-vk-android](https://github.com/SpaceNeuroX/proxy-turn-vk-android), [amurcanov/csqtt](https://github.com/amurcanov/csqtt), [WDTT Plus](https://github.com/Ivan4537/WDTT-Plus), [free-turn-proxy](https://github.com/hackdiaz-dev/free-turn-proxy), [olcRTC](https://github.com/openlibrecommunity/olcrtc), [OpenFlux](https://github.com/p1neappleXpress/OpenFlux), [openflux-server](https://github.com/wlruscfd/openflux-server)
- DNS-туннели: [dnstt](https://www.bamsoftware.com/software/dnstt/), [VayDNS](https://github.com/net2share/vaydns), [slipstream-rust](https://github.com/Mygod/slipstream-rust), [MasterDnsVPN](https://github.com/masterking32/MasterDnsVPN), [CottenDNS](https://github.com/TaJirax/cottenDNS), [Soar](https://github.com/getlantern/soar), [dnst-url-spec](https://github.com/net2share/dnst-url-spec), [SlipNet](https://github.com/anonvector/SlipNet), [WhiteDNS](https://github.com/WhiteDNS/WhiteDNS-Android)
- S3 Bypass и TrustTunnel: [s3-bypass](https://github.com/SpaceNeuroX/s3-bypass), [Xray-core-fedarisha](https://github.com/Fedarisha/Xray-core-fedarisha), [sing-trusttunnel](https://github.com/xchacha20-poly1305/sing-trusttunnel), [TrustTunnelClient](https://github.com/TrustTunnel/TrustTunnelClient)
- SSTP: [SwiftSSTP](https://github.com/alichdrdzn/swiftsstp)
- Обфускация WireGuard: [wg-obfuscator](https://github.com/ClusterM/wg-obfuscator), [Phobos](https://github.com/Ground-Zerro/Phobos), [xt_wgobfs](https://github.com/infinet/xt_wgobfs), [rs-wgobfs](https://github.com/infinet/rs-wgobfs)
- Прочее: [routeprofiles](https://github.com/throneproj/routeprofiles), [sing-box-dashboard](https://github.com/SagerNet/sing-box-dashboard), [flag-icons](https://github.com/lipis/flag-icons), шрифт [Geologica](https://fonts.google.com/specimen/Geologica)

## Обсуждение и поддержка

[Группа в Telegram](https://t.me/raw_comm)

Понравилось - ставь ⭐ репозиторию: это помогает другим найти проект.

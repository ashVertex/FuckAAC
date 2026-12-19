<div align="center">

  <p align="center">
    <img src="../../art/icon.png" width="128" alt="FuckAAC">
  </p>

  <h1 align="center">FuckAAC</h1>

  <p align="center">
    <strong>Os teus auscultadores, com o codec que escolheres. Sempre.</strong>
    <br />
    <em>Sempre que ligas uns auscultadores Bluetooth, o Android escolhe o codec por ti, e muitas vezes escolhe AAC. O FuckAAC muda-o na hora para o que quiseres: SBC, LDAC, aptX… com um botão e sem abrir mais nada.</em>
  </p>

  <p align="center">
    <a href="#funcionalidades"><b>Funcionalidades</b></a> •
    <a href="#capturas"><b>Capturas</b></a> •
    <a href="#descargar"><b>Transferir</b></a> •
    <a href="#puesta-en-marcha"><b>Começar</b></a> •
    <a href="#idiomas"><b>Idiomas</b></a>
  </p>

  <div align="center">
    <img src="https://img.shields.io/badge/vers%C3%A3o-1.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="versão 1.0" />
    <img src="https://img.shields.io/badge/Android-13%2B-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=android" alt="Android 13+" />
    <img src="https://img.shields.io/badge/Kotlin-sem%20depend%C3%AAncias-FF4A3D?style=for-the-badge&labelColor=0E0E10&logo=kotlin" alt="Kotlin" />
    <a href="../../LICENSE"><img src="https://img.shields.io/badge/licen%C3%A7a-GPL--3.0-FF4A3D?style=for-the-badge&labelColor=0E0E10" alt="licença GPL-3.0" /></a>
  </div>

  <p align="center">
    <a href="../../README.md">Español</a> ·
    <a href="README.en.md">English</a> ·
    <a href="README.fr.md">Français</a> ·
    <a href="README.it.md">Italiano</a> ·
    <a href="README.de.md">Deutsch</a> ·
    <b>Português</b> ·
    <a href="README.ru.md">Русский</a>
  </p>

</div>

<hr />

> [!IMPORTANT]
> **O Android só deixa mudar o codec às apps associadas a cada par de auscultadores.** Da primeira vez que adicionares uns, o Android pede-te para os associar ao FuckAAC: é um passo único por dispositivo e, sem ele, a app não pode fazer nada.

---

O **FuckAAC** faz uma única coisa e fá-la bem. Não é um equalizador nem um painel cheio de opções: é um botão. Liga-se, escolhe-se o codec uma vez e a app trata do resto: atua sozinha sempre que ligas os auscultadores, mesmo fechada.

O FuckAAC nasceu de uma necessidade: encontrar uma alternativa simples e eficaz ao AAC, o codec que o Android escolhe **sempre** por predefinição, mesmo que o mudes nas opções de programador (sempre que o dispositivo Bluetooth se desliga e volta a ligar, regressa ao AAC). Deu-me problemas em todas as colunas e auscultadores Bluetooth que tive: artefactos, compressão elevada nos agudos e um som que acaba por parecer um MP3 de 128 kbps.

É **simples**, porque o essencial cabe num ecrã: um botão grande, uma mensagem clara e, se quiseres mais, definições arrumadas em cartões. Tem um **design moderno**: tema escuro pensado para o telemóvel, tipo de letra Space Grotesk, animações que acompanham cada toque, resposta háptica, painéis que se fecham a deslizar e sete cores de destaque ou uma personalizada. E **faz o que promete**: depois de pedir a mudança, confirma que o codec foi realmente aplicado; se os auscultadores não o aceitarem, volta a SBC e avisa em vez de falhar em silêncio.

Tudo isto **grátis, sem anúncios e para sempre**. O FuckAAC não tem versão paga, não tem rastreadores, não usa bibliotecas de terceiros e não pede acesso à internet.

```
ligas os auscultadores
  └─▶ o Android acorda o FuckAAC ··· mesmo com a app fechada
        └─▶ estão associados? ······· se não, um aviso para os adicionar
              └─▶ codec escolhido ··· o do dispositivo ou o geral
                    ├─▶ aplicado e confirmado ──▶ feito
                    └─▶ não suportado ──────────▶ SBC + aviso
```

---

## 📸 Capturas

<div align="center" id="capturas">

<img src="../../art/screenshots/pt/main.png" alt="Ecrã principal: o botão ligado e «AAC KILLED»" width="32%" />
<img src="../../art/screenshots/pt/settings.png" alt="Definições: os codecs que o telemóvel e os auscultadores suportam; os outros, a cinzento" width="32%" />
<img src="../../art/screenshots/pt/credits.png" alt="Créditos: sem anúncios nem rastreadores, grátis e de código aberto" width="32%" />

</div>

---

## ✨ Funcionalidades

<div align="center" id="funcionalidades">

<table>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>O codec que escolheres</h3>
        <ul>
          <li>SBC, LDAC, aptX, aptX HD, LC3, Opus e Samsung SSC</li>
          <li>Os que o telemóvel ou os auscultadores não suportam ficam a cinzento, com o motivo</li>
          <li>O AAC também está disponível, separado dos restantes</li>
          <li>Se o codec falhar, volta a SBC e avisa-te</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>LDAC à tua medida</h3>
        <ul>
          <li>Automático, Hi-Res, Fidelidade máxima, Equilibrado e Estável</li>
          <li>Personalizado: frequência, bits e qualidade, um a um</li>
          <li>Guarda as tuas combinações como predefinições com nome</li>
          <li>Reordena-as a arrastar e apaga-as a deslizar para a direita</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Cada dispositivo à sua maneira</h3>
        <ul>
          <li>Adiciona todos os teus auscultadores, colunas e amplificadores</li>
          <li>Dá a cada um o seu codec e a sua predefinição LDAC</li>
          <li>Configura-os sem estarem ligados: aplica-se na próxima ligação</li>
          <li>Os que não configurares usam as definições gerais</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Funciona sozinha</h3>
        <ul>
          <li>Atua ao ligar, mesmo com a app fechada</li>
          <li>Sem serviço permanente: o Android acorda-a só quando é preciso</li>
          <li>Avisa-te quando ligas um dispositivo novo (podes desativar)</li>
          <li>Ajuda-te a remover as restrições de bateria</li>
        </ul>
      </div>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Design</h3>
        <ul>
          <li>Um botão grande com animações ao ligar e desligar</li>
          <li>Tema escuro, tipo de letra Space Grotesk e sete cores de destaque ou uma personalizada</li>
          <li>Vibração ajustável de 0 a 100 %</li>
          <li>Painéis que se fecham a deslizar para baixo</li>
        </ul>
      </div>
    </td>
    <td width="50%" valign="top">
      <div align="left">
        <h3>Privacidade e acessibilidade</h3>
        <ul>
          <li>Sem anúncios, sem rastreadores e sem acesso à internet</li>
          <li>Grátis e de código aberto, para sempre</li>
          <li>Em espanhol, inglês, francês, italiano, alemão, português e russo</li>
          <li>Acessível com o TalkBack, também para reordenar e apagar</li>
        </ul>
      </div>
    </td>
  </tr>
</table>

</div>

---

## 📥 Transferir

<div align="center" id="descargar">

<table>
  <thead>
    <tr>
      <th align="center">Android 13 ou superior</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <a href="https://github.com/ashVertex/FuckAAC/releases/latest"><img src="https://img.shields.io/badge/Transferir-APK-FF4A3D?style=for-the-badge&labelColor=0E0E10" height="40" alt="Transferir" /></a>
        <br />
        <sub>Obtém a versão mais recente em Releases. O Android vai pedir que permitas a instalação. Também a podes compilar a partir do código-fonte.</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

> [!NOTE]
> O LDAC, o aptX e os outros dependem do telemóvel e dos auscultadores, não da app. Alguns auscultadores só oferecem LDAC se o ativares primeiro na app do fabricante.

---

## 🚀 Começar

<div id="puesta-en-marcha"></div>

**Requisitos:**

* JDK 17 ou superior.
* Android SDK com a plataforma 36 (por exemplo, o que o Android Studio instala).
* Um telemóvel com Android 13 ou superior e a depuração USB ativada.

```bash
git clone https://github.com/ashVertex/FuckAAC.git
cd FuckAAC

# Compila a app (no Windows: gradlew.bat assembleDebug)
./gradlew assembleDebug

# Instala-a no telemóvel ligado por USB
adb install app/build/outputs/apk/debug/app-debug.apk
```

Se o Gradle não encontrar o SDK, cria um ficheiro `local.properties` com a linha `sdk.dir=` seguida do caminho do teu SDK, ou define a variável `ANDROID_HOME`.

**Da primeira vez:**

1. Abre o FuckAAC e aceita as permissões **Dispositivos próximos** e **Notificações**.
2. Abre as definições (a roda dentada no canto superior direito) e toca em **Adicionar auscultadores**.
3. Escolhe os auscultadores e aceita a associação que o Android propõe.
4. Escolhe o codec. A partir daí, o FuckAAC aplica-o sempre que os ligares.

---

## 🗺️ Estado

| Parte | Estado |
|---|---|
| Mudança de codec ao ligar | ✅ Testado num Samsung Galaxy S25 com CMF Buds Pro 2 |
| Funciona com a app fechada | ✅ Testado |
| Volta a SBC com aviso se o codec falhar | ✅ Testado |
| Predefinições LDAC e predefinições próprias | ✅ Testado |
| Definições por dispositivo | ✅ Testado |
| Tema claro e escuro, cor de destaque personalizada | ✅ Testado |
| Sete idiomas | ✅ Feito |
| APK assinado para transferir | ✅ Publicado: v1.0 |

---

## 🛠️ Arquitetura e desenvolvimento

```
           HeadphonesReceiver                 MainActivity · SettingsActivity
   (o Android acorda-o ao ligar)               o botão e as definições
                    │                                    │
                    └──────────────┬─────────────────────┘
                                   │
                             CodecSwitcher
       confirma a associação, pede o codec e verifica o resultado
                                   │
                  BluetoothA2dp.setCodecConfigPreference
```

O Android não oferece uma API pública para escolher o codec, por isso o FuckAAC usa a das opções de programador do sistema, a que chega por reflexão. O Android só a permite às apps associadas ao dispositivo através do `CompanionDeviceManager`, e é por isso que cada par de auscultadores se adiciona uma vez. O aviso de ligação chega por um recetor declarado no manifesto, sem serviços em segundo plano.

| Área | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| Interface | Vistas do Android, sem AndroidX nem bibliotecas externas |
| Versões | Mínimo Android 13 (API 33), alvo API 36 |
| Compilação | Gradle 9 e Android Gradle Plugin 9 |

| Ficheiro | O que faz |
|---|---|
| `CodecSwitcher.kt` | Lê e muda o codec, e confirma que a mudança foi aplicada |
| `HeadphonesReceiver.kt` | Recebe a ligação dos auscultadores e aplica o codec |
| `Settings.kt` | Definições gerais, por dispositivo e predefinições LDAC |
| `SettingsActivity.kt` | O ecrã de definições |
| `Sheet.kt` · `SwipeList.kt` | Painéis deslizantes e listas que se reordenam e apagam a deslizar |

**Verificação:**

```bash
./gradlew lintDebug
```

---

<div id="idiomas"></div>

## 🌍 Idiomas

| Idioma | README |
|---|---|
| Español | [README.md](../../README.md) |
| English | [README.en.md](README.en.md) |
| Français | [README.fr.md](README.fr.md) |
| Italiano | [README.it.md](README.it.md) |
| Deutsch | [README.de.md](README.de.md) |
| Português | Este documento |
| Русский | [README.ru.md](README.ru.md) |

A app usa o idioma do telemóvel. Também podes escolher outro só para o FuckAAC em **Definições do Android → Aplicações → FuckAAC → Idioma**.

---

## 📄 Licença

O FuckAAC é software livre com licença [GPL-3.0](../../LICENSE). Podes usá-lo, estudá-lo, modificá-lo e partilhá-lo, também dentro de outros projetos, com duas condições:

- Manter o aviso de copyright: `Copyright (C) 2026 ashVertex · https://github.com/ashVertex/FuckAAC`.
- Publicar o código da tua versão com a mesma licença, GPL-3.0.

---

### Agradecimentos

O FuckAAC apoia-se no trabalho destes projetos:

- [Space Grotesk](https://github.com/floriankarsten/space-grotesk), de Florian Karsten, o tipo de letra de toda a app (SIL Open Font License 1.1).
- [Kotlin](https://kotlinlang.org) e a sua biblioteca padrão, da JetBrains (Apache 2.0).
- O [Android Open Source Project](https://source.android.com), da Google (Apache 2.0).
- [Gradle](https://gradle.org) e o Android Gradle Plugin (Apache 2.0).

---

## ⚖️ Aviso legal

- O FuckAAC é um projeto independente e não está afiliado à Google, Sony, Qualcomm, Samsung, Nothing nem Fraunhofer. Android é uma marca da Google LLC; LDAC, da Sony; aptX, da Qualcomm; AAC é um formato desenvolvido, entre outros, pelo Fraunhofer IIS.
- O FuckAAC usa uma função não pública do Android. Uma atualização do sistema pode alterá-la ou bloqueá-la.
- O software é fornecido tal como está, sem garantia.

---

<div align="center">
  <img src="../../art/icon.png" width="64" alt="FuckAAC">
  <br />
  <sub>Feito por <a href="https://github.com/ashVertex">ashVertex</a></sub>
</div>

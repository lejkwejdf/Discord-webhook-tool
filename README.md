# 💜 XPLORE — Discord Webhook Toolkit

**A purple-themed Java Discord webhook utility with an animated terminal interface, customizable embeds, image support, and message delivery controls.**

## ✨ Features

- **Animated ASCII Banner** — Glitch effects, RGB purple gradients, and terminal animations.
- **Message Sender** — Send customized text messages through Discord webhooks.
- **Image Sender** — Send images using embed image URLs.
- **Custom Embeds** — Create rich Discord embeds with:
  - Custom titles and descriptions.
  - Customizable embed colors.
  - Multiple embed fields.
  - Inline field support.
  - Thumbnail and image URLs.
  - Automatic timestamps.
- **Link Sender** — Send clickable links.
- **Custom Identity** — Configure the webhook username and avatar.
- **Delivery Controls** — Configure message count and delay.
- **HTTP Error Handling** — Handles common HTTP errors, timeouts, and rate limits.
- **Cross-Platform** — Supports Windows, Linux, and macOS terminals.

## 📸 Interface

XPLORE features a custom terminal interface with a purple RGB aesthetic, animated ASCII branding, and glitch effects.

## 🚀 Getting Started

### Requirements

- Java 17 or newer.
- Internet connection.
- A Discord webhook  to use.

### 1. Clone the repository

```bash
git clone https://github.com/lejkwejdf/Discord-webhook-tool.git
```

### 2. Enter the directory

```bash
cd XPLORE
```

### 3. Compile

```bash
javac XPLORE.java
```

### 4. Run

```bash
java XPLORE
```

Disable terminal colors and animations:

```bash
java XPLORE --no-color
```

You can also use:

```bash
java XPLORE -n
```

## 📋 Menu Overview

| Option | Feature | Description |
|:---:|---|---|
| 1 | Message | Send a text message |
| 2 | Image | Send an image embed |
| 3 | Embed | Build a customized Discord embed |
| 4 | Settings | Configure webhook and bot identity |
| 5 | Link | Send a clickable link |
| 6 | Exit | Close XPLORE |

## ⚙️ Configuration

On startup, XPLORE requests:

- **Webhook URL:** Your Discord webhook endpoint.
- **Bot Name:** The display name used for webhook messages.
- **Bot Avatar URL:** An optional avatar image URL.

Configuration can be changed through the Settings menu.

## 🎨 Custom Embeds

XPLORE supports customizable Discord embeds.

Available options include:

- Embed title.
- Description.
- Up to 25 fields.
- Inline fields.
- Thumbnail.
- Main image.
- Timestamp.
- Hexadecimal embed color.

Default embed color:

```text
#AA23FF
```

## 🛠️ Built With

- Java
- Java HTTP Client
- Java Time API
- Java Collections Framework
- ANSI Escape Sequences
- Discord Webhook API

No external Java dependencies are required.

## ⚠️ Important Notes

- Use appropriate message counts and delays.
- Discord may reject requests that exceed its API limits.
- Developer is not responsible for any spams

XPLORE is intended for legitimate Webhook management.

### 💜 XPLORE

**Explore. Customize. Connect.**

*Made with Java.*

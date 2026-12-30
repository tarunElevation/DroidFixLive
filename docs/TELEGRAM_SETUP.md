# Telegram setup (private credentials stay outside Git)

The web and Android projects must never contain the Telegram bot token. Deploy the Worker in `worker/` to Cloudflare Workers and add these Worker secrets/variables:

- `BOT_TOKEN` — secret from BotFather
- `WEBHOOK_SECRET` — random long secret used to verify Telegram webhook requests
- `ANNOUNCE_SECRET` — separate random long secret for trusted release announcements
- `CHANNEL_ID` — Telegram channel numeric ID or @public_channel_username
- `ADMIN_CHAT_ID` — private admin Telegram chat ID (optional but recommended)

## Connect the bot

1. Deploy with Wrangler: `cd worker && npx wrangler deploy`.
2. Add secrets with `npx wrangler secret put BOT_TOKEN`, then repeat for `WEBHOOK_SECRET` and `ANNOUNCE_SECRET`.
3. Set non-secret variables `CHANNEL_ID` and `ADMIN_CHAT_ID` in Worker settings.
4. Make the bot an administrator of the channel with permission to post.
5. Start a private chat with your bot and send `/start`, then send `/myid`. Copy the returned Chat ID into the Worker `ADMIN_CHAT_ID` variable. Do not post that ID publicly.\n6. Set the webhook (replace placeholders locally; do not commit the real token or secret):
   `curl -X POST "https://api.telegram.org/bot<TOKEN>/setWebhook" -d "url=https://<worker-subdomain>.workers.dev/telegram/webhook" -d "secret_token=<WEBHOOK_SECRET>"`
7. Set the public bot and channel URLs in `web/config.js` and publish the web app.

## Channel announcements

Trusted automation can call `POST https://<worker-subdomain>.workers.dev/admin/announce` with header `x-admin-secret: <ANNOUNCE_SECRET>` and JSON `{"text":"Release announcement" }`. Never expose the secret in browser code. A future GitHub release workflow should call this endpoint only from GitHub Actions secrets.

## Current scope

The bot provides a small built-in Hindi troubleshooting knowledge base and forwards unmatched text/photo requests to `ADMIN_CHAT_ID`. It is not an AI diagnosis service. Do not send passwords, OTPs, private keys, or personal documents. The bot must be deployed and configured before Telegram links or live replies work.

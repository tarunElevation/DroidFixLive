const json = (data, status = 200) => new Response(JSON.stringify(data), { status, headers: { "content-type": "application/json; charset=utf-8", "access-control-allow-origin": "*", "access-control-allow-methods": "GET,POST,OPTIONS", "access-control-allow-headers": "content-type" } });
async function tg(env, method, body) { const r = await fetch(`https://api.telegram.org/bot${env.BOT_TOKEN}/${method}`, { method:"POST", headers:{"content-type":"application/json"}, body:JSON.stringify(body) }); if (!r.ok) throw new Error("Telegram API request failed"); return r.json(); }
const faq = [
  [/wifi|wi-fi|internet|नेट|इंटरनेट/i, "Internet/Wi-Fi जाँच:\n1) Airplane mode बंद करें। 2) Wi-Fi और mobile data अलग-अलग जाँचें। 3) Router और phone restart करें। 4) VPN/Private DNS जाँचें। 5) SIM data plan और signal देखें।"],
  [/dns/i, "DNS समस्या: Private DNS hostname की spelling जाँचें। परीक्षण के लिए Settings में Private DNS को Automatic करें। फिर connection जाँचें।"],
  [/bootloop|restart|boot loop/i, "Bootloop: पहले charging और हाल में install किए app/update याद करें। Recovery में अनजान विकल्प न चुनें। Factory reset से data मिटता है; पहले backup लें।"],
  [/update|अपडेट/i, "System update: storage, battery, date/time और stable Wi-Fi जाँचें। केवल अपने exact model के लिए निर्माता का official update लें।"],
  [/root|magisk/i, "Root से सुरक्षा, warranty और banking apps प्रभावित हो सकते हैं। केवल exact model/build और आधिकारिक Magisk निर्देश अपनाएँ।"],
  [/bootloader|unlock/i, "Bootloader unlock से सामान्यतः सभी user data मिटते हैं। पहले backup लें और अपने निर्माता की official unlock eligibility जाँचें।"]
];
async function reply(env, chatId, text) { return tg(env,"sendMessage",{chat_id:chatId,text,disable_web_page_preview:true}); }
export default {
 async fetch(request, env) {
  if (request.method === "OPTIONS") return new Response(null,{headers:{"access-control-allow-origin":"*","access-control-allow-methods":"GET,POST,OPTIONS","access-control-allow-headers":"content-type"}});
  const url = new URL(request.url);
  if (url.pathname === "/health") return json({ok:true,service:"Droid Fix Live Telegram Support"});
  if (url.pathname === "/admin/announce" && request.method === "POST") {
   if (!env.ANNOUNCE_SECRET || request.headers.get("x-admin-secret") !== env.ANNOUNCE_SECRET) return json({error:"unauthorized"},401);
   const data=await request.json(); if(!data.text || !env.CHANNEL_ID) return json({error:"text and CHANNEL_ID required"},400);
   await tg(env,"sendMessage",{chat_id:env.CHANNEL_ID,text:String(data.text).slice(0,3900),disable_web_page_preview:true});
   return json({ok:true});
  }
  if (url.pathname === "/telegram/webhook" && request.method === "POST") {
   if (!env.WEBHOOK_SECRET || request.headers.get("x-telegram-bot-api-secret-token") !== env.WEBHOOK_SECRET) return json({error:"unauthorized"},401);
   const update=await request.json(); const msg=update.message; if(!msg?.chat?.id) return json({ok:true});
   const id=msg.chat.id; const body=(msg.text||msg.caption||"").trim();
   if(body.startsWith("/start")) { await reply(env,id,"नमस्ते! मैं Droid Fix Live सहायता Bot हूँ। अपनी समस्या, फोन का model और Android version लिखें। Screenshot भी भेज सकते हैं।\n\n/help से सहायता देखें।"); return json({ok:true}); }
   if(body.startsWith("/help")) { await reply(env,id,"आप मुझसे Wi-Fi, Internet, DNS, Bootloop, Update, Root और Bootloader के बारे में पूछ सकते हैं। सही सहायता के लिए phone model + Android version + पूरा error भेजें। Screenshot भेजना भी ठीक है।\n\nव्यवस्थापक अपना निजी Chat ID जानने के लिए /myid भेजें।"); return json({ok:true}); }
   if(body.startsWith("/myid")) { await reply(env,id,"आपका Telegram Chat ID: "+id+"\\nइसे केवल Cloudflare Worker के ADMIN_CHAT_ID मान में रखें। इसे सार्वजनिक रूप से साझा न करें।"); return json({ok:true}); }
   // Always forward screenshots/attachments for human review, even when their caption contains FAQ words.
   if(msg.photo?.length || msg.document || msg.video || msg.audio) {
    if(env.ADMIN_CHAT_ID) {
     const who=msg.from?.username ? "@"+msg.from.username : "Telegram user";
     await tg(env,"sendMessage",{chat_id:env.ADMIN_CHAT_ID,text:`Droid Fix Live attachment request\\nFrom: ${who}\\nUser ID: ${id}\\nCaption: ${body||"(no caption)"}`.slice(0,3900)});
     if(msg.photo?.length) await tg(env,"sendPhoto",{chat_id:env.ADMIN_CHAT_ID,photo:msg.photo[msg.photo.length-1].file_id,caption:"User diagnostic screenshot"});
     else if(msg.document) await tg(env,"sendDocument",{chat_id:env.ADMIN_CHAT_ID,document:msg.document.file_id,caption:"User attachment"});
     else if(msg.video) await tg(env,"sendVideo",{chat_id:env.ADMIN_CHAT_ID,video:msg.video.file_id,caption:"User video"});
     else if(msg.audio) await tg(env,"sendAudio",{chat_id:env.ADMIN_CHAT_ID,audio:msg.audio.file_id,caption:"User audio"});
     await reply(env,id,"आपका चित्र/दस्तावेज़ व्यवस्थापक को भेज दिया गया है। कृपया फोन का model और Android version भी लिखें।");
    } else await reply(env,id,"चित्र मिल गया है, लेकिन व्यवस्थापक सहायता अभी configure नहीं है। कृपया बाद में फिर प्रयास करें।");
    return json({ok:true});
   }
   const hit=faq.find(([pattern])=>pattern.test(body));
   if(hit) { await reply(env,id,hit[1]+"\n\nयदि समस्या बनी है तो phone model, Android version और पूरा error भेजें।"); return json({ok:true}); }
   if(env.ADMIN_CHAT_ID) {
    const who=msg.from?.username ? "@"+msg.from.username : "Telegram user";
    const summary=`Droid Fix Live support request\nFrom: ${who}\nUser ID: ${id}\nMessage: ${body||"(photo or attachment)"}`;
    await tg(env,"sendMessage",{chat_id:env.ADMIN_CHAT_ID,text:summary.slice(0,3900)});
    if(msg.photo?.length) { const photo=msg.photo[msg.photo.length-1]; await tg(env,"sendPhoto",{chat_id:env.ADMIN_CHAT_ID,photo:photo.file_id,caption:"User diagnostic screenshot"}); }
    await reply(env,id,"आपका प्रश्न सहायता के लिए भेज दिया गया है। कृपया phone model और Android version भी भेजें।");
   } else await reply(env,id,"इस विषय का तैयार उत्तर अभी उपलब्ध नहीं है। कृपया model, Android version और पूरा error भेजें; सहायता व्यवस्था अभी पूरी तरह configure नहीं हुई है।");
   return json({ok:true});
  }
  return json({error:"not found"},404);
 }
};
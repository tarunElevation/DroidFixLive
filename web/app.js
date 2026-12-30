const cfg = window.DROID_FIX_CONFIG || {};
const byId = id => document.getElementById(id);
byId("year").textContent = new Date().getFullYear();

const links = [
  ["channelBtn", cfg.telegramChannelUrl],
  ["botBtn", cfg.telegramBotUrl],
  ["botHero", cfg.telegramBotUrl],
  ["botHelp", cfg.telegramBotUrl],
  ["shotBot", cfg.telegramBotUrl]
];
for (const [id, url] of links) {
  const el = byId(id);
  if (!el) continue;
  if (url) {
    el.href = url;
    el.target = "_blank";
    el.rel = "noopener noreferrer";
  } else {
    el.addEventListener("click", event => {
      event.preventDefault();
      byId("tgStatus").textContent = "Telegram सहायता अभी जोड़ी नहीं गई है। Bot और Channel के सार्वजनिक लिंक जुड़ने के बाद यह सुविधा चालू होगी।";
    });
  }
}
if (cfg.telegramChannelUrl && cfg.telegramBotUrl) {
  byId("tgStatus").textContent = "Channel updates और direct bot support के लिंक तैयार हैं।";
} else {
  byId("tgStatus").textContent = "Telegram सहायता के सार्वजनिक लिंक जोड़ने का काम शेष है।";
}

const knowledge = [
  { keys:["wifi","wi-fi","wireless","वाइफाइ"], answer:"Wi-Fi: Router restart करें, दूसरे device पर जाँचें, network भूलकर फिर जोड़ें और VPN/Private DNS अस्थायी रूप से जाँचें।" },
  { keys:["internet","नेट","इंटरनेट","connected no internet"], answer:"Internet: Airplane mode, signal, data plan और active network जाँचें। Wi-Fi और mobile data अलग-अलग जाँचें, फिर phone और router restart करें।" },
  { keys:["dns","private dns"], answer:"DNS: Private DNS hostname की spelling जाँचें। परीक्षण के लिए Private DNS को Automatic करें और फिर connection जाँचें।" },
  { keys:["bootloop","boot loop","restart loop","stuck logo"], answer:"Bootloop: पहले charging और हाल में किए बदलाव जाँचें। Recovery में अनजान विकल्प न चुनें। Factory reset से data मिटता है; backup के बिना न करें।" },
  { keys:["update","अपडेट","ota","system update"], answer:"Update: खाली storage, battery, date/time और stable Wi-Fi जाँचें। केवल exact model और region के लिए निर्माता का official update लें।" },
  { keys:["crash","app close","force close","ऐप बंद"], answer:"App crash: App update करें, force stop और cache clear करें। Clear data से app की जानकारी मिट सकती है।" },
  { keys:["apn","mobile data","मोबाइल डेटा","sim data"], answer:"Mobile data: SIM plan और signal जाँचें; APN केवल operator के official मान से reset करें।" },
  { keys:["bootloader","unlock","अनलॉक"], answer:"Bootloader: Unlock से प्रायः phone का पूरा user data मिटता है और सुरक्षा/warranty प्रभावित हो सकती है। पहले backup लें और exact model के निर्माता के official निर्देश देखें।" },
  { keys:["root","magisk"], answer:"Root: गलत file या build से phone boot न हो पाने और सुरक्षा घटने का जोखिम है। केवल exact model/build के लिए विश्वसनीय official project निर्देश अपनाएँ।" },
  { keys:["integrity","play integrity","play protect","certification"], answer:"Play Integrity: Play Store certification, system updates, device security और official firmware की स्थिति जाँचें। Integrity spoof या सुरक्षा जाँच bypass करने में सहायता उपलब्ध नहीं है।" },
  { keys:["firmware","flash","rom"], answer:"Firmware: केवल exact model number, region और build के लिए निर्माता की official file लें। Flash करने से data मिट सकता है या device अनुपयोगी हो सकता है; checksum और backup जाँचें।" },
  { keys:["404","not found"], answer:"404: सही URL, internet connection और service availability जाँचें। App या website का पूरा error message सहायता के लिए भेजें।" }
];

function search() {
  const q = byId("q").value.trim().toLowerCase();
  if (!q) {
    byId("answer").textContent = "कृपया समस्या या error लिखें। उदाहरण: Wi-Fi connected no internet, bootloop, APN या Play Integrity.";
    return;
  }
  const terms = q.split(/\\s+/).filter(Boolean);
  const hits = knowledge.filter(item =>
    item.keys.some(key => q.includes(key) || key.split(/\\s+/).some(part => terms.includes(part)))
  );
  byId("answer").textContent = hits.length
    ? [...new Set(hits.map(item => item.answer))].join("\\n\\n")
    : "इस शुरुआती guide में उत्तर नहीं मिला। Phone का exact model, Android version और पूरा error लिखें। Screenshot के साथ Telegram सहायता को भेजने का विकल्प सार्वजनिक Bot लिंक जुड़ने के बाद उपलब्ध होगा।";
}
byId("search").addEventListener("click", search);
byId("q").addEventListener("keydown", event => { if (event.key === "Enter") search(); });

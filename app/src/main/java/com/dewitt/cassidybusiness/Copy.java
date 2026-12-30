package com.dewitt.cassidybusiness;

/**
 * All native app copy, English + Spanish (SCOPE.md section 7: bilingual
 * is a v1 requirement). One consistent form of address in Spanish: tu,
 * matching the website's friendly register. The language preference is
 * persistent state owned by MainActivity; this class just renders it.
 */
final class Copy {
    final boolean es;

    Copy(boolean es) {
        this.es = es;
    }

    private String p(String en, String esText) {
        return es ? esText : en;
    }

    String langToggle() {
        // Label is always the OTHER language's own name, no flags
        // (crew synthesis, bilingual mechanics).
        return es ? "English" : "Español";
    }

    String tagline() {
        return p("DeWitt Digital & Creative Services — printables and done-for-you services, in English and Spanish.",
                 "DeWitt Digital & Creative Services — imprimibles y servicios hechos por nosotros, en inglés y español.");
    }

    // ---- tabs ----
    String tabShop()     { return p("Shop", "Tienda"); }
    String tabServices() { return p("Services", "Servicios"); }
    String tabOrder()    { return p("Order", "Pedir"); }
    String tabChat()     { return p("Chat", "Chat"); }
    String tabAbout()    { return p("About", "Nosotros"); }

    // ---- shop ----
    String shopTitle() {
        return p("Printables & downloads", "Imprimibles y descargas");
    }
    String shopIntro() {
        return p("Planners, trackers and kits that come to you as files — print them at home or use them on your phone. Instant delivery by email, and if something's wrong we fix it or replace it free. The full live catalog, with every cover and price, is one tap away.",
                 "Planificadores, registros y kits que recibes como archivos: imprímelos en casa o úsalos en tu teléfono. Entrega inmediata por correo, y si algo sale mal lo arreglamos o lo reemplazamos gratis. El catálogo completo en vivo, con cada portada y precio, está a un toque.");
    }
    String openLiveShop() {
        return p("Open the live shop", "Abrir la tienda en vivo");
    }
    String seeItLive() {
        return p("See it in the live shop", "Verlo en la tienda en vivo");
    }
    String shopNote() {
        return p("Prices shown here are the shop's listed prices; the live shop always governs at checkout. Checkout is secure through Beacons & Stripe.",
                 "Los precios aquí son los de la tienda; la tienda en vivo siempre manda al pagar. El pago es seguro con Beacons y Stripe.");
    }

    // ---- services ----
    String servicesTitle() {
        return p("Services — we do the work", "Servicios — nosotros hacemos el trabajo");
    }
    String servicesIntro() {
        return p("Not a download: real work, done online and delivered by email. Pick a service, tell us the details, and we confirm the scope with you before any payment.",
                 "No es una descarga: es trabajo real, hecho en línea y entregado por correo. Elige un servicio, cuéntanos los detalles y confirmamos el alcance contigo antes de cualquier pago.");
    }
    String orderThis() {
        return p("Order this", "Pedir este");
    }
    String servicesNote() {
        return p("Listed prices are our standard prices; the live website always governs. Looking for something else? The full menu — 55 services in English and Spanish — is on the website, and new services are born from real requests.",
                 "Los precios son nuestros precios estándar; el sitio web en vivo siempre manda. ¿Buscas otra cosa? El menú completo — 55 servicios en inglés y español — está en el sitio web, y los servicios nuevos nacen de pedidos reales.");
    }
    String openLiveServices() {
        return p("See the full services menu", "Ver el menú completo de servicios");
    }

    // ---- order ----
    String orderTitle() {
        return p("Order / ask for a service", "Pedir / solicitar un servicio");
    }
    String orderIntro() {
        return p("Fill this in and tap “Send by email.” Your email app opens with everything written for you — just press send there. We reply to confirm the details before any payment. Nothing you type here is stored by anyone else; it goes straight to our mailbox.",
                 "Completa esto y toca «Enviar por correo». Tu aplicación de correo se abre con todo escrito — solo pulsa enviar allí. Te respondemos para confirmar los detalles antes de cualquier pago. Nada de lo que escribas aquí lo guarda nadie más; va directo a nuestro buzón.");
    }
    String fieldWhat()    { return p("What do you need?", "¿Qué necesitas?"); }
    String fieldName()    { return p("Your name", "Tu nombre"); }
    String fieldEmail()   { return p("Your email (where we reply and deliver)", "Tu correo (donde respondemos y entregamos)"); }
    String fieldDetails() { return p("Details — what, for whom, deadline, anything that matters", "Detalles: qué, para quién, fecha límite, todo lo importante"); }
    String sendByEmail()  { return p("Send by email", "Enviar por correo"); }
    String saveDraft()    { return p("Save draft on this phone", "Guardar borrador en este teléfono"); }
    String draftSaved()   { return p("Draft saved on this phone.", "Borrador guardado en este teléfono."); }
    String draftsTitle()  { return p("Saved drafts (only on this phone)", "Borradores guardados (solo en este teléfono)"); }
    String deleteDraft()  { return p("Delete", "Borrar"); }
    String loadDraft()    { return p("Load", "Cargar"); }
    String needFields() {
        return p("Add your name, your email and a few details first — then send.",
                 "Agrega tu nombre, tu correo y algunos detalles primero, y luego envía.");
    }
    String noEmailApp() {
        return p("No email app found. Write to us directly: dewitt3089@hotmail.com",
                 "No se encontró una aplicación de correo. Escríbenos directo: dewitt3089@hotmail.com");
    }
    String orderSubjectTag() {
        return es ? "[Pedido ES]" : "[Order EN]";
    }
    String orderBodyIntro() {
        return p("Hello DeWitt Digital & Creative Services,\n\nI'd like to order / ask about:",
                 "Hola DeWitt Digital & Creative Services:\n\nQuiero pedir / preguntar por:");
    }
    String orderBodyName()    { return p("Name", "Nombre"); }
    String orderBodyEmail()   { return p("Reply to", "Responder a"); }
    String orderBodyDetails() { return p("Details", "Detalles"); }
    String orderBodyLang()    { return p("Preferred language: English", "Idioma preferido: español"); }

    // ---- chat / web ----
    String chatTitle() {
        return p("Ask us anything", "Pregúntanos lo que quieras");
    }
    String chatIntro() {
        return p("This is our live website, with the same help chat it carries — ask about a printable, a service, or what fits your situation. Prefer email? That works too, in English or Spanish.",
                 "Este es nuestro sitio web en vivo, con el mismo chat de ayuda: pregunta por un imprimible, un servicio o qué te conviene. ¿Prefieres correo? También funciona, en inglés o español.");
    }
    String emailUs() {
        return p("Email us: dewitt3089@hotmail.com", "Escríbenos: dewitt3089@hotmail.com");
    }
    String offlineTitle() {
        return p("You're offline", "No tienes conexión");
    }
    String offlineBody() {
        return p("The live shop and chat need an internet connection. Everything else in this app — services, prices, the order form, about us — works right here offline. Reconnect and tap retry.",
                 "La tienda en vivo y el chat necesitan conexión a internet. Todo lo demás en esta app — servicios, precios, el formulario de pedido, nosotros — funciona aquí sin conexión. Reconéctate y toca reintentar.");
    }
    String retry() { return p("Retry", "Reintentar"); }
    String back()  { return p("‹ Back", "‹ Volver"); }
    String loading() { return p("Loading…", "Cargando…"); }
    String webError() {
        return p("That page didn't load. Check your connection and tap retry — or email us and we'll help directly.",
                 "Esa página no cargó. Revisa tu conexión y toca reintentar, o escríbenos y te ayudamos directo.");
    }

    // ---- about ----
    String aboutTitle() {
        return p("About DeWitt Digital & Creative Services", "Sobre DeWitt Digital & Creative Services");
    }
    String aboutBody() {
        return p("We're a small bilingual business: DeWitt Printables (planners, trackers and kits in English and Spanish, delivered instantly by email) and done-for-you services — review replies, social content, resumes, translation and more — ordered here and delivered by email.\n\nEvery download is tied to your email: lose your file next week or next year, write to us and we send it again, free, forever. If something's wrong with a download, we fix it or replace it with any other download of your choice. Services: if we haven't started, you can have a refund; if we've delivered and it isn't right, we rework it first.\n\nQuestions in English or Spanish — we answer both.",
                 "Somos un negocio pequeño y bilingüe: DeWitt Printables (planificadores, registros y kits en inglés y español, con entrega inmediata por correo) y servicios hechos por nosotros — respuestas a reseñas, contenido social, currículums, traducción y más — pedidos aquí y entregados por correo.\n\nCada descarga queda ligada a tu correo: si pierdes tu archivo la próxima semana o el próximo año, escríbenos y te lo enviamos otra vez, gratis, para siempre. Si algo sale mal con una descarga, lo arreglamos o lo reemplazamos por cualquier otra descarga que elijas. Servicios: si no hemos empezado, puedes pedir reembolso; si ya entregamos y no está bien, primero lo corregimos.\n\nPreguntas en inglés o español: respondemos en los dos.");
    }
    String contactTitle() { return p("Reach us", "Contáctanos"); }
    String openWebsite()  { return p("Open our website", "Abrir nuestro sitio web"); }
    String privacyTitle() { return p("Privacy, plainly", "Privacidad, en claro"); }
    String privacyBody() {
        return p("This app has no ads, no tracking and no account. Your order form opens your own email app and goes straight to our mailbox — no form company holds your details. Drafts you save stay on your phone only. The live shop and chat are our website inside the app; checkout there is handled by Beacons & Stripe under their terms.",
                 "Esta app no tiene anuncios, ni rastreo, ni cuenta. Tu formulario de pedido abre tu propia aplicación de correo y va directo a nuestro buzón: ninguna empresa de formularios guarda tus datos. Los borradores que guardes quedan solo en tu teléfono. La tienda en vivo y el chat son nuestro sitio web dentro de la app; el pago allí lo manejan Beacons y Stripe bajo sus términos.");
    }
    String versionLine() {
        return p("Cassidy Business v1.0 · DeWitt Digital & Creative Services",
                 "Cassidy Business v1.0 · DeWitt Digital & Creative Services");
    }
}

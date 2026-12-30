package com.dewitt.cassidybusiness;

/**
 * Cached catalog basics for offline browsing (SCOPE.md section 5: the
 * website + Beacons stay the single source of truth; this is a display
 * convenience only, and the live shop governs at checkout).
 *
 * Service prices are the canonical standing prices from SCOPE.md
 * section 4 — do not improvise. Shop highlights mirror the live
 * website's "Most useful first" picks as read Dec 30, 2026.
 */
final class Catalog {

    static final class Item {
        final String nameEn, nameEs, price, blurbEn, blurbEs;

        Item(String nameEn, String nameEs, String price, String blurbEn, String blurbEs) {
            this.nameEn = nameEn;
            this.nameEs = nameEs;
            this.price = price;
            this.blurbEn = blurbEn;
            this.blurbEs = blurbEs;
        }

        String name(boolean es)  { return es ? nameEs : nameEn; }
        String blurb(boolean es) { return es ? blurbEs : blurbEn; }
    }

    static final Item[] SERVICES = {
        new Item("Review Replies — English & Spanish", "Respuestas a reseñas — inglés y español", "$49",
            "Up to 30 new reviews answered in English and Spanish, in your voice, every month.",
            "Hasta 30 reseñas nuevas respondidas en inglés y español, con tu voz, cada mes."),
        new Item("Social Content Pack", "Paquete de contenido social", "$40",
            "Ready-to-post bilingual content for your business pages, written for your customers.",
            "Contenido bilingüe listo para publicar en las páginas de tu negocio, escrito para tus clientes."),
        new Item("Business Hub Page", "Página central de tu negocio", "$35",
            "One clean page that gathers your links, hours, menu and contact buttons in one place.",
            "Una página limpia que reúne tus enlaces, horarios, menú y botones de contacto en un solo lugar."),
        new Item("Resume", "Currículum", "$30",
            "A clean, honest resume written from your real experience — English or Spanish.",
            "Un currículum limpio y honesto, escrito desde tu experiencia real, en inglés o español."),
        new Item("Translation", "Traducción", "$20 / ~500 words",
            "English ⇄ Spanish translation, about 500 words, non-certified. Menus, letters, posts, paperwork.",
            "Traducción inglés ⇄ español, unas 500 palabras, no certificada. Menús, cartas, publicaciones, documentos."),
        new Item("Bilingual Business Retainer", "Retainer bilingüe para tu negocio", "$99/mo",
            "Monthly: 8 bilingual posts, 1 menu or hours update, up to 20 review replies. Prepaid month to month.",
            "Mensual: 8 publicaciones bilingües, 1 actualización de menú u horario, hasta 20 respuestas a reseñas. Prepago mes a mes."),
    };

    static final Item[] SHOP_HIGHLIGHTS = {
        new Item("All-Access Pass — Every Download in the Shop", "Pase All-Access — todas las descargas de la tienda", "$67",
            "Every download in the shop, one pass, instant delivery.",
            "Todas las descargas de la tienda, un solo pase, entrega inmediata."),
        new Item("Debt Payoff Tracker — Snowball Method", "Registro para salir de deudas — método bola de nieve", "$7",
            "Debt list, snowball order, payoff progress and milestones.",
            "Lista de deudas, orden bola de nieve, progreso y metas."),
        new Item("US Citizenship Test Study Kit", "Kit de estudio para el examen de ciudadanía", "$12",
            "Study the civics test with a kit built to be finished.",
            "Estudia para el examen de civismo con un kit hecho para terminarse."),
        new Item("Tight-Budget Household Budget Kit", "Kit de presupuesto del hogar ajustado", "$9",
            "Monthly budget worksheet, bill calendar by payday, minimum-payments map.",
            "Hoja de presupuesto mensual, calendario de pagos por quincena y mapa de pagos mínimos."),
        new Item("Wedding Planning Checklist & Budget Pack", "Lista de planificación de boda y presupuesto", "$12",
            "The whole wedding, checklisted and budgeted, in one pack.",
            "Toda la boda, con lista de tareas y presupuesto, en un solo paquete."),
        new Item("Custom Songs — your names & words in a real song", "Canciones personalizadas — tus nombres y palabras en una canción real", "from $10",
            "Birthdays, weddings, anniversaries, quinceañeras, business jingles — made to order, delivered by email in 1–3 days.",
            "Cumpleaños, bodas, aniversarios, quinceañeras, jingles de negocio: hechos a pedido, entregados por correo en 1–3 días."),
    };

    private Catalog() {}
}

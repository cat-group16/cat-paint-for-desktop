package com.catpaint.catpaint;

import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public class LanguageManager {

    private static final String KEY_LANG = "app_language";
    private static final String KEY_FIRST_RUN = "first_run_completed";
    private static final Preferences prefs = Preferences.userNodeForPackage(MainApp.class);

    private static final Map<String, Map<String, String>> DICT = new HashMap<>();

    static {
        Map<String, String> en = new HashMap<>();
        en.put("welcome_title", "Welcome to Cat Paint Studio! 🐾");
        en.put("welcome_sub", "Choose your language to get started:");
        en.put("btn_continue", "Continue →");
        en.put("menu_sub", "Choose to draw or write 🐾");
        en.put("menu_draw", "🎨  Drawing Studio");
        en.put("menu_write", "📝  Writing Notes");
        en.put("menu_settings", "⚙  Settings");
        en.put("menu_exit", "✕  Exit");
        en.put("back_menu", "← Menu");
        en.put("undo", "↩ Undo");
        en.put("clear", "🗑 Clear");
        en.put("open", "📂 Open");
        en.put("save", "💾 Save");
        en.put("tools", "TOOLS");
        en.put("brush", "🖌 Brush");
        en.put("eraser", "⌫ Eraser");
        en.put("insert", "INSERT");
        en.put("image", "🖼 Image");
        en.put("pdf", "📄 PDF Page");
        en.put("stroke_size", "BRUSH SIZE");
        en.put("thickness", "Size");
        en.put("palette", "COLOR PALETTE");
        en.put("settings_title", "⚙ Settings");
        en.put("lang_label", "🌐 Interface language:");
        en.put("check_update", "↻  Check for updates now");
        en.put("reset_btn", "⚠  Reset application");
        en.put("reset_title", "Reset Application");
        en.put("reset_header", "Restore Cat Paint to factory settings?");
        en.put("reset_content", "Language, preferences, and developer mode will be cleared, returning to initial setup.");
        en.put("open_term", "💻 Open Developer Terminal");
        en.put("term_title", "💻 Developer Terminal");
        en.put("term_welcome", "Type 'help' to see available commands (or 'recovery' for Recovery Mode).");
        en.put("term_prompt", "Enter a command (e.g. help)...");
        en.put("term_run", "Run");
        en.put("term_unknown", "Unknown command:");
        en.put("term_help", "Available commands:\n  help          - Show this list\n  version       - Show current version\n  lang <code>   - Change language (en, it, es, fr, de, pt, ja, ko)\n  xmas <on|off> - Enable or disable Christmas theme\n  draw          - Open Drawing Studio\n  notes         - Open Writing Notes\n  update        - Check GitHub updates\n  recovery      - Enter System Recovery Mode\n  reset         - Reset app to first run\n  clear         - Clear terminal screen");
        en.put("rec_title", "⚠ CAT PAINT STUDIO - SYSTEM RECOVERY TERMINAL");
        en.put("rec_reboot_btn", "↻ Reboot Normal Mode");
        en.put("rec_banner_title", "CAT PAINT STUDIO - RECOVERY & DIAGNOSTIC ENVIRONMENT");
        en.put("rec_reason", "[BOOT REASON]:");
        en.put("rec_reason_cli", "Manual boot via --recovery parameter");
        en.put("rec_reason_f8", "Manual activation via F8 key");
        en.put("rec_reason_term", "Manual boot from Developer Terminal");
        en.put("rec_reason_crash", "Critical startup error:");
        en.put("rec_reason_txt_limit", "Memory protection: .txt limit of 1,000,000 characters reached");
        en.put("rec_banner_sub", "Standard graphical interface is disabled for safety.\nType 'help' for the list of recovery commands.");
        en.put("rec_help", "Available Recovery commands:\n  diag         - Run system, Java, CSS and preferences diagnostics\n  fix-xmas     - Force disable Christmas Mode\n  fix-lang     - Reset default language to English (en)\n  reset-hard   - Perform full factory reset (LanguageManager.resetApp)\n  boot         - Attempt to boot normal graphical interface\n  clear        - Clear terminal screen\n  exit         - Close application");
        en.put("rec_fix_xmas_ok", "[OK] Christmas Mode successfully disabled.");
        en.put("rec_fix_lang_ok", "[OK] Language reset to 'en' (English).");
        en.put("rec_reset_ok", "[OK] Full reset completed. Type 'boot' to start initial setup.");
        en.put("rec_booting", "Attempting to reboot into normal mode...");
        en.put("rec_boot_fail", "[ERROR] Reboot failed:");
        en.put("rec_boot_hint", "Use 'diag' to inspect the issue or 'reset-hard' to restore settings.");
        en.put("rec_unknown", "Unknown command in Recovery Mode:");
        DICT.put("en", en);

        Map<String, String> it = new HashMap<>();
        it.put("welcome_title", "Benvenuto in Cat Paint Studio! 🐾");
        it.put("welcome_sub", "Scegli la tua lingua per iniziare:");
        it.put("btn_continue", "Continua →");
        it.put("menu_sub", "Scegli se dipingere o scrivere 🐾");
        it.put("menu_draw", "🎨  Sezione Disegno");
        it.put("menu_write", "📝  Sezione Scrittura");
        it.put("menu_settings", "⚙  Impostazioni");
        it.put("menu_exit", "✕  Esci");
        it.put("back_menu", "← Menu");
        it.put("undo", "↩ Annulla");
        it.put("clear", "🗑 Pulisci");
        it.put("open", "📂 Apri");
        it.put("save", "💾 Salva");
        it.put("tools", "STRUMENTI");
        it.put("brush", "🖌 Pennello");
        it.put("eraser", "⌫ Gomma");
        it.put("insert", "INSERISCI");
        it.put("image", "🖼 Immagine");
        it.put("pdf", "📄 Pagina PDF");
        it.put("stroke_size", "DIMENSIONE TRATTO");
        it.put("thickness", "Spessore");
        it.put("palette", "TAVOLOZZA COLORI");
        it.put("settings_title", "⚙ Impostazioni");
        it.put("lang_label", "🌐 Lingua interfaccia:");
        it.put("check_update", "↻  Controlla aggiornamenti ora");
        it.put("reset_btn", "⚠  Resetta applicazione");
        it.put("reset_title", "Reset Applicazione");
        it.put("reset_header", "Vuoi ripristinare Cat Paint alle impostazioni di fabbrica?");
        it.put("reset_content", "Verranno azzerate la lingua, le preferenze e la modalità sviluppatore, tornando alla configurazione iniziale.");
        it.put("open_term", "💻 Apri Terminale Sviluppatore");
        it.put("term_title", "💻 Terminale Sviluppatore");
        it.put("term_welcome", "Digita 'help' per i comandi disponibili (oppure 'recovery' per la Recovery Mode).");
        it.put("term_prompt", "Scrivi un comando (es. help)...");
        it.put("term_run", "Esegui");
        it.put("term_unknown", "Comando non riconosciuto:");
        it.put("term_help", "Comandi disponibili:\n  help          - Mostra questo elenco\n  version       - Mostra la versione attuale\n  lang <codice> - Cambia lingua (en, it, es, fr, de, pt, ja, ko)\n  xmas <on|off> - Attiva o disattiva tema Natale\n  draw          - Apri sezione Disegno\n  notes         - Apri sezione Scrittura\n  update        - Controlla aggiornamenti GitHub\n  recovery      - Entra in System Recovery Mode\n  reset         - Ripristina l'app al primo avvio\n  clear         - Pulisce lo schermo del terminale");
        it.put("rec_title", "⚠ CAT PAINT STUDIO - TERMINALE DI RIPRISTINO SISTEMA");
        it.put("rec_reboot_btn", "↻ Riavvia in Modalità Normale");
        it.put("rec_banner_title", "CAT PAINT STUDIO - AMBIENTE DI RECOVERY E DIAGNOSTICA");
        it.put("rec_reason", "[MOTIVO AVVIO]:");
        it.put("rec_reason_cli", "Avvio manuale tramite parametro --recovery");
        it.put("rec_reason_f8", "Attivazione manuale tramite tasto F8");
        it.put("rec_reason_term", "Avvio manuale dal Terminale Sviluppatore");
        it.put("rec_reason_crash", "Errore critico all'avvio:");
        it.put("rec_reason_txt_limit", "Protezione memoria: raggiunto limite di 1.000.000 caratteri nel .txt");
        it.put("rec_banner_sub", "L'interfaccia grafica standard è disattivata per sicurezza.\nDigita 'help' per l'elenco dei comandi di ripristino.");
        it.put("rec_help", "Comandi disponibili in Recovery Mode:\n  diag         - Esegue diagnostica di sistema, Java, CSS e preferenze\n  fix-xmas     - Disattiva forzatamente la modalità Natale (Xmas Mode)\n  fix-lang     - Ripristina la lingua predefinita su Inglese (en)\n  reset-hard   - Esegue il reset completo delle impostazioni (LanguageManager.resetApp)\n  boot         - Tenta l'avvio dell'interfaccia grafica normale\n  clear        - Pulisce lo schermo del terminale\n  exit         - Chiude l'applicazione");
        it.put("rec_fix_xmas_ok", "[OK] Modalità Natale disattivata con successo.");
        it.put("rec_fix_lang_ok", "[OK] Lingua reimpostata su 'en' (English).");
        it.put("rec_reset_ok", "[OK] Reset completo effettuato. Digita 'boot' per avviare il Setup iniziale.");
        it.put("rec_booting", "Tentativo di riavvio in modalità normale...");
        it.put("rec_boot_fail", "[ERRORE] Riavvio fallito:");
        it.put("rec_boot_hint", "Usa 'diag' per controllare il problema o 'reset-hard' per ripristinare le impostazioni.");
        it.put("rec_unknown", "Comando sconosciuto in Recovery Mode:");
        DICT.put("it", it);

        Map<String, String> es = new HashMap<>();
        es.put("welcome_title", "¡Bienvenido a Cat Paint Studio! 🐾");
        es.put("welcome_sub", "Elige tu idioma para comenzar:");
        es.put("btn_continue", "Continuar →");
        es.put("menu_sub", "Elige dibujar o escribir 🐾");
        es.put("menu_draw", "🎨  Sección Dibujo");
        es.put("menu_write", "📝  Sección Escritura");
        es.put("menu_settings", "⚙  Ajustes");
        es.put("menu_exit", "✕  Salir");
        es.put("back_menu", "← Menú");
        es.put("undo", "↩ Deshacer");
        es.put("clear", "🗑 Limpiar");
        es.put("open", "📂 Abrir");
        es.put("save", "💾 Guardar");
        es.put("tools", "HERRAMIENTAS");
        es.put("brush", "🖌 Pincel");
        es.put("eraser", "⌫ Borrador");
        es.put("insert", "INSERTAR");
        es.put("image", "🖼 Imagen");
        es.put("pdf", "📄 Página PDF");
        es.put("stroke_size", "TAMAÑO DE TRAZO");
        es.put("thickness", "Grosor");
        es.put("palette", "PALETA DE COLORES");
        es.put("settings_title", "⚙ Ajustes");
        es.put("lang_label", "🌐 Idioma de la interfaz:");
        es.put("check_update", "↻  Buscar actualizaciones ahora");
        es.put("reset_btn", "⚠  Restablecer aplicación");
        es.put("reset_title", "Restablecer Aplicación");
        es.put("reset_header", "¿Restaurar Cat Paint a los ajustes de fábrica?");
        es.put("reset_content", "Se borrarán el idioma, las preferencias y el modo desarrollador, volviendo a la configuración inicial.");
        es.put("open_term", "💻 Abrir Terminal de Desarrollador");
        es.put("term_title", "💻 Terminal de Desarrollador");
        es.put("term_welcome", "Escribe 'help' para ver los comandos disponibles (o 'recovery' para Modo Recuperación).");
        es.put("term_prompt", "Escribe un comando (ej. help)...");
        es.put("term_run", "Ejecutar");
        es.put("term_unknown", "Comando desconocido:");
        es.put("term_help", "Comandos disponibles:\n  help          - Muestra esta lista\n  version       - Muestra la versión actual\n  lang <código> - Cambia idioma (en, it, es, fr, de, pt, ja, ko)\n  xmas <on|off> - Activa o desactiva tema Navidad\n  draw          - Abrir sección Dibujo\n  notes         - Abrir sección Escritura\n  update        - Buscar actualizaciones en GitHub\n  recovery      - Entrar en Modo Recuperación\n  reset         - Restablecer la app al inicio\n  clear         - Limpia la pantalla del terminal");
        es.put("rec_title", "⚠ CAT PAINT STUDIO - TERMINAL DE RECUPERACIÓN");
        es.put("rec_reboot_btn", "↻ Reiniciar en Modo Normal");
        es.put("rec_banner_title", "CAT PAINT STUDIO - ENTORNO DE RECUPERACIÓN Y DIAGNÓSTICO");
        es.put("rec_reason", "[MOTIVO DE INICIO]:");
        es.put("rec_reason_cli", "Inicio manual mediante parámetro --recovery");
        es.put("rec_reason_f8", "Activación manual mediante tecla F8");
        es.put("rec_reason_term", "Inicio manual desde el Terminal de Desarrollador");
        es.put("rec_reason_crash", "Error crítico al iniciar:");
        es.put("rec_reason_txt_limit", "Protección de memoria: límite de 1.000.000 caracteres alcanzado en .txt");
        es.put("rec_banner_sub", "La interfaz gráfica estándar está desactivada por seguridad.\nEscribe 'help' para ver los comandos de recuperación.");
        es.put("rec_help", "Comandos en Modo Recuperación:\n  diag         - Ejecutar diagnóstico de sistema, Java, CSS y preferencias\n  fix-xmas     - Desactivar forzadamente el modo Navidad\n  fix-lang     - Restablecer idioma predeterminado a Inglés (en)\n  reset-hard   - Restablecer ajustes de fábrica (LanguageManager.resetApp)\n  boot         - Intentar iniciar la interfaz gráfica normal\n  clear        - Limpiar pantalla del terminal\n  exit         - Cerrar la aplicación");
        es.put("rec_fix_xmas_ok", "[OK] Modo Navidad desactivado correctamente.");
        es.put("rec_fix_lang_ok", "[OK] Idioma restablecido a 'en' (English).");
        es.put("rec_reset_ok", "[OK] Restablecimiento completo. Escribe 'boot' para iniciar.");
        es.put("rec_booting", "Intentando reiniciar en modo normal...");
        es.put("rec_boot_fail", "[ERROR] Fallo al reiniciar:");
        es.put("rec_boot_hint", "Usa 'diag' para revisar el problema o 'reset-hard' para restaurar.");
        es.put("rec_unknown", "Comando desconocido en Modo Recuperación:");
        DICT.put("es", es);
        Map<String, String> fr = new HashMap<>();
        fr.put("welcome_title", "Bienvenue dans Cat Paint Studio ! 🐾");
        fr.put("welcome_sub", "Choisissez votre langue pour commencer :");
        fr.put("btn_continue", "Continuer →");
        fr.put("menu_sub", "Choisissez de dessiner ou d'écrire 🐾");
        fr.put("menu_draw", "🎨  Espace Dessin");
        fr.put("menu_write", "📝  Espace Écriture");
        fr.put("menu_settings", "⚙  Paramètres");
        fr.put("menu_exit", "✕  Quitter");
        fr.put("back_menu", "← Menu");
        fr.put("undo", "↩ Annuler");
        fr.put("clear", "🗑 Effacer");
        fr.put("open", "📂 Ouvrir");
        fr.put("save", "💾 Enregistrer");
        fr.put("tools", "OUTILS");
        fr.put("brush", "🖌 Pinceau");
        fr.put("eraser", "⌫ Gomme");
        fr.put("insert", "INSÉRER");
        fr.put("image", "🖼 Image");
        fr.put("pdf", "📄 Page PDF");
        fr.put("stroke_size", "TAILLE DU TRAIT");
        fr.put("thickness", "Épaisseur");
        fr.put("palette", "PALETTE DE COULEURS");
        fr.put("settings_title", "⚙ Paramètres");
        fr.put("lang_label", "🌐 Langue de l'interface :");
        fr.put("check_update", "↻  Vérifier les mises à jour");
        fr.put("reset_btn", "⚠  Réinitialiser l'application");
        fr.put("reset_title", "Réinitialiser l'application");
        fr.put("reset_header", "Restaurer Cat Paint aux paramètres d'usine ?");
        fr.put("reset_content", "La langue, les préférences et le mode développeur seront effacés, revenant à la configuration initiale.");
        fr.put("open_term", "💻 Ouvrir le Terminal Développeur");
        fr.put("term_title", "💻 Terminal Développeur");
        fr.put("term_welcome", "Tapez 'help' pour voir les commandes disponibles (ou 'recovery' pour le mode récupération).");
        fr.put("term_prompt", "Entrez une commande (ex. help)...");
        fr.put("term_run", "Exécuter");
        fr.put("term_unknown", "Commande inconnue :");
        fr.put("term_help", "Commandes disponibles :\n  help          - Affiche cette liste\n  version       - Affiche la version actuelle\n  lang    - Change la langue (en, it, es, fr, de, pt, ja, ko)\n  xmas <on|off> - Active ou désactive le thème Noël\n  draw          - Ouvrir l'espace Dessin\n  notes         - Ouvrir l'espace Écriture\n  update        - Vérifier les mises à jour GitHub\n  recovery      - Entrer en mode récupération\n  reset         - Réinitialiser l'application\n  clear         - Efface l'écran du terminal");
        fr.put("rec_title", "⚠ CAT PAINT STUDIO - TERMINAL DE RÉCUPÉRATION");
        fr.put("rec_reboot_btn", "↻ Redémarrer en Mode Normal");
        fr.put("rec_banner_title", "CAT PAINT STUDIO - ENVIRONNEMENT DE RÉCUPÉRATION ET DIAGNOSTIC");
        fr.put("rec_reason", "[RAISON DU DÉMARRAGE] :");
        fr.put("rec_reason_cli", "Démarrage manuel via le paramètre --recovery");
        fr.put("rec_reason_f8", "Activation manuelle via la touche F8");
        fr.put("rec_reason_term", "Démarrage manuel depuis le Terminal Développeur");
        fr.put("rec_reason_crash", "Erreur critique au démarrage :");
        fr.put("rec_reason_txt_limit", "Protection mémoire : limite de 1 000 000 caractères atteinte dans le .txt");
        fr.put("rec_banner_sub", "L'interface graphique standard est désactivée par sécurité.\nTapez 'help' pour la liste des commandes de récupération.");
        fr.put("rec_help", "Commandes en Mode Récupération :\n  diag         - Lancer le diagnostic système, Java, CSS et préférences\n  fix-xmas     - Désactiver de force le mode Noël\n  fix-lang     - Réinitialiser la langue par défaut sur Anglais (en)\n  reset-hard   - Réinitialisation complète (LanguageManager.resetApp)\n  boot         - Tenter le démarrage de l'interface normale\n  clear        - Effacer l'écran du terminal\n  exit         - Fermer l'application");
        fr.put("rec_fix_xmas_ok", "[OK] Mode Noël désactivé avec succès.");
        fr.put("rec_fix_lang_ok", "[OK] Langue réinitialisée sur 'en' (English).");
        fr.put("rec_reset_ok", "[OK] Réinitialisation complète effectuée. Tapez 'boot' pour démarrer.");
        fr.put("rec_booting", "Tentative de redémarrage en mode normal...");
        fr.put("rec_boot_fail", "[ERREUR] Échec du redémarrage :");
        fr.put("rec_boot_hint", "Utilisez 'diag' pour vérifier le problème ou 'reset-hard' pour restaurer.");
        fr.put("rec_unknown", "Commande inconnue en Mode Récupération :");
        DICT.put("fr", fr);
        ExtraLanguages.load(DICT);
    }
    public static boolean isFirstRun() {
        return !prefs.getBoolean(KEY_FIRST_RUN, false);
    }
    public static void completeFirstRun() {
        prefs.putBoolean(KEY_FIRST_RUN, true);
    }
    public static void resetApp() {
        try {
            prefs.clear();
            prefs.flush();
        } catch (Exception ignored) {
        }
    }
    public static String getLanguage() {
        return prefs.get(KEY_LANG, "en");
    }
    public static void setLanguage(String langCode) {
        prefs.put(KEY_LANG, langCode);
    }
    public static String getLanguageName(String code) {
        switch (code) {
            case "it": return "Italiano";
            case "es": return "Español";
            case "fr": return "Français";
            case "de": return "Deutsch";
            case "pt": return "Português";
            case "ja": return "日本語";
            case "ko": return "한국어";
            default: return "English";
        }
    }
    public static String getLanguageCode(String name) {
        switch (name) {
            case "Italiano": return "it";
            case "Español": return "es";
            case "Français": return "fr";
            case "Deutsch": return "de";
            case "Português": return "pt";
            case "日本語": return "ja";
            case "한국어": return "ko";
            default: return "en";
        }
    }
    public static String t(String key) {
        try {
            String lang = getLanguage();
            Map<String, String> map = DICT.getOrDefault(lang, DICT.get("en"));
            if (map != null && map.containsKey(key)) {
                return map.get(key);
            }
            Map<String, String> fallback = DICT.get("en");
            return fallback != null ? fallback.getOrDefault(key, key) : key;
        } catch (Exception e) {
            Map<String, String> fallback = DICT.get("en");
            return fallback != null ? fallback.getOrDefault(key, key) : key;
        }
    }
}
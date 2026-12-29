import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import en from "./locales/en.json";

// To add a language, create locales/<code>.json and register it here
const resources = {
  en: { translation: en },
};

export const LANGUAGES = Object.keys(resources);

const STORAGE_KEY = "language";

i18n.on("languageChanged", () => {
  document.documentElement.lang = i18n.resolvedLanguage ?? "en";
});

i18n.use(initReactI18next).init({
  resources,
  lng: localStorage.getItem(STORAGE_KEY) ?? navigator.language,
  load: "languageOnly", // "en-US" uses "en"
  fallbackLng: "en",
  interpolation: { escapeValue: false }, // React already escapes values
});

export function saveLanguage(language: string) {
  localStorage.setItem(STORAGE_KEY, language);
  i18n.changeLanguage(language);
}

export default i18n;

import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import en from "./locales/en.json";

// To add a language, create locales/<code>.json and register it here
const resources = {
  en: { translation: en },
};

i18n.use(initReactI18next).init({
  resources,
  lng: navigator.language,
  load: "languageOnly", // "en-US" uses "en"
  fallbackLng: "en",
  interpolation: { escapeValue: false }, // React already escapes values
});

export default i18n;

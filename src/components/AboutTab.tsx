import React from 'react';
import { AppLogo } from './AppLogo';
import {
  Smartphone,
  ShieldCheck,
  GraduationCap,
  Sparkles,
  Phone,
  Mail,
  CheckCircle2,
  FileText,
  Share2,
  Layers,
  Award
} from 'lucide-react';

export const AboutTab: React.FC = () => {
  return (
    <div className="space-y-6 pb-28 max-w-4xl mx-auto animate-fadeIn">

      {/* CARTE A : PROFIL DU CONCEPTEUR */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 shadow-xl border border-slate-200">
        <div className="flex flex-col sm:flex-row items-start sm:items-center gap-5 border-b border-slate-100 pb-6 mb-6">
          <div className="relative">
            <div className="w-20 h-20 sm:w-24 sm:h-24 rounded-2xl bg-gradient-to-tr from-[#0a3d8a] to-blue-600 border-4 border-white shadow-xl flex items-center justify-center text-amber-300 font-black text-2xl sm:text-3xl tracking-wider">
              AK
            </div>
            <div className="absolute -bottom-1 -right-1 w-7 h-7 rounded-full bg-amber-400 border-2 border-white flex items-center justify-center shadow-md">
              <Sparkles className="w-4 h-4 text-slate-950" />
            </div>
          </div>

          <div className="space-y-1">
            <div className="inline-block bg-blue-50 text-[#0a3d8a] border border-blue-200 px-3 py-1 rounded-full text-xs font-black uppercase tracking-wider mb-1">
              Concepteur Officiel
            </div>
            <h2 className="text-xl sm:text-2xl font-black text-slate-950 tracking-tight">
              Arsène KAPEND A KALEND
            </h2>
            <p className="text-xs sm:text-sm font-bold text-[#0a3d8a]">
              Concepteur, Ingénieur Réseaux & Développeur d'Applications Mobiles
            </p>
          </div>
        </div>

        <div className="space-y-5">
          {/* Qualifications & Titres */}
          <div>
            <h3 className="text-xs font-black uppercase tracking-wider text-slate-400 mb-3 flex items-center gap-1.5">
              <GraduationCap className="w-4 h-4 text-[#0a3d8a]" />
              <span>Qualification & Titres Académiques</span>
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <div className="p-3.5 bg-slate-50 border border-slate-200 rounded-2xl">
                <span className="text-[10px] font-black text-[#0a3d8a] uppercase block mb-1">
                  Enseignement Supérieur
                </span>
                <p className="text-xs sm:text-sm font-black text-slate-900 leading-snug">
                  Licence en Réseaux et Télécommunications
                </p>
                <p className="text-xs text-slate-500 font-medium mt-0.5">
                  Université Technologique M'siri 1er de Bunkeya
                </p>
              </div>

              <div className="p-3.5 bg-slate-50 border border-slate-200 rounded-2xl">
                <span className="text-[10px] font-black text-amber-700 uppercase block mb-1">
                  Enseignement Secondaire
                </span>
                <p className="text-xs sm:text-sm font-black text-slate-900 leading-snug">
                  Diplôme d'État en Commercial et Administratif
                </p>
                <p className="text-xs text-slate-500 font-medium mt-0.5">
                  Institut Saint Donatien de Likasi
                </p>
              </div>
            </div>
          </div>

          {/* Message / Engagement */}
          <div className="p-4 bg-gradient-to-r from-blue-50 to-slate-50 border border-blue-200 rounded-2xl">
            <span className="text-[10px] uppercase font-black tracking-wider text-[#0a3d8a] block mb-1">
              Message & Engagement du Développeur :
            </span>
            <p className="text-xs sm:text-sm font-bold text-slate-800 italic leading-relaxed">
              "Application conçue sur-mesure pour répondre aux réalités du marché et faciliter la gestion commerciale et financière des entrepreneurs."
            </p>
          </div>

          {/* Contacts */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
            <a
              href="tel:+243977811446"
              className="p-3 bg-slate-50 hover:bg-slate-100 rounded-2xl border border-slate-200 flex items-center gap-3 transition"
            >
              <div className="w-8 h-8 rounded-xl bg-emerald-100 text-emerald-700 flex items-center justify-center shrink-0">
                <Phone className="w-4 h-4" />
              </div>
              <div>
                <span className="text-[10px] uppercase font-bold text-slate-400 block">Téléphone / WhatsApp</span>
                <span className="text-xs font-black text-slate-900">(+243) 977 811 446</span>
              </div>
            </a>

            <a
              href="mailto:arsenekapendakalend@gmail.com"
              className="p-3 bg-slate-50 hover:bg-slate-100 rounded-2xl border border-slate-200 flex items-center gap-3 transition truncate"
            >
              <div className="w-8 h-8 rounded-xl bg-blue-100 text-[#0a3d8a] flex items-center justify-center shrink-0">
                <Mail className="w-4 h-4" />
              </div>
              <div className="truncate">
                <span className="text-[10px] uppercase font-bold text-slate-400 block">Email Professionnel</span>
                <span className="text-xs font-black text-slate-900 truncate block">arsenekapendakalend@gmail.com</span>
              </div>
            </a>
          </div>
        </div>
      </div>

      {/* CARTE B : FICHE TECHNIQUE DE L'APPLICATION */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 shadow-xl border border-slate-200">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 border-b border-slate-100 pb-5 mb-5">
          <div className="flex items-center gap-3.5">
            <div className="p-2 bg-slate-50 border border-slate-200 rounded-2xl shadow-sm">
              <AppLogo className="w-12 h-12" />
            </div>
            <div>
              <h3 className="text-lg font-black text-slate-950 uppercase tracking-tight">
                Gestion de Stock & Caisse Pro
              </h3>
              <div className="flex items-center gap-2 mt-0.5">
                <span className="bg-[#0a3d8a] text-white text-[11px] font-black px-2.5 py-0.5 rounded-full">
                  Édition Android Native
                </span>
                <span className="text-xs font-bold text-amber-600">
                  Version 1.0.0 (Build Android)
                </span>
              </div>
            </div>
          </div>

          <div className="flex items-center gap-1.5 bg-emerald-50 text-emerald-800 border border-emerald-200 px-3 py-1.5 rounded-xl text-xs font-bold">
            <ShieldCheck className="w-4 h-4 text-emerald-600" />
            <span>100% Offline • Room DB</span>
          </div>
        </div>

        <p className="text-xs sm:text-sm text-slate-700 leading-relaxed font-medium mb-6">
          Solution Android native d'inventaire, de suivi des mouvements de stock et de gestion de caisse bidevise (Franc Congolais FC & Dollar USD $).
        </p>

        <div>
          <h4 className="text-xs font-black uppercase tracking-wider text-slate-400 mb-3 flex items-center gap-1.5">
            <Award className="w-4 h-4 text-[#0a3d8a]" />
            <span>Points Forts du Système</span>
          </h4>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {[
              {
                title: "Fonctionnement 100% Hors-Ligne",
                desc: "Persistance locale intégrale sans besoin de connexion Internet."
              },
              {
                title: "Calculs automatiques bidevises",
                desc: "Conversion en direct FC et Dollar ($) selon le taux du jour modifiable."
              },
              {
                title: "Bilan de clôture de semaine",
                desc: "Calcul précis des ventes, stocks restants et caisse totale."
              },
              {
                title: "Génération de PDF natif",
                desc: "Création instantanée d'un rapport PDF imprimable haute lisibilité."
              },
              {
                title: "Partage direct sur WhatsApp",
                desc: "Envoi immédiat du bilan récapitulatif via Android Intent (ACTION_SEND)."
              },
              {
                title: "Architecture Kotlin Native",
                desc: "Jetpack Compose, Room Database, StateFlow et Material Design 3."
              }
            ].map((pt, idx) => (
              <div key={idx} className="p-3 bg-slate-50 border border-slate-200 rounded-2xl flex items-start gap-2.5">
                <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                <div>
                  <span className="text-xs font-bold text-slate-900 block">{pt.title}</span>
                  <span className="text-[11px] text-slate-500 font-medium">{pt.desc}</span>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Localisation */}
        <div className="mt-6 pt-5 border-t border-slate-100 text-center text-xs text-slate-500 font-semibold">
          Lubumbashi • Kolwezi • Haut-Katanga • République Démocratique du Congo
        </div>
      </div>

    </div>
  );
};

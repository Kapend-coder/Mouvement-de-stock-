import React from 'react';
import {
  PackagePlus,
  Truck,
  Coins,
  DollarSign,
  BarChart3,
  FileText,
  ShieldCheck,
  CheckCircle,
  HelpCircle,
  Smartphone,
  Laptop
} from 'lucide-react';

export const GuideTab: React.FC = () => {
  const steps = [
    {
      num: 1,
      icon: PackagePlus,
      title: '📦 STOCK ENTRÉE',
      badge: 'Premier démarrage',
      color: 'blue',
      text: 'App vierge au début. Dans le champ CODE tapez Ex: 2530, Quantité Ex: 12, Prix Ex: 25000 FC. Date auto.',
      exampleBox: 'Champs guidés : CODE = 2530 | Qté = 12 | Prix = 25 000 FC'
    },
    {
      num: 2,
      icon: Truck,
      title: '🚚 NOUVEL ARRIVAGE EN SEMAINE',
      badge: 'Addition auto',
      color: 'indigo',
      text: "Si même CODE Ex: 2530 revient jeudi, retapez CODE 2530 + Qté 6. L'app additionne : 12+6=18 et garde les 2 dates.",
      exampleBox: 'Historique conservé : 06/10 (12 pcs) + 08/10 (6 pcs) = 18 pcs totales'
    },
    {
      num: 3,
      icon: Coins,
      title: '💰 VENTE JOURNALIÈRE',
      badge: 'Sortie de stock',
      color: 'emerald',
      text: "Choisissez CODE Ex: 2530, Qté vendue Ex: 3. L'app calcule : Reste = 15. Lundi 3, Mardi 3...",
      exampleBox: 'Sécurité : Si stock = 10 et demande = 12, l\'app bloque avec alerte rouge'
    },
    {
      num: 4,
      icon: DollarSign,
      title: '💵 TAUX 2270 FC MODIFIABLE',
      badge: 'Multi-devises',
      color: 'amber',
      text: 'Taux actuel par défaut 1$ = 2270 FC (modifiable en haut). Affichage auto 25.000 FC (∼11,01$) + valeur totale boutique.',
      exampleBox: 'Conversion instantanée : FC / 2270 = USD calculé partout en temps réel'
    },
    {
      num: 5,
      icon: BarChart3,
      title: '📊 CLÔTURE SAMEDI',
      badge: 'Synthèse hebdo',
      color: 'violet',
      text: 'Bouton CLÔTURE affiche pour chaque CODE : début, liste arrivages avec dates, total, vendu, clôture, argent vendu, reste.',
      exampleBox: 'Tableau officiel : Vue détaillée de toute la semaine sans erreur de calcul'
    },
    {
      num: 6,
      icon: FileText,
      title: '📄 PDF PRO WHATSAPP',
      badge: 'Export sans papier',
      color: 'rose',
      text: 'Export PDF premium propre à envoyer sur WhatsApp ou imprimer. Plus de cahier.',
      exampleBox: 'Fichier PDF officiel avec totaux généraux, en-tête Lubumbashi et signature'
    }
  ];

  return (
    <div className="space-y-6 pb-28 max-w-4xl mx-auto">
      {/* Header Banner */}
      <div className="bg-gradient-to-r from-[#0a3d8a] to-blue-900 rounded-2xl p-6 text-white shadow-xl">
        <div className="flex items-center gap-3 mb-2">
          <div className="w-10 h-10 rounded-xl bg-white/10 flex items-center justify-center">
            <HelpCircle className="w-6 h-6 text-amber-400" />
          </div>
          <div>
            <h2 className="text-xl sm:text-2xl font-black tracking-tight">
              COMMENT ÇA MARCHE ?
            </h2>
            <p className="text-xs sm:text-sm text-blue-200">
              Guide professionnel étape par étape pour la gestion de votre boutique
            </p>
          </div>
        </div>
      </div>

      {/* 6 Step Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {steps.map((step) => {
          const Icon = step.icon;

          return (
            <div
              key={step.num}
              className="bg-white rounded-2xl p-5 shadow-md border border-slate-200 hover:shadow-lg hover:border-blue-300 transition flex flex-col justify-between"
            >
              <div>
                {/* Header with Step Number & Badge */}
                <div className="flex items-center justify-between mb-3">
                  <div className="flex items-center gap-2.5">
                    <div className="w-8 h-8 rounded-xl bg-[#0a3d8a] text-white flex items-center justify-center font-black text-sm shadow-sm">
                      {step.num}
                    </div>
                    <h3 className="font-black text-sm text-slate-900 tracking-tight">
                      {step.title}
                    </h3>
                  </div>

                  <span className="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700 border border-slate-200">
                    {step.badge}
                  </span>
                </div>

                {/* Body Text */}
                <p className="text-xs sm:text-sm text-slate-600 leading-relaxed font-medium mb-3">
                  {step.text}
                </p>
              </div>

              {/* Example Box */}
              <div className="bg-slate-50 border border-slate-200 rounded-xl p-2.5 text-[11px] font-mono text-slate-700">
                <span className="font-bold text-[#0a3d8a] font-sans block text-[10px] uppercase tracking-wider mb-0.5">
                  Exemple concret :
                </span>
                {step.exampleBox}
              </div>
            </div>
          );
        })}
      </div>

      {/* Final Note Premium as specified */}
      <div className="bg-amber-50/90 border-2 border-amber-300 rounded-2xl p-5 sm:p-6 shadow-sm">
        <div className="flex items-start gap-3.5">
          <div className="w-9 h-9 rounded-xl bg-amber-500 text-slate-950 flex items-center justify-center shrink-0 font-bold shadow-sm">
            <ShieldCheck className="w-5 h-5 stroke-[2.5]" />
          </div>
          <div className="space-y-1">
            <h4 className="text-sm font-black text-amber-950 uppercase tracking-wide">
              RÈGLE D'OR & CONFORT D'UTILISATION
            </h4>
            <p className="text-xs sm:text-sm text-amber-900 font-semibold leading-relaxed">
              "Tout est modifiable, supprimable. Fonctionne sans internet. Placeholders Ex: ... pour vous guider."
            </p>
            <p className="text-xs text-amber-800 leading-relaxed pt-1">
              Vos données restent stockées directement dans votre mémoire locale (LocalStorage du téléphone ou du PC). Aucune connexion Internet requise, aucun risque de fuite de données.
            </p>
          </div>
        </div>
      </div>

      {/* Device Readiness Box */}
      <div className="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="flex -space-x-2">
            <div className="w-10 h-10 rounded-xl bg-blue-100 text-[#0a3d8a] flex items-center justify-center border-2 border-white">
              <Smartphone className="w-5 h-5" />
            </div>
            <div className="w-10 h-10 rounded-xl bg-amber-100 text-amber-800 flex items-center justify-center border-2 border-white">
              <Laptop className="w-5 h-5" />
            </div>
          </div>
          <div>
            <h5 className="text-xs font-bold text-slate-900">
              Prêt pour compilation APK Android & EXE Windows
            </h5>
            <p className="text-[11px] text-slate-500">
              Interface tactile 56px, PWA installable, Service Worker et support Electron natif.
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <span className="text-[11px] font-extrabold bg-emerald-100 text-emerald-800 px-3 py-1 rounded-full border border-emerald-300">
            ✓ 100% Autonome
          </span>
        </div>
      </div>
    </div>
  );
};

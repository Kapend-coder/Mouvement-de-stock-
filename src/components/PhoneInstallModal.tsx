import React from 'react';
import { Smartphone, Download, CheckCircle2, X, ArrowRight, ShieldCheck, Sparkles } from 'lucide-react';

interface PhoneInstallModalProps {
  deferredPrompt: any;
  onClose: () => void;
}

export const PhoneInstallModal: React.FC<PhoneInstallModalProps> = ({
  deferredPrompt,
  onClose
}) => {
  const [installedSuccess, setInstalledSuccess] = React.useState(false);

  const handleNativeInstall = async () => {
    if (deferredPrompt) {
      try {
        deferredPrompt.prompt();
        const { outcome } = await deferredPrompt.userChoice;
        if (outcome === 'accepted') {
          setInstalledSuccess(true);
        }
      } catch (err) {
        console.log('Install prompt error:', err);
      }
    } else {
      // If browser doesn't expose beforeinstallprompt (already installed or manual trigger needed)
      alert("Sur votre navigateur Android : Appuyez sur les 3 points ⋮ en haut à droite, puis sur 'Installer l'application' ou 'Ajouter à l'écran d'accueil'.");
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="bg-white rounded-3xl max-w-md w-full p-6 sm:p-7 shadow-2xl border border-slate-200 relative overflow-hidden">
        
        {/* Close Button */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-400 hover:text-slate-700 bg-slate-100 hover:bg-slate-200 p-2 rounded-full transition cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        {/* Modal Header */}
        <div className="text-center mb-6">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-[#0a3d8a] to-blue-600 text-white flex items-center justify-center mx-auto mb-3 shadow-lg shadow-blue-900/20">
            <Smartphone className="w-8 h-8 stroke-[2.2]" />
          </div>
          <h3 className="text-xl font-black text-slate-950 tracking-tight">
            Installer sur votre Téléphone
          </h3>
          <p className="text-xs text-slate-500 font-medium mt-1">
            MOUVEMENT DE STOCK BOUTIQUE PRO • Édition Lubumbashi
          </p>
          <div className="inline-flex items-center gap-1.5 mt-2 bg-emerald-50 text-emerald-800 border border-emerald-200 px-3 py-1 rounded-full text-[11px] font-black">
            <ShieldCheck className="w-3.5 h-3.5 text-emerald-600" />
            <span>100% Hors-ligne • Sans connexion requise</span>
          </div>
        </div>

        {installedSuccess ? (
          <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-2xl text-center space-y-2">
            <CheckCircle2 className="w-10 h-10 text-emerald-600 mx-auto" />
            <h4 className="font-black text-sm text-emerald-950">
              Application installée avec succès !
            </h4>
            <p className="text-xs text-emerald-800">
              Retrouvez l'icône Stock Pro directement sur l'écran d'accueil de votre téléphone.
            </p>
            <button
              onClick={onClose}
              className="mt-2 bg-emerald-600 text-white font-bold text-xs px-4 py-2 rounded-xl"
            >
              Fermer
            </button>
          </div>
        ) : (
          <div className="space-y-4">
            
            {/* OPTION 1: INSTALL DIRECTLY */}
            <div className="bg-gradient-to-br from-amber-50 to-orange-50 border-2 border-amber-300 rounded-2xl p-4 shadow-sm hover:border-amber-400 transition">
              <div className="flex items-start justify-between gap-3 mb-2">
                <div className="flex items-center gap-2">
                  <span className="w-6 h-6 rounded-full bg-amber-500 text-slate-950 flex items-center justify-center text-xs font-black">
                    1
                  </span>
                  <h4 className="text-sm font-black text-slate-900">
                    Installation Directe (Recommandé)
                  </h4>
                </div>
                <span className="text-[10px] font-extrabold uppercase bg-amber-200 text-amber-900 px-2 py-0.5 rounded-full">
                  Instant
                </span>
              </div>

              <p className="text-xs text-slate-600 mb-3 leading-relaxed">
                Ajoute l'application directement à vos applications Android sans manipulation de fichier.
              </p>

              <button
                onClick={handleNativeInstall}
                className="w-full bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-600 hover:to-amber-700 active:scale-95 text-slate-950 font-black text-xs py-3 px-4 rounded-xl shadow-md transition flex items-center justify-center gap-2 cursor-pointer"
              >
                <Sparkles className="w-4 h-4" />
                <span>INSTALLER DIRECTEMENT SUR CE TÉLÉPHONE</span>
              </button>
            </div>

            {/* OPTION 2: DOWNLOAD REAL APK FILE */}
            <div className="bg-slate-50 border border-slate-200 rounded-2xl p-4 hover:border-blue-300 transition">
              <div className="flex items-start justify-between gap-3 mb-2">
                <div className="flex items-center gap-2">
                  <span className="w-6 h-6 rounded-full bg-blue-600 text-white flex items-center justify-center text-xs font-black">
                    2
                  </span>
                  <h4 className="text-sm font-black text-slate-900">
                    Télécharger le Fichier APK Officiel
                  </h4>
                </div>
                <span className="text-[10px] font-extrabold uppercase bg-blue-100 text-blue-900 px-2 py-0.5 rounded-full">
                  358 Ko
                </span>
              </div>

              <p className="text-xs text-slate-600 mb-3 leading-relaxed">
                Véritable fichier APK signé (v1, v2, v3), zéro problème d'analyse.
              </p>

              <a
                href="/Stock_Boutique_Pro_Lubumbashi.apk"
                download="Stock_Boutique_Pro_Lubumbashi.apk"
                className="w-full bg-[#0a3d8a] hover:bg-blue-800 active:scale-95 text-white font-bold text-xs py-3 px-4 rounded-xl shadow-md transition flex items-center justify-center gap-2 cursor-pointer text-center block"
              >
                <Download className="w-4 h-4" />
                <span>TÉLÉCHARGER LE FICHIER APK (358 Ko)</span>
              </a>
            </div>

            {/* Android instructions help */}
            <div className="bg-slate-100/80 p-3 rounded-xl border border-slate-200 text-[11px] text-slate-600 leading-relaxed">
              <span className="font-bold text-slate-800 block mb-0.5">
                💡 Astuce navigateur Android :
              </span>
              Si le bouton ne s'affiche pas, appuyez sur les <strong>3 petits points ⋮</strong> en haut de votre navigateur, puis sur <strong>« Installer l'application »</strong>.
            </div>

          </div>
        )}

      </div>
    </div>
  );
};

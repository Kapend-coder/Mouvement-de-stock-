import React, { useState } from 'react';
import { AppLogo } from './AppLogo';
import { Check, Edit2, ShieldCheck, DollarSign, Smartphone } from 'lucide-react';

interface HeaderProps {
  taux: number;
  onTauxChange: (newTaux: number) => void;
  onOpenInstallModal: () => void;
}

export const Header: React.FC<HeaderProps> = ({ taux, onTauxChange, onOpenInstallModal }) => {
  const [isEditingTaux, setIsEditingTaux] = useState(false);
  const [tempTaux, setTempTaux] = useState(taux.toString());

  const handleSaveTaux = () => {
    const val = parseFloat(tempTaux.replace(/\s/g, ''));
    if (!isNaN(val) && val > 0) {
      onTauxChange(val);
      setIsEditingTaux(false);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleSaveTaux();
    } else if (e.key === 'Escape') {
      setTempTaux(taux.toString());
      setIsEditingTaux(false);
    }
  };

  return (
    <header className="sticky top-0 z-30 bg-[#0a3d8a] text-white shadow-md border-b border-blue-900/60">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-2.5 sm:py-3">
        <div className="flex flex-col sm:flex-row items-center justify-between gap-3">
          
          {/* Logo & Titles */}
          <div className="flex items-center gap-3 w-full sm:w-auto justify-between sm:justify-start">
            <div className="flex items-center gap-3">
              <div className="p-1 bg-white rounded-xl shadow-sm flex items-center justify-center">
                <AppLogo className="w-10 h-10" />
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <h1 className="text-base sm:text-lg font-black tracking-tight leading-tight text-white uppercase">
                    MOUVEMENT DE STOCK BOUTIQUE PRO
                  </h1>
                </div>
                <div className="flex items-center gap-2 mt-0.5">
                  <span className="text-xs font-semibold text-amber-400 tracking-wide uppercase">
                    Edition Lubumbashi
                  </span>
                  <span className="inline-block w-1.5 h-1.5 rounded-full bg-emerald-400"></span>
                  <span className="text-[11px] text-blue-200 font-medium hidden sm:inline">
                    100% Offline • APK
                  </span>
                </div>
              </div>
            </div>

            {/* Install Button Mobile */}
            <div className="sm:hidden flex items-center gap-2">
              <button
                onClick={onOpenInstallModal}
                className="flex items-center gap-1.5 bg-amber-500 hover:bg-amber-600 active:scale-95 text-slate-950 font-black px-2.5 py-1.5 rounded-xl text-xs shadow-md cursor-pointer"
              >
                <Smartphone className="w-4 h-4 stroke-[2.5]" />
                <span>Installer</span>
              </button>
            </div>
          </div>

          {/* Right Header Widget: Install Button Desktop + Taux du jour */}
          <div className="w-full sm:w-auto flex items-center justify-between sm:justify-end gap-2.5">
            <button
              onClick={onOpenInstallModal}
              className="hidden sm:flex items-center gap-2 bg-gradient-to-r from-amber-500 to-amber-600 hover:from-amber-600 hover:to-amber-700 active:scale-95 text-slate-950 font-black text-xs px-3.5 py-2 rounded-xl shadow-md transition cursor-pointer"
              title="Installer sur votre téléphone Android"
            >
              <Smartphone className="w-4 h-4 stroke-[2.5]" />
              <span>INSTALLER SUR TÉLÉPHONE</span>
            </button>

            {/* Taux du jour Widget */}
            <div className="flex-1 sm:flex-none flex items-center justify-between sm:justify-end gap-2 bg-[#082f6c] px-3.5 py-1.5 rounded-xl border border-blue-700/60 shadow-inner">
              <div className="flex items-center gap-1.5 text-xs text-blue-200">
                <DollarSign className="w-4 h-4 text-amber-400" />
                <span className="font-bold text-white tracking-wide text-[11px] sm:text-xs">
                  TAUX DU JOUR :
                </span>
                <span className="text-amber-300 font-extrabold text-xs">1$ =</span>
              </div>

              {isEditingTaux ? (
                <div className="flex items-center gap-1.5">
                  <input
                    type="number"
                    value={tempTaux}
                    onChange={(e) => setTempTaux(e.target.value)}
                    onKeyDown={handleKeyDown}
                    autoFocus
                    className="w-20 bg-white text-slate-900 text-xs font-bold px-2 py-1 rounded-md outline-none border border-amber-400 text-center"
                    placeholder="Ex: 2270"
                  />
                  <span className="text-xs text-white font-semibold">FC</span>
                  <button
                    onClick={handleSaveTaux}
                    title="Valider le taux"
                    className="bg-amber-500 hover:bg-amber-600 active:scale-95 text-slate-950 p-1 rounded-md transition"
                  >
                    <Check className="w-3.5 h-3.5 stroke-[3]" />
                  </button>
                </div>
              ) : (
                <div className="flex items-center gap-2">
                  <span className="bg-amber-400/20 text-amber-300 border border-amber-400/40 font-black text-xs sm:text-sm px-2.5 py-0.5 rounded-md tracking-wider">
                    {taux.toLocaleString('fr-FR')} FC
                  </span>
                  <button
                    onClick={() => {
                      setTempTaux(taux.toString());
                      setIsEditingTaux(true);
                    }}
                    className="text-blue-300 hover:text-white bg-blue-800/80 hover:bg-blue-700 p-1.5 rounded-md transition active:scale-95 flex items-center gap-1 text-[11px] font-medium"
                    title="Modifier le taux du jour"
                  >
                    <Edit2 className="w-3 h-3" />
                    <span className="hidden md:inline text-[11px]">Modifier</span>
                  </button>
                </div>
              )}
            </div>
          </div>

        </div>
      </div>
    </header>
  );
};


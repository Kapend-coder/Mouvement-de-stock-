import React from 'react';
import { ActiveTab } from '../types';
import { LayoutDashboard, ShoppingBag, BarChart3, HelpCircle, Info } from 'lucide-react';

interface BottomNavProps {
  activeTab: ActiveTab;
  onTabChange: (tab: ActiveTab) => void;
  stockAlertsCount: number;
}

export const BottomNav: React.FC<BottomNavProps> = ({
  activeTab,
  onTabChange,
  stockAlertsCount
}) => {
  const tabs = [
    {
      id: 'dashboard' as ActiveTab,
      label: 'Tableau de Bord',
      shortLabel: 'Tableau de bord',
      icon: LayoutDashboard,
      badge: stockAlertsCount > 0 ? stockAlertsCount : null
    },
    {
      id: 'entries_sales' as ActiveTab,
      label: 'Entrée Stock',
      shortLabel: 'Entrée Stock',
      icon: ShoppingBag,
      badge: null
    },
    {
      id: 'cloture' as ActiveTab,
      label: 'Clôture Semaine',
      shortLabel: 'Clôture',
      icon: BarChart3,
      badge: null
    },
    {
      id: 'about' as ActiveTab,
      label: 'À Propos',
      shortLabel: 'À Propos',
      icon: Info,
      badge: null
    }
  ];

  return (
    <nav className="fixed bottom-0 left-0 right-0 z-40 bg-white/95 backdrop-blur-md border-t border-slate-200 shadow-2xl py-1 px-2 no-print safe-area-pb">
      <div className="max-w-2xl mx-auto flex items-center justify-between">
        {tabs.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;

          return (
            <button
              key={tab.id}
              onClick={() => onTabChange(tab.id)}
              className={`relative flex flex-col items-center justify-center flex-1 py-1.5 px-1 rounded-xl transition-all duration-200 cursor-pointer ${
                isActive
                  ? 'text-[#0a3d8a] font-bold'
                  : 'text-slate-500 hover:text-slate-800 font-medium'
              }`}
              style={{ minHeight: '54px' }}
            >
              {/* Active top pill indicator */}
              {isActive && (
                <span className="absolute top-0.5 w-6 h-1 bg-amber-500 rounded-full"></span>
              )}

              <div className="relative mt-1">
                <Icon
                  className={`w-5 h-5 transition-transform duration-200 ${
                    isActive ? 'scale-115 stroke-[2.4]' : 'scale-100'
                  }`}
                />

                {tab.badge !== null && (
                  <span className="absolute -top-1.5 -right-2 bg-red-600 text-white text-[9px] font-black w-4 h-4 rounded-full flex items-center justify-center shadow-sm">
                    {tab.badge}
                  </span>
                )}
              </div>

              <span
                className={`text-[10px] sm:text-[11px] mt-1 tracking-tight truncate max-w-full leading-none ${
                  isActive ? 'text-[#0a3d8a] font-bold' : 'text-slate-500'
                }`}
              >
                <span className="hidden sm:inline">{tab.label}</span>
                <span className="sm:hidden">{tab.shortLabel}</span>
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
};

import React from 'react';

interface AppLogoProps {
  className?: string;
  size?: number;
}

export const AppLogo: React.FC<AppLogoProps> = ({ className = 'w-10 h-10', size }) => {
  const dimensionProps = size ? { width: size, height: size } : {};

  return (
    <svg
      viewBox="0 0 512 512"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      {...dimensionProps}
    >
      {/* Background container with rounded corners */}
      <rect width="512" height="512" rx="128" fill="#ffffff" />
      
      {/* Bag Handle */}
      <path
        d="M192 144 C192 96, 320 96, 320 144"
        stroke="#0a3d8a"
        strokeWidth="28"
        strokeLinecap="round"
        fill="none"
      />
      
      {/* Bag Outline */}
      <path
        d="M162 160 L350 160 C374 160, 400 180, 408 220 L430 380 C436 414, 412 438, 376 438 L136 438 C100 438, 76 414, 82 380 L104 220 C112 180, 138 160, 162 160 Z"
        stroke="#0a3d8a"
        strokeWidth="28"
        strokeLinejoin="round"
        fill="#ffffff"
      />
      
      {/* Left Blue Bar */}
      <rect x="160" y="196" width="38" height="190" rx="3" fill="#0a3d8a" />
      
      {/* Middle-Left Orange Chart Bar with sloped top */}
      <polygon points="214,386 250,386 250,312 214,276" fill="#f59e0b" />
      
      {/* Middle-Right Orange Chart Bar (higher peak) */}
      <polygon points="262,386 298,386 298,240 262,274" fill="#f59e0b" />
      
      {/* Right Blue Bar */}
      <rect x="312" y="196" width="38" height="190" rx="3" fill="#0a3d8a" />
    </svg>
  );
};

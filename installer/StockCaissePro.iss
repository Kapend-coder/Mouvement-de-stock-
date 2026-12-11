#ifndef AppVersion
  #define AppVersion "1.0.1"
#endif

[Setup]
AppId={{8A4EE217-AF8F-4BDB-A078-973708108B3E}
AppName=Stock & Caisse Pro
AppVersion={#AppVersion}
AppPublisher=Arsene KAPEND A KALEND
AppVerName=Stock & Caisse Pro v{#AppVersion}
DefaultDirName={localappdata}\StockCaissePro
DefaultGroupName=Stock & Caisse Pro
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
OutputDir=..\dist-win
OutputBaseFilename=StockCaissePro_Windows_v{#AppVersion}
SetupIconFile=..\composeApp\src\desktopMain\resources\app_icon.ico
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible

[Languages]
Name: "french"; MessagesFile: "compiler:Languages\French.isl"

[Tasks]
Name: "desktopicon"; Description: "Creer un raccourci sur le Bureau"; GroupDescription: "Raccourcis :"; Flags: unchecked

[Files]
Source: "..\composeApp\build\compose\binaries\main-release\app\StockCaissePro\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\Stock & Caisse Pro"; Filename: "{app}\StockCaissePro.exe"
Name: "{autodesktop}\Stock & Caisse Pro"; Filename: "{app}\StockCaissePro.exe"; Tasks: desktopicon

[Run]
Filename: "{app}\StockCaissePro.exe"; Description: "Lancer Stock & Caisse Pro"; Flags: nowait postinstall skipifsilent

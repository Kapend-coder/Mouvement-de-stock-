/**
 * MOUVEMENT DE STOCK BOUTIQUE PRO - Edition Lubumbashi
 * Electron Main Process for Windows (.exe) & Desktop
 * Conçu par KAPEND A KALEND Arsène
 */

const { app, BrowserWindow, Menu } = require('electron');
const path = require('path');

function createWindow() {
  const mainWindow = new BrowserWindow({
    width: 1200,
    height: 820,
    minWidth: 400,
    minHeight: 600,
    title: 'MOUVEMENT DE STOCK BOUTIQUE PRO - Edition Lubumbashi',
    icon: path.join(__dirname, 'public/icon.svg'),
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      enableRemoteModule: false
    },
    backgroundColor: '#0a3d8a'
  });

  // Remove default menu for clean native app look
  Menu.setApplicationMenu(null);

  // In production load the built index.html
  if (process.env.NODE_ENV === 'development') {
    mainWindow.loadURL('http://localhost:3000');
  } else {
    mainWindow.loadFile(path.join(__dirname, 'dist', 'index.html'));
  }
}

app.whenReady().then(() => {
  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') {
    app.quit();
  }
});

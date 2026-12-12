const { contextBridge } = require('electron');
contextBridge.exposeInMainWorld('zunoDesktop', Object.freeze({
  platform: process.platform,
  version: '1.0.0'
}));

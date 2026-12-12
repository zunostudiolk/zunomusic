const {app,BrowserWindow,shell,ipcMain}=require('electron');
const path=require('path');
const http=require('http');
const crypto=require('crypto');
const CLIENT_ID='4a7a837eff1d4277bfef014efa3491b6';
const REDIRECT='http://127.0.0.1:8000/callback';
let mainWindow, accessToken=null, refreshToken=null;
function b64url(b){return b.toString('base64').replace(/=/g,'').replace(/\+/g,'-').replace(/\//g,'_')}
function createWindow(){mainWindow=new BrowserWindow({width:1536,height:900,minWidth:1050,minHeight:680,title:'Zuno Music',icon:path.join(__dirname,'..','assets','zuno-icon.ico'),backgroundColor:'#120d09',autoHideMenuBar:true,show:false,titleBarStyle:'hidden',titleBarOverlay:{color:'#17110d',symbolColor:'#eee7df',height:48},webPreferences:{preload:path.join(__dirname,'preload.js'),contextIsolation:true,nodeIntegration:false,sandbox:true}});mainWindow.loadFile(path.join(__dirname,'index.html'));mainWindow.once('ready-to-show',()=>mainWindow.show());mainWindow.webContents.setWindowOpenHandler(({url})=>{if(url.startsWith('https://'))shell.openExternal(url);return{action:'deny'}});mainWindow.on('closed',()=>mainWindow=null)}
ipcMain.handle('spotify:connect',async()=>{const verifier=b64url(crypto.randomBytes(32));const challenge=b64url(crypto.createHash('sha256').update(verifier).digest());return new Promise((resolve,reject)=>{const server=http.createServer(async(req,res)=>{const u=new URL(req.url,'http://127.0.0.1:8000');if(u.pathname!='/callback'){res.end('Zuno Music');return}server.close();if(u.searchParams.get('error')){res.end('Spotify connection cancelled. You can close this tab.');reject(new Error(u.searchParams.get('error')));return}try{const code=u.searchParams.get('code');const body=new URLSearchParams({client_id:CLIENT_ID,grant_type:'authorization_code',code,redirect_uri:REDIRECT,code_verifier:verifier});const response=await fetch('https://accounts.spotify.com/api/token',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body});const data=await response.json();if(!response.ok)throw new Error(data.error_description||'Token exchange failed');accessToken=data.access_token;refreshToken=data.refresh_token||null;res.end('<h2>Zuno Music connected</h2><p>You can return to Zuno Music.</p>');resolve({connected:true});}catch(e){res.end('Could not connect. Return to Zuno Music.');reject(e)}});server.on('error',reject);server.listen(8000,'127.0.0.1',()=>{const q=new URLSearchParams({client_id:CLIENT_ID,response_type:'code',redirect_uri:REDIRECT,code_challenge_method:'S256',code_challenge:challenge,scope:'user-read-private user-read-email user-library-read playlist-read-private playlist-read-collaborative user-top-read user-read-recently-played'});shell.openExternal('https://accounts.spotify.com/authorize?'+q.toString())});setTimeout(()=>{try{server.close()}catch{};reject(new Error('Spotify login timed out'))},180000).unref()})});
ipcMain.handle('spotify:search',async(_,query)=>{if(!accessToken)throw new Error('Connect Spotify first');const r=await fetch('https://api.spotify.com/v1/search?'+new URLSearchParams({q:query,type:'track,artist,album',limit:'10'}),{headers:{Authorization:'Bearer '+accessToken}});if(!r.ok)throw new Error('Spotify search failed: '+r.status);return r.json()});
ipcMain.handle('spotify:status',()=>({connected:!!accessToken}));

const {autoUpdater}=require('electron-updater');
let updateState={status:'idle',version:null,releaseNotes:'',percent:0,transferred:0,total:0};
function sendUpdate(){if(mainWindow&&!mainWindow.isDestroyed())mainWindow.webContents.send('updates:status',updateState)}
autoUpdater.autoDownload=false;
autoUpdater.autoInstallOnAppQuit=false;
autoUpdater.allowPrerelease=false;
autoUpdater.on('checking-for-update',()=>{updateState={...updateState,status:'checking'};sendUpdate()});
autoUpdater.on('update-available',info=>{updateState={status:'available',version:info.version,releaseNotes:typeof info.releaseNotes==='string'?info.releaseNotes:(info.releaseNotes||[]).map(x=>x.note||'').join('\n'),percent:0,transferred:0,total:0};sendUpdate()});
autoUpdater.on('update-not-available',info=>{updateState={status:'current',version:info.version,percent:0,transferred:0,total:0};sendUpdate()});
autoUpdater.on('download-progress',p=>{updateState={...updateState,status:'downloading',percent:Math.round(p.percent||0),transferred:p.transferred||0,total:p.total||0,bytesPerSecond:p.bytesPerSecond||0};sendUpdate()});
autoUpdater.on('update-downloaded',info=>{updateState={...updateState,status:'downloaded',version:info.version,releaseNotes:typeof info.releaseNotes==='string'?info.releaseNotes:(info.releaseNotes||[]).map(x=>x.note||'').join('\n'),percent:100,transferred:updateState.total,total:updateState.total};sendUpdate()});
autoUpdater.on('error',err=>{updateState={...updateState,status:'error',error:err.message};sendUpdate()});
ipcMain.handle('updates:check',async()=>{if(!app.isPackaged)return {status:'dev-mode'};await autoUpdater.checkForUpdates();return updateState});
ipcMain.handle('updates:download',async()=>{if(updateState.status!=='available')return updateState;await autoUpdater.downloadUpdate();return updateState});
ipcMain.handle('updates:install',()=>{if(updateState.status==='downloaded')autoUpdater.quitAndInstall(true,true);return true});
ipcMain.handle('updates:state',()=>updateState);

app.whenReady().then(()=>{app.setAppUserModelId('lk.zunostudio.zunomusic');createWindow();app.on('activate',()=>{if(BrowserWindow.getAllWindows().length===0)createWindow()})});
app.on('window-all-closed',()=>{if(process.platform!=='darwin')app.quit()});
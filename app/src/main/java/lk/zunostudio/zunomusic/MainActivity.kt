package lk.zunostudio.zunomusic

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private val Ink = Color(0xFF100D18)
private val Panel = Color(0xFF1C1726)
private val Panel2 = Color(0xFF282033)
private val Accent = Color(0xFFFF9B45)
private val Muted = Color(0xFFAAA2B5)
private val White = Color(0xFFF8F5FC)
data class Song(val id:String,val uri:String,val title:String,val artist:String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ZunoApp(this) }
    }
}

@Composable
private fun ZunoApp(context:Context) {
    val prefs = remember { context.getSharedPreferences("zuno_android", Context.MODE_PRIVATE) }
    var songs by remember { mutableStateOf(readSongs(prefs)) }
    var liked by remember { mutableStateOf(prefs.getStringSet("liked", emptySet())?.toSet() ?: emptySet()) }
    var history by remember { mutableStateOf(prefs.getString("history", "")!!.split("|").filter { it.isNotBlank() }) }
    var playlists by remember { mutableStateOf<List<String>>(prefs.getStringSet("playlists", emptySet<String>())?.toList()?.sorted() ?: emptyList<String>()) }
    var page by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var splash by remember { mutableStateOf(true) }
    var current by remember { mutableStateOf<Song?>(null) }
    var playing by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylist by remember { mutableStateOf("") }
    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(player) {
        val listener = object:Player.Listener {
            override fun onIsPlayingChanged(isPlaying:Boolean) { playing = isPlaying }
            override fun onMediaItemTransition(mediaItem:MediaItem?, reason:Int) {
                val uri = mediaItem?.localConfiguration?.uri?.toString()
                current = songs.firstOrNull { it.uri == uri }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener); player.release() }
    }
    LaunchedEffect(Unit) { delay(5000); splash = false }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val added = uris.map { uri ->
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val name = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                    if (it.moveToFirst()) it.getString(0) else null
                }
            }.getOrNull()?.substringBeforeLast('.') ?: "Unknown track"
            Song(uri.toString(), uri.toString(), name, "Local audio")
        }
        songs = (songs + added).distinctBy { it.uri }
        writeSongs(prefs, songs)
        page = "Library"
    }

    MaterialTheme(colorScheme = darkColorScheme(primary=Accent, onPrimary=Ink, background=Ink, surface=Panel,
        onBackground=White, onSurface=White, secondary=Color(0xFFB58BFF))) {
        if (splash) {
            Box(Modifier.fillMaxSize().background(Ink), contentAlignment=Alignment.Center) { Logo(136) }
        } else {
            Scaffold(containerColor=Ink, bottomBar={
                Column {
                    current?.let { song -> MiniPlayer(song, playing,
                        { if(player.isPlaying) player.pause() else player.play() },
                        { if(player.hasNextMediaItem()) player.seekToNextMediaItem() }) }
                    NavigationBar(containerColor=Panel) {
                        val tabs = listOf("Home","Search","Library","Liked","Playlists","History","Settings")
                        val icons = listOf(Icons.Default.Home,Icons.Default.Search,Icons.Default.LibraryMusic,Icons.Default.Favorite,
                            Icons.Default.QueueMusic,Icons.Default.History,Icons.Default.Settings)
                        tabs.forEachIndexed { i, tab ->
                            NavigationBarItem(selected=page==tab, onClick={page=tab},
                                icon={Icon(icons[i], contentDescription=tab)},
                                label={Text(tab,fontSize=9.sp,maxLines=1)},
                                colors=NavigationBarItemDefaults.colors(selectedIconColor=Accent,selectedTextColor=Accent,
                                    unselectedIconColor=Muted,unselectedTextColor=Muted,indicatorColor=Panel2))
                        }
                    }
                }
            }) { inset ->
                Column(Modifier.fillMaxSize().padding(inset)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
                        Logo(34); Spacer(Modifier.width(10.dp)); Text("zuno",fontSize=25.sp,fontWeight=FontWeight.Bold,color=White)
                        Spacer(Modifier.weight(1f)); Text("2.4.6",color=Muted,fontSize=11.sp)
                    }
                    when(page) {
                        "Home" -> Home(songs,history,liked.size,{page=it},{picker.launch(arrayOf("audio/*"))})
                        "Search" -> {
                            Heading("Search","Find music in your library")
                            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth().padding(horizontal=18.dp),
                                placeholder={Text("Song or artist")},leadingIcon={Icon(Icons.Default.Search,null)},
                                singleLine=true,shape=RoundedCornerShape(15.dp),colors=fieldColors())
                            TrackList(songs.filter { it.title.contains(query,true) || it.artist.contains(query,true) },liked,
                                {id -> liked=flip(liked,id);prefs.edit().putStringSet("liked",liked).apply()},
                                { play(it,songs,player,{current=it},{history=listOf(it.id)+history.filterNot{x->x==it.id};prefs.edit().putString("history",history.joinToString("|")).apply()}) })
                        }
                        "Library" -> {
                            Heading("Your library",songs.size.toString()+" tracks on this device")
                            Action("＋  Add music files"){picker.launch(arrayOf("audio/*"))}
                            if(songs.isEmpty()) Empty("Your library is empty","Import audio files stored on this device.")
                            TrackList(songs,liked,{id->liked=flip(liked,id);prefs.edit().putStringSet("liked",liked).apply()},
                                {play(it,songs,player,{current=it},{history=listOf(it.id)+history.filterNot{x->x==it.id};prefs.edit().putString("history",history.joinToString("|")).apply()})})
                        }
                        "Liked" -> {
                            Heading("Liked songs","Your favourite tracks")
                            val list=songs.filter{liked.contains(it.id)}
                            if(list.isEmpty()) Empty("No liked songs yet","Tap the heart beside a track to save it here.")
                            TrackList(list,liked,{id->liked=flip(liked,id);prefs.edit().putStringSet("liked",liked).apply()},
                                {play(it,list,player,{current=it},{})})
                        }
                        "Playlists" -> {
                            Heading("Playlists","Your personal collections")
                            Action("＋  Create playlist"){showPlaylistDialog=true}
                            if(playlists.isEmpty()) Empty("No playlists yet","Create a playlist to organise your music.")
                            playlists.forEach { name -> Surface(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=5.dp),
                                color=Panel,shape=RoundedCornerShape(15.dp)) {
                                Row(Modifier.padding(17.dp),verticalAlignment=Alignment.CenterVertically) {
                                    Icon(Icons.Default.QueueMusic,null,tint=Accent);Spacer(Modifier.width(12.dp));Text(name,color=White,fontWeight=FontWeight.SemiBold)
                                }
                            } }
                        }
                        "History" -> {
                            Heading("Recently played","Your listening history")
                            val list=history.mapNotNull{id->songs.find{it.id==id}}
                            if(list.isEmpty()) Empty("Nothing played yet","Your recently played tracks will appear here.")
                            TrackList(list,liked,{id->liked=flip(liked,id);prefs.edit().putStringSet("liked",liked).apply()},
                                {play(it,list,player,{current=it},{})})
                        }
                        "Settings" -> {
                            Heading("Settings","Zuno Music for Android")
                            Setting("Account","No account required. Sign-up is disabled.")
                            Setting("Music library","Imported audio files stay on this device. Zuno does not include music.")
                            Setting("Version","Zuno Music Android · 2.4.6")
                            Setting("Spotify","Spotify catalogue connection will be added after API configuration.")
                        }
                    }
                }
            }
        }
    }
    if(showPlaylistDialog) AlertDialog(onDismissRequest={showPlaylistDialog=false},
        title={Text("Create playlist")},text={OutlinedTextField(newPlaylist,{newPlaylist=it},label={Text("Playlist name")},singleLine=true)},
        confirmButton={TextButton(onClick={
            val name=newPlaylist.trim()
            if(name.isNotEmpty()){playlists=(playlists+name).distinct();prefs.edit().putStringSet("playlists",playlists.toSet()).apply()}
            newPlaylist="";showPlaylistDialog=false
        }){Text("Create",color=Accent)}},
        dismissButton={TextButton(onClick={showPlaylistDialog=false}){Text("Cancel")}},
        containerColor=Panel,titleContentColor=White,textContentColor=Muted)
}

private fun readSongs(prefs:android.content.SharedPreferences):List<Song> = runCatching {
    val a=JSONArray(prefs.getString("songs","[]"))
    (0 until a.length()).map { i -> val o=a.getJSONObject(i);Song(o.getString("id"),o.getString("uri"),o.getString("title"),o.optString("artist","Local audio")) }
}.getOrDefault(emptyList())
private fun writeSongs(prefs:android.content.SharedPreferences,list:List<Song>) {
    val a=JSONArray();list.forEach{a.put(JSONObject().put("id",it.id).put("uri",it.uri).put("title",it.title).put("artist",it.artist))}
    prefs.edit().putString("songs",a.toString()).apply()
}
private fun flip(old:Set<String>,id:String)=if(old.contains(id))old-id else old+id
private fun play(song:Song,list:List<Song>,player:ExoPlayer,set:(Song)->Unit,recent:()->Unit) {
    val index=list.indexOfFirst{it.id==song.id}.coerceAtLeast(0)
    player.setMediaItems(list.map{MediaItem.fromUri(Uri.parse(it.uri))},index,0L);player.prepare();player.play();set(song);recent()
}
@Composable private fun Logo(size:Int) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(size.dp*.27f))
        .background(Brush.linearGradient(listOf(Color(0xFF24117F),Color(0xFF42117F),Color(0xFF81156F)))),
        contentAlignment=Alignment.Center) {
        androidx.compose.foundation.Image(painterResource(R.drawable.ic_zuno_foreground), contentDescription="Zuno Music", modifier=Modifier.fillMaxSize().padding(size.dp*.18f))
    }
}
@Composable private fun Heading(title:String,sub:String) {
    Column(Modifier.padding(horizontal=20.dp,vertical=8.dp)) {
        Text(title,color=White,fontSize=27.sp,fontWeight=FontWeight.Bold);Text(sub,color=Muted,fontSize=13.sp)
    }
}
@Composable private fun Home(songs:List<Song>,history:List<String>,liked:Int,navigate:(String)->Unit,add:()->Unit) {
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=20.dp)) {
        item {
            Column(Modifier.padding(horizontal=20.dp,vertical=14.dp)) {
                Text("Your music, your space.",color=White,fontSize=27.sp,fontWeight=FontWeight.Bold)
                Text("Welcome to Zuno Music.",color=Muted,fontSize=14.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal=14.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                Tile("Library",songs.size.toString(),Icons.Default.LibraryMusic,Modifier.weight(1f)){navigate("Library")}
                Tile("Liked",liked.toString(),Icons.Default.Favorite,Modifier.weight(1f)){navigate("Liked")}
                Tile("History",history.size.toString(),Icons.Default.History,Modifier.weight(1f)){navigate("History")}
            }
        }
        item { Spacer(Modifier.height(24.dp));Text("Recently added",Modifier.padding(horizontal=20.dp),color=White,fontSize=18.sp,fontWeight=FontWeight.Bold) }
        if(songs.isEmpty()) item { Empty("Start with your own music","Your library is ready. Add audio files from this device.") }
        else items(songs.takeLast(5).reversed(),key={it.id}) { SimpleSong(it) }
        item { Action("＋  Import music",add) }
    }
}
@Composable private fun Tile(title:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,modifier:Modifier,onClick:()->Unit) {
    Surface(modifier.clickable(onClick=onClick),color=Panel,shape=RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(13.dp)) {
            Icon(icon,null,tint=Accent,modifier=Modifier.size(20.dp));Spacer(Modifier.height(12.dp))
            Text(value,color=White,fontWeight=FontWeight.Bold,fontSize=19.sp);Text(title,color=Muted,fontSize=11.sp)
        }
    }
}
@Composable private fun TrackList(list:List<Song>,liked:Set<String>,onLike:(String)->Unit,onPlay:(Song)->Unit) {
    LazyColumn(Modifier.fillMaxWidth(),contentPadding=PaddingValues(bottom=18.dp)) {
        items(list,key={it.id}) { song ->
            Row(Modifier.fillMaxWidth().clickable{onPlay(song)}.padding(horizontal=18.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Panel2),contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.MusicNote,null,tint=Accent)
                }
                Column(Modifier.weight(1f).padding(horizontal=12.dp)) {
                    Text(song.title,color=White,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Text(song.artist,color=Muted,fontSize=12.sp)
                }
                IconButton(onClick={onLike(song.id)}) { Icon(if(liked.contains(song.id))Icons.Default.Favorite else Icons.Default.FavoriteBorder,null,
                    tint=if(liked.contains(song.id))Accent else Muted) }
                IconButton(onClick={onPlay(song)}) { Icon(Icons.Default.PlayArrow,null,tint=White) }
            }
        }
    }
}
@Composable private fun SimpleSong(song:Song) {
    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(Panel),contentAlignment=Alignment.Center){Icon(Icons.Default.MusicNote,null,tint=Accent)}
        Column(Modifier.padding(start=12.dp)){Text(song.title,color=White,fontWeight=FontWeight.Medium,maxLines=1);Text(song.artist,color=Muted,fontSize=12.sp)}
    }
}
@Composable private fun MiniPlayer(song:Song,playing:Boolean,onPlay:()->Unit,onNext:()->Unit) {
    Surface(color=Panel2,modifier=Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
            Icon(Icons.Default.MusicNote,null,tint=Accent)
            Column(Modifier.weight(1f).padding(horizontal=12.dp)) {
                Text(song.title,color=White,fontWeight=FontWeight.SemiBold,maxLines=1);Text(song.artist,color=Muted,fontSize=11.sp)
            }
            IconButton(onClick=onPlay){Icon(if(playing)Icons.Default.Pause else Icons.Default.PlayArrow,null,tint=White)}
            IconButton(onClick=onNext){Icon(Icons.Default.SkipNext,null,tint=White)}
        }
    }
}
@Composable private fun Action(label:String,onClick:()->Unit) {
    Button(onClick=onClick,modifier=Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=8.dp),
        colors=ButtonDefaults.buttonColors(containerColor=Accent,contentColor=Ink),shape=RoundedCornerShape(14.dp)){Text(label,fontWeight=FontWeight.Bold)}
}
@Composable private fun Empty(title:String,body:String) {
    Column(Modifier.fillMaxWidth().padding(horizontal=28.dp,vertical=34.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Box(Modifier.size(66.dp).clip(CircleShape).background(Panel),contentAlignment=Alignment.Center){Icon(Icons.Default.MusicNote,null,tint=Accent,modifier=Modifier.size(30.dp))}
        Spacer(Modifier.height(14.dp));Text(title,color=White,fontWeight=FontWeight.Bold,fontSize=17.sp)
        Spacer(Modifier.height(6.dp));Text(body,color=Muted,fontSize=13.sp,lineHeight=19.sp)
    }
}
@Composable private fun Setting(title:String,body:String) {
    Surface(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=6.dp),color=Panel,shape=RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)){Text(title,color=White,fontWeight=FontWeight.Bold);Spacer(Modifier.height(5.dp));Text(body,color=Muted,fontSize=13.sp,lineHeight=18.sp)}
    }
}
@Composable private fun fieldColors()=OutlinedTextFieldDefaults.colors(
    focusedBorderColor=Accent,unfocusedBorderColor=Panel2,focusedTextColor=White,unfocusedTextColor=White,
    focusedLabelColor=Accent,cursorColor=Accent
)

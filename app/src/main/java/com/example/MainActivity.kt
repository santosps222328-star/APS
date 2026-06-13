package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

// --- SCREEN DATA CLASSES ---
sealed class Screen {
  object Dashboard : Screen()
  data class Detail(val anime: Anime) : Screen()
  data class Player(val anime: Anime, val episode: Episode) : Screen()
}

data class Anime(
  val id: String,
  val title: String,
  val secondaryTitle: String,
  val description: String,
  val genre: String,
  val rating: String,
  val episodeCount: Int,
  val studio: String,
  val iconEmoji: String,
  val gradientStart: Color,
  val gradientEnd: Color,
  val popularRank: Int
)

data class Episode(
  val number: Int,
  val title: String,
  val duration: String
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      var isDarkTheme by remember { mutableStateOf(false) }
      MyApplicationTheme(darkTheme = isDarkTheme) {
        AnimeAppRoot(
          isDarkTheme = isDarkTheme,
          onToggleTheme = { isDarkTheme = !isDarkTheme }
        )
      }
    }
  }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimeAppRoot(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit
) {
  // --- IN-MEMORY DATA COLLECTION ---
  val animeDataset = remember {
    listOf(
      Anime(
        id = "frieren",
        title = "Sousou no Frieren",
        secondaryTitle = "Frieren: Beyond Journey's End",
        description = "Após uma busca de 10 anos ao lado do herói Himmel e sua equipe, a maga elfa Frieren derrotou o Rei Demônio e restaurou a paz no mundo. Sendo uma elfa imortal, ela testemunha a passagem do tempo de forma diferente de seus companheiros mortais. Frieren embarca em uma nova jornada espiritual para compreender as conexões humanas e valorizar cada momento precioso com os que ama.",
        genre = "Fantasia",
        rating = "9.4",
        episodeCount = 28,
        studio = "Madhouse",
        iconEmoji = "🧝‍♀️",
        gradientStart = Color(0xFF0061A6),
        gradientEnd = Color(0xFF64B5F6),
        popularRank = 1
      ),
      Anime(
        id = "demonslayer",
        title = "Kimetsu no Yaiba",
        secondaryTitle = "Demon Slayer",
        description = "No Japão da Era Taisho, Tanjiro Kamado é um garoto de bom coração que descobre que sua família foi massacrada por um demônio. Para piorar, sua irmã caçula Nezuko, única sobrevivente, foi transformada ela mesma em demônio. Determinado a salvá-la e restaurar sua humanidade, Tanjiro junta-se à corporação dos Caçadores de Demônios para derrotar o temível Muzan Kibutsuji.",
        genre = "Ação",
        rating = "8.7",
        episodeCount = 26,
        studio = "ufotable",
        iconEmoji = "⚔️",
        gradientStart = Color(0xFF1E3C72),
        gradientEnd = Color(0xFF2A5298),
        popularRank = 2
      ),
      Anime(
        id = "onepiece",
        title = "One Piece",
        secondaryTitle = "Grande Aventura Pirata",
        description = "Monkey D. Luffy se recusa a deixar que qualquer obstáculo impeça sua jornada para se tornar o Rei dos Piratas. Com seu navio e sua fiel tripulação do Chapéu de Palha, ele navega pela Grand Line em busca do lendário tesouro deixado pelo lendário pirata Gol D. Roger, enfrentando marinheiros malignos e perigos imensos.",
        genre = "Aventura",
        rating = "8.9",
        episodeCount = 1080,
        studio = "Toei Animation",
        iconEmoji = "🏴‍☠️",
        gradientStart = Color(0xFF0A2540),
        gradientEnd = Color(0xFF007BFF),
        popularRank = 3
      ),
      Anime(
        id = "jujutsu",
        title = "Jujutsu Kaisen",
        secondaryTitle = "Batalha de Feiticeiros",
        description = "Yuji Itadori é um estudante colegial com habilidades atléticas inacreditáveis. Ao tentar salvar seus amigos de uma Relíquia Amaldiçoada, ele engole o dedo desidratado de Ryomen Sukuna, a mais poderosa das maldições, hospedando o demônio em sua própria alma. Sob a tutela do lendário Satoru Gojo, ele ingressa na Escola Técnica de Jujutsu de Tóquio para combater as maldições que ameaçam o mundo.",
        genre = "Ação",
        rating = "8.8",
        episodeCount = 47,
        studio = "MAPPA",
        iconEmoji = "👁️",
        gradientStart = Color(0xFF001020),
        gradientEnd = Color(0xFF1C6EA4),
        popularRank = 4
      ),
      Anime(
        id = "shingeki",
        title = "Shingeki no Kyojin",
        secondaryTitle = "Attack on Titan",
        description = "Séculos atrás, a humanidade foi massacrada por terríveis criaturas gigantes chamadas Titãs, forçando os sobreviventes a se esconderem atrás de gigantescas muralhas concêntricas. Após cem anos de paz, uma brecha na muralha externa provocada por um Titã Colossal gera o caos. Eren Yeager testemunha a morte de sua mãe e jura exterminar absolutamente todos os Titãs do planeta.",
        genre = "Drama",
        rating = "9.1",
        episodeCount = 87,
        studio = "WIT/MAPPA",
        iconEmoji = "🧱",
        gradientStart = Color(0xFF330000),
        gradientEnd = Color(0xFF990000),
        popularRank = 5
      )
    )
  }

  // --- STATE LISTS ---
  val favoriteIds = remember { mutableStateListOf<String>("frieren") }
  val watchedEpisodes = remember { mutableStateListOf<String>("frieren-1", "demonslayer-1") }

  // --- COMPOSABLE APP STATE ---
  var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("Todos") }

  // --- SCREEN NAVIGATION HANDLING ---
  BackHandler(enabled = currentScreen !is Screen.Dashboard) {
    when (val screen = currentScreen) {
      is Screen.Player -> currentScreen = Screen.Detail(screen.anime)
      is Screen.Detail -> currentScreen = Screen.Dashboard
      else -> {}
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
          fadeIn() with fadeOut()
        },
        label = "ScreenTransition"
      ) { targetScreen ->
        when (targetScreen) {
          is Screen.Dashboard -> {
            DashboardScreen(
              animes = animeDataset,
              selectedCategory = selectedCategory,
              onSelectCategory = { selectedCategory = it },
              searchQuery = searchQuery,
              onSearchChange = { searchQuery = it },
              favoriteIds = favoriteIds,
              onToggleFavorite = { id ->
                if (favoriteIds.contains(id)) favoriteIds.remove(id) else favoriteIds.add(id)
              },
              onSelectAnime = { anime -> currentScreen = Screen.Detail(anime) },
              isDarkTheme = isDarkTheme,
              onToggleTheme = onToggleTheme
            )
          }
          is Screen.Detail -> {
            DetailScreen(
              anime = targetScreen.anime,
              isFavorite = favoriteIds.contains(targetScreen.anime.id),
              onToggleFavorite = { id ->
                if (favoriteIds.contains(id)) favoriteIds.remove(id) else favoriteIds.add(id)
              },
              watchedEpisodes = watchedEpisodes,
              onSelectEpisode = { episode ->
                currentScreen = Screen.Player(targetScreen.anime, episode)
              },
              onBack = { currentScreen = Screen.Dashboard }
            )
          }
          is Screen.Player -> {
            PlayerScreen(
              anime = targetScreen.anime,
              episode = targetScreen.episode,
              onBack = { currentScreen = Screen.Detail(targetScreen.anime) },
              onEpisodeWatched = { key ->
                if (!watchedEpisodes.contains(key)) {
                  watchedEpisodes.add(key)
                }
              }
            )
          }
        }
      }
    }
  }
}

// --- DASHBOARD FEATURE SCREEN ---
@Composable
fun DashboardScreen(
  animes: List<Anime>,
  selectedCategory: String,
  onSelectCategory: (String) -> Unit,
  searchQuery: String,
  onSearchChange: (String) -> Unit,
  favoriteIds: List<String>,
  onToggleFavorite: (String) -> Unit,
  onSelectAnime: (Anime) -> Unit,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit
) {
  val filteredAnimes = remember(selectedCategory, searchQuery, animes, favoriteIds) {
    animes.filter { anime ->
      val matchesCategory = when (selectedCategory) {
        "Todos" -> true
        "Favoritos" -> favoriteIds.contains(anime.id)
        else -> anime.genre.lowercase() == selectedCategory.lowercase()
      }
      val matchesSearch = anime.title.lowercase().contains(searchQuery.lowercase()) ||
          anime.secondaryTitle.lowercase().contains(searchQuery.lowercase()) ||
          anime.genre.lowercase().contains(searchQuery.lowercase())

      matchesCategory && matchesSearch
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(bottom = 16.dp)
  ) {
    // --- TOP LOGO SECTION ---
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Aesthetic white-blue mini-avatar matching Rule of 3
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                colors = listOf(
                  MaterialTheme.colorScheme.primary,
                  MaterialTheme.colorScheme.tertiary
                )
              )
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "🎬",
            fontSize = 22.sp,
            modifier = Modifier.offset(y = (-1).dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = "AnimeSphere",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = (-0.5).sp
          )
          Text(
            text = "O melhor portal de animações",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
          )
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier
            .size(48.dp)
            .testTag("theme_toggle_button")
        ) {
          Text(
            text = if (isDarkTheme) "☀️" else "🌙",
            fontSize = 22.sp
          )
        }
      }
    }

    // --- SEARCH BAR ---
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 8.dp)
          .testTag("search_field"),
        placeholder = { Text("Pesquise por títulos, gêneros...") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Buscar",
            tint = MaterialTheme.colorScheme.primary
          )
        },
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        singleLine = true
      )
    }

    // --- CATEGORY SLIDER CHIPS ---
    item {
      val categories = listOf("Todos", "Favoritos", "Ação", "Fantasia", "Aventura", "Drama")
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(categories) { category ->
          val isSelected = category == selectedCategory
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .clickable { onSelectCategory(category) }
              .testTag("category_chip_$category"),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            tonalElevation = if (isSelected) 4.dp else 1.dp,
            border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant) else null
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (category == "Favoritos") {
                Icon(
                  imageVector = Icons.Default.Favorite,
                  contentDescription = null,
                  tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
              }
              Text(
                text = category,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
              )
            }
          }
        }
      }
    }

    // --- MAIN EXPLO HIGHLIGHT (Banner) ---
    if (selectedCategory == "Todos" && searchQuery.isEmpty() && animes.isNotEmpty()) {
      item {
        val highlightedAnime = animes[0] // Frieren
        Text(
          text = "Destaque do Dia",
          fontWeight = FontWeight.Black,
          fontSize = 18.sp,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp)
            .height(180.dp)
            .clickable { onSelectAnime(highlightedAnime) }
            .testTag("highlighted_banner"),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.linearGradient(
                  colors = listOf(
                    highlightedAnime.gradientStart,
                    highlightedAnime.gradientEnd
                  )
                )
              )
          ) {
            // Decorative background patterns on Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = 120.dp.toPx(),
                center = Offset(size.width * 0.9f, size.height * 0.2f)
              )
              drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 70.dp.toPx(),
                center = Offset(size.width * 0.1f, size.height * 0.8f)
              )
            }

            // Foreground layout
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(
                modifier = Modifier.weight(1.3f)
              ) {
                Surface(
                  color = Color.White.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Text(
                    text = highlightedAnime.genre,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = highlightedAnime.title,
                  fontWeight = FontWeight.Black,
                  fontSize = 22.sp,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = highlightedAnime.secondaryTitle,
                  color = Color.White.copy(alpha = 0.85f),
                  fontSize = 13.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = highlightedAnime.rating,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                  )
                  Spacer(modifier = Modifier.width(16.dp))
                  Text(
                    text = "${highlightedAnime.episodeCount} Episódios",
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                  )
                }
              }
              Box(
                modifier = Modifier
                  .weight(0.7f)
                  .fillMaxHeight(),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = highlightedAnime.iconEmoji,
                  fontSize = 72.sp
                )
              }
            }
          }
        }
      }
    }

    // --- RECOMENDADOS SECTION ---
    item {
      Text(
        text = if (searchQuery.isNotEmpty() || selectedCategory != "Todos") "Animes Encontrados" else "Recomendados Para Você",
        fontWeight = FontWeight.Black,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
      )
    }

    if (filteredAnimes.isEmpty()) {
      item {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(text = "🌌", fontSize = 56.sp)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Nenhum anime encontrado",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 16.sp
          )
          Text(
            text = "Tente alterar os filtros ou a busca.",
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      items(filteredAnimes) { anime ->
        AnimeItemCard(
          anime = anime,
          isFavorite = favoriteIds.contains(anime.id),
          onToggleFavorite = { onToggleFavorite(anime.id) },
          onClick = { onSelectAnime(anime) }
        )
      }
    }
  }
}

// --- CARD LAYOUT COMPOSABLE ---
@Composable
fun AnimeItemCard(
  anime: Anime,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 8.dp)
      .clickable { onClick() }
      .testTag("anime_card_${anime.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Stylized cover replacement matching the modern Blue design
      Box(
        modifier = Modifier
          .size(76.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(
                anime.gradientStart.copy(alpha = 0.9f),
                anime.gradientEnd.copy(alpha = 0.7f)
              )
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = anime.iconEmoji,
          fontSize = 36.sp
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column(
        modifier = Modifier.weight(1f)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            shape = RoundedCornerShape(6.dp)
          ) {
            Text(
              text = anime.genre,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "🌟 ${anime.rating}",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color(0xFFFFA000)
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = anime.title,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = anime.secondaryTitle,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier
          .size(48.dp)
          .testTag("favorite_button_${anime.id}")
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
          contentDescription = "Favoritar",
          tint = if (isFavorite) Color(0xFFFF3D00) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}

// --- DETAIL SCREEN COMPOSABLE ---
@Composable
fun DetailScreen(
  anime: Anime,
  isFavorite: Boolean,
  onToggleFavorite: (String) -> Unit,
  watchedEpisodes: List<String>,
  onSelectEpisode: (Episode) -> Unit,
  onBack: () -> Unit
) {
  // Mock listing of 6 beautiful interactive episodes
  val episodes = remember(anime) {
    List(12) { index ->
      Episode(
        number = index + 1,
        title = when (anime.id) {
          "frieren" -> when (index) {
            0 -> "A Jornada Termina e Começa"
            1 -> "Não Precisa Ser Fantasia"
            2 -> "Chamas que Matam Dragões"
            3 -> "O Segredo do Livro de Runas"
            4 -> "O Ritual das Flores Azuis"
            else -> "Seguindo em Frente - Parte ${index + 1}"
          }
          "demonslayer" -> when (index) {
            0 -> "Crueldade"
            1 -> "O Caçador Sakonji Urokodaki"
            2 -> "Treinamento Árduo"
            3 -> "Seleção Final"
            else -> "A Lâmina de Nichirin ${index + 1}"
          }
          else -> "Episódio Especial ${index + 1}"
        },
        duration = "24:15"
      )
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Elegant details Header featuring high contrast Blue gradient
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(240.dp)
        .background(
          Brush.verticalGradient(
            colors = listOf(
              anime.gradientStart,
              anime.gradientEnd
            )
          )
        )
        .statusBarsPadding()
    ) {
      // Top functional row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .size(48.dp)
            .background(Color.White.copy(alpha = 0.2f), CircleShape)
            .testTag("detail_back_button")
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Voltar",
            tint = Color.White
          )
        }
        Text(
          text = "Detalhes",
          fontWeight = FontWeight.ExtraBold,
          fontSize = 17.sp,
          color = Color.White
        )
        IconButton(
          onClick = { onToggleFavorite(anime.id) },
          modifier = Modifier
            .size(48.dp)
            .background(Color.White.copy(alpha = 0.2f), CircleShape)
            .testTag("detail_fav_button")
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Favoritar",
            tint = if (isFavorite) Color(0xFFFF3D00) else Color.White
          )
        }
      }

      // Visual alignment representation
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(24.dp)
      ) {
        Surface(
          color = Color.White.copy(alpha = 0.25f),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(
            text = anime.genre,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = anime.title,
          fontWeight = FontWeight.Black,
          fontSize = 26.sp,
          color = Color.White,
          lineHeight = 32.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Estúdio: ${anime.studio}  •  Popularidade: #${anime.popularRank}",
          color = Color.White.copy(alpha = 0.85f),
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium
        )
      }

      Text(
        text = anime.iconEmoji,
        fontSize = 84.sp,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .offset(x = (-16).dp, y = (10).dp)
          .clip(CircleShape)
      )
    }

    // Rest of details
    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp, start = 24.dp, end = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Column {
          Text(
            text = "Sinopse",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = anime.description,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f)
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Episódios Disponíveis",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "${episodes.size} episódios",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
          )
        }
      }

      // Display list of episodes cleanly
      items(episodes) { ep ->
        val epKey = "${anime.id}-${ep.number}"
        val isWatched = watchedEpisodes.contains(epKey)

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelectEpisode(ep) }
            .testTag("episode_item_${ep.number}"),
          color = if (isWatched) MaterialTheme.colorScheme.primary.copy(alpha = 0.03f) else MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
          tonalElevation = 1.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Elegant blue Play Arrow representing high visual feedback
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                  if (isWatched) MaterialTheme.colorScheme.surfaceVariant
                  else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ),
              contentAlignment = Alignment.Center
            ) {
              if (isWatched) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Assistido",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp)
                )
              } else {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = "Reproduzir",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
              modifier = Modifier.weight(1f)
            ) {
              Text(
                text = "Episódio ${ep.number}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary
              )
              Text(
                text = ep.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            Text(
              text = ep.duration,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
            )
          }
        }
      }
    }
  }
}

// --- IMMERSIVE COMPOSABLE PLAYER SIMULATOR ---
@Composable
fun PlayerScreen(
  anime: Anime,
  episode: Episode,
  onBack: () -> Unit,
  onEpisodeWatched: (String) -> Unit
) {
  // State elements
  var isPlaying by remember { mutableStateOf(true) }
  var progressValue by remember { mutableStateOf(0.4f) }
  var currentTimeSeconds by remember { mutableStateOf(582) } // ~9:42 minutes in
  val totalTimeSeconds = 1455 // 24:15 total duration

  // Watching state effect
  LaunchedEffect(Unit) {
    onEpisodeWatched("${anime.id}-${episode.number}")
  }

  // Live timer tick simulator
  LaunchedEffect(isPlaying) {
    while (isPlaying) {
      delay(1000L)
      if (currentTimeSeconds < totalTimeSeconds) {
        currentTimeSeconds++
        progressValue = currentTimeSeconds.toFloat() / totalTimeSeconds.toFloat()
      } else {
        isPlaying = false
      }
    }
  }

  fun formatTime(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return String.format("%02d:%02d", m, s)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF070A0F)) // Immersive theater mode black backdrop
      .statusBarsPadding()
      .navigationBarsPadding()
  ) {
    // Immersive Player Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .size(48.dp)
          .background(Color.White.copy(alpha = 0.08f), CircleShape)
          .testTag("player_back_button")
      ) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Fechar Player",
          tint = Color.White
        )
      }
      Spacer(modifier = Modifier.width(16.dp))
      Column {
        Text(
          text = "REPRODUZINDO: EPISÓDIO ${episode.number}",
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 1.sp,
          fontSize = 11.sp,
          color = AnimeBlueTertiary
        )
        Text(
          text = "${anime.title} - ${episode.title}",
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }

    // Beautiful animated simulated Player Screen canvas area
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1.77f) // Landscape video standard aspect ratio (16:9)
        .padding(horizontal = 16.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xFF101622)),
      contentAlignment = Alignment.Center
    ) {
      // Background generator wave that ticks on playing
      var animationTick by remember { mutableStateOf(0f) }
      LaunchedEffect(isPlaying) {
        while (isPlaying) {
          delay(16L)
          animationTick += 0.04f
        }
      }

      Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background atmosphere lines resembling vector firefly embers
        repeat(6) { i ->
          val offsetVal = (sin(animationTick + i) * 16.dp.toPx())
          drawCircle(
            color = Color(0xFF00B0FF).copy(alpha = 0.15f),
            radius = (10.dp.toPx() + i * 2f),
            center = Offset(
              x = width * (0.15f + i * 0.14f),
              y = height * (0.4f + sin(animationTick + i * 0.8f).toFloat() * 0.2f)
            )
          )
        }

        // Kinetic sine soundwave visualizer line
        val wavePath = Path()
        wavePath.moveTo(0f, height / 2)
        for (x in 0..width.toInt() step 5) {
          val relativeX = x / width
          val sineAmp = if (isPlaying) {
            sin(relativeX * 12 + animationTick) * 36.dp.toPx() * sin(relativeX * Math.PI).toFloat()
          } else {
            sin(relativeX * 12) * 5.dp.toPx() * sin(relativeX * Math.PI).toFloat()
          }
          wavePath.lineTo(x.toFloat(), height / 2 + sineAmp)
        }

        drawPath(
          path = wavePath,
          color = Color(0xFF00B0FF),
          style = Stroke(width = 3.dp.toPx())
        )
      }

      // Live Center Overlay
      Surface(
        color = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.padding(12.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (isPlaying) Color.Green else Color.Red)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isPlaying) "SIMULANDO FLUXO DE VÍDEO" else "PAUSADO",
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Color.White
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Interactive scrubber slider controls
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
    ) {
      Slider(
        value = progressValue,
        onValueChange = {
          progressValue = it
          currentTimeSeconds = (it * totalTimeSeconds).toInt()
        },
        colors = SliderDefaults.colors(
          thumbColor = AnimeBlueTertiary,
          activeTrackColor = AnimeBlueTertiary,
          inactiveTrackColor = Color.White.copy(alpha = 0.15f)
        ),
        modifier = Modifier.fillMaxWidth()
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = formatTime(currentTimeSeconds),
          fontSize = 12.sp,
          color = Color.White.copy(alpha = 0.7f),
          fontWeight = FontWeight.Bold
        )
        Text(
          text = formatTime(totalTimeSeconds),
          fontSize = 12.sp,
          color = Color.White.copy(alpha = 0.7f),
          fontWeight = FontWeight.Bold
        )
      }
    }

    Spacer(modifier = Modifier.height(30.dp))

    // Beautiful playback keys layout (Play | Pause | Quick-Scrubbing)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = {
          val newTime = (currentTimeSeconds - 10).coerceAtLeast(0)
          currentTimeSeconds = newTime
          progressValue = newTime.toFloat() / totalTimeSeconds.toFloat()
        },
        modifier = Modifier
          .size(56.dp)
          .background(Color.White.copy(alpha = 0.05f), CircleShape)
      ) {
        Text(text = "⏪", fontSize = 20.sp)
      }

      Spacer(modifier = Modifier.width(28.dp))

      IconButton(
        onClick = { isPlaying = !isPlaying },
        modifier = Modifier
          .size(80.dp)
          .background(AnimeBlueTertiary, CircleShape)
          .testTag("player_toggle_button")
      ) {
        if (isPlaying) {
          Canvas(modifier = Modifier.size(24.dp)) {
            val w = size.width
            val h = size.height
            drawRect(color = Color.White, topLeft = Offset(0f, 0f), size = size.copy(width = w * 0.35f))
            drawRect(color = Color.White, topLeft = Offset(w * 0.65f, 0f), size = size.copy(width = w * 0.35f))
          }
        } else {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Iniciar",
            tint = Color.White,
            modifier = Modifier.size(42.dp)
          )
        }
      }

      Spacer(modifier = Modifier.width(28.dp))

      IconButton(
        onClick = {
          val newTime = (currentTimeSeconds + 10).coerceAtLeast(totalTimeSeconds)
          currentTimeSeconds = newTime
          progressValue = newTime.toFloat() / totalTimeSeconds.toFloat()
        },
        modifier = Modifier
          .size(56.dp)
          .background(Color.White.copy(alpha = 0.05f), CircleShape)
      ) {
        Text(text = "⏩", fontSize = 20.sp)
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    // Friendly prompt tip in "Rule of 3" container matching the style guidelines
    Surface(
      color = Color.White.copy(alpha = 0.04f),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp)
    ) {
      Row(
        modifier = Modifier.padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = "💡", fontSize = 26.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
          Text(
            text = "Streaming Simulado Habilitado",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White
          )
          Text(
            text = "O progresso é sincronizado localmente. De acordo com as diretrizes do projeto, codecs externos ou acessos a rede estão desativados.",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.7f),
            lineHeight = 17.sp
          )
        }
      }
    }
  }
}


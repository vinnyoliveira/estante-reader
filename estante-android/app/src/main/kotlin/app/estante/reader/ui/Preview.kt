package app.estante.reader.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import app.estante.reader.i18n.I18nData
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.i18n.Strings
import app.estante.reader.model.AppData
import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.Book
import app.estante.reader.model.BookProgress
import app.estante.reader.model.Chapter
import app.estante.reader.model.Habit
import app.estante.reader.model.Quote
import app.estante.reader.model.Settings
import app.estante.reader.ui.components.EnergyBackground
import app.estante.reader.ui.components.GrainOverlay
import app.estante.reader.ui.screens.HomeScreen
import app.estante.reader.ui.screens.RhythmScreen
import app.estante.reader.ui.screens.SettingsScreen
import app.estante.reader.ui.theme.EstanteTheme
import app.estante.reader.ui.theme.LocalTints
import java.time.LocalDate
import java.time.ZoneOffset

private val sampleParagraphs = listOf(
    "Uma noite destas, vindo da cidade para o Engenho Novo, encontrei no trem da Central um rapaz aqui do bairro, que eu conheço de vista e de chapéu.",
    "Cumprimentou-me, sentou-se ao pé de mim, falou da lua e dos ministros, e acabou recitando-me versos.",
    "A viagem era curta, e os versos pode ser que não fossem inteiramente maus.",
)

private fun sampleBook(
    id: String,
    title: String,
    author: String,
    c1: Long,
    c2: Long,
) = Book(
    id = id,
    title = title,
    author = author,
    description = "Clássico de domínio público. Trecho de abertura usado na estante de demonstração.",
    chapters = listOf(
        Chapter("I — Do título", sampleParagraphs.map { Block(BlockType.Body, it) }),
        Chapter(
            "II — Do livro",
            listOf(
                Block(BlockType.Body, "Agora que expliquei o título, passo a escrever o livro."),
                Block(BlockType.Body, "Não consultes dicionários. Casmurro não está aqui no sentido que eles lhe dão."),
            ),
        ),
    ),
    c1 = c1,
    c2 = c2,
)

private fun sampleData(theme: String = "prisma"): AppData {
    val books = listOf(
        sampleBook("1", "Dom Casmurro", "Machado de Assis", 0xFF1F4A48, 0xFF37827A),
        sampleBook("2", "Os Lusíadas", "Luís de Camões", 0xFF4A2A1E, 0xFF8A5A3A),
        sampleBook("3", "Pride and Prejudice", "Jane Austen", 0xFF3A2A50, 0xFF7A5A9E),
        sampleBook("4", "Don Quijote", "Miguel de Cervantes", 0xFF4A3A1E, 0xFFA98A34),
        sampleBook("5", "Les Misérables", "Victor Hugo", 0xFF2A2A34, 0xFF5B5B6E),
    )
    val today = LocalDate.now(ZoneOffset.UTC).toEpochDay().toString()
    return AppData(
        books = books,
        quotes = listOf(
            Quote(
                id = "q1",
                bookId = "1",
                text = "A viagem era curta, e os versos pode ser que não fossem inteiramente maus.",
                chapter = 0,
                chapterTitle = "I — Do título",
            ),
        ),
        habit = Habit(
            dailyGoalMinutes = 20,
            secondsByDay = mapOf(today to 1080L),
            pagesByDay = mapOf(today to 342),
        ),
        settings = Settings(theme = theme),
        progress = mapOf("1" to BookProgress(chapter = 0, offset = 120, fraction = 0.06f)),
        lastId = "1",
        seeded = true,
    )
}

@Composable
private fun PreviewFrame(theme: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalStrings provides Strings(I18nData(), "pt-BR")) {
        EstanteTheme(theme) {
            val t = LocalTints.current
            Box(Modifier.fillMaxSize().background(t.bg)) {
                EnergyBackground()
                if (t.grain) {
                    GrainOverlay(strength = .55f)
                }
                content()
            }
        }
    }
}

@Preview(name = "Home · Prisma", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomePrismaPreview() {
    PreviewFrame("prisma") {
        HomeScreen(
            data = sampleData("prisma"),
            todaySeconds = 1080,
            streak = 12,
            onOpenBook = {},
            onSearch = {},
            onRemoveBook = {},
        )
    }
}

@Preview(name = "Home · Afterglow", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeAfterglowPreview() {
    PreviewFrame("afterglow") {
        HomeScreen(
            data = sampleData("afterglow"),
            todaySeconds = 480,
            streak = 4,
            onOpenBook = {},
            onSearch = {},
            onRemoveBook = {},
        )
    }
}

@Preview(name = "Ajustes · Prisma", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun SettingsPrismaPreview() {
    PreviewFrame("prisma") {
        SettingsScreen(
            data = sampleData("prisma"),
            streak = 12,
            onUpdateSettings = {},
            onImport = {},
        )
    }
}

@Preview(name = "Ajustes · Afterglow", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun SettingsAfterglowPreview() {
    PreviewFrame("afterglow") {
        SettingsScreen(
            data = sampleData("afterglow"),
            streak = 4,
            onUpdateSettings = {},
            onImport = {},
        )
    }
}

@Preview(name = "Ritmo · Prisma", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun RhythmPrismaPreview() {
    PreviewFrame("prisma") {
        RhythmScreen(sampleData("prisma"), streak = 12)
    }
}

@Preview(name = "Ritmo · Afterglow", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun RhythmAfterglowPreview() {
    PreviewFrame("afterglow") {
        RhythmScreen(sampleData("afterglow"), streak = 4)
    }
}

@Preview(name = "Home · Aurora", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeAuroraPreview() {
    PreviewFrame("aurora") {
        HomeScreen(sampleData("aurora"), 720, 7, {}, {}, {})
    }
}

@Preview(name = "Home · Pergaminho", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomePergaminhoPreview() {
    PreviewFrame("pergaminho") {
        HomeScreen(sampleData("pergaminho"), 600, 3, {}, {}, {})
    }
}

@Preview(name = "Home · Revista", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeRevistaPreview() {
    PreviewFrame("revista") {
        HomeScreen(sampleData("revista"), 900, 9, {}, {}, {})
    }
}

@Preview(name = "Home final · Prisma", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomePrismaFinalPreview() {
    PreviewFrame("prisma") {
        HomeScreen(sampleData("prisma"), 1080, 12, {}, {}, {})
    }
}

@Preview(name = "Home final · Afterglow", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeAfterglowFinalPreview() {
    PreviewFrame("afterglow") {
        HomeScreen(sampleData("afterglow"), 480, 4, {}, {}, {})
    }
}

@Preview(name = "Home final · Pergaminho", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomePergaminhoFinalPreview() {
    PreviewFrame("pergaminho") {
        HomeScreen(sampleData("pergaminho"), 600, 3, {}, {}, {})
    }
}

@Preview(name = "Home final · Revista", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeRevistaFinalPreview() {
    PreviewFrame("revista") {
        HomeScreen(sampleData("revista"), 900, 9, {}, {}, {})
    }
}

@Preview(name = "Home final · Aurora", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun HomeAuroraFinalPreview() {
    PreviewFrame("aurora") {
        HomeScreen(sampleData("aurora"), 720, 7, {}, {}, {})
    }
}

@Preview(name = "Perfil · Prisma", widthDp = 390, heightDp = 1200, showBackground = true)
@Composable
private fun ProfilePrismaPreview() {
    PreviewFrame("prisma") {
        SettingsScreen(
            data = sampleData("prisma"),
            streak = 12,
            onUpdateSettings = {},
            onImport = {},
        )
    }
}

@Preview(name = "Perfil · Pergaminho", widthDp = 390, heightDp = 1200, showBackground = true)
@Composable
private fun ProfilePergaminhoPreview() {
    PreviewFrame("pergaminho") {
        SettingsScreen(
            data = sampleData("pergaminho"),
            streak = 21,
            onUpdateSettings = {},
            onImport = {},
        )
    }
}

package com.wingedsheep.gameserver.deck

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.gameserver.config.PrintingRefMixin
import com.wingedsheep.gameserver.controller.DecksController
import com.wingedsheep.gameserver.controller.UnfinityController
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.persistence.restoreGameSession
import com.wingedsheep.gameserver.persistence.toPersistent
import com.wingedsheep.gameserver.protocol.DeckEntryDTO
import com.wingedsheep.gameserver.protocol.DeckRequestConverter
import com.wingedsheep.gameserver.replay.CompactReplay
import com.wingedsheep.gameserver.replay.ReplayCardPin
import com.wingedsheep.gameserver.replay.ReplayFile
import com.wingedsheep.gameserver.replay.ReplayFingerprint
import com.wingedsheep.gameserver.replay.ReplayPlayerInfo
import com.wingedsheep.gameserver.replay.ReplayReconstructor
import com.wingedsheep.gameserver.scenario.PlayerConfig
import com.wingedsheep.gameserver.scenario.ScenarioBuilderService
import com.wingedsheep.gameserver.scenario.ScenarioRequest
import com.wingedsheep.gameserver.session.GameSession
import com.wingedsheep.gameserver.session.PlayerSession
import com.wingedsheep.mtg.sets.definitions.por.PortalSet
import com.wingedsheep.mtg.sets.definitions.unf.UnfinitySet
import com.wingedsheep.sdk.model.CardEntry
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.PrintingRef
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import org.springframework.web.socket.WebSocketSession
import tools.jackson.databind.json.JsonMapper

class SupplementaryDecksTest : FunSpec({
    val registry = CardRegistry().apply {
        register(PortalSet.basicLands)
        register(UnfinitySet.cards)
    }
    val validator = DeckValidator(registry)
    val catalog = UnfinityController(registry).catalog()
    val attractions = catalog.attractions.take(10).map {
        DeckEntryDTO(it.name, PrintingRef("UNF", it.faces.last().collectorNumber))
    }
    val sheets = catalog.stickerSheets.take(10).map { it.number }
    val deck = DeckRequestConverter.toDeck(mapOf("Forest" to 60), attractions = attractions, stickerSheets = sheets)
    val extra = SupplementaryDecks.from(attractions, sheets)

    test("HTTP validation and scenarios accept pinned printings and absent supplementary fields") {
        val mapper = JsonMapper.builder().addMixIn(PrintingRef::class.java, PrintingRefMixin::class.java).build()
        val pinned = """{"name":"Balloon Stand","printing":{"setCode":"UNF","collectorNumber":"200d"}}"""
        val scenario = mapper.readValue(
            """{"player1":{"attractions":[$pinned],"stickerSheets":[1,2,3]},"player2":{"hand":["Forest"]}}""",
            ScenarioRequest::class.java,
        )
        val result = ScenarioBuilderService(registry).buildScenario(scenario)
        result.state.attractionDecks[result.player1Id] shouldBe listOf(CardEntry("Balloon Stand", PrintingRef("UNF", "200d")))
        result.state.stickerSheets[result.player1Id] shouldBe listOf(1, 2, 3)
        result.state.attractionDecks[result.player2Id].orEmpty() shouldBe emptyList()

        val controller = DecksController(validator, registry, PrintingRegistry())
        fun validate(json: String) = controller.validate(mapper.readValue(json, DecksController.ValidateRequest::class.java))
        validate("""{"deckList":{"Forest":60}}""").valid shouldBe true
        val invalid = validate("""{"deckList":{"Forest":60},"attractions":[$pinned]}""")
        invalid.errors.map { it.code } shouldBe listOf("ATTRACTION_COUNT")
        val batch = mapper.readValue(
            """{"decks":{"a":{"Forest":60},"b":{"Forest":60}},"supplements":{"b":{"attractions":[$pinned]}}}""",
            DecksController.LegalFormatsRequest::class.java,
        )
        val formats = controller.legalFormats(batch)
        formats.getValue("a").isNotEmpty() shouldBe true
        formats.getValue("b") shouldBe emptyList()
    }

    test("count-based submissions bound allocation before constructing an AI, library or sideboard list") {
        val huge = mapOf("Forest" to Int.MAX_VALUE, "Island" to Int.MAX_VALUE, "Swamp" to Int.MIN_VALUE)
        val spec = AiDeckSpec.Fixed(huge, attractions = attractions, stickerSheets = sheets)
        for (commanderRules in listOf(true, false)) {
            spec.validate(validator, null, commanderRules).errors.single().code shouldBe "TOO_MANY_CARDS"
            val negative = spec.copy(deckList = mapOf("Forest" to -1))
            negative.validate(validator, null, commanderRules).valid shouldBe false
        }
        val controller = DecksController(validator, registry, PrintingRegistry())
        val request = DecksController.ValidateRequest(mapOf("Forest" to 60), sideboard = huge)
        controller.validate(request).errors.single().code shouldBe "TOO_MANY_CARDS"
        controller.validate(request.copy(sideboard = mapOf("Island" to -1))).valid shouldBe true
    }

    test("Attractions and sticker sheets are independent of deck size and commander choices") {
        catalog.attractions.first { it.name == "Balloon Stand" }.faces.last().lights shouldBe listOf(5, 6)
        catalog.stickerSheets.size shouldBe 48
        deck.cards.size shouldBe 60
        deck.sideboard.size shouldBe 0
        validator.validate(deck).valid shouldBe true
        val commander = DeckRequestConverter.toCommanderDeck(
            mapOf("Forest" to 99, "Captain Rex Nebula" to 1), "Captain Rex Nebula",
            attractions = attractions, stickerSheets = sheets,
        )
        commander.cards.size shouldBe 99
        commander.attractions shouldBe deck.attractions
        commander.stickerSheets shouldBe deck.stickerSheets
    }

    test("reject ordinary slots, wrong names and lights, short or duplicate constructed submissions") {
        val ride = deck.attractions.first()
        validator.validate(deck.copy(sideboard = listOf(ride))).errors.map { it.code } shouldContain "SUPPLEMENTARY_CARD"
        validator.validate(mapOf("Forest" to 59, ride.name to 1)).errors.map { it.code } shouldContain "SUPPLEMENTARY_CARD"
        val entries = List(59) { DeckEntryDTO("Forest") } + attractions.first()
        val rich = validator.validate(mapOf("Forest" to 60), cardEntries = entries)
        rich.errors.map { it.code } shouldContain "SUPPLEMENTARY_CARD"
        fun codes(value: SupplementaryDecks) = value.issues(registry, emptyList()).map { it.code }
        codes(extra.copy(attractions = listOf(ride))) shouldContain "ATTRACTION_COUNT"
        codes(extra.copy(attractions = deck.attractions + ride.copy(printing = null))) shouldContain "DUPLICATE_ATTRACTION"
        codes(extra.copy(attractions = listOf(ride.copy(printing = PrintingRef("UNF", "999"))))) shouldContain "INVALID_PRINTING"
        codes(extra.copy(attractions = listOf(CardEntry("Forest")))) shouldContain "INVALID_ATTRACTION"
        codes(extra.copy(stickerSheets = sheets.take(3))) shouldContain "STICKER_SHEET_COUNT"
        codes(extra.copy(stickerSheets = sheets + sheets.first())) shouldContain "STICKER_SHEET_COUNT"
        codes(extra.copy(stickerSheets = sheets + 999)) shouldContain "UNKNOWN_STICKER_SHEET"
    }

    test("replay and persistence keep the submitted deck, play uses shuffled Attractions and three sheets") {
        val session = GameSession(cardRegistry = registry)
        val id = EntityId.of("seat-1")
        session.addPlayer(PlayerSession(mockk<WebSocketSession>(relaxed = true), id, "One"), mapOf("Forest" to 60), supplementary = extra)
        session.addPlayer(PlayerSession(mockk<WebSocketSession>(relaxed = true), EntityId.of("seat-2"), "Two"), mapOf("Forest" to 60))
        val state = session.startGame()
        state.attractionDecks.getValue(id).toSet() shouldBe deck.attractions.toSet()
        state.stickerSheets.getValue(id).distinct().size shouldBe 3
        sheets.containsAll(state.stickerSheets.getValue(id)) shouldBe true
        val replay = session.getReplaySetup()!!.players.first { it.playerId == id.value }.deck
        replay.attractions shouldBe deck.attractions
        replay.stickerSheets shouldBe sheets
        val setup = session.getReplaySetup()!!
        val pins = ReplayCardPin.capture(registry, setup)
        val archived = ReplayCardPin.overlay(CardRegistry(), pins)
        for (entry in deck.attractions) {
            archived.requireCard(entry.name).metadata.attractionFaces shouldBe registry.requireCard(entry.name).metadata.attractionFaces
        }
        val recording = CompactReplay(
            gameId = session.sessionId,
            players = setup.players.map { ReplayPlayerInfo(it.playerId, it.name) },
            startedAt = "2026-01-01T00:00:00Z", endedAt = "2026-01-01T00:01:00Z", winnerName = null,
            setup = setup, actions = emptyList(), pinnedCards = pins,
        )
        val decoded = ReplayFile.parse(ReplayFile.export(recording).toByteArray())
        val rebuilt = ReplayReconstructor(registry, null).initialState(decoded)
        rebuilt.attractionDecks shouldBe state.attractionDecks
        rebuilt.stickerSheets shouldBe state.stickerSheets
        ReplayFingerprint.of(rebuilt) shouldBe ReplayFingerprint.of(state)
        val restored = restoreGameSession(session.toPersistent(null), registry).first
        restored.getSupplementaryDecksForPersistence()[id] shouldBe extra
    }

    test("a staged scenario preserves the remaining Attraction order and revealed sheets") {
        val service = ScenarioBuilderService(registry)
        val request = ScenarioRequest(player1 = PlayerConfig(attractions = attractions.take(2), stickerSheets = sheets.take(3)))
        service.validate(request, enforceLimits = true) shouldBe emptyList()
        val result = service.buildScenario(request)
        result.state.attractionDecks[result.player1Id] shouldBe deck.attractions.take(2)
        result.state.stickerSheets[result.player1Id] shouldBe sheets.take(3)
    }
})

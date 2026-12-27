package com.wingedsheep.gameserver.lobby

import com.wingedsheep.engine.limited.BoosterGenerator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.gameserver.persistence.dto.PersistentTournamentLobby
import com.wingedsheep.gameserver.persistence.restoreTournamentLobby
import com.wingedsheep.gameserver.persistence.toPersistent
import com.wingedsheep.gameserver.session.PlayerIdentity
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftAbility.*
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ConspiracyDraftTest : FunSpec({
    val a = EntityId("Ada")
    val b = EntityId("Bea")
    val c = EntityId("Cai")

    fun creature(name: String, ability: DraftAbility? = null) = card(name) {
        typeLine = "Creature — Bird"
        manaCost = "{2}"
        power = 1
        toughness = 1
        keywords(Keyword.FLYING)
        draftAbility = ability
    }

    fun draft(vararg packs: List<CardDefinition>): TournamentLobby {
        val lobby = TournamentLobby(
            setCodes = listOf("CNS"),
            setNames = listOf("Conspiracy"),
            format = TournamentFormat.DRAFT,
            boosterGenerator = BoosterGenerator(emptyMap()),
            boosterCount = 1,
        )
        val players = listOf(a, b, c).take(packs.size)
        for ((id, pack) in players.zip(packs)) {
            lobby.addPlayer(PlayerIdentity(playerId = id, playerName = id.value))
            lobby.players.getValue(id).currentPack = pack
        }
        lobby.restoreFromPersistence(LobbyState.DRAFTING, a)
        lobby.restoreDraftState(1, 1, players)
        lobby.draftTable = ConspiracyDraft().also { it.startRound(lobby) }
        return lobby
    }

    fun TournamentLobby.pick(id: EntityId, vararg names: String) {
        makePick(id, names.toList()).shouldBeInstanceOf<PickResult.Success>()
    }

    fun TournamentLobby.choose(id: EntityId, index: Int) {
        makePick(id, emptyList(), index, draftTable!!.view(this, id).revision).shouldBeInstanceOf<PickResult.Success>()
    }

    val bird = creature("Bird")
    val owl = creature("Owl")
    val hawk = creature("Hawk")

    test("Regicide choices run right, owner, left and survive restoring the draft table") {
        val lobby = draft(listOf(creature("Regicide", REGICIDE)), listOf(bird), listOf(owl))
        lobby.pick(a, "Regicide")
        lobby.draftTable!!.chooser shouldBe c
        lobby.makePick(b, emptyList(), 0).shouldBeInstanceOf<PickResult.Error>()
        val old = lobby.draftTable!!.view(lobby, c).revision
        lobby.choose(c, 0)
        lobby.draftTable = Json.decodeFromString<ConspiracyDraft>(Json.encodeToString(lobby.draftTable!!))
        lobby.draftTable!!.view(lobby, a).actions.size shouldBe 4
        lobby.choose(a, 0)
        lobby.makePick(c, emptyList(), 1, old).shouldBeInstanceOf<PickResult.Error>()
        lobby.draftTable!!.view(lobby, b).actions.size shouldBe 3
        lobby.choose(b, 0)
        lobby.players.getValue(a).draftNotes.colors[REGICIDE] shouldBe Color.entries.take(3).toSet()
        lobby.draftTable!!.chooser shouldBe null
    }

    test("Librarian returns to the pack after two picks and Tracker notes its passer") {
        val librarian = creature("Librarian", COGWORK_LIBRARIAN)
        val lobby = draft(listOf(librarian), listOf(hawk, creature("Tracker", COGWORK_TRACKER), bird))
        lobby.pick(a, "Librarian")
        lobby.pick(b, "Hawk")
        lobby.choose(a, 0)
        lobby.draftTable!!.pickCount(lobby, a) shouldBe 2
        lobby.makePick(a, listOf("Bird", "Bird")).shouldBeInstanceOf<PickResult.Error>()
        lobby.pick(a, "Tracker", "Bird")
        lobby.players.getValue(a).draftNotes.trackers shouldBe setOf(b)
        lobby.players.getValue(a).cardPool.map { it.name } shouldBe listOf("Tracker", "Bird")
        lobby.players.getValue(b).currentPack shouldBe listOf(librarian)
        lobby.pick(b, "Librarian")
        lobby.state shouldBe LobbyState.DECK_BUILDING
    }

    test("Vanguard and Animus can both use a creature before it leaves the pool") {
        val lobby = draft(listOf(bird), listOf(owl))
        lobby.draftTable!!.seat(a).active.addAll(listOf(ANIMUS_OF_PREDATION, PALIANO_VANGUARD))
        lobby.pick(a, "Bird")
        lobby.choose(a, 1)
        lobby.choose(a, 1)
        val p = lobby.players.getValue(a)
        p.cardPool.size shouldBe 0
        p.draftNotes.creatureTypes[PALIANO_VANGUARD] shouldBe setOf("Bird")
        p.draftNotes.names[PALIANO_VANGUARD] shouldBe null
        p.draftNotes.creatureKeywords[ANIMUS_OF_PREDATION] shouldBe setOf(Keyword.FLYING)
        p.draftNotes.removed[ANIMUS_OF_PREDATION] shouldBe listOf("Bird")
    }

    test("Animus notes which quality a removed creature has hexproof from") {
        val knight = card("Knight") {
            typeLine = "Creature — Knight"
            power = 2
            toughness = 2
            keywordAbility(KeywordAbility.Hexproof(ProtectionScope.Color(Color.WHITE)))
        }
        val lobby = draft(listOf(knight), listOf(owl))
        lobby.draftTable!!.seat(a).active.add(ANIMUS_OF_PREDATION)
        lobby.pick(a, "Knight")
        lobby.choose(a, 1)
        val notes = lobby.players.getValue(a).draftNotes
        notes.creatureKeywords[ANIMUS_OF_PREDATION].orEmpty().contains(Keyword.HEXPROOF) shouldBe false
        notes.creatureHexproofFrom[ANIMUS_OF_PREDATION] shouldBe setOf(ProtectionScope.Color(Color.WHITE))
    }

    test("Agent takes a pack in order and counts removed cards toward Lurking Automaton") {
        val lobby = draft(listOf(bird, creature("Automaton", LURKING_AUTOMATON)), listOf(owl, hawk))
        val table = lobby.draftTable!!
        table.seat(a).active.addAll(listOf(AGENT_OF_ACQUISITIONS, COGWORK_GRINDER))
        lobby.choose(a, 0)
        lobby.pick(a, "Bird")
        lobby.choose(a, 1)
        lobby.pick(a, "Automaton")
        lobby.choose(a, 0)
        lobby.players.getValue(a).draftNotes.numbers[LURKING_AUTOMATON] shouldBe 2
        lobby.pick(b, "Owl")
        lobby.players.getValue(b).currentPack shouldBe listOf(hawk)
        lobby.pick(b, "Hawk")
        lobby.state shouldBe LobbyState.DECK_BUILDING
    }

    test("Archdemon enforces three random picks including across an auto-pick") {
        val lobby = draft(listOf(creature("Archdemon", ARCHDEMON_OF_PALIANO), bird, owl, hawk), listOf(owl, bird, hawk, owl))
        val table = lobby.draftTable!!
        lobby.pick(a, "Archdemon")
        repeat(3) {
            lobby.autoPickFirstCards(b).shouldBeInstanceOf<PickResult.Success>()
            table.blind(a) shouldBe true
            table.view(lobby, a).actions shouldBe listOf("Draft a random card")
            if (it == 0) lobby.autoPickFirstCards(a) else lobby.choose(a, 0)
        }
        table.blind(a) shouldBe false
        lobby.players.getValue(a).cardPool.size shouldBe 4
        lobby.autoPickFirstCards(b)
        lobby.state shouldBe LobbyState.DECK_BUILDING
    }

    test("Spire Phantasm follows its pack even when the recipient has a different pack open") {
        val lobby = draft(listOf(creature("Phantasm", SPIRE_PHANTASM), bird, hawk), listOf(owl))
        lobby.pick(a, "Phantasm")
        lobby.choose(a, 0)
        lobby.pick(b, "Owl")
        lobby.players.getValue(a).draftNotes.numbers[SPIRE_PHANTASM] shouldBe null
        lobby.pick(b, "Bird")
        lobby.players.getValue(a).draftNotes.numbers[SPIRE_PHANTASM] shouldBe 1
    }

    test("Deal Broker offers and acceptance finish before deck construction") {
        val broker = creature("Broker", DEAL_BROKER)
        val lobby = draft(listOf(broker), listOf(bird))
        lobby.pick(a, "Broker")
        lobby.pick(b, "Bird")
        lobby.state shouldBe LobbyState.DRAFTING
        lobby.choose(a, 1)
        lobby.choose(b, 1)
        lobby.choose(a, 1)
        lobby.state shouldBe LobbyState.DECK_BUILDING
        lobby.players.getValue(a).cardPool shouldBe listOf(bird)
        lobby.players.getValue(b).cardPool shouldBe listOf(broker)
    }

    test("Deal Broker waits for every bid before revealing and transfers the notes") {
        val broker = creature("Broker", DEAL_BROKER)
        val automaton = creature("Automaton", LURKING_AUTOMATON)
        val lobby = draft(listOf(broker), listOf(automaton), listOf(bird))
        lobby.pick(a, "Broker")
        lobby.pick(b, "Automaton")
        lobby.pick(c, "Bird")
        lobby.choose(a, 1)
        lobby.choose(b, 1)
        lobby.draftTable!!.view(lobby, c).entries.any { "offered Automaton" in it } shouldBe false
        lobby.choose(c, 0)
        lobby.draftTable!!.view(lobby, c).entries.any { "offered Automaton" in it } shouldBe true
        lobby.choose(a, 1)
        lobby.players.getValue(a).draftNotes.numbers[LURKING_AUTOMATON] shouldBe 1
        lobby.players.getValue(b).draftNotes.numbers[LURKING_AUTOMATON] shouldBe null
    }

    test("Cogwork Spy can look at a face-down removal without sharing it with the table") {
        val lobby = draft(listOf(creature("Spy", COGWORK_SPY), bird), listOf(owl), listOf(hawk))
        val table = lobby.draftTable!!
        lobby.pick(a, "Spy")
        lobby.pick(b, "Owl")
        table.seat(b).active.add(COGWORK_GRINDER)
        lobby.pick(b, "Bird")
        table.chooser shouldBe a
        lobby.choose(a, 1)
        lobby.choose(b, 1)
        table.view(lobby, a).entries.any { "Bea drafted Bird" in it } shouldBe true
        table.view(lobby, c).entries.none { "Bird" in it } shouldBe true
        table.view(lobby, c).notes.none { "Bird" in it } shouldBe true
    }

    test("removing a face-up card disables its draft ability") {
        val lobby = draft(listOf(creature("Archdemon", ARCHDEMON_OF_PALIANO)), listOf(bird))
        val table = lobby.draftTable!!
        table.seat(a).active.add(ANIMUS_OF_PREDATION)
        lobby.pick(a, "Archdemon")
        lobby.choose(a, 1)
        table.blind(a) shouldBe false
        table.seat(a).active shouldBe listOf(ANIMUS_OF_PREDATION)
        lobby.players.getValue(a).cardPool.size shouldBe 0
    }

    test("Operative skips a future booster and the skipped seat can inspect it") {
        val lobby = draft(listOf(bird, hawk), listOf(owl, creature("Finch")))
        val table = lobby.draftTable!!
        table.seat(a).active.add(LEOVOLDS_OPERATIVE)
        lobby.choose(a, 0)
        lobby.pick(a, "Bird", "Hawk")
        lobby.pick(b, "Owl")
        table.view(lobby, a).entries.any { "Finch" in it } shouldBe true
        lobby.pick(b, "Finch")
        lobby.state shouldBe LobbyState.DECK_BUILDING
    }

    test("the passer chooses among Dredgers even when both have unopened packs") {
        val lobby = draft(listOf(bird), listOf(owl), listOf(hawk, creature("Finch")))
        val table = lobby.draftTable!!
        table.seat(a).active.add(CANAL_DREDGER)
        table.seat(b).active.add(CANAL_DREDGER)
        lobby.pick(c, "Hawk")
        table.view(lobby, c).actions shouldBe listOf("Ada", "Bea")
        lobby.choose(c, 1)
        lobby.pick(b, "Owl")
        lobby.players.getValue(b).currentPack!!.single().name shouldBe "Finch"
    }

    test("Sneak fixes an unopened pack, Aether Searcher notes the next round's card after a restart") {
        val searcher = creature("Searcher", AETHER_SEARCHER)
        val first = draft(listOf(searcher), listOf(owl))
        first.boosterCount = 2
        first.unopened["2/Ada"] = listOf(bird)
        first.unopened["2/Bea"] = listOf(hawk)
        val table = first.draftTable!!
        table.seat(a).active.add(WHISPERGEAR_SNEAK)
        val look = table.view(first, a).actions.indexOfFirst { "Ada" in it }
        first.choose(a, look)
        table.view(first, a).entries.any { "Bird" in it } shouldBe true
        table.view(first, b).entries.none { "Bird" in it } shouldBe true
        first.pick(a, "Searcher")
        val saved = Json.decodeFromString<PersistentTournamentLobby>(Json.encodeToString(first.toPersistent()))
        val registry = CardRegistry().also { it.register(listOf(searcher, bird, hawk, owl)) }
        val (lobby, _) = restoreTournamentLobby(saved, registry, BoosterGenerator(emptyMap()))
        lobby.pick(b, "Owl")
        lobby.currentPackNumber shouldBe 2
        lobby.pick(a, "Bird")
        lobby.players.getValue(a).draftNotes.names[AETHER_SEARCHER] shouldBe setOf("Bird")
        lobby.draftTable!!.view(lobby, b).notes.any { "Bird" in it } shouldBe true
    }

    test("a blind second pick replaces the preselected card in a multi-pick draft") {
        val lobby = draft(listOf(creature("Archdemon", ARCHDEMON_OF_PALIANO), bird, owl), listOf(hawk))
        lobby.picksPerRound = 2
        lobby.pick(a, "Archdemon", "Bird")
        lobby.players.getValue(a).cardPool.size shouldBe 1
        lobby.choose(a, 0)
        lobby.players.getValue(a).cardPool.size shouldBe 2
        lobby.draftTable!!.seat(a).blind shouldBe listOf(2)
    }

    test("a seat skipping its pack still hands a last card to Canal Dredger") {
        val lobby = draft(listOf(bird, owl), listOf(hawk, creature("Finch")), listOf(hawk, bird))
        val table = lobby.draftTable!!
        lobby.pick(a, "Bird")
        table.seat(a).active.add(CANAL_DREDGER)
        table.seat(b).skipPacks = 1
        lobby.pick(b, "Hawk")
        val dredger = lobby.players.getValue(a)
        dredger.currentPack!!.single().name shouldBe "Finch"
        dredger.packQueue.single().single().name shouldBe "Owl"
        lobby.players.getValue(c).packQueue.size shouldBe 0
    }

    test("a changed optional menu rejects a stale action but not a card pick") {
        val lobby = draft(listOf(bird, hawk), listOf(owl, creature("Finch")), listOf(hawk, owl))
        val table = lobby.draftTable!!
        table.seat(a).active.add(WHISPERGEAR_SNEAK)
        val seen = table.view(lobby, a).revision
        lobby.pick(c, "Hawk")
        lobby.pick(b, "Owl")
        (table.view(lobby, a).revision > seen) shouldBe true
        lobby.makePick(a, emptyList(), 0, seen).shouldBeInstanceOf<PickResult.Error>()
        lobby.makePick(a, listOf("Bird"), null, seen).shouldBeInstanceOf<PickResult.Success>()
        lobby.makePick(a, listOf("Owl"), null, seen).shouldBeInstanceOf<PickResult.Error>()
    }

    test("a player who quits keeps a seat that plays itself, so packs pass through it") {
        val lobby = draft(listOf(bird, owl, hawk), listOf(owl, hawk, bird), listOf(hawk, bird, owl))
        lobby.vacateDraftSeat(b, permanent = true)
        lobby.players.getValue(b).cardPool.size shouldBe 1
        lobby.players.getValue(b).identity.currentLobbyId shouldBe null
        lobby.wasPlayerInTournament(b) shouldBe false
        lobby.pick(a, "Bird")
        lobby.players.getValue(b).cardPool.size shouldBe 2
        repeat(2) { lobby.autoPickFirstCards(c) }
        lobby.autoPickFirstCards(a)
        lobby.state shouldBe LobbyState.DRAFTING
        repeat(2) { for (id in listOf(a, c)) if (lobby.players.getValue(id).currentPack != null) lobby.autoPickFirstCards(id) }
        lobby.state shouldBe LobbyState.DECK_BUILDING
        lobby.players.keys.toSet() shouldBe setOf(a, c)
        lobby.players.values.sumOf { it.cardPool.size } shouldBe 6
    }

    test("a leaver who owes the table a choice doesn't hold it up") {
        val lobby = draft(listOf(creature("Regicide", REGICIDE), bird), listOf(owl, bird), listOf(hawk, bird))
        lobby.pick(a, "Regicide")
        lobby.draftTable!!.chooser shouldBe c
        lobby.vacateDraftSeat(c, permanent = true)
        lobby.draftTable!!.chooser shouldBe a
        lobby.choose(a, 0)
        lobby.choose(b, 0)
        lobby.draftTable!!.chooser shouldBe null
        lobby.players.getValue(a).draftNotes.colors[REGICIDE]!!.size shouldBe 3
        // The vacated seat resumes picking only once every choice is made.
        lobby.players.getValue(c).cardPool.size shouldBe 1
    }

    test("a leaver's face-up cards stay on the table, and the host seat moves on") {
        val lobby = draft(listOf(bird, owl), listOf(hawk, creature("Finch"), owl, bird))
        val table = lobby.draftTable!!
        table.seat(a).active.add(CANAL_DREDGER)
        lobby.isHost(a) shouldBe true
        lobby.vacateDraftSeat(a, permanent = true)
        lobby.isHost(b) shouldBe true
        table.view(lobby, b).faceUp.single() shouldBe "Ada • Canal Dredger"
        lobby.pick(b, "Hawk")
        lobby.players.getValue(a).cardPool.map { it.name } shouldBe listOf("Bird", "Owl", "Finch")
        lobby.pick(b, "Owl")
        lobby.state shouldBe LobbyState.DECK_BUILDING
        lobby.players.keys.toSet() shouldBe setOf(b)
    }

    test("a disconnected player can return to a seat that played itself") {
        val lobby = draft(listOf(bird, owl), listOf(hawk, creature("Finch")))
        lobby.vacateDraftSeat(a, permanent = false)
        lobby.players.getValue(a).cardPool shouldBe listOf(bird)
        lobby.isSeatVacant(a) shouldBe true
        lobby.rejoinPlayer(PlayerIdentity(playerId = a, playerName = "Ada")) shouldBe true
        lobby.isSeatVacant(a) shouldBe false
        lobby.pick(b, "Hawk")
        lobby.players.getValue(a).currentPack!!.single().name shouldBe "Finch"
    }
})

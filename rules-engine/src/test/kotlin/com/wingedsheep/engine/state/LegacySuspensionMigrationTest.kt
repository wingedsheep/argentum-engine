package com.wingedsheep.engine.state

import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PendingDecision
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.core.engineSerializersModule
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Effect
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class LegacySuspensionMigrationTest : ScenarioTestBase() {
    private val json = Json {
        serializersModule = engineSerializersModule
        allowStructuredMapKeys = true
        encodeDefaults = true
    }

    init {
        for (fixture in listOf("nested-may", "repeat-while", "suspended-mana-window", "free-cast-target")) {
            test("legacy $fixture loads without allocation and resumes the captured response trace") {
                val original = fixtureObject(fixture, "state.json")
                val manifest = fixtureObject(fixture, "manifest.json")
                manifest.getValue("sourceRevision").jsonPrimitive.content shouldBe
                    "fba4b704cb213843a1420809e0cf6aee656045c9"
                manifest.getValue("verified") shouldBe JsonPrimitive(true)
                var state = json.decodeFromString<GameState>(original.toString())
                state.zoneReturns shouldBe emptyList()
                state.regenerationsThisTurn shouldBe emptyList()
                state.playerActionPermissions shouldBe emptyList()
                state.damageReplacementChoices shouldBe emptyList()
                state.damageReplacementRevealOriginals shouldBe emptyMap()
                state.damageReplacementRevealTimestamp shouldBe null
                state.turnOrderReversed shouldBe false
                state.lastRegularTurnPlayerId shouldBe null
                assertTurnTrackingDefaults(state)
                state.nextRoutingId shouldBe original.getValue("nextRoutingId").jsonPrimitive.content.toLong()
                state.pendingDecision shouldBe json.decodeFromString<PendingDecision>(original.getValue("pendingDecision").toString())

                // The reader changes only suspension representation. Entity state, RNG, counters,
                // permissions, and all other saved fields are retained exactly on initial load.
                // Object identity, zone returns and the waiting-trigger queue postdate these
                // captures. Compare the saved fields after checking that the new return
                // bookkeeping starts empty.
                val encoded = encodeState(state)
                withoutPostCaptureCardDefaults(JsonObject(encoded - "continuationStack" - POST_CAPTURE_FIELDS)) shouldBe
                    JsonObject(original - "continuationStack" - "pendingDecision" - RENAMED_FIELDS)
                assertCurrentRoundTrip(state)

                val actions = json.decodeFromString<List<GameAction>>(fixtureText(fixture, "actions.json"))
                for ((index, recorded) in actions.withIndex()) {
                    val action = if (recorded is SubmitDecision) {
                        val question = checkNotNull(state.pendingDecision)
                        if (index == 0) question.id shouldBe recorded.response.decisionId
                        // New automatic work allocates no routing IDs. Only subsequent response
                        // routing is rebound; the recorded player and complete choice payload stay.
                        recorded.copy(response = recorded.response.withDecisionId(question.id))
                    } else recorded
                    val result = actionProcessor.process(state, action).result
                    result.error shouldBe null
                    state = result.state
                    val expected = json.decodeFromString<GameState>(fixtureText(fixture, "after-${index + 1}.json"))
                        .withCapturedCastCost(fixture)
                    normalizeRouting(encodeState(state), root = true) shouldBe
                        normalizeRouting(encodeState(expected), root = true)
                    assertCurrentRoundTrip(state)
                }
            }
        }

        test("default-omitting parent cycling snapshot loads and completes its deferred draw") {
            val fixture = "compact-cycling"
            val compactJson = Json(json) { encodeDefaults = false }
            val original = fixtureObject(fixture, "state.json")
            val manifest = fixtureObject(fixture, "manifest.json")
            manifest.getValue("sourceRevision").jsonPrimitive.content shouldBe
                "fba4b704cb213843a1420809e0cf6aee656045c9"
            manifest.getValue("encodeDefaults") shouldBe JsonPrimitive(false)
            manifest.getValue("verified") shouldBe JsonPrimitive(true)
            val oldDraw = fixtureStack(fixture).first().jsonObject
            oldDraw.getValue("type") shouldBe JsonPrimitive(CORE + "CycleDrawContinuation")
            oldDraw.containsKey("decisionId") shouldBe false

            val state = json.decodeFromString<GameState>(original.toString())
            state.zoneReturns shouldBe emptyList()
            assertTurnTrackingDefaults(state)
            state.nextRoutingId shouldBe original.getValue("nextRoutingId").jsonPrimitive.content.toLong()
            state.pendingDecision shouldBe json.decodeFromString<PendingDecision>(original.getValue("pendingDecision").toString())
            val compact = compactJson.parseToJsonElement(compactJson.encodeToString(state)).jsonObject
            JsonObject(compact - "continuationStack" - POST_CAPTURE_FIELDS) shouldBe
                JsonObject(original - "continuationStack" - "pendingDecision")
            assertCurrentRoundTrip(state)

            val action = json.decodeFromString<List<GameAction>>(fixtureText(fixture, "actions.json")).single()
            val result = actionProcessor.process(state, action).result
            result.error shouldBe null
            result.state.copy(controlAtTurnStart = null, untappedAtTurnStart = null, controlAtUpkeepStart = emptyMap()) shouldBe
                json.decodeFromString<GameState>(fixtureText(fixture, "after-1.json"))
                    .withCapturedCyclingDraw(action.playerId)
            result.events shouldBe json.decodeFromString<List<GameEvent>>(fixtureText(fixture, "events-1.json"))
            result.state.pendingDecision shouldBe null
            result.state.continuationStack shouldBe emptyList()
            result.state.getHand(action.playerId).size shouldBe 1
            result.state.getLibrary(action.playerId).size shouldBe 1
        }

        test("a retired mana-value target cap lifts to the property-general total cap") {
            val amount = JsonObject(mapOf("type" to JsonPrimitive("Fixed"), "amount" to JsonPrimitive(6)))
            val script = RetiredSdkTypeLift.lift(JsonObject(mapOf("totalManaValueAtMost" to amount))).jsonObject
            script shouldBe JsonObject(mapOf("totalAtMost" to JsonObject(mapOf(
                "property" to JsonPrimitive("MANA_VALUE"), "amount" to amount,
            ))))
            val pause = RetiredSdkTypeLift.lift(JsonObject(mapOf("totalManaValueAtMost" to JsonPrimitive(6)))).jsonObject
            pause shouldBe JsonObject(mapOf("totalCap" to JsonPrimitive(6), "totalCapLabel" to JsonPrimitive("mana value")))
            RetiredSdkTypeLift.lift(JsonObject(mapOf("totalManaValueAtMost" to JsonNull))) shouldBe JsonObject(emptyMap())
        }

        test("legacy active answer still requires its response identity") {
            val old = fixtureObject("nested-may", "state.json")
            val stack = fixtureStack("nested-may").toMutableList()
            stack[stack.lastIndex] = JsonObject(stack.last().jsonObject - "decisionId")
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack))))
        }

        test("legacy mana reopen still requires its saved association identity") {
            val old = fixtureObject("suspended-mana-window", "state.json")
            val stack = fixtureStack("suspended-mana-window").toMutableList()
            stack[1] = JsonObject(stack[1].jsonObject - "decisionId")
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack))))
        }

        test("legacy repeat decision becomes an answer carrying an automatic loop") {
            val state = json.decodeFromString<GameState>(fixtureText("repeat-while", "state.json"))
            val suspension = encodedStack(state).last().jsonObject
            suspension.getValue("type") shouldBe JsonPrimitive(CORE + "Suspension")
            val answer = suspension.getValue("answer").jsonObject
            answer.getValue("type") shouldBe JsonPrimitive(CORE + "RepeatWhileDecisionContinuation")
            val loop = answer.getValue("loop").jsonObject
            loop.containsKey("phase") shouldBe false
            loop.containsKey("decisionId") shouldBe false
            loop.getValue("body") shouldBe fixtureStack("repeat-while").last().jsonObject.getValue("body")
        }

        test("legacy hidden payment question is paired inside its reopen frame") {
            val state = json.decodeFromString<GameState>(fixtureText("suspended-mana-window", "state.json"))
            val migrated = encodedStack(state)
            migrated.size shouldBe 2
            val reopen = migrated.first().jsonObject
            reopen.getValue("type") shouldBe JsonPrimitive(CORE + "ReopenManaPaymentDecisionContinuation")
            val saved = reopen.getValue("suspension").jsonObject
            val original = fixtureStack("suspended-mana-window")
            // Compared on the captured keys: a field the decision gained since (defaulted on decode,
            // e.g. suggestedPhyrexianLifePayments) is not the reader's doing.
            val savedQuestion = JsonObject(
                original[1].jsonObject.getValue("decision").jsonObject + ("type" to JsonPrimitive("SelectManaSourcesDecision"))
            )
            restrictTo(saved.getValue("question"), savedQuestion) shouldBe savedQuestion
            // Every field the legacy frame carried survives untouched. Fields added since the
            // capture (object identity's, and anything later) decode to their defaults and are
            // not the reader's doing, so the comparison is restricted to the captured shape. The
            // capture predates the trigger-fact record, so its flat trigger keys are compared as the
            // reader lifts them (LegacyTriggerContextLift) — all null here, so they simply fold away.
            val capturedAnswer = LegacyTriggerContextLift.lift(JsonObject(original[0].jsonObject - "decisionId")).jsonObject
            restrictTo(saved.getValue("answer"), capturedAnswer) shouldBe capturedAnswer
            // Same rule for the pending question: fields added to the decision since the capture
            // (ChooseColorDecision.maxColors) decode to their defaults, so compare the captured shape.
            val legacyQuestion = fixtureObject("suspended-mana-window", "state.json").getValue("pendingDecision")
            restrictTo(migrated.last().jsonObject.getValue("question"), legacyQuestion) shouldBe legacyQuestion
        }

        test("legacy combat question is retained once and the duplicate answer shape is removed") {
            val original = legacyCombatState()
            val state = json.decodeFromString<GameState>(original.toString())
            state.zoneReturns shouldBe emptyList()
            state.nextRoutingId shouldBe original.getValue("nextRoutingId").jsonPrimitive.content.toLong()
            val suspension = encodedStack(state).last().jsonObject
            suspension.getValue("question") shouldBe json.parseToJsonElement(
                json.encodeToString(json.decodeFromString<PendingDecision>(original.getValue("pendingDecision").toString()))
            )
            suspension.getValue("answer").jsonObject.containsKey("decisionShape") shouldBe false
            assertCurrentRoundTrip(state)
        }

        test("legacy combat answer cannot silently replace a different represented question") {
            val original = legacyCombatState()
            val question = original.getValue("pendingDecision").jsonObject
            expectMalformed(JsonObject(original + (
                "pendingDecision" to JsonObject(question + ("prompt" to JsonPrimitive("A different question")))
            )))
        }

        test("legacy active question with a mismatched top answer fails explicitly") {
            val old = fixtureObject("nested-may", "state.json")
            val mismatched = JsonObject(old.getValue("pendingDecision").jsonObject + ("id" to JsonPrimitive("other-question")))
            expectMalformed(JsonObject(old + ("pendingDecision" to mismatched)))
        }

        test("legacy active question without an answer fails explicitly") {
            val old = fixtureObject("nested-may", "state.json")
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(emptyList()))))
        }

        test("legacy unanswered frame without any represented question fails explicitly") {
            val old = fixtureObject("nested-may", "state.json")
            expectMalformed(JsonObject(old + ("pendingDecision" to JsonNull)))
        }

        test("legacy active question cannot skip automatic work to find an answer") {
            val old = fixtureObject("nested-may", "state.json")
            val stack = fixtureStack("nested-may")
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack + stack.first()))))
        }

        test("legacy mana reopen cannot claim a different lower answer") {
            val old = fixtureObject("suspended-mana-window", "state.json")
            val stack = fixtureStack("suspended-mana-window").toMutableList()
            stack[0] = JsonObject(stack[0].jsonObject + ("decisionId" to JsonPrimitive("other-payment")))
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack))))
        }

        test("legacy mana reopen requires its saved question") {
            val old = fixtureObject("suspended-mana-window", "state.json")
            val stack = fixtureStack("suspended-mana-window").toMutableList()
            stack[1] = JsonObject(stack[1].jsonObject - "decision")
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack))))
        }

        test("legacy repeat with an unknown phase fails explicitly") {
            val old = fixtureObject("repeat-while", "state.json")
            val stack = fixtureStack("repeat-while").toMutableList()
            stack[stack.lastIndex] = JsonObject(stack.last().jsonObject + ("phase" to JsonPrimitive("UNKNOWN")))
            expectMalformed(JsonObject(old + ("continuationStack" to JsonArray(stack))))
        }

        test("a retired next-spell uncounterable rider lifts to the general next-spell rider") {
            val filter = json.encodeToJsonElement(GameObjectFilter.serializer(), GameObjectFilter.Creature)
            val lifted = RetiredSdkTypeLift.lift(JsonObject(mapOf(
                "type" to JsonPrimitive("MakeNextSpellUncounterable"), "spellFilter" to filter,
            )))
            json.decodeFromJsonElement(Effect.serializer(), lifted) shouldBe
                Effects.MakeNextSpellUncounterable(GameObjectFilter.Creature)
        }

        test("legacy migration does not silently ignore unrelated unknown payload fields") {
            val old = fixtureObject("nested-may", "state.json")
            val stack = fixtureStack("nested-may").toMutableList()
            stack[stack.lastIndex] = JsonObject(stack.last().jsonObject + ("unknownPayload" to JsonPrimitive(true)))
            shouldThrow<SerializationException> {
                json.decodeFromString<GameState>(JsonObject(old + ("continuationStack" to JsonArray(stack))).toString())
            }
        }
    }

    /** Synthetic representation fixture: migration needs no gameplay or combat execution. */
    private fun legacyCombatState(): JsonObject {
        val state = fixtureObject("nested-may", "state.json")
        val previous = state.getValue("pendingDecision").jsonObject
        val question = JsonObject(mapOf(
            "type" to JsonPrimitive("CombatResolutionDecision"),
            "id" to previous.getValue("id"),
            "playerId" to previous.getValue("playerId"),
            "prompt" to JsonPrimitive("Assign combat damage"),
            "context" to previous.getValue("context"),
            "firstStrike" to JsonPrimitive(false),
            "attackers" to JsonArray(emptyList()),
            "blockers" to JsonArray(emptyList()),
            "defenders" to JsonArray(emptyList()),
            "edges" to JsonArray(emptyList()),
        ))
        val answer = JsonObject(mapOf(
            "type" to JsonPrimitive(CORE + "CombatResolutionContinuation"),
            "decisionId" to previous.getValue("id"),
            "firstStrike" to JsonPrimitive(false),
            "pendingChoosers" to JsonArray(listOf(previous.getValue("playerId"))),
            "decisionShape" to JsonObject(question - "type"),
        ))
        return JsonObject(state + mapOf(
            "pendingDecision" to question,
            "continuationStack" to JsonArray(listOf(answer)),
        ))
    }

    private fun expectMalformed(state: JsonObject) {
        shouldThrow<LegacySuspensionSerializationException> { json.decodeFromString<GameState>(state.toString()) }
    }

    private fun assertTurnTrackingDefaults(state: GameState) {
        state.monarchAtTurnStart shouldBe null
        state.initiativeAtTurnStart shouldBe null
        state.barredFromMonarchThisTurn shouldBe emptySet()
        state.notedExileManaValues shouldBe emptyMap()
        state.specialActionsThisTurn shouldBe emptyMap()
        state.dieResultsThisTurn shouldBe emptyMap()
        state.planarRollsThisTurn shouldBe emptyMap()
        state.usedDieModifiers shouldBe emptySet()
        state.attractionDecks shouldBe emptyMap()
        state.attractionsVisitedThisTurn shouldBe emptyMap()
        state.phasingHistory shouldBe emptyList()
        state.sectors shouldBe emptyMap()
        state.restrictBlockingToSectorThisTurn shouldBe false
        state.stickerSheets shouldBe emptyMap()
    }

    private fun assertCurrentRoundTrip(state: GameState) {
        val encoded = encodeState(state)
        encoded.containsKey("pendingDecision") shouldBe false
        containsObsoleteId(encoded.getValue("continuationStack")) shouldBe false
        json.decodeFromString<GameState>(encoded.toString()) shouldBe state
    }

    private fun containsObsoleteId(value: JsonElement): Boolean = when (value) {
        is JsonObject -> value.containsKey("decisionId") || value.values.any(::containsObsoleteId)
        is JsonArray -> value.any(::containsObsoleteId)
        else -> false
    }

    /**
     * Preserve the captured state and payload identities; normalize routing and omit control history,
     * which postdates this trace and is verified by ControlHistoryTest and scenario tests.
     * Source-choice target references also postdate the trace; ChosenSourceDamageRedirectionTest
     * independently verifies their capture, retention after departure and serialization.
     */
    private fun normalizeRouting(value: JsonElement, root: Boolean = false): JsonElement = when (value) {
        is JsonObject -> JsonObject(((if (root) value - "controlAtTurnStart" - "untappedAtTurnStart" - "controlAtUpkeepStart" else value) - "targetObjectRefs" - "referencedObjects" - "manaUnits" -
            // The graveyard turn history (Crawling Sensation) postdates the capture, as does the
            // per-card stamp on a resolved spell; the rules suite pins both.
            "com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardThisTurnComponent" -
            "com.wingedsheep.engine.state.components.player.ControlledCardTypesPutIntoGraveyardThisTurnComponent" -
            // Its per-origin count (Cruel Calculations, Welcome the Dead) too.
            "com.wingedsheep.engine.state.components.player.CardsPutIntoGraveyardByOriginThisTurnComponent" -
            // So does the per-owner card-type record of permanents put into a graveyard from the
            // battlefield; KamiOfTransienceScenarioTest pins it.
            "com.wingedsheep.engine.state.components.player.CardTypesPutIntoGraveyardFromBattlefieldThisTurnComponent" -
            // Its hand-destination sibling too; MilesOBrienTransporterOpsScenarioTest pins it.
            "com.wingedsheep.engine.state.components.player.CardTypesReturnedToHandFromBattlefieldThisTurnComponent" -
            // The game-long spell count postdates the capture too; SpellsCastThisGameTest pins it.
            "com.wingedsheep.engine.state.components.player.SpellsCastThisGameComponent" -
            "com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent").mapValues { (key, child) ->
            when {
                // Captured ownership also postdates these traces; SourceOwnerLastKnownTest pins it.
                // Departure object references postdate these historical traces. EnlistTest
                // checks that the captured reference preserves the old object's power across a blink.
                // Snapshot names were captured later; DepartedSourceCounterPaymentTest pins the
                // actual departure metadata and masked prompts. Keep historical input fixtures intact.
                // The zone it left for postdates them too; AttachedHostDepartureTriggerTest pins it.
                key == "snapshot" && value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.battlefield.LastKnownPermanentComponent"
                ) -> normalizeRouting(JsonObject(child.jsonObject - "objectRef" - "name" - "ownerId" - "leftTo"))
                root && key == "nextRoutingId" -> JsonPrimitive(0)
                key == "question" && "answer" in value -> {
                    val question = child.jsonObject
                    // A mana payment's auto-pay check postdates these traces; ManaPaymentTest pins it.
                    JsonObject(question - "autoPaySucceeds" + ("id" to JsonPrimitive("<question-routing>")))
                }
                else -> normalizeRouting(child)
            }
        })
        is JsonArray -> JsonArray(value.map { normalizeRouting(it) })
        else -> value
    }

    /**
     * Added copiable rules data postdates the capture; old identities must default those lists empty.
     * Likewise a may-play permission's later `spendAsAnyColor` / `withAnyManaColor` / `castColorCount` riders and the card's later
     * `hasCycling` / `hasKicker` flags must default false, and its `startingLoyaltyOverride` null.
     */
    private fun withoutPostCaptureCardDefaults(value: JsonElement): JsonElement = when (value) {
        is JsonObject -> {
            val fields = if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.identity.CardComponent"
                )) {
                value.getValue("flipSide") shouldBe JsonNull
                value.getValue("copyNumericKeywords") shouldBe JsonArray(emptyList())
                value.getValue("copyStaticAbilities") shouldBe JsonArray(emptyList())
                value.getValue("copyWardCosts") shouldBe JsonArray(emptyList())
                value.getValue("copyTriggeredAbilities") shouldBe JsonArray(emptyList())
                value.getValue("copyActivatedAbilities") shouldBe JsonArray(emptyList())
                value.getValue("manaSpendingGrants") shouldBe JsonArray(emptyList())
                value.getValue("hasCycling") shouldBe JsonPrimitive(false)
                value.getValue("hasKicker") shouldBe JsonPrimitive(false)
                value.getValue("hasDoctorsCompanion") shouldBe JsonPrimitive(false)
                value.getValue("creatureOutsideBattlefield") shouldBe JsonNull
                value.getValue("startingLoyaltyOverride") shouldBe JsonNull
                value - "startingLoyaltyOverride" - "copyStaticAbilities" - "copyNumericKeywords" - "flipSide" - "copyWardCosts" - "copyTriggeredAbilities" - "copyActivatedAbilities" - "manaSpendingGrants" - "hasCycling" - "hasKicker" -
                    "hasDoctorsCompanion" - "creatureOutsideBattlefield"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.identity.PlayerComponent"
                )) {
                value.getValue("startingDeckSize") shouldBe JsonPrimitive(0)
                value - "startingDeckSize"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.player.ManaPoolComponent"
                )) {
                // Snow-mana tracking (CR 107.4h) postdates the capture.
                value.getValue("snowMana") shouldBe JsonObject(emptyMap())
                value.getValue("snowColorless") shouldBe JsonPrimitive(0)
                // Exact mana-source units postdate this trace; ActivationManaProvenanceTest
                // separately verifies their consumption, retention and round-trip serialization.
                value - "snowMana" - "snowColorless" - "manaUnits"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.player.LandDropsComponent"
                )) {
                // The direct lands-played count postdates the capture.
                value.getValue("playedThisTurn") shouldBe JsonPrimitive(0)
                value - "playedThisTurn"
            } else if ("spendAsAnyColor" in value && "playsRemaining" in value) {
                // MayPlayPermission's any-color, colorless-as-any-color, face-down, once-per-turn,
                // color-count, spell-type, type history, play-cap and step-keyed expiry riders postdate the capture.
                value.getValue("playsRemaining") shouldBe JsonNull
                value.getValue("expiresAtStep") shouldBe JsonNull
                value.getValue("withAnyManaColor") shouldBe JsonPrimitive(false)
                value.getValue("spendAsAnyColor") shouldBe JsonNull
                value.getValue("castFaceDown") shouldBe JsonPrimitive(false)
                value.getValue("turnsFaceUpInstead") shouldBe JsonPrimitive(false)
                value.getValue("oncePerTurn") shouldBe JsonPrimitive(false)
                value.getValue("castColorCount") shouldBe JsonNull
                value.getValue("castSpellTypes") shouldBe JsonNull
                value.getValue("castTypeHistory") shouldBe JsonNull
                value.getValue("genericCostReduction") shouldBe JsonPrimitive(0)
                value.getValue("grantsUndaunted") shouldBe JsonPrimitive(false)
                value.getValue("withoutPayingManaCost") shouldBe JsonPrimitive(false)
                value - "withAnyManaColor" - "spendAsAnyColor" - "castFaceDown" - "turnsFaceUpInstead" - "oncePerTurn" -
                    "castColorCount" - "castSpellTypes" - "castTypeHistory" - "playsRemaining" - "expiresAtStep" -
                    "genericCostReduction" - "grantsUndaunted" - "withoutPayingManaCost"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.stack.SpellOnStackComponent"
                )) {
                // The turns-face-up-instead rider (Illusionary Mask) and the departed-convoker
                // last-known information postdate the capture.
                value.getValue("turnsFaceUpInstead") shouldBe JsonPrimitive(false)
                value.getValue("convokedLastKnown") shouldBe JsonObject(emptyMap())
                value - "turnsFaceUpInstead" - "convokedLastKnown"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent"
                )) {
                // The recorded activation payment postdates the capture.
                value - "manaSpent"
            } else if (value["type"] == JsonPrimitive(
                    "com.wingedsheep.engine.state.components.identity.PlayWithoutPayingCostComponent"
                )) {
                // The turn-keyed waiver expiry (Ignite the Future) and its step key postdate the capture.
                value.getValue("expiresAfterTurn") shouldBe JsonNull
                value.getValue("expiryControllerId") shouldBe JsonNull
                value.getValue("expiresAtStep") shouldBe JsonNull
                value - "expiresAfterTurn" - "expiryControllerId" - "expiresAtStep"
            } else if (value["type"] == JsonPrimitive("MoveToZone")) {
                // The entering-attack defender choice (ninjutsu, CR 702.49c) and the as-it-enters
                // characteristics (Dance of the Manse) postdate the capture.
                value.getValue("attackDefender") shouldBe JsonPrimitive("JOIN_SOURCE")
                value.getValue("entersWith") shouldBe JsonNull
                // The delayed-until-an-untap-step rider postdates the capture too.
                value.getValue("duringNextUntapOf") shouldBe JsonNull
                value.getValue("foretellCost") shouldBe JsonNull
                // The captured single entry counter (`addCounterType`/`addCounterIf`, both null
                // here) is now the `entryCounters` list; RetiredSdkTypeLift rewrote it on load.
                value.getValue("entryCounters") shouldBe JsonArray(emptyList())
                JsonObject(value - "attackDefender" - "entersWith" - "duringNextUntapOf" - "foretellCost" - "entryCounters" +
                    ("addCounterType" to JsonNull) + ("addCounterIf" to JsonNull))
            } else value
            JsonObject(fields.mapValues { withoutPostCaptureCardDefaults(it.value) })
        }
        is JsonArray -> JsonArray(value.map(::withoutPostCaptureCardDefaults))
        else -> value
    }

    /** [actual] narrowed to the keys [shape] has, at every depth — additions are ignored. */
    private fun restrictTo(actual: JsonElement, shape: JsonElement): JsonElement = when {
        actual is JsonObject && shape is JsonObject ->
            JsonObject(actual.filterKeys { it in shape }.mapValues { restrictTo(it.value, shape.getValue(it.key)) })
        actual is JsonArray && shape is JsonArray && actual.size == shape.size ->
            JsonArray(actual.mapIndexed { i, child -> restrictTo(child, shape[i]) })
        else -> actual
    }

    private fun encodeState(state: GameState): JsonObject = json.parseToJsonElement(json.encodeToString(state)).jsonObject
    private fun encodedStack(state: GameState): JsonArray = encodeState(state).getValue("continuationStack") as JsonArray
    private fun fixtureStack(fixture: String): JsonArray = fixtureObject(fixture, "state.json").getValue("continuationStack") as JsonArray
    private fun fixtureObject(fixture: String, name: String): JsonObject =
        withoutRetiredFields(json.parseToJsonElement(fixtureText(fixture, name))).jsonObject

    /**
     * Fields these captures carry that the engine has since retired. A may-play permission's
     * `singleUse` flag became the `playsRemaining` cap; every captured permission is uncapped, so the
     * flag is false and drops out (its replacement defaults to null). Its `landEntersTapped` flag
     * became the `entersTapped` filter; every captured permission's flag is false, which is a null
     * filter. A target pause's `totalManaValueAtMost` cap became `totalCap`; every captured one is
     * uncapped (null), which drops out.
     */
    private fun withoutRetiredFields(value: JsonElement): JsonElement = when (value) {
        is JsonObject -> {
            if ("singleUse" in value) value.getValue("singleUse") shouldBe JsonPrimitive(false)
            val lifted = if ("landEntersTapped" in value) {
                value.getValue("landEntersTapped") shouldBe JsonPrimitive(false)
                JsonObject(value - "landEntersTapped" + ("entersTapped" to JsonNull))
            } else value
            if ("totalManaValueAtMost" in value) value.getValue("totalManaValueAtMost") shouldBe JsonNull
            JsonObject((lifted - "singleUse" - "totalManaValueAtMost").mapValues { (_, child) -> withoutRetiredFields(child) })
        }
        is JsonArray -> JsonArray(value.map { withoutRetiredFields(it) })
        else -> value
    }
    private fun fixtureText(fixture: String, name: String): String =
        checkNotNull(javaClass.getResource("/legacy-suspensions/$fixture/$name")) { "Missing captured fixture $fixture/$name" }.readText()

    companion object {
        private const val CORE = "com.wingedsheep.engine.core."

        /** Saved fields renamed or dropped since these captures (by GameStateSerializer); all captured empty. */
        private val RENAMED_FIELDS = setOf("pendingUncounterableSpells", "optionalDamageRedirectChoices")

        /** Fields introduced after these captures; decoding supplies their defaults. */
        private val POST_CAPTURE_FIELDS = setOf(
            "turnOrderReversed", "lastRegularTurnPlayerId",
            "monarchAtTurnStart", "initiativeAtTurnStart", "barredFromMonarchThisTurn",
            "notedExileManaValues", "specialActionsThisTurn",
            "regenerationsThisTurn",
            "playerActionPermissions", "pendingNextSpellRiders",
            "objectIdentities", "nextObjectGeneration", "zoneReturns", "pendingTriggers", "triggersBeingPlaced",
            "controlAtTurnStart", "untappedAtTurnStart", "controlAtUpkeepStart",
            "playersDealtNoncombatDamageThisTurn", "playersDealtNoncombatDamageLastTurn", "playersWhoLostLifeLastTurn",
            "playersWithPermanentDealtExcessDamageThisTurn",
            "pendingReplacementRiders", "playersDealtCombatDamageSinceTheirLastTurn", "roundNumber", "monarch",
            "initiative", "pendingAnyManaTypeSpells", "departedSpells", "departedAbilities",
            "damageReplacementChoices", "damageReplacementRevealOriginals", "damageReplacementRevealTimestamp",
            "pendingCyclingDiscardIds", "previousTurnSpellCountsByPlayer", "pendingNextSpellResolveDestinations",
            "isExtraTurn", "untapStepSkippedThisTurn", "replacementChoices", "untargetableThroughTurn",
        )
    }
}

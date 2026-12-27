package com.wingedsheep.engine.state

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWas
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect
import com.wingedsheep.sdk.scripting.effects.SkipDuration
import com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/**
 * Games persisted before the SDK consolidation hold retired discriminators inside card scripts.
 * [RetiredSdkTypeLift] must rewrite each one to the shape its cards author today — decoded, the
 * lifted JSON is exactly what the migrated card builds — and leave current JSON untouched.
 */
class RetiredSdkTypeLiftTest : FunSpec({

    val json = Json {
        encodeDefaults = true
        classDiscriminator = "type"
    }

    fun old(type: String, vararg fields: Pair<String, JsonElement>) =
        JsonObject(mapOf("type" to JsonPrimitive(type)) + fields)

    fun <T> lifted(serializer: KSerializer<T>, element: JsonElement): T =
        json.decodeFromJsonElement(serializer, RetiredSdkTypeLift.lift(element))

    fun target(value: EffectTarget) = json.encodeToJsonElement(EffectTarget.serializer(), value)

    test("the X comparisons become CompareNumericProperty over XValue") {
        listOf(
            "PowerEqualsX" to CardPredicate.CompareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.EQ, DynamicAmount.XValue),
            "PowerAtLeastX" to CardPredicate.CompareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.GTE, DynamicAmount.XValue),
            "ToughnessAtMostX" to CardPredicate.CompareNumericProperty(CardNumericProperty.TOUGHNESS, ComparisonOperator.LTE, DynamicAmount.XValue),
            "ManaValueEqualsX" to CardPredicate.CompareNumericProperty(CardNumericProperty.MANA_VALUE, ComparisonOperator.EQ, DynamicAmount.XValue),
            "ManaValueAtMostX" to CardPredicate.CompareNumericProperty(CardNumericProperty.MANA_VALUE, ComparisonOperator.LTE, DynamicAmount.XValue),
        ).forEach { (type, expected) ->
            lifted(CardPredicate.serializer(), old(type)) shouldBe expected
        }
    }

    test("the token-only controller redirect becomes a token-filtered RedirectEntryController") {
        val expected = com.wingedsheep.sdk.scripting.RedirectEntryController(
            com.wingedsheep.sdk.scripting.EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Token, to = Zone.BATTLEFIELD)
        )
        val replacement = com.wingedsheep.sdk.scripting.ReplacementEffect.serializer()
        val oldEvent = json.encodeToJsonElement(
            com.wingedsheep.sdk.scripting.EventPattern.serializer(),
            com.wingedsheep.sdk.scripting.EventPattern.TokenCreationEvent(controller = Player.EachOpponent),
        )
        lifted(replacement, old("RedirectTokenCreationController", "appliesTo" to oldEvent)) shouldBe expected
        lifted(replacement, old("RedirectTokenCreationController")) shouldBe expected
    }

    test("one more Treasure becomes an additional Treasure token") {
        val treasure = com.wingedsheep.sdk.scripting.EventPattern.TokenCreationEvent(
            tokenFilter = GameObjectFilter.Artifact.withSubtype("Treasure")
        )
        lifted(
            com.wingedsheep.sdk.scripting.ReplacementEffect.serializer(),
            old(
                "ModifyTokenCount", "modifier" to JsonPrimitive(1),
                "appliesTo" to json.encodeToJsonElement(com.wingedsheep.sdk.scripting.EventPattern.serializer(), treasure),
            )
        ) shouldBe com.wingedsheep.sdk.scripting.CreateAdditionalToken("Treasure", inheritTapped = true, appliesTo = treasure)
    }

    test("the name-not-shared predicates become a negated SharesNameWithYourCard") {
        lifted(CardPredicate.serializer(), old("NameNotSharedWithControlledToken")) shouldBe
            CardPredicate.Not(CardPredicate.SharesNameWithYourCard(GameObjectFilter.Token, excludeSelf = false))
        lifted(CardPredicate.serializer(), old("NameNotSharedWithAnotherControlledPermanent")) shouldBe
            CardPredicate.Not(CardPredicate.SharesNameWithYourCard(GameObjectFilter.Permanent, excludeSelf = true))
    }

    test("SharesNameWithPermanentYouControl becomes a battlefield SharesNameWithYourCard") {
        val filter = json.encodeToJsonElement(GameObjectFilter.serializer(), GameObjectFilter.Token)
        lifted(CardPredicate.serializer(), old("SharesNameWithPermanentYouControl", "filter" to filter, "excludeSelf" to JsonPrimitive(true))) shouldBe
            CardPredicate.SharesNameWithYourCard(GameObjectFilter.Token, excludeSelf = true, zone = Zone.BATTLEFIELD)
    }

    test("the life conditions keep their threshold") {
        val threshold = "threshold" to JsonPrimitive(10)
        lifted(Condition.serializer(), old("AnOpponentLifeAtMost", threshold)) shouldBe Conditions.AnOpponentLifeAtMost(10)
        lifted(Condition.serializer(), old("EachPlayerLifeAtMost", threshold)) shouldBe Conditions.EachPlayerLifeAtMost(10)
        lifted(Condition.serializer(), old("APlayerLifeAtMost", threshold)) shouldBe Conditions.APlayerLifeAtMost(10)
    }

    test("the last-known type checks become TriggeringEntityWas") {
        lifted(Condition.serializer(), old("TriggeringEntityHadSubtype", "subtype" to JsonPrimitive("Demon"))) shouldBe
            TriggeringEntityWas(GameObjectFilter.Any.withSubtype(Subtype("Demon")))
        lifted(Condition.serializer(), old("TriggeringEntityHadCardType", "cardType" to JsonPrimitive("CREATURE"))) shouldBe
            TriggeringEntityWas(GameObjectFilter.Creature)
    }

    test("the sacrificed-permanent checks become one filter over either permanent sacrificed, a fixed word staying fixed") {
        val condition = Condition.serializer()
        fun either(filter: GameObjectFilter) = Conditions.Any(
            Conditions.SacrificedPermanentMatches(filter, 0), Conditions.SacrificedPermanentMatches(filter, 1)
        )
        fun hadSubtype(vararg fields: Pair<String, JsonElement>) =
            lifted(condition, old("SacrificedPermanentHadSubtype", "subtype" to JsonPrimitive("Goblin"), *fields))
        hadSubtype() shouldBe either(GameObjectFilter.Any.withSubtype("Goblin"))
        hadSubtype("fixedWord" to JsonPrimitive(false)) shouldBe either(GameObjectFilter.Any.withSubtype("Goblin"))
        hadSubtype("fixedWord" to JsonPrimitive(true)) shouldBe either(GameObjectFilter.Any.withSubtype("Goblin", fixedWord = true))
        lifted(condition, old("SacrificedPermanentWasLegendary")) shouldBe either(GameObjectFilter.Any.legendary())
        lifted(condition, old("SacrificedPermanentWasSuspected")) shouldBe either(GameObjectFilter.Any.suspected())
    }

    test("the one keyword an attacker is treated as lacking becomes a set of one") {
        val current = CanBlockAsThough(GameObjectFilter.Creature, BlockingAssumption.AttackerLacks(Keyword.SHADOW))
        val now = json.encodeToJsonElement(StaticAbility.serializer(), current).jsonObject
        val saved = JsonObject(now + ("assumption" to old("AttackerLacks", "keyword" to JsonPrimitive("SHADOW"))))
        lifted(StaticAbility.serializer(), saved) shouldBe current
        RetiredSdkTypeLift.lift(now) shouldBeSameInstanceAs now
    }

    test("the card-type entry count becomes the filter-shaped one, keeping its player") {
        val you = json.encodeToJsonElement(Player.serializer(), Player.You)
        lifted(
            DynamicAmount.serializer(),
            old("CardTypeEnteredUnderControlThisTurn", "player" to you, "cardType" to JsonPrimitive("ARTIFACT"))
        ) shouldBe DynamicAmount.PermanentsEnteredUnderControlThisTurn(Player.You, GameObjectFilter.Artifact)
    }

    test("the skip effects keep their target and gain a duration") {
        val triggering = target(EffectTarget.PlayerRef(Player.TriggeringPlayer))
        lifted(Effect.serializer(), old("SkipNextDrawStep", "target" to target(EffectTarget.Controller))) shouldBe
            SkipStepOrPhaseEffect(TurnPart.DRAW_STEP, SkipDuration.NEXT, EffectTarget.Controller)
        lifted(Effect.serializer(), old("SkipNextUntapStep", "target" to triggering)) shouldBe
            SkipStepOrPhaseEffect(TurnPart.UNTAP_STEP, SkipDuration.NEXT, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        lifted(
            Effect.serializer(),
            old("SkipStepOrPhaseThisTurn", "part" to JsonPrimitive("COMBAT_PHASE"), "target" to triggering)
        ) shouldBe SkipStepOrPhaseEffect(TurnPart.COMBAT_PHASE, SkipDuration.THIS_TURN, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    test("the standing skips and hexproof grants keep their player and filter") {
        val each = json.encodeToJsonElement(Player.serializer(), Player.Each)
        lifted(StaticAbility.serializer(), old("SkipUntapStep", "player" to each)) shouldBe
            SkipStepOrPhase(TurnPart.UNTAP_STEP, Player.Each)
        lifted(StaticAbility.serializer(), old("SkipDrawStep")) shouldBe SkipStepOrPhase(TurnPart.DRAW_STEP)
        val source = json.encodeToJsonElement(GroupFilter.serializer(), GroupFilter.source())
        lifted(StaticAbility.serializer(), old("GrantHexproofFromMulticoloredToGroup", "filter" to source)) shouldBe
            GrantHexproofFromToGroup(ProtectionScope.Multicolored, GroupFilter.source())
        val opponents = json.encodeToJsonElement(GroupFilter.serializer(), GroupFilter.AllCreaturesOpponentsControl)
        lifted(
            StaticAbility.serializer(),
            old("SetBaseToughnessForCreatureGroup", "toughness" to JsonPrimitive(1), "filter" to opponents)
        ) shouldBe SetBasePowerToughnessStatic(power = null, toughness = 1, filter = GroupFilter.AllCreaturesOpponentsControl)
    }

    test("a retired object nested deep in a document is rewritten in place") {
        val doc = JsonObject(mapOf("cards" to JsonArray(listOf(JsonObject(mapOf("filter" to old("PowerAtLeastX")))))))
        val expected = json.encodeToJsonElement(
            CardPredicate.serializer(),
            CardPredicate.CompareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.GTE, DynamicAmount.XValue)
        )
        RetiredSdkTypeLift.lift(doc) shouldBe
            JsonObject(mapOf("cards" to JsonArray(listOf(JsonObject(mapOf("filter" to expected))))))
    }

    test("the retired may-play singleUse flag becomes a cap of one play, or drops out when false") {
        val grant = GrantMayPlayFromExileEffect(from = "exiled", nonLandOnly = true)
        val encodedGrant = json.encodeToJsonElement(Effect.serializer(), grant).jsonObject
        lifted(Effect.serializer(), JsonObject(encodedGrant - "maxPlays" + ("singleUse" to JsonPrimitive(true)))) shouldBe
            grant.copy(maxPlays = 1)
        lifted(Effect.serializer(), JsonObject(encodedGrant - "maxPlays" + ("singleUse" to JsonPrimitive(false)))) shouldBe
            grant

        val permission = MayPlayPermission(
            id = EntityId.of("perm"), cardIds = setOf(EntityId.of("card")), controllerId = EntityId.of("player"), timestamp = 1
        )
        val encodedPermission = json.encodeToJsonElement(MayPlayPermission.serializer(), permission).jsonObject
        lifted(
            MayPlayPermission.serializer(),
            JsonObject(encodedPermission - "playsRemaining" + ("singleUse" to JsonPrimitive(true)))
        ) shouldBe permission.copy(playsRemaining = 1)
    }

    test("the retired colorlessAsAnyColor flag becomes spendAsAnyColor = COLORLESS, or drops out when false") {
        val grant = GrantMayPlayFromExileEffect(from = "exiled", nonLandOnly = true)
        val encodedGrant = json.encodeToJsonElement(Effect.serializer(), grant).jsonObject
        lifted(Effect.serializer(), JsonObject(encodedGrant - "spendAsAnyColor" + ("colorlessAsAnyColor" to JsonPrimitive(true)))) shouldBe
            grant.copy(spendAsAnyColor = com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor.COLORLESS)
        lifted(Effect.serializer(), JsonObject(encodedGrant - "spendAsAnyColor" + ("colorlessAsAnyColor" to JsonPrimitive(false)))) shouldBe
            grant

        val permission = MayPlayPermission(
            id = EntityId.of("perm"), cardIds = setOf(EntityId.of("card")), controllerId = EntityId.of("player"), timestamp = 1
        )
        val encodedPermission = json.encodeToJsonElement(MayPlayPermission.serializer(), permission).jsonObject
        lifted(
            MayPlayPermission.serializer(),
            JsonObject(encodedPermission - "spendAsAnyColor" + ("colorlessAsAnyColor" to JsonPrimitive(true)))
        ) shouldBe permission.copy(spendAsAnyColor = com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor.COLORLESS)
    }

    test("the retired landEntersTapped flag becomes a Land entersTapped filter, or drops out when false") {
        val grant = GrantMayPlayFromExileEffect(from = "exiled")
        val encodedGrant = json.encodeToJsonElement(Effect.serializer(), grant).jsonObject
        lifted(Effect.serializer(), JsonObject(encodedGrant - "entersTapped" + ("landEntersTapped" to JsonPrimitive(true)))) shouldBe
            grant.copy(entersTapped = GameObjectFilter.Land)
        lifted(Effect.serializer(), JsonObject(encodedGrant - "entersTapped" + ("landEntersTapped" to JsonPrimitive(false)))) shouldBe
            grant

        val permission = MayPlayPermission(
            id = EntityId.of("perm"), cardIds = setOf(EntityId.of("card")), controllerId = EntityId.of("player"), timestamp = 1
        )
        val encodedPermission = json.encodeToJsonElement(MayPlayPermission.serializer(), permission).jsonObject
        lifted(
            MayPlayPermission.serializer(),
            JsonObject(encodedPermission - "entersTapped" + ("landEntersTapped" to JsonPrimitive(true)))
        ) shouldBe permission.copy(entersTapped = GameObjectFilter.Land)
    }

    test("the redirection shield's retired creaturesOnly flag becomes a Creature protectedFilter, or drops out when false") {
        val effect = com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect(
            protectedTargets = emptyList(), redirectTo = EffectTarget.Controller
        )
        val encodedEffect = json.encodeToJsonElement(Effect.serializer(), effect).jsonObject
        lifted(Effect.serializer(), JsonObject(encodedEffect - "protectedFilter" + ("creaturesOnly" to JsonPrimitive(true)))) shouldBe
            effect.copy(protectedFilter = GameObjectFilter.Creature)
        lifted(Effect.serializer(), JsonObject(encodedEffect - "protectedFilter" + ("creaturesOnly" to JsonPrimitive(false)))) shouldBe
            effect

        val shield = com.wingedsheep.engine.mechanics.layers.SerializableModification.RedirectNextDamage(EntityId.of("player"))
        val serializer = com.wingedsheep.engine.mechanics.layers.SerializableModification.serializer()
        val encodedShield = json.encodeToJsonElement(serializer, shield).jsonObject
        lifted(serializer, JsonObject(encodedShield - "protectedFilter" + ("creaturesOnly" to JsonPrimitive(true)))) shouldBe
            shield.copy(protectedFilter = GameObjectFilter.Creature)
    }

    test("the cast-time flag reader becomes a comparison over the numeric capture") {
        lifted(Condition.serializer(), old("CastTimeFlagSet", "flag" to JsonPrimitive("controlledMount"))) shouldBe
            Conditions.CapturedAtCast("controlledMount")
    }

    test("a spell's retired castTimeFlags become castTimeValues of one") {
        val spell = SpellOnStackComponent(casterId = EntityId.of("player"), castTimeValues = mapOf("controlledMount" to 1))
        val encoded = json.encodeToJsonElement(SpellOnStackComponent.serializer(), spell).jsonObject
        val legacy = JsonObject(encoded - "castTimeValues" + ("castTimeFlags" to JsonArray(listOf(JsonPrimitive("controlledMount")))))
        lifted(SpellOnStackComponent.serializer(), legacy) shouldBe spell
    }

    test("a move's retired single entry counter becomes a one-entry entryCounters list") {
        val move = MoveToZoneEffect(EffectTarget.Self, Zone.BATTLEFIELD,
            entryCounters = listOf(EntryCounter(CounterType.PLUS_ONE_PLUS_ONE, GameObjectFilter.Creature)))
        val encoded = json.encodeToJsonElement(Effect.serializer(), move).jsonObject
        val counter = json.encodeToJsonElement(CounterType.serializer(), CounterType.PLUS_ONE_PLUS_ONE)
        val filter = json.encodeToJsonElement(GameObjectFilter.serializer(), GameObjectFilter.Creature)
        lifted(Effect.serializer(), JsonObject(encoded - "entryCounters" +
            ("addCounterType" to counter) + ("addCounterIf" to filter))) shouldBe move
        lifted(Effect.serializer(), JsonObject(encoded - "entryCounters" +
            ("addCounterType" to JsonNull) + ("addCounterIf" to JsonNull))) shouldBe move.copy(entryCounters = emptyList())
    }

    test("a document with no retired type passes through as the same instance") {
        val current = json.encodeToJsonElement(
            Effect.serializer(),
            SkipStepOrPhaseEffect(TurnPart.DRAW_STEP, SkipDuration.NEXT)
        )
        RetiredSdkTypeLift.lift(current) shouldBeSameInstanceAs current
    }

    test("the retired skip-untap flags become a permanents filter, on the effect and the pending marker") {
        lifted(Effect.serializer(), old("SkipUntap", "affectsCreatures" to JsonPrimitive(true), "affectsLands" to JsonPrimitive(false))) shouldBe
            com.wingedsheep.sdk.scripting.effects.SkipUntapEffect(permanents = GameObjectFilter.Creature)
        lifted(Effect.serializer(), old("SkipUntap", "affectsCreatures" to JsonPrimitive(true), "affectsLands" to JsonPrimitive(true))) shouldBe
            com.wingedsheep.sdk.scripting.effects.SkipUntapEffect()
        lifted(
            com.wingedsheep.engine.state.components.player.SkipUntapComponent.serializer(),
            JsonObject(mapOf("affectsCreatures" to JsonPrimitive(false), "affectsLands" to JsonPrimitive(true)))
        ) shouldBe com.wingedsheep.engine.state.components.player.SkipUntapComponent(listOf(GameObjectFilter.Land))
    }

    test("a retired bare-number additional-land count becomes a Fixed amount") {
        lifted(Effect.serializer(), old("PlayAdditionalLands", "count" to JsonPrimitive(2))) shouldBe
            com.wingedsheep.sdk.scripting.effects.PlayAdditionalLandsEffect(DynamicAmount.Fixed(2))
    }

    test("a retired bare-number redirection capacity becomes a Fixed amount, and the stored shield keeps its number") {
        val effect = com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect(
            protectedTargets = listOf(EffectTarget.Self), redirectTo = EffectTarget.Controller, amount = DynamicAmount.Fixed(3)
        )
        val encoded = json.encodeToJsonElement(Effect.serializer(), effect).jsonObject
        lifted(Effect.serializer(), JsonObject(encoded + ("amount" to JsonPrimitive(3)))) shouldBe effect

        val shield = com.wingedsheep.engine.mechanics.layers.SerializableModification.RedirectNextDamage(EntityId.of("player"), amount = 3)
        val serializer = com.wingedsheep.engine.mechanics.layers.SerializableModification.serializer()
        lifted(serializer, json.encodeToJsonElement(serializer, shield).jsonObject) shouldBe shield
    }

    test("the retired hexproof suppressor becomes the keyword form with hexproof") {
        lifted(com.wingedsheep.sdk.scripting.StaticAbility.serializer(), old("SuppressHexproofForGroup")) shouldBe
            com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup()
    }

    test("the retired sacrifice trackers become a filtered PermanentsSacrificedThisTurn, keeping the player") {
        val opponents = json.encodeToJsonElement(
            com.wingedsheep.sdk.scripting.references.Player.serializer(),
            com.wingedsheep.sdk.scripting.references.Player.EachOpponent,
        )
        fun tracker(name: String) = old("TurnTracking", "player" to opponents, "tracker" to JsonPrimitive(name))
        val each = com.wingedsheep.sdk.scripting.references.Player.EachOpponent
        lifted(DynamicAmount.serializer(), tracker("PERMANENTS_SACRIFICED")) shouldBe
            DynamicAmount.PermanentsSacrificedThisTurn(each, GameObjectFilter.Any)
        lifted(DynamicAmount.serializer(), tracker("NONTOKEN_PERMANENTS_SACRIFICED")) shouldBe
            DynamicAmount.PermanentsSacrificedThisTurn(each, GameObjectFilter.Any.nontoken())
        lifted(DynamicAmount.serializer(), tracker("ARTIFACT_SACRIFICED")) shouldBe
            DynamicAmount.PermanentsSacrificedThisTurn(each, GameObjectFilter.Artifact)
        lifted(DynamicAmount.serializer(), tracker("FOOD_SACRIFICED")) shouldBe
            DynamicAmount.PermanentsSacrificedThisTurn(each, GameObjectFilter.Any.withSubtype(com.wingedsheep.sdk.core.Subtype.FOOD))
        // A current tracker passes through untouched.
        val current = tracker("CARDS_DRAWN")
        RetiredSdkTypeLift.lift(current) shouldBe current
    }

    test("the block history since your last upkeep becomes CombatSinceYourLastUpkeep") {
        lifted(StatePredicate.serializer(), old("BlockedOrWasBlockedSinceLastUpkeep")) shouldBe
            StatePredicate.CombatSinceYourLastUpkeep(setOf(CombatDeed.BLOCKED, CombatDeed.WAS_BLOCKED))
    }

    test("the retired role-specific owners become OwnerOf over the entity they named") {
        lifted(Player.serializer(), old("OwnerOfSource")) shouldBe Player.OwnerOfSource
        lifted(Player.serializer(), old("OwnerOfTriggeringEntity")) shouldBe Player.OwnerOfTriggeringEntity
        lifted(Player.serializer(), old("OwnerOfIterationEntity")) shouldBe Player.OwnerOfIterationEntity
        // Nested, as a saved script carries it.
        lifted(EffectTarget.serializer(), old("PlayerRef", "player" to old("OwnerOfSource"))) shouldBe
            EffectTarget.PlayerRef(Player.OwnerOfSource)
    }
})

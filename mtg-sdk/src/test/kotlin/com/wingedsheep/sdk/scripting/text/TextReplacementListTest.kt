package com.wingedsheep.sdk.scripting.text

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forMirrodin
import com.wingedsheep.sdk.dsl.giftEffect
import com.wingedsheep.sdk.dsl.jobSelect
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersAs
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GiftKind
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.ModifyDrawAmount
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.effects.CreateTokenBatchEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

class TextReplacementListTest : FunSpec({
    val redToBlue = object : TextReplacer {
        override fun replaceCreatureType(subtype: String) = subtype
        override fun replaceSubtype(subtype: Subtype) = subtype
        override fun replaceColor(color: Color) = if (color == Color.RED) Color.BLUE else color
    }
    fun colored(color: Color) = GameObjectFilter(cardPredicates = listOf(CardPredicate.HasColor(color)))
    val red = colored(Color.RED)
    val blue = colored(Color.BLUE)
    val green = colored(Color.GREEN)

    test("absent or irrelevant replacements preserve the list") {
        val redFilters = listOf(red)
        redFilters.applyTextReplacement(null) shouldBeSameInstanceAs redFilters
        val filters = listOf(green, blue)
        filters.applyTextReplacement(redToBlue) shouldBeSameInstanceAs filters
    }

    test("rewrite repeated branches in order and share unaffected siblings and parent fields") {
        val branches = listOf(green, red, green, red)
        val filter = GameObjectFilter.Creature.copy(anyOf = branches)
        val changed = filter.applyTextReplacement(redToBlue)

        changed.anyOf shouldBe listOf(green, blue, green, blue)
        changed.anyOf.first() shouldBeSameInstanceAs green
        changed.cardPredicates shouldBeSameInstanceAs filter.cardPredicates
        filter.anyOf shouldBe listOf(green, red, green, red)
        changed.applyTextReplacement(redToBlue) shouldBeSameInstanceAs changed
    }

    test("filter and move steps rewrite predicates without changing the slots or ranking") {
        val split = FilterCollectionEffect("pool", red, CollectionFilter.GreatestPower, "winners", "rest")
        val changed = split.applyTextReplacement(redToBlue)
        changed shouldBe split.copy(filter = blue)
        changed.applyTextReplacement(redToBlue) shouldBeSameInstanceAs changed

        val move = MoveCollectionEffect("winners", CardDestination.ToZone(Zone.BATTLEFIELD), filter = red)
        move.applyTextReplacement(redToBlue) shouldBe move.copy(filter = blue)
        val aura = move.copy(filter = green, auraHostFilter = red)
        aura.applyTextReplacement(redToBlue) shouldBe aura.copy(auraHostFilter = blue)
        val unchanged = move.copy(filter = null)
        unchanged.applyTextReplacement(redToBlue) shouldBeSameInstanceAs unchanged
    }

    test("single moves, collection moves and entry replacements share printed color and type changes") {
        val rewrite = object : TextReplacer by redToBlue {
            override fun replaceSubtype(subtype: Subtype) = if (subtype == Subtype.ZOMBIE) Subtype.ELF else subtype
        }
        val printed = EntersWithCharacteristics.adding(Subtype.ZOMBIE, Color.RED)
        val changed = EntersWithCharacteristics.adding(Subtype.ELF, Color.BLUE)
        val counter = EntryCounter(CounterType.PLUS_ONE_PLUS_ONE, onlyIf = red)
        val move = MoveToZoneEffect(EffectTarget.Self, Zone.BATTLEFIELD, entryCounters = listOf(counter), entersWith = printed)
        val group = MoveCollectionEffect("pool", CardDestination.ToZone(Zone.BATTLEFIELD), entersWith = printed)
        val replacement = EntersAs(printed)
        move.applyTextReplacement(rewrite) shouldBe
            move.copy(entryCounters = listOf(counter.copy(onlyIf = blue)), entersWith = changed)
        group.applyTextReplacement(rewrite) shouldBe group.copy(entersWith = changed)
        replacement.applyTextReplacement(rewrite) shouldBe replacement.copy(characteristics = changed)
        changed.applyTextReplacement(rewrite) shouldBeSameInstanceAs changed
        printed.copy(onlyIf = red).applyTextReplacement(rewrite) shouldBe changed.copy(onlyIf = blue)
        val assimilated = EntersWithCharacteristics.assimilated()
        val allTypes = object : TextReplacer by rewrite {
            override fun replaceSubtype(subtype: Subtype) = Subtype.ELF
        }
        assimilated.applyTextReplacement(allTypes) shouldBeSameInstanceAs assimilated
    }

    val goblin = CreateTokenEffect(power = 1, toughness = 1, colors = setOf(Color.RED), creatureTypes = setOf("Goblin"))

    val hasRed = Exists(Player.You, Zone.BATTLEFIELD, red)
    val hasBlue = hasRed.copy(filter = blue)
    val hasGreen = hasRed.copy(filter = green)

    test("a draw restriction alone can change while the event and action stay shared") {
        val token = goblin.copy(colors = setOf(Color.GREEN))
        val draw = ReplaceDrawWith(token, restrictions = listOf(hasRed, hasGreen))
        val changed = draw.applyTextReplacement(redToBlue) as ReplaceDrawWith

        changed.restrictions shouldBe listOf(hasBlue, hasGreen)
        changed.appliesTo shouldBeSameInstanceAs draw.appliesTo
        changed.replacementEffect shouldBeSameInstanceAs token
        changed.description shouldBe "If you would draw a card while ${hasBlue.description.removePrefix("if ")}" +
            " and ${hasGreen.description.removePrefix("if ")}, instead ${token.description}"
        changed.applyTextReplacement(redToBlue) shouldBeSameInstanceAs changed
    }

    test("draw event, restriction and action are rewritten together or independently") {
        val cycling = EventPattern.DrawEvent(cyclingOf = red)
        val draw = ReplaceDrawWith(goblin, appliesTo = cycling, restrictions = listOf(hasRed))
        val blueToken = goblin.copy(colors = setOf(Color.BLUE))
        draw.applyTextReplacement(redToBlue) shouldBe
            ReplaceDrawWith(blueToken, appliesTo = cycling.copy(cyclingOf = blue), restrictions = listOf(hasBlue))
        ReplaceDrawWith(goblin).applyTextReplacement(redToBlue) shouldBe ReplaceDrawWith(blueToken)
        val eventOnly = ReplaceDrawWith(blueToken, appliesTo = cycling)
        eventOnly.applyTextReplacement(redToBlue) shouldBe eventOnly.copy(appliesTo = cycling.copy(cyclingOf = blue))
    }

    test("a counted draw keeps its conditional prefix and concrete event type") {
        val draw = ModifyDrawAmount(multiplier = 2)
        val restricted = draw.copy(restrictions = listOf(hasRed))
        val changed = restricted.applyTextReplacement(redToBlue) as ModifyDrawAmount
        changed.appliesTo shouldBeSameInstanceAs draw.appliesTo
        val clause = hasBlue.description.removePrefix("if ").replaceFirstChar { it.uppercase() }
        changed.description shouldBe "$clause, if ${draw.description.removePrefix("If ")}"
    }

    test("a modal target can change independently of its effect and sibling modes") {
        val token = goblin.copy(colors = setOf(Color.GREEN))
        val unchanged = Mode.noTarget(token)
        val targeted = Mode.withTarget(token, TargetObject(filter = TargetFilter(red)))
        val modal = ModalEffect.chooseOne(unchanged, targeted)
        val changed = modal.applyTextReplacement(redToBlue) as ModalEffect
        changed.modes.first() shouldBeSameInstanceAs unchanged
        changed.modes.last().effect shouldBeSameInstanceAs token
        changed.modes.last().targetRequirements shouldBe listOf(TargetObject(filter = TargetFilter(blue)))
    }

    test("a batch rewrites explicit color words but leaves choices alone") {
        val chosen = goblin.copy(colorsFromChoice = ChoiceSlot.COLOR)
        val batch = CreateTokenBatchEffect(listOf(chosen, goblin))
        val changed = batch.applyTextReplacement(redToBlue) as CreateTokenBatchEffect
        changed.groups.first() shouldBeSameInstanceAs chosen
        changed.groups.last() shouldBe goblin.copy(colors = setOf(Color.BLUE))
        changed.applyTextReplacement(redToBlue) shouldBeSameInstanceAs changed
    }

    test("a keyword's token definition is fixed even when its reminder text names a color") {
        val fish = giftEffect(GiftKind.TAPPED_FISH)
        val blueToRed = object : TextReplacer by redToBlue {
            override fun replaceColor(color: Color) = if (color == Color.BLUE) Color.RED else color
        }
        fish.applyTextReplacement(blueToRed) shouldBeSameInstanceAs fish
    }

    test("nor does an Equipment that makes its own bearer") {
        val blackToRed = object : TextReplacer by redToBlue {
            override fun replaceColor(color: Color) = if (color == Color.BLACK) Color.RED else redToBlue.replaceColor(color)
        }
        val equipment = card("Bearers") { typeLine = "Artifact — Equipment"; livingWeapon(); forMirrodin(); jobSelect() }
        equipment.triggeredAbilities.size shouldBe 3
        equipment.triggeredAbilities.applyTextReplacement(blackToRed) shouldBeSameInstanceAs equipment.triggeredAbilities
    }

    test("the colors and types a choice leaves out are words, card types aren't") {
        val artifacts = object : TextReplacer by redToBlue {
            override fun replaceCreatureType(subtype: String) = if (subtype == "Artifact") "Forest" else if (subtype == "Desert") "Gate" else subtype
        }
        fun excluded(type: OptionType, vararg options: String) =
            (Effects.ChooseOption(type, excludedOptions = options.toList()).applyTextReplacement(artifacts) as ChooseOptionEffect).excludedOptions
        excluded(OptionType.COLOR, "Red", "Green") shouldBe listOf("Blue", "Green")
        excluded(OptionType.LAND_TYPE, "Desert") shouldBe listOf("Gate")
        excluded(OptionType.CARD_TYPE, "Artifact") shouldBe listOf("Artifact")
    }

    test("all colors contains no individual color word to replace") {
        val allColors = goblin.copy(colors = Color.entries.toSet())
        allColors.applyTextReplacement(redToBlue) shouldBeSameInstanceAs allColors
    }

    test("both ways to express a token copy's color exception read the changed word") {
        val copy = CreateTokenCopyOfTargetEffect(target = EffectTarget.Self)
        val colors = setOf(Color.RED, Color.BLUE)
        for (effect in listOf(
            copy.copy(addedColors = colors),
            copy.copy(exceptions = CopyExceptions(addedColors = colors))
        )) {
            val changed = effect.applyTextReplacement(redToBlue) as CreateTokenCopyOfTargetEffect
            changed.copyExceptions.addedColors shouldBe setOf(Color.BLUE)
        }
        val override = copy.copy(overrideColors = colors)
        override.applyTextReplacement(redToBlue) shouldBe copy.copy(overrideColors = setOf(Color.BLUE))
    }

    test("a keyword string is rewritten where it names a color, a land type or a creature type") {
        val replacer = object : TextReplacer {
            override fun replaceCreatureType(subtype: String) = when (subtype) { "GOBLIN" -> "Elf"; "FOREST" -> "Island"; else -> subtype }
            override fun replaceSubtype(subtype: Subtype) = Subtype(replaceCreatureType(subtype.value))
            override fun replaceColor(color: Color) = redToBlue.replaceColor(color)
        }
        mapOf(
            "PROTECTION_FROM_RED" to "PROTECTION_FROM_BLUE",
            "HEXPROOF_FROM_NON_RED" to "HEXPROOF_FROM_NON_BLUE",
            "PROTECTION_FROM_SUBTYPE_!GOBLIN@CREATURE" to "PROTECTION_FROM_SUBTYPE_!ELF@CREATURE",
            "SNOW_FORESTWALK" to "SNOW_ISLANDWALK",
            "PROTECTION_FROM_EVERYTHING" to "PROTECTION_FROM_EVERYTHING",
            "FLYING" to "FLYING",
        ).forEach { (printed, read) -> replaceKeywordText(printed, replacer) shouldBe read }
    }

    test("keywords for all five colors are from each color, which names none") {
        fun Set<String>.read() = replaceKeywordTexts { replaceKeywordText(it, redToBlue) }
        val each = Color.entries.map { "HEXPROOF_FROM_${it.name}" }.toSet()
        each.read() shouldBeSameInstanceAs each
        (each + "PROTECTION_FROM_RED").read() shouldBe each + "PROTECTION_FROM_BLUE"
        (each - "HEXPROOF_FROM_GREEN").read() shouldBe setOf("HEXPROOF_FROM_WHITE", "HEXPROOF_FROM_BLUE", "HEXPROOF_FROM_BLACK")
    }

    test("a color the text prints no word for stays") {
        val fixed = GameObjectFilter.Any.withColor(Color.RED, fixedColor = true).notColor(Color.RED, fixedColor = true)
        fixed.applyTextReplacement(redToBlue) shouldBeSameInstanceAs fixed
        val static = GrantProtectionFromToGroup(ProtectionScope.Colors(Color.entries.toSet()))
        static.applyTextReplacement(redToBlue) shouldBeSameInstanceAs static
        val each = Effects.GrantProtectionFromEachColor(EffectTarget.Self)
        each.applyTextReplacement(redToBlue) shouldBeSameInstanceAs each
        Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self).applyTextReplacement(redToBlue) shouldBe
            Effects.GrantProtectionFromColor(Color.BLUE, EffectTarget.Self)
        fun symbols(vararg colors: Color) = CardPredicate.ColoredManaSymbolsAtLeast(colors.toList(), 3)
        val any = symbols(*Color.entries.toTypedArray())
        any.applyTextReplacement(redToBlue) shouldBeSameInstanceAs any
        symbols(Color.RED, Color.GREEN).applyTextReplacement(redToBlue) shouldBe symbols(Color.BLUE, Color.GREEN)
    }

    test("the color words of a choice change, whether it offers them or leaves them out") {
        val choice = EntersWithChoice(ChoiceType.COLOR, allowedColors = setOf(Color.BLACK, Color.RED))
        val changed = choice.applyTextReplacement(redToBlue) as EntersWithChoice
        changed.choosableColors shouldBe setOf(Color.BLACK, Color.BLUE)
        choice.description shouldBe "As this permanent enters, choose black or red"
        val otherThan = EntersWithChoice(ChoiceType.COLOR, excludedColors = setOf(Color.RED)).applyTextReplacement(redToBlue) as EntersWithChoice
        otherThan.choosableColors shouldBe Color.entries.toSet() - Color.BLUE
    }

    test("a color word changes, a mana symbol does not") {
        val word = DynamicAmount.ManaOfColorSpent(Color.RED)
        word.applyTextReplacement(redToBlue) shouldBe DynamicAmount.ManaOfColorSpent(Color.BLUE)
        val symbol = word.copy(fixedColor = true)
        symbol.applyTextReplacement(redToBlue) shouldBeSameInstanceAs symbol
    }
})

package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OctaviaLivingThesis = card("Octavia, Living Thesis") {
    manaCost = "{8}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Elemental Octopus"
    power = 8
    toughness = 8
    oracleText = "This spell costs {8} less to cast if you have eight or more instant and/or sorcery cards in your " +
        "graveyard.\n" +
        "Ward {8}\n" +
        "Magecraft — Whenever you cast or copy an instant or sorcery spell, target creature has base power " +
        "and toughness 8/8 until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGeneric(8),
        )
        condition = Conditions.CardsInGraveyardMatchingAtLeast(8, GameObjectFilter.InstantOrSorcery)
    }

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{8}")))

    triggeredAbility {
        trigger = Triggers.you.castsOrCopies(GameObjectFilter.InstantOrSorcery)
        val t = target(TargetFilter.Creature)
        effect = Effects.SetBasePowerAndToughness(8, 8, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb5e63cc-eb4f-40c6-b298-99cb8fe8585f.jpg?1783927604"
        ruling("2021-04-16", " If an effect creates a copy of an instant or sorcery spell, this will also cause the magecraft ability to trigger.")
        ruling("2021-04-16", " Some effects instruct you to copy an instant or sorcery card in a zone other than the stack. These copies do not cause magecraft abilities to trigger. However, most effects that do this also allow you to cast the copy, and casting the copy will cause magecraft abilities to trigger.")
        ruling("2021-04-16", " For example, if you control Archmage Emeritus and cast an instant or sorcery spell, Archmage Emeritus's magecraft ability will trigger and you will draw a card.")
        ruling("2021-04-16", " Each magecraft ability has a different effect, although they all have the same trigger condition, whenever you cast or copy an instant or sorcery spell.")
        ruling("2021-04-16", " If an effect creates multiple copies of an instant or sorcery spell, magecraft abilities trigger once for each copy created by the effect.")
        ruling("2021-04-16", "If a player casts a spell that targets multiple permanents their opponent controls with ward, each of those ward abilities will trigger. If that player doesn't pay for all of them, the spell will be countered.")
    }
}

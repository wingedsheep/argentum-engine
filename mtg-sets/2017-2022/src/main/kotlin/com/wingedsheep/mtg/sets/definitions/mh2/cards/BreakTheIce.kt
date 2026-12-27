package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BreakTheIce = card("Break the Ice") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target land that is snow or could produce {C}.\n" +
        "Overload {4}{B}{B} (You may cast this spell for its overload cost. If you do, change \"target\" in its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{B}{B}"))

    spell {
        val lands = GameObjectFilter.Land.snow() or GameObjectFilter.Land.couldProduceColorlessMana()
        val land = target(TargetFilter(lands))
        effect = Effects.Destroy(land)
        overloadEffect = Effects.DestroyAll(lands)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01ca9568-06b6-4c57-b1f6-8a74ec2a2b91.jpg?1783926864"
        ruling("2021-06-18", "A land \"is snow\" if it has the snow supertype.")
        ruling("2021-06-18", "Break the Ice cares about what kind of mana could be produced by abilities of a land, even if that ability couldn't currently be activated. For example, a land with \"{T}: Add {C}\" is still a legal target even if it is currently tapped.")
        ruling("2024-01-12", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-01-12", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2024-01-12", "If you don't pay the overload cost of a spell with overload, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}

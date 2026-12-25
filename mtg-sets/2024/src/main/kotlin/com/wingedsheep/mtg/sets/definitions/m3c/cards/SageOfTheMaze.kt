package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SageOfTheMaze = card("Sage of the Maze") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Wizard"
    power = 1
    toughness = 3
    oracleText = "{T}: Add two mana in any combination of colors.\n" +
        "{T}: Until end of turn, target land you control becomes an X/X Citizen creature with haste in " +
        "addition to its other types, where X is twice the number of Gates you control. Activate only as a " +
        "sorcery.\n" +
        "Tap an untapped Gate you control: Untap this creature."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaInAnyCombination(2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Land.youControl())
        effect = Effects.BecomeCreature(
            target = t,
            power = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count() * 2,
            toughness = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count() * 2,
            creatureTypes = setOf("Citizen"),
            keywords = setOf(Keyword.HASTE),
        )
        timing = TimingRule.SorcerySpeed
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Land.withSubtype("Gate"))
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d420385a-3f20-411c-b686-fecdbae29717.jpg?1783911419"
        ruling("2024-06-07", "The value of X is calculated only once, as Sage of the Maze's second ability resolves.")
    }
}

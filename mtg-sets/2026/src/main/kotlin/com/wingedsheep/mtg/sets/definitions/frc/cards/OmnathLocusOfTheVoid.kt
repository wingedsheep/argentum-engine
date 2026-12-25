package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConvertEmptyingMana
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val OmnathLocusOfTheVoid = card("Omnath, Locus of the Void") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "Omnath gets +1/+1 for each unspent mana you have.\n" +
        "If you would lose unspent mana, that mana becomes colorless instead.\n" +
        "Landfall — Whenever a land you control enters, add {C}{C}."

    val unspent = DynamicAmounts.unspentMana(Player.You)

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), unspent, unspent)
    }

    staticAbility {
        ability = ConvertEmptyingMana(null)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.AddColorlessMana(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Arif Wijaya"
        flavorText = "Unconnected to the land, it hungers."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/727511d8-be1a-4c2e-92f6-5cc9d67a2b0c.jpg?1789644395"
        ruling("2026-08-21", "As long as Omnath, Locus of the Void remains under your control, you'll retain unspent mana as steps and phases end, although that mana will become colorless. This means you can add mana and spend it during a future step, phase, or turn. Once Omnath leaves your control, you'll have until the end of the current step or phase to spend the mana before it is lost.")
        ruling("2026-08-21", "If unspent mana you have has any restrictions or riders associated with it (for example, if it was produced by Jeweled Lotus), those restrictions or riders remain associated with that mana when it becomes colorless.")
    }
}

package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val IvySeer = card("Ivy Seer") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{G}, {T}: Reveal any number of green cards in your hand. Target creature gets +X/+X until end " +
        "of turn, where X is the number of cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.GREEN))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of green cards from your hand"
            )
            reveal(revealed)
            run(Effects.ModifyStats(revealed.count, revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/018ad11c-1351-4eff-94ac-3926037d7247.jpg?1783946062"
        ruling("2004-10-04", "You can reveal zero cards and give +0/+0.")
    }
}

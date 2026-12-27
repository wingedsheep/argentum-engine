package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SlitheringShade = card("Slithering Shade") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade"
    power = 0
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "{B}: This creature gets +1/+1 until end of turn.\n" +
        "Hellbent — This creature can attack as though it didn't have defender as long as you have no cards in hand."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = CanAttackDespiteDefender(condition = Conditions.EmptyHand)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c216194-0c6b-4c03-9262-bd2613e17d9a.jpg?1783943426"
        ruling(
            "2006-05-01",
            "If you declare Slithering Shade as an attacker, then a card is put into your hand, the Shade won't " +
                "be removed from combat. It continues to attack."
        )
    }
}

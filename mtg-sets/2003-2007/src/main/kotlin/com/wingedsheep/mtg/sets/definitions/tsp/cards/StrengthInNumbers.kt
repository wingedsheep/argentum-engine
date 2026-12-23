package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Strength in Numbers — Time Spiral #224
 * {1}{G} · Instant · Common
 *
 * Until end of turn, target creature gains trample and gets +X/+X, where X is the number of
 * attacking creatures.
 */
val StrengthInNumbers = card("Strength in Numbers") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature gains trample and gets +X/+X, where X is the number of " +
        "attacking creatures."

    spell {
        val creature = target(TargetFilter.Creature)
        // Every attacking creature counts, whoever controls it.
        val attackers = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count()
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature) then
            Effects.ModifyStats(attackers, attackers, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "224"
        artist = "Ron Spencer"
        flavorText = "\"The hermit dies. The outcast dies. The lone wolf dies. Only those who stick together " +
            "survive this world.\"\n—Uros, Pendelhaven elder"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca5a571a-f323-473a-b5ec-f881bea82ce1.jpg?1783943205"
        ruling(
            "2021-03-19",
            "The value of X is determined only as Strength in Numbers resolves. It won't change later in the " +
                "turn if the number of attacking creatures changes."
        )
    }
}

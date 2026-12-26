package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WingStorm = card("Wing Storm") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Wing Storm deals damage to each player equal to twice the number of creatures that player " +
        "controls with flying."

    spell {
        val flyers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
        val count = DynamicAmounts.battlefield(Player.You, flyers).count()
        effect = Effects.ForEachPlayer(Player.Each, Effects.DealDamage(count * 2, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Heather Hudson"
        flavorText = "A thousand wings beating as one can choke the sky itself."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59e66be1-f18a-433f-8504-aa1e85e22023.jpg?1783945768"
    }
}

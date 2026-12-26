package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val FlameBurst = card("Flame Burst") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Flame Burst deals X damage to any target, where X is 2 plus the number of cards named Flame Burst " +
        "in all graveyards."

    spell {
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val matches = GameObjectFilter.Any.namedInGraveyard("Flame Burst", alsoCounts = "Pardic Firecat")
            val amount = gather(Zone.GRAVEYARD, Player.Each, matches).count + 2
            run(Effects.DealDamage(amount, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "194"
        artist = "Ron Spencer"
        flavorText = "As hot as a dwarf's rage."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64bbd438-7df2-4d7b-88ad-4531ebaf3931.jpg?1783945230"
    }
}
